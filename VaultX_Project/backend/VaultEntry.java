package backend;

import java.io.Serializable;

public class VaultEntry implements Serializable {
    private String ownerUsername;
    private String siteName;
    private String usernameForSite;
    private String encryptedPassword; // AES Encrypted
    private String encryptedAesKey;   // RSA Encrypted

    private String encodedSignature; // SHA256withRSA Signature of the encrypted data

    public VaultEntry(String ownerUsername, String siteName, String usernameForSite, String encryptedPassword, String encryptedAesKey, String encodedSignature) {
        this.ownerUsername = ownerUsername;
        this.siteName = siteName;
        this.usernameForSite = usernameForSite;
        this.encryptedPassword = encryptedPassword;
        this.encryptedAesKey = encryptedAesKey;
        this.encodedSignature = encodedSignature;
    }

    public String getOwnerUsername() { return ownerUsername; }
    public String getSiteName() { return siteName; }
    public String getUsernameForSite() { return usernameForSite; }
    public String getEncryptedPassword() { return encryptedPassword; }
    public String getEncryptedAesKey() { return encryptedAesKey; }
    public String getEncodedSignature() { return encodedSignature; }
}
