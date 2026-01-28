# VaultX – Viva Questions & Answers

## 🔐 Core Security Concepts

### Q1: Why did you use Hybrid Encryption instead of just AES?
**A:** AES is fast but has a "Key Distribution Problem" – how do we safely store the key? RSA is good for keys (Asymmetric) but too slow for large data. 
**Solution:** I use AES to encrypt the password (Fast), and RSA to encrypt the small AES key (Secure). Best of both worlds.

### Q2: What is Zero-Knowledge Architecture?
**A:** It means the server (database) knows *nothing* about the user's data. Even if a hacker dumps the database, they only see encrypted blobs. Only the user has the Private Key to decrypt them.

### Q3: Explain your Authentication Flow. Which NIST level is it?
**A:** It follows **NIST SP 800-63-2 Level 3 (LoA-3)**.
1.  **Identification:** Username.
2.  **Authentication:** Password (Something you Know) -> Hashed with Salt.
3.  **Verification:** OTP (Something you Have).

### Q4: Why use Salt with Hashing?
**A:** To prevent **Rainbow Table Attacks**. Without salt, two users with the password "123456" would have the same hash `7c4a8d...`. With salt, their hashes are completely different.

---

## 💻 Technical Implementation

### Q5: What is the difference between Encoding and Encryption?
**A:** 
*   **Encoding (Base64):** Changes format (Binary -> Text). It is NOT secure; anyone can decode it.
*   **Encryption (AES):** Scrambles data using a math formula + Secret Key. Cannot be reversed without the key.

### Q6: How do you ensure the admin cannot see user passwords?
**A:** The `AccessControl.java` class denies `VIEW` permission to the `ADMIN` role for User objects. Also, cryptographically, the Admin does not possess the User's Private Key, so decryption is mathematically impossible for them.

### Q7: Where are the keys stored?
**A:** 
*   **Public Key:** Stored openly in the DB.
*   **Private Key:** Encrypted with the user's Master Password and stored. It is temporarily decrypted into RAM only during the login session.

### Q8: What happens if I forget my Master Password?
**A:** In a Zero-Knowledge system, **your data is lost**. Since the server doesn't know your password, it cannot recover your Private Key. This is a security feature, not a bug.

---

## 🛡 Attack Scenarios

### Q9: How does this prevent SQL Injection?
**A:** By using **Prepared Statements** (or in this Java simulation, strongly typed Object models) rather than string concatenation for queries.

### Q10: What if someone intercepts the OTP?
**A:** The OTP is valid for one-time use only and expires shortly. Without the first factor (Password), the OTP alone is useless (MFA protection).
