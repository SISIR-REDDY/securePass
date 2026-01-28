# VaultX Project Walkthrough

This document summarizes the deliverables for your **VaultX – Secure Password Manager** Lab Evaluation.

## Deliverables

### 1. [Design Report](VaultX_Design_Report.md)
This is your primary documentation for the evaluator. It includes:
*   **System Architecture:** Zero-Knowledge, 3-Tier architecture.
*   **Authentication:** MFA flow adhering to NIST SP 800-63-2 (Level 3 Assurance).
*   **Authorization:** Full Access Control Matrix (Admin, User, Auditor).
*   **Cryptography:** Detailed explanation of the Hybrid Encryption (AES + RSA) and PBKDF2 Hashing.
*   **Viva Prep:** A section specifically designed to help you answer oral questions.

### 2. [Java Code Snippets](VaultX_Java_Snippets.md)
This file contains the "proof of implementation" code blocks.
*   **HybridEncryption.java:** Shows how to generate AES keys, encrypt data, and then encrypt the AES key with RSA.
*   **PasswordManager.java:** Implements PBKDF2 hashing with salt.
*   **AccessControl.java:** A simple Java Enums implementation of your Access Control Matrix.

## How to Present
1.  **Start with the Overview:** Explain the "Zero-Knowledge" concept to show originality.
2.  **Show the Matrix:** Walk them through the Authorization table in the report.
3.  **Explain the Crypto:** When asked about encryption, show the `HybridEncryption` code snippet to demonstrate you understand the difference between Symmetric and Asymmetric schemes.
4.  **Viva:** Use the Q&A section in the report to prepare for common questions about "Hashing vs Encryption" and "Why Salt?".

Good luck with your evaluation!
