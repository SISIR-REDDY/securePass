# VaultX – Secure Password Manager

**Course:** 23CSE313 – Foundations of Cyber Security
**Project:** Lab Evaluation 1
**Tech Stack:** Java, AES-256, RSA-2048, PBKDF2, SHA-256

---

## 1. Project Overview
VaultX is a secure, role-based password manager that uses **Hybrid Encryption** and **Zero-Knowledge Architecture**.

### User Roles
| Role | Permissions |
| :--- | :--- |
| **Admin** | Manage users, delete accounts, view audit logs. Cannot view user passwords. |
| **User** | Store, view (decrypt), add, and delete their own passwords. |
| **Auditor** | View audit logs only. Read-only access. |

---

## 2. System Architecture & Tech Stack

### Backend (Java)
*   `vaultx.security`: Contains **HybridEncryption** (AES+RSA) and **PasswordUtils** (PBKDF2 Hashing).
*   `vaultx.access`: Contains **AccessControl** (RBAC Logic).
*   `vaultx.models`: Data objects for Users and Vault Entries.

### Storage (Simulated Database)
*   **Encrypted Storage:** Passwords are never stored in plaintext. 
*   **Structure:** `{ "website", "AES_Encrypted_Password", "RSA_Encrypted_Key" }`

---

## 3. Security Features (Viva Points)

### Authentication (MFA)
1.  **Login:** Verifies `PBKDF2(Password + Salt)`.
2.  **MFA:** Simulates an OTP (Something You Have) after password verification (Something You Know).

### Hybrid Encryption (The Core Feature)
*   **Why Hybrid?** RSA is too slow for large data. AES is fast.
*   **Process:** 
    1.  Generate random **AES Key**.
    2.  Encrypt Password with AES.
    3.  Encrypt AES Key with User’s **RSA Public Key**.
    4.  Store both.

### Access Control
*   **Programmatic Enforcement:**
    ```java
    if (currentUser.role != Role.ADMIN && action == DELETE_USER) throw new SecurityException();
    ```

---

## 4. How to Run
**(Requires Java Installed)**

1.  Open Terminal in this folder.
2.  Run the script:
    ```cmd
    .\run.bat
    ```
3.  **Demo Flow:**
    *   Register as `alice` / `pass123`.
    *   Login (Enter OTP `123456`).
    *   Add Password for `facebook.com`.
    *   View Password (Decryption happens here).
    *   Logout and Login as `admin` to show you CANNOT see Alice's password.

---
