package backend;

import java.util.Base64;

public class Base64Util {
    
    // Encode bytes to String
    public static String encode(byte[] data) {
        return Base64.getEncoder().encodeToString(data);
    }

    // Decode String to bytes
    public static byte[] decode(String data) {
        return Base64.getDecoder().decode(data);
    }
}
