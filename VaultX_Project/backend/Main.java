package backend;

import javax.crypto.SecretKey;
import java.io.*;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.util.*;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static VaultXData dbData; // Single Source of Truth
    private static User currentUser = null;

    public static void main(String[] args) {
        try {
            WebServer.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void showAuthMenu() {
        System.out.println("\n[1] Register  [2] Login  [3] Exit");
        System.out.print("> ");
        String choice = scanner.nextLine();

        try {
            switch (choice) {
                case "1":
                    handleRegistration();
                    break;
                case "2":
                    handleLogin();
                    break;
                case "3":
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void handleRegistration() throws Exception {
        System.out.println("\n--- Registration ---");
        System.out.print("Username: ");
        String username = scanner.nextLine();
        if (dbData.users.containsKey(username)) {
            System.out.println("User already exists!");
            return;
        }

        System.out.print("Master Password: ");
        String password = scanner.nextLine();

        // Use AuthService
        User newUser = AuthService.register(username, password, Role.USER);
        dbData.users.put(username, newUser);
        DatabaseService.saveData(dbData);
        
        System.out.println("Registration Successful! Keys Generated. Please Login.");
    }

    private static void handleLogin() throws Exception {
        System.out.println("\n--- Login ---");
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        // 1. Core Auth Check (Hash)
        User user = AuthService.login(username, password, dbData.users);
        if (user == null) {
            System.out.println("Authentication Failed.");
            return;
        }

        // 2. MFA Step (OTP)
        String otp = OTPService.generateOTP(username);
        System.out.println("[MFA] EMAIL SIMULATION: Your OTP is: " + otp); 
        System.out.print("Enter OTP: ");
        String inputOtp = scanner.nextLine();
        
        if (!OTPService.validateOTP(username, inputOtp)) {
            System.out.println("MFA Failed! Access Denied.");
            return;
        }

        currentUser = user;
        System.out.println("Login Successful! Welcome, " + currentUser.getUsername());
    }

    private static void showMainMenu() {
        System.out.println("\n--- Main Menu (" + currentUser.getRole() + ") ---");
        System.out.println("[1] View Passwords");
        System.out.println("[2] Add Password");
        System.out.println("[3] Delete Password");
        System.out.println("[4] Audit Logs (Auditor Only)");
        System.out.println("[5] Logout");
        System.out.print("> ");

        String choice = scanner.nextLine();

        try {
            switch (choice) {
                case "1":
                    viewPasswords();
                    break;
                case "2":
                    addPassword();
                    break;
                case "3":
                    deletePassword();
                    break;
                case "4":
                    auditLogs();
                    break;
                case "5":
                    currentUser = null;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void addPassword() throws Exception {
        if (!AccessControl.isAllowed(currentUser.getRole(), AccessControl.Action.ADD, true)) {
            System.out.println("Access Denied.");
            return;
        }

        System.out.print("Site Name: ");
        String site = scanner.nextLine();
        System.out.print("Site Username: ");
        String siteUser = scanner.nextLine();
        System.out.print("Site Password: ");
        String sitePass = scanner.nextLine();

        // 1. Generate AES Key (Using CryptoService)
        SecretKey aesKey = CryptoService.generateAESKey();

        // 2. Encrypt Password
        String encryptedPass = CryptoService.encryptData(sitePass, aesKey);

        // 3. Encrypt AES Key with User's Public Key
        String encryptedAesKey = CryptoService.encryptAESKey(aesKey, currentUser.getPublicKey());

        // 4. Digital Signature
        PrivateKey privateKey = getPrivateKey(currentUser);
        String dataToSign = site + encryptedPass;
        String signature = SignatureService.signData(dataToSign, privateKey);

        VaultEntry entry = new VaultEntry(currentUser.getUsername(), site, siteUser, encryptedPass, encryptedAesKey, signature);
        dbData.vaultEntries.add(entry);
        DatabaseService.saveData(dbData);
        
        System.out.println("Password saved securely (Encrypted + Signed)!");
    }

    private static void viewPasswords() throws Exception {
        System.out.println("\n--- Your Vault ---");
        boolean found = false;

        // Retrieve User's Private Key
        PrivateKey privateKey = getPrivateKey(currentUser);

        for (VaultEntry entry : dbData.vaultEntries) {
            boolean isOwner = entry.getOwnerUsername().equals(currentUser.getUsername());
            
            // Check Access Control
            if (AccessControl.isAllowed(currentUser.getRole(), AccessControl.Action.VIEW, isOwner)) {
                if (isOwner) {
                    // Integrity Check First
                    String dataToVerify = entry.getSiteName() + entry.getEncryptedPassword();
                    boolean isValid = SignatureService.verifySignature(dataToVerify, entry.getEncodedSignature(), currentUser.getPublicKey());
                    
                    String integrityStatus = isValid ? "[Integrity OK]" : "[TAMPERED!]";
                    
                    if (!isValid) {
                        System.out.println("WARNING: Record for " + entry.getSiteName() + " verification failed!");
                        continue;
                    }

                    // Decrypt Flow
                    SecretKey aesKey = CryptoService.decryptAESKey(entry.getEncryptedAesKey(), privateKey);
                    String plainPass = CryptoService.decryptData(entry.getEncryptedPassword(), aesKey);
                    
                    System.out.println(integrityStatus + " Site: " + entry.getSiteName() + " | User: " + entry.getUsernameForSite() + " | Pass: " + plainPass);
                    found = true;
                }
            }
        }
        
        if (!found) System.out.println("No passwords found.");
    }

    private static void deletePassword() {
        if (!AccessControl.isAllowed(currentUser.getRole(), AccessControl.Action.DELETE, true)) {
            System.out.println("Access Denied.");
            return;
        } 
        
        System.out.print("Enter Site Name to delete: ");
        String site = scanner.nextLine();
        
        boolean removed = dbData.vaultEntries.removeIf(e -> e.getOwnerUsername().equals(currentUser.getUsername()) && e.getSiteName().equals(site));
        if (removed) {
             DatabaseService.saveData(dbData);
             System.out.println("Deletion process completed.");
        } else {
             System.out.println("Item not found.");
        }
    }

    private static void auditLogs() {
        if (!AccessControl.isAllowed(currentUser.getRole(), AccessControl.Action.AUDIT, false)) {
            System.out.println("Access Denied: Auditors Only.");
            return;
        }
        System.out.println("--- Audit Log ---");
        System.out.println("User 'admin' registered.");
        System.out.println("User '" + currentUser.getUsername() + "' accessed audit logs.");
    }

    // Helper to get Private Key from User model
    private static PrivateKey getPrivateKey(User user) throws Exception {
        byte[] keyBytes = Base64Util.decode(user.getEncryptedPrivateKey());
        java.security.KeyFactory kf = java.security.KeyFactory.getInstance("RSA");
        return kf.generatePrivate(new java.security.spec.PKCS8EncodedKeySpec(keyBytes));
    }
}
