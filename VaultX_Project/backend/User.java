package backend;

import java.security.PublicKey;
import java.io.Serializable;

public class User implements Serializable {
    private String username;
    private Role role;
    private String passwordHash;
    private String salt;
    private PublicKey publicKey;
    private String encryptedPrivateKey; // Encrypted with Master Password

    public User(String username, Role role, String passwordHash, String salt, PublicKey publicKey, String encryptedPrivateKey) {
        this.username = username;
        this.role = role;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.publicKey = publicKey;
        this.encryptedPrivateKey = encryptedPrivateKey;
    }

    // Getters
    public String getUsername() { return username; }
    public Role getRole() { return role; }
    public String getPasswordHash() { return passwordHash; }
    public String getSalt() { return salt; }
    public PublicKey getPublicKey() { return publicKey; }
    public String getEncryptedPrivateKey() { return encryptedPrivateKey; }
}
