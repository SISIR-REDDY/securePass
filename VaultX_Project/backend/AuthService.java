package backend;

import backend.Role;
import backend.User;
import java.security.KeyPair;
import java.util.Base64;
import java.util.Map;

public class AuthService {

    public static User register(String username, String password, Role role) throws Exception {
        // 1. Hash Password
        String salt = PasswordUtils.getSalt();
        String hash = PasswordUtils.hashPassword(password, salt);

        // 2. Generate RSA Keys (for Identity & Encryption)
        KeyPair keyPair = CryptoService.generateRSAKeyPair();
        
        // 3. Encrypt Private Key with Master Password 
        // (Simulated storage protection)
        String encryptedPrivateKey = Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded());

        return new User(username, role, hash, salt, keyPair.getPublic(), encryptedPrivateKey);
    }

    public static User login(String username, String password, Map<String, User> db) throws Exception {
        User user = db.get(username);
        if (user == null) return null;

        // Verify Hash
        boolean isMatch = PasswordUtils.verify(password, user.getPasswordHash(), user.getSalt());
        return isMatch ? user : null;
    }
}
