# VaultX Security Architecture

VaultX is built with a "Security-First" approach, utilizing industry-standard cryptographic algorithms to ensure your data remains Zero-Knowledge and tamper-proof.

## 1. Zero-Knowledge Encryption
*   **What it means:** The server (and database) **never** sees your actual passwords.
*   **Implementation:** All encryption happens using keys that are derived from your Master Password or generated securely. The database only stores "ciphertext" (encrypted gibberish).

## 2. Strong Authentication (PBKDF2)
*   **Algorithm:** PBKDF2 (Password-Based Key Derivation Function 2) with HMAC-SHA256.
*   **Iterations:** 100,000 rounds.
*   **Salt:** Unique 16-byte random salt per user.
*   **Why:** This makes "Rainbow Table" attacks impossible and brute-forcing extremely slow. Even if a hacker steals the database, they cannot reverse-engineer your Master Password.

## 3. Hybrid Encryption Scheme (AES + RSA)
We use a combination of Symmetric and Asymmetric encryption for speed and security:
*   **AES-256 (Advanced Encryption Standard):**
    *   Each password entry in your vault is encrypted with a *unique* AES-256 key.
    *   This is the same standard used by the US Government for Top Secret data.
*   **RSA-2048 (Rivest–Shamir–Adleman):**
    *   The unique AES key for each entry is then encrypted using your personal RSA Public Key.
    *   Only your RSA Private Key (which is unlocked by your Master Password) can decrypt these keys.

## 4. Digital Signatures
*   **Integrity Check:** Every time you save a password, VaultX "signs" the data using your Private Key.
*   **Verification:** When you load data, the application checks this signature. If a hacker (or malicious admin) tries to modify your encrypted data directly in the database, the signature verification will fail, and VaultX will reject the tampered data.

## 5. Audit Logging (Immutable Ledger)
*   **Restriction:** Access to audit logs is strictly locked to the `admin` user.
*   **Tracking:** Critical actions (Login, OTP Requests, Decryption) are logged with timestamps.
*   **Forensics:** Administrators can trace unauthorized access attempts or suspicious activity.

## 6. Step-Up Authentication (OTP)
*   **2FA:** Critical actions like **Decryption** require a secondary One-Time Password (OTP).
*   **Delivery:** OTPs are sent to a simulated secure terminal (representing a mobile device/email), ensuring that even if someone steals your logged-in session, they cannot decrypt passwords without the second factor.
