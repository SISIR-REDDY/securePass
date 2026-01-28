# VaultX – Secure Password Manager
## Project Design & Security Report

**Course:** 23CSE313 – Foundations of Cyber Security
**Project:** Lab Evaluation 1
**Application Type:** Secure Credential Management System

---

## 1. Project Overview & Architecture

### 1.1 Project Description
**VaultX** is a secure, enterprise-grade password management system designed to safely store, retrieve, and manage sensitive user credentials. Unlike generic storage solutions, VaultX employs a **Zero-Knowledge Architecture** where the backend server stores only encrypted blobs and hashes, ensuring that even system administrators cannot access user passwords in plaintext.

The system features a **Hybrid Encryption Model** combining the speed of symmetric encryption (AES) with the security of asymmetric encryption (RSA), tailored for a multi-user environment structured around Role-Based Access Control (RBAC).

### 1.2 System Architecture
The application follows a 3-tier architecture:

1.  **Presentation Layer (Client):** Java Swing/JavaFX Interface or CLI. Handles user input, local encryption/decryption, and displays decrypted credentials.
2.  **Application Logic Layer (Middleware):** Handles authentication logic, access control enforcement, and session management.
3.  **Data Persistence Layer (Database):** MySQL/PostgreSQL database storing:
    *   Hashed User Credentials (SHA-256/Argon2)
    *   Encrypted Access Keys (RSA Encrypted)
    *   Encrypted Password Vaults (AES Encrypted)

---

## 2. Authentication (NIST SP 800-63-2 Compliance)

The system implements **Level of Assurance (LoA) 3** compatible authentication using Multi-Factor Authentication (MFA).

### 2.1 Factors Implemented
1.  **Something You Know:** Access Password (Primary).
2.  **Something You Have:** One-Time Password (OTP) sent to registered email (or simulated via console for lab environment).

### 2.2 E-Authentication Architecture Flow
Following the NIST model:
1.  **Registration:**
    *   User provides `username` + `master_password`.
    *   System generates a random `User_Salt`.
    *   `Hash(password + salt)` is stored in the DB.
    *   An RSA Key Pair is generated. Public Key stored in DB; Private Key encrypted with the `master_password` (derived key) and stored.

2.  **Login Process (MFA Flow):**
    *   **Step 1 (Creds):** User enters `username` and `password`. System verifies hash.
    *   **Step 2 (OTP):** If hash matches, system generates a 6-digit OTP, expires in 60s.
    *   **Step 3 (Verification):** User enters OTP. System validates against session store.
    *   **Step 4 (Session):** On success, the user's encrypted Private Key is retrieved and decrypted locally using the session password.

---

## 3. Authorization (Access Control)

VaultX enforces strict boundaries using an **Access Control Matrix (ACM)** implemented via an Access Control List (ACL) mechanism in the database.

### 3.1 Subjects (Roles)
1.  **Admin:** System super-user. functionality. Can manage users but *cannot* decrypt user vaults (privacy separation).
2.  **User:** Standard entity. Can manage their own specific passwords.
3.  **Auditor:** Compliance role. Can view logs and integrity checks but *cannot* add/delete passwords or view encrypted values.

### 3.2 Objects (Resources)
1.  **View Password:** Decrypting and reading stored credentials.
2.  **Add Password:** creating new vault entries.
3.  **Delete Password:** Removing vault entries.
4.  **Audit Logs:** Viewing access history.

### 3.3 Authorization Matrix

| Subject \ Object | View Password | Add Password | Delete Password | Audit Logs |
| :--- | :---: | :---: | :---: | :---: |
| **Admin** | ❌ (Deny) * | ❌ (Deny) * | ✅ (Allow) | ✅ (Allow) |
| **User** | ✅ (Own Only) | ✅ (Own Only) | ✅ (Own Only) | ❌ (Deny) |
| **Auditor** | ❌ (Deny) | ❌ (Deny) | ❌ (Deny) | ✅ (Allow) |

*\* Note: Admins are denied "View" and "Add" access to User passwords to preserve privacy and prevent Insider Threats. They can only delete accounts or reset locks.*

### 3.4 Implementation Logic
The Authorization Check is performed at the Controller level:

```java
if (currentUser.role != Role.ADMIN && request.action == Action.DELETE_USER) {
    throw new SecurityException("Access Denied: Isufficient Privileges");
}
```

