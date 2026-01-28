# VaultX Project Design & Implementation Tasks

- [x] Create `VaultX_Design_Report.md` covering Requirements 1-3 (Overview, Auth, Authz)
    - [x] Project Overview & System Architecture
    - [x] Authentication Flow (MFA, NIST SP 800-63-2)
    - [x] Authorization Matrix (Admin, User, Auditor)
- [x] Update `VaultX_Design_Report.md` covering Requirements 4-7 (Crypto, Security)
    - [x] Encryption Logic (Hybrid AES + RSA)
    - [x] Hashing & Digital Signatures
    - [x] Encoding Techniques
    - [x] Security Levels, Risks & Countermeasures
- [x] Create `VaultX_Java_Snippets.md` with required code samples
    - [x] AES/RSA Hybrid Encryption Implementation
    - [x] Salted Password Hashing (PBKDF2/Argon2) & Digital Signature
    - [x] Access Control Matrix Implementation
- [x] Finalize `VaultX_Design_Report.md` with Viva Preparation section

## Implementation Phase
- [x] Implemenet Working Java Application (CLI)
    - [x] Create `Security` package (Encryption/Hashing utils)
    - [x] Create `Models` package (User, VaultEntry, Role)
    - [x] Create `AccessControl` package (RBAC Logic)
    - [x] Create `Main` application loop (CLI Interface)
    - [x] Create Build/Run scripts
