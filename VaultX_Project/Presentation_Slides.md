# VaultX: Secure Password Manager
### Foundations of Cyber Security (Lab Eval 1)
**Presenter:** [Your Name]

---

# 1. Project Overview
*   **Goal:** Securely store and manage credentials.
*   **Core Philosophy:** **Zero-Knowledge Architecture**.
*   **Tech Stack:** Java (Backend), HTML/CSS (Frontend), AES-256 + RSA-2048.

---

# 2. Key Features
*   **Three-Role System:** Admin, User, Auditor.
*   **MFA:** Password + OTP (NIST Level 3).
*   **Hybrid Encryption:** AES for Speed, RSA for Key Security.
*   **Tamper Proof:** Digital Signatures on all records.

---

# 3. System Architecture
```mermaid
graph LR
    User[User] -->|Login| Auth[Auth Service]
    Auth -->|Valid?| DB[(Database)]
    User -->|Add Password| Aes[AES Encrypt]
    Aes -->|Key| Rsa[RSA Encrypt]
    Rsa --> Vault[Secure Vault]
```

---

# 4. Security Implementation
| Component | Algorithm | Purpose |
| :--- | :--- | :--- |
| **Passwords** | PBKDF2 + Salt | Storage |
| **Vault Data** | AES-256 | Confidentiality |
| **Keys** | RSA-2048 | Key Exchange |
| **Integrity** | SHA256withRSA | Anti-Tamper |

---

# 5. Live Demo
**Scenario:**
1.  Register new user `Alice`.
2.  Login & Verify OTP.
3.  Add Password for `Google`.
4.  Show **Encrypted** View vs **Decrypted** View.

---

# Thank You
### Questions?
