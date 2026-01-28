# VaultX – Core Security Implementations (Java)

This document contains precise Java code snippets for the Critical Security Components.

---

## 1. Hybrid Encryption (AES + RSA)
**Requirement:** Encrypt password using AES; encrypt AES key using RSA.

```java
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.PublicKey;
import java.security.PrivateKey;
import java.util.Base64;

public class HybridEncryption {

    // 1. Generate AES Key (Per Entry)
    public static SecretKey generateAESKey() throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(256); // AES-256
        return keyGen.generateKey();
    }

    // 2. Encrypt Data with AES
    public static String encryptData(String data, SecretKey aesKey) throws Exception {
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, aesKey);
        byte[] encryptedBytes = cipher.doFinal(data.getBytes());
        return Base64.getEncoder().encodeToString(encryptedBytes); // Encoding (Req 6)
    }

    // 3. Encrypt AES Key with RSA (Hybrid Step)
    public static String encryptAESKey(SecretKey aesKey, PublicKey userPublicKey) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, userPublicKey);
        byte[] encryptedKeyBytes = cipher.doFinal(aesKey.getEncoded());
        return Base64.getEncoder().encodeToString(encryptedKeyBytes);
    }
    
    // 4. Decrypt AES Key with RSA
    public static SecretKey decryptAESKey(String encryptedKeyStr, PrivateKey userPrivateKey) throws Exception {
        byte[] encryptedKeyBytes = Base64.getDecoder().decode(encryptedKeyStr);
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, userPrivateKey);
        byte[] decryptedKeyBytes = cipher.doFinal(encryptedKeyBytes);
        return new SecretKeySpec(decryptedKeyBytes, 0, decryptedKeyBytes.length, "AES");
    }
}
```

---

## 2. Secure Hashing & Verification (PBKDF2)
**Requirement:** Hash passwords with Salt.

```java
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;

public class PasswordManager {

    // Generate Random Salt
    public static String getSalt() throws Exception {
        SecureRandom sr = SecureRandom.getInstance("SHA1PRNG");
        byte[] salt = new byte[16];
        sr.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    // Hash Password with PBKDF2
    public static String hashPassword(String password, String salt) throws Exception {
        int iterations = 100000;
        int keyLength = 256;
        char[] passwordChars = password.toCharArray();
        byte[] saltBytes = Base64.getDecoder().decode(salt);

        PBEKeySpec spec = new PBEKeySpec(passwordChars, saltBytes, iterations, keyLength);
        SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] hash = skf.generateSecret(spec).getEncoded();
        
        return Base64.getEncoder().encodeToString(hash);
    }

    // Boolean Verification Check
    public static boolean verify(String enteredPassword, String storedHash, String storedSalt) throws Exception {
        String newHash = hashPassword(enteredPassword, storedSalt);
        return newHash.equals(storedHash);
    }
}
```

---

## 3. Digital Signature (Authentication)
**Requirement:** Sign record to ensure integrity.

```java
import java.security.Signature;

public class DigitalSig {
    
    public static String signData(String data, PrivateKey privateKey) throws Exception {
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(privateKey);
        signature.update(data.getBytes());
        return Base64.getEncoder().encodeToString(signature.sign());
    }

    public static boolean verifySignature(String data, String sigStr, PublicKey publicKey) throws Exception {
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initVerify(publicKey);
        signature.update(data.getBytes());
        return signature.verify(Base64.getDecoder().decode(sigStr));
    }
}
```

---

## 4. Access Control Matrix (Authorization)
**Requirement:** Enforce Subject/Object matrix.

```java
enum Role { ADMIN, USER, AUDITOR }
enum Action { VIEW, ADD, DELETE, AUDIT }

public class AccessControl {
    
    public static boolean isAllowed(Role subject, Action action, boolean isOwner) {
        // Access Control Matrix Logic
        switch (subject) {
            case ADMIN:
                // Admin can delete/audit, but NOT view/add user passwords (Privacy)
                if (action == Action.DELETE || action == Action.AUDIT) return true;
                return false; 
                
            case USER:
                // User can do everything on their OWN data, but cannot Audit
                if (isOwner && action != Action.AUDIT) return true;
                return false;
                
            case AUDITOR:
                // Auditor can ONLY Audit
                if (action == Action.AUDIT) return true;
                return false;
                
            default:
                return false;
        }
    }
}
```
