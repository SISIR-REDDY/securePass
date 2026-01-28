package backend;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;

public class OTPService {
    
    // Simulating OTP storage (Username -> OTP)
    private static Map<String, String> otpStorage = new HashMap<>();
    private static Map<String, String> userTotpSecrets = new HashMap<>(); // Username -> Secret (Base32)
    private static SecureRandom random = new SecureRandom();

    // EMAIL CONFIGURATION - USER MUST UPDATE THIS
    private static final String SENDER_EMAIL = "sisirreddy771@gmail.com";
    private static final String SENDER_PASSWORD = "ayom mmyo ubss pdxj"; // App Password, NOT login password

    public static String generateOTP(String username) {
        int otpValue = 100000 + random.nextInt(900000); // 6-digit random code
        String otp = String.valueOf(otpValue);
        otpStorage.put(username, otp);
        
        // Log to terminal as backup
        System.out.println(">>> OTP Generated: " + otp);

        // SEND REAL EMAIL
        // For 'admin' user (testing), send to the sender's email so they can see it working.
        // Otherwise, send to username@gmail.com
        String recipient;
        if (username.equalsIgnoreCase("admin")) {
            recipient = SENDER_EMAIL;
            System.out.println(">>> [TEST MODE] Username is 'admin', sending OTP to your configured SENDER_EMAIL.");
        } else {
            recipient = username.contains("@") ? username : username + "@gmail.com";
        }
        
        sendEmail(recipient, otp);
        
        return otp;
    }

    public static void sendEmail(String recipient, String otp) {
        System.out.println("Attempting to send email to " + recipient + "...");
        
        // Properties
        java.util.Properties props = new java.util.Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        // Session
        javax.mail.Session session = javax.mail.Session.getInstance(props, new javax.mail.Authenticator() {
            @Override
            protected javax.mail.PasswordAuthentication getPasswordAuthentication() {
                // Google App Passwords are often copied with spaces. We must strip them.
                String cleanPassword = SENDER_PASSWORD.replace(" ", "").trim();
                return new javax.mail.PasswordAuthentication(SENDER_EMAIL, cleanPassword);
            }
        });

        try {
            javax.mail.Message message = new javax.mail.internet.MimeMessage(session);
            message.setFrom(new javax.mail.internet.InternetAddress(SENDER_EMAIL));
            message.setRecipients(javax.mail.Message.RecipientType.TO, javax.mail.internet.InternetAddress.parse(recipient));
            message.setSubject("VaultX Security Code");
            message.setText("Your VaultX One-Time Password is: " + otp + "\n\nThis code expires in 5 minutes.");

            javax.mail.Transport.send(message);
            System.out.println(">>> EMAIL SENT SUCCESSFULLY TO " + recipient);

        } catch (javax.mail.AuthenticationFailedException e) {
            System.out.println("\n!!! AUTHENTICATION FAILED !!!");
            System.out.println("Error: " + e.getMessage());
            System.out.println("---------------------------------------------------");
            System.out.println("SOLUTION: You are likely using your Login Password.");
            System.out.println("You MUST use a Google App Password (16 characters).");
            System.out.println("Go to: Google Account > Security > 2-Step Verification > App Passwords");
            System.out.println("---------------------------------------------------\n");
        } catch (javax.mail.MessagingException e) {
            System.out.println("!!! FAILED TO SEND EMAIL: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static boolean validateOTP(String username, String inputOtp) {
        // 1. Check Standard Email OTP
        if (otpStorage.containsKey(username)) {
            String validOtp = otpStorage.get(username);
            if (validOtp.equals(inputOtp)) {
                otpStorage.remove(username); // One-time use
                return true;
            }
        }
        
        // 2. Check TOTP from Authenticator App (if secret exists)
        if (userTotpSecrets.containsKey(username)) {
             try {
                 String secret = userTotpSecrets.get(username);
                 if (checkTotp(secret, inputOtp)) {
                     return true;
                 }
             } catch (Exception e) {
                 e.printStackTrace();
             }
        }
        
        return false;
    }

    // --- TOTP Logic (Time-based One-Time Password) ---

    // Generate a random Base32 secret for the user
    public static String generateSecretKey(String username) {
        // Base32 alphabet: A-Z, 2-7
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            sb.append(alphabet.charAt(random.nextInt(alphabet.length())));
        }
        String secret = sb.toString();
        userTotpSecrets.put(username, secret);
        return secret;
    }
    
    public static String getSecret(String username) {
        return userTotpSecrets.get(username);
    }

    private static boolean checkTotp(String secret, String inputCode) {
        long timeIndex = System.currentTimeMillis() / 1000 / 30; // 30 second window
        // Check current window and previous window (to account for drift)
        return verifyCode(secret, inputCode, timeIndex) || verifyCode(secret, inputCode, timeIndex - 1);
    }

    private static boolean verifyCode(String secret, String inputCode, long timeIndex) {
        try {
            String generated = generateTOTP(secret, timeIndex);
            return generated.equals(inputCode);
        } catch (Exception e) {
            return false;
        }
    }

    private static String generateTOTP(String secret, long timeIndex) throws Exception {
        byte[] keyBytes = decodeBase32(secret);
        byte[] data = new byte[8];
        for (int i = 8; i-- > 0; timeIndex >>>= 8) {
            data[i] = (byte) timeIndex;
        }

        javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA1");
        mac.init(new javax.crypto.spec.SecretKeySpec(keyBytes, "HmacSHA1"));
        byte[] hash = mac.doFinal(data);

        int offset = hash[hash.length - 1] & 0xF;
        long truncatedHash = 0;
        for (int i = 0; i < 4; ++i) {
            truncatedHash <<= 8;
            truncatedHash |= (hash[offset + i] & 0xFF);
        }

        truncatedHash &= 0x7FFFFFFF;
        truncatedHash %= 1000000;

        return String.format("%06d", truncatedHash);
    }
    
    private static byte[] decodeBase32(String base32) {
        // Simplified Base32 decoder
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
        base32 = base32.toUpperCase().replaceAll("[=]", "");
        int l = base32.length();
        byte[] out = new byte[l * 5 / 8];
        int i = 0, j = 0, val = 0, bits = 0;
        for (char c : base32.toCharArray()) {
            val = (val << 5) | alphabet.indexOf(c);
            bits += 5;
            if (bits >= 8) {
                out[i++] = (byte) ((val >> (bits - 8)) & 0xFF);
                bits -= 8;
            }
        }
        return out;
    }
}
