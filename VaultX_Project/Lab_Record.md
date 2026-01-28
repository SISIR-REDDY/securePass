# Lab Record: VaultX – Secure Password Manager

**Student Name:** [Your Name]
**Roll Number:** [Your Roll No]
**Course:** Foundations of Cyber Security (23CSE313)
**Experiment:** Lab Evaluation 1

---

## 1. Aim
To design and develop a secure Password Manager application ("VaultX") that implements NIST-compliant authentication, hybrid encryption for data storage, and Role-Based Access Control (RBAC).

## 2. Tools & Technologies
*   **Language:** Java (JDK 17)
*   **Cryptography:** `javax.crypto` (AES-256), `java.security` (RSA-2048, SHA-256)
*   **Frontend:** HTML5, CSS3
*   **Architecture:** Zero-Knowledge, 3-Tier Layered Architecture

## 3. Implementation Details

### 3.1 Authentication (MFA)
We implemented a Multi-Factor Authentication system achieving implementation of **NIST LoA-3**.
*   **Factor 1:** Password (Hashed using PBKDF2 with HMAC-SHA256 and 16-byte random salt).
*   **Factor 2:** OTP (Time-sensitive 6-digit code for identity verification).

### 3.2 Hybrid Encryption
To ensure secure storage and key management, we used a hybrid approach:
*   **Data Encryption:** Passwords are encrypted using **AES-256**.
*   **Key Encryption:** The AES key is encrypted using the user's **RSA-2048 Public Key**.
*   **Decryption:** Requires the user's Private Key, which is unlocked only upon successful login.

### 3.3 Integrity & Access Control
*   **Integrity:** Every vault entry is digitally signed using the user's Private Key (`SHA256withRSA`).
*   **Authorization:** An Access Control Matrix (ACM) enforces strict boundaries between Admin, User, and Auditor roles.

## 4. Code Modules (Core Logic)

**Snippet: Hybrid Encryption (CryptoService.java)**
```java
public static String encryptAESKey(SecretKey aesKey, PublicKey userPublicKey) throws Exception {
    Cipher cipher = Cipher.getInstance("RSA");
    cipher.init(Cipher.ENCRYPT_MODE, userPublicKey);
    return Base64.getEncoder().encodeToString(cipher.doFinal(aesKey.getEncoded()));
}
```

**Snippet: PBKDF2 Hashing (PasswordUtils.java)**
```java
PBEKeySpec spec = new PBEKeySpec(passwordChars, saltBytes, 100000, 256);
SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
byte[] hash = skf.generateSecret(spec).getEncoded();
```

## 5. Output Results

1.  **Registration:** Successful creation of User `alice` with generated RSA Key Pair.
2.  **Login:** Validated Password Hash -> Requested OTP -> Access Granted.
3.  **Vault Storage:**
    *   Site: `google.com`
    *   Encrypted AES Key: `MIIBIjANBgkqh...`
    *   Encrypted Password: `U2FsdGVkX19...`
4.  **Decryption:** Original password retrieved successfully using Private Key.

## 6. Conclusion
The "VaultX" project successfully demonstrates the application of cryptographic primitives to solve real-world security challenges. The system ensures confidentiality (AES), integrity (Signatures), and availability (Persistence), meeting all specified security requirements.