---

## 4. Encryption (Hybrid Model)

To solve the key management problem, we use a **Hybrid Encryption Scheme**.

### 4.1 Key Generation & Exchange
*   **Symmetric Key (AES-256):** Generated randomly for each password entry. Used to encrypt the actual credential data. Fast and efficient.
*   **Asymmetric Key (RSA-2048):** Generated per user. The Public Key is stored openly. The Private Key is encrypted with the user's master password.

### 4.2 Encryption Process (Add Password)
1.  User enters `Site`, `Username`, `Password`.
2.  System generates a random `AES_Key`.
3.  `Cipher_Text = AES_Encrypt(Data, AES_Key)`
4.  `Encrypted_Key = RSA_Encrypt(AES_Key, User_Public_Key)`
5.  Database stores: `{Cipher_Text, Encrypted_Key}`. 
    *   *Note: The server never sees the raw AES key or the raw Password.*

### 4.3 Decryption Process (View Password)
1.  User authenticates -> Private Key is decrypted into memory.
2.  System fetches `{Cipher_Text, Encrypted_Key}`.
3.  `AES_Key = RSA_Decrypt(Encrypted_Key, User_Private_Key)`
4.  `Data = AES_Decrypt(Cipher_Text, AES_Key)`

---

## 5. Hashing & Digital Signatures

### 5.1 Password Hashing (Integrity & Storage)
We use **PBKDF2 (Password-Based Key Derivation Function 2)** with HMAC-SHA256.
*   **Salt:** A unique 16-byte random salt is generated for every user.
*   **Iterations:** 100,000 iterations to resist GPU Brute-force attacks.
*   **Formula:** `Derived_Key = PBKDF2(HMAC-SHA256, Password, Salt, 100000, 256)`

### 5.2 Digital Signature (Non-Repudiation)
When a user modifies a password, a digital signature is created to verify authenticity.
1.  Hash the modified record: `H = SHA256(Record_Data)`
2.  Sign the hash: `Signature = RSA_Sign(H, User_Private_Key)`
3.  Store signature.
4.  **Verification:** Admin/Auditor can use `User_Public_Key` to verify that the record was indeed signed by the user and hasn't been tampered with by the DB admin.

---

## 6. Encoding Techniques

Encoding is NOT encryption. It is used for safe data transport.

*   **Base64 Encoding:** Used to convert binary data (Ciphertext, Keys, Salts) into ASCII strings for storage in the database (VARCHAR fields) and transmission over JSON/XML.
*   **Difference:**
    *   *Encoding* (Base64) formats data (Public, Reversible).
    *   *Encryption* (AES) scrambles data (Secret, requires Key).

---

## 7. Security Levels & Risk Analysis

### 7.1 Security Levels
*   **L1 (Transport):** TLS 1.3 enforced for all client-server communication.
*   **L2 (Storage):** AES-256 for data at rest.
*   **L3 (Application):** Input validation to prevent SQL Injection and XSS.

### 7.2 Risks & Countermeasures

| Attack Vector | Countermeasure |
| :--- | :--- |
| **SQL Injection** | Use of Prepared Statements (Java PreparedStatement) for all DB queries. |
| **Brute Force** | Account lockout after 3 failed attempts; PBKDF2 slow hashing. |
| **Man-in-the-Middle** | TLS/SSL Certificates; Digital Signatures on records. |
| **Insider Threat (DB Admin)** | Zero-Knowledge architecture (Admin sees only blobs). |

---

## 8. Viva Preparation (Oral Exam Points)

*   **Q: Why Hybrid Encryption?**
    *   **A:** RSA is slow for large data. AES is fast. We use RSA to safely share/store the small AES key, and AES to encrypt the large data. Best of both worlds.
*   **Q: Difference between Hashing and Encryption?**
    *   **A:** Encryption is reversible (two-way) if you have the key. Hashing is one-way (irreversible). Passwords are hashed; credentials are encrypted.
*   **Q: Why Salt?**
    *   **A:** To prevent Rainbow Table attacks. Two users with the same password "password123" will have completely different hashes due to unique salts.
*   **Q: What is the NIST guideline you followed?**
    *   **A:** SP 800-63-2. Specifically the differentiation of registration, authentication, and the use of MFA (Level 3 Assurance).

---

