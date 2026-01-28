package backend;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import javax.crypto.SecretKey;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.util.*;
import java.util.stream.Collectors;

public class WebServer {

    private static final int PORT = 8000;
    private static VaultXData dbData;

    public static void start() throws IOException {
        dbData = DatabaseService.loadData();
        
        // Ensure admin exists
        if (dbData.users.isEmpty()) {
            try {
                User admin = AuthService.register("admin", "admin123", Role.ADMIN);
                dbData.users.put("admin", admin);
                DatabaseService.saveData(dbData);
                System.out.println("[Init] Admin user created (admin / admin123)");
            } catch (Exception e) { e.printStackTrace(); }
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // API Endpoints
        server.createContext("/api/register", new RegisterHandler());
        server.createContext("/api/login", new LoginHandler());
        server.createContext("/api/otp", new OtpHandler());
        server.createContext("/api/resend-otp", new ResendOtpHandler());
        server.createContext("/api/vault", new VaultHandler());
        server.createContext("/api/add", new AddPasswordHandler());
        server.createContext("/api/decrypt", new DecryptHandler());
        server.createContext("/api/audit", new AuditHandler());

        // Static File Server
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null); // default executor
        System.out.println("Starting Server on port " + PORT + "...");
        System.out.println("Open http://localhost:" + PORT + "/login.html in your browser.");
        server.start();
    }

    // --- Handlers ---

    static class RegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            handleCORS(exchange);
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                Map<String, String> params = parseJson(body);
                
                String username = params.get("username");
                String password = params.get("password");

                if (dbData.users.containsKey(username)) {
                    sendResponse(exchange, 400, "{\"error\": \"User already exists\"}");
                    return;
                }

                try {
                    User newUser = AuthService.register(username, password, Role.USER);
                    dbData.users.put(username, newUser);
                    DatabaseService.saveData(dbData);
                    
                    // Generate TOTP Secret
                    String totpSecret = OTPService.generateSecretKey(username);
                    System.out.println("[Init] TOTP Secret for " + username + ": " + totpSecret);
                    
                    sendResponse(exchange, 200, "{\"message\": \"Registration successful\", \"totpSecret\": \"" + totpSecret + "\"}");
                } catch (Exception e) {
                    sendResponse(exchange, 500, "{\"error\": \"" + e.getMessage() + "\"}");
                }
            } else if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 204, "");
            } else {
                sendResponse(exchange, 405, "Method Not Allowed");
            }
        }
    }

    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            handleCORS(exchange);
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                Map<String, String> params = parseJson(body);

                String username = params.get("username");
                String password = params.get("password");

                try {
                    User user = AuthService.login(username, password, dbData.users);
                    if (user != null) {
                        // Generate OTP
                        // Generate OTP
                        OTPService.generateOTP(username); // Logging happens inside now
                        logAudit(username, "LOGIN_ATTEMPT", "User logged in (OTP Requested)");
                        sendResponse(exchange, 200, "{\"message\": \"Credentials valid\", \"requireOtp\": true}");
                    } else {
                        sendResponse(exchange, 401, "{\"error\": \"Invalid credentials\"}");
                    }
                } catch (Exception e) {
                    sendResponse(exchange, 500, "{\"error\": \"" + e.getMessage() + "\"}");
                }
            } else if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 204, "");
            }
        }
    }

    static class OtpHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            handleCORS(exchange);
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                Map<String, String> params = parseJson(body);
                String username = params.get("username");
                String otp = params.get("otp");

                if (OTPService.validateOTP(username, otp)) {
                     // In a real app we would issue a JWT here. 
                     // For this simple demo, we'll basically verify it on client side storage.
                     User user = dbData.users.get(username);
                     String role = user.getRole().toString();
                     logAudit(username, "LOGIN_SUCCESS", "OTP Verified. Role: " + role);
                     sendResponse(exchange, 200, "{\"success\": true, \"username\": \"" + username + "\", \"role\": \"" + role + "\"}");
                } else {
                    sendResponse(exchange, 401, "{\"error\": \"Invalid OTP\"}");
                }
            } else if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 204, "");
            }
        }
    }

    static class VaultHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            handleCORS(exchange);
            if ("GET".equals(exchange.getRequestMethod())) {
                // Parse query param for username
                String query = exchange.getRequestURI().getQuery();
                String username = null;
                if(query != null && query.contains("username=")) {
                    username = query.split("username=")[1].split("&")[0];
                }

                if (username == null || !dbData.users.containsKey(username)) {
                    sendResponse(exchange, 401, "{\"error\": \"Unauthorized\"}");
                    return;
                }

                // Filter entries for this user
                String finalUser = username;
                List<VaultEntry> userEntries = dbData.vaultEntries.stream()
                        .filter(e -> e.getOwnerUsername().equals(finalUser))
                        .collect(Collectors.toList());

                // Build JSON Manually
                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < userEntries.size(); i++) {
                    VaultEntry e = userEntries.get(i);
                    json.append("{")
                        .append("\"site\": \"").append(e.getSiteName()).append("\",")
                        .append("\"username\": \"").append(e.getUsernameForSite()).append("\",")
                        .append("\"encryptedPassword\": \"").append(e.getEncryptedPassword()).append("\",")
                        .append("\"encryptedAesKey\": \"").append(e.getEncryptedAesKey()).append("\",")
                         .append("\"signature\": \"").append(e.getEncodedSignature()).append("\"")
                        .append("}");
                    if (i < userEntries.size() - 1) json.append(",");
                }
                json.append("]");

                sendResponse(exchange, 200, json.toString());

            } else if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 204, "");
            }
        }
    }

    static class AddPasswordHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            handleCORS(exchange);
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                Map<String, String> params = parseJson(body);

                String username = params.get("username");
                String site = params.get("site");
                String siteUser = params.get("siteUser");
                String sitePass = params.get("sitePass");

                User user = dbData.users.get(username);
                if (user == null) {
                    sendResponse(exchange, 401, "{\"error\": \"User not found\"}");
                    return;
                }

                try {
                    SecretKey aesKey = CryptoService.generateAESKey();
                    String encryptedPass = CryptoService.encryptData(sitePass, aesKey);
                    String encryptedAesKey = CryptoService.encryptAESKey(aesKey, user.getPublicKey());
                    
                    PrivateKey privateKey = getPrivateKey(user);
                    String dataToSign = site + encryptedPass;
                    String signature = SignatureService.signData(dataToSign, privateKey);

                    VaultEntry entry = new VaultEntry(username, site, siteUser, encryptedPass, encryptedAesKey, signature);
                    dbData.vaultEntries.add(entry);
                    DatabaseService.saveData(dbData);

                    sendResponse(exchange, 200, "{\"success\": true}");

                } catch(Exception e) {
                    e.printStackTrace();
                    sendResponse(exchange, 500, "{\"error\": \"Encryption failed\"}");
                }

            } else if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 204, "");
            }
        }
    }

    static class DecryptHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            handleCORS(exchange);
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                Map<String, String> params = parseJson(body);

                String username = params.get("username");
                String encryptedPass = params.get("encryptedPassword");
                String encryptedAesKey = params.get("encryptedAesKey");

                User user = dbData.users.get(username);
                if (user == null) {
                    sendResponse(exchange, 401, "{\"error\": \"User not found\"}");
                    return;
                }

                try {
                    PrivateKey privateKey = getPrivateKey(user);
                    SecretKey aesKey = CryptoService.decryptAESKey(encryptedAesKey, privateKey);
                    String plainPass = CryptoService.decryptData(encryptedPass, aesKey);
                    
                    logAudit(username, "DECRYPT", "Decrypted password for entry");

                    sendResponse(exchange, 200, "{\"password\": \"" + plainPass + "\"}");

                } catch(Exception e) {
                    sendResponse(exchange, 500, "{\"error\": \"Decryption failed\"}");
                }

            } else if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 204, "");
            }
        }
    }

    static class ResendOtpHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            handleCORS(exchange);
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                Map<String, String> params = parseJson(body);
                String username = params.get("username");

                if (username != null && dbData.users.containsKey(username)) {
                    logAudit(username, "OTP_REQ", "Requested new OTP");
                    OTPService.generateOTP(username);
                    sendResponse(exchange, 200, "{\"message\": \"OTP Resent\"}");
                } else {
                    sendResponse(exchange, 400, "{\"error\": \"Invalid User\"}");
                }
            } else if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 204, "");
            }
        }
    }

    static class AuditHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            handleCORS(exchange);
            if ("GET".equals(exchange.getRequestMethod())) {
                // Check auth/role (Simplified: just check if user param exists and is admin/auditor)
                String query = exchange.getRequestURI().getQuery();
                String username = null;
                if(query != null && query.contains("username=")) {
                    username = query.split("username=")[1].split("&")[0];
                }

                if (username == null || !dbData.users.containsKey(username)) {
                    sendResponse(exchange, 401, "{\"error\": \"Unauthorized\"}");
                    return;
                }
                
                User user = dbData.users.get(username);
                // Strict check: Only 'admin' user can access logs
                if (!user.getUsername().equals("admin")) {
                     sendResponse(exchange, 403, "{\"error\": \"Forbidden: Access restricted to 'admin' only.\"}");
                     return;
                }

                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < dbData.auditLogs.size(); i++) {
                    AuditLog log = dbData.auditLogs.get(i);
                    json.append("{")
                        .append("\"timestamp\": \"").append(log.getTimestamp()).append("\",")
                        .append("\"username\": \"").append(log.getUsername()).append("\",")
                        .append("\"action\": \"").append(log.getAction()).append("\",")
                        .append("\"details\": \"").append(log.getDetails()).append("\"")
                        .append("}");
                    if (i < dbData.auditLogs.size() - 1) json.append(",");
                }
                json.append("]");
                sendResponse(exchange, 200, json.toString());

            } else if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 204, "");
            }
        }
    }

    // Helper to log audit events
    private static void logAudit(String username, String action, String details) {
        dbData.auditLogs.add(new AuditLog(username, action, details));
        DatabaseService.saveData(dbData);
    }

    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) path = "/login.html";

            File file = new File("frontend" + path);
            if (file.exists() && !file.isDirectory()) {
                String mime = "text/html";
                if(path.endsWith(".css")) mime = "text/css";
                if(path.endsWith(".js")) mime = "application/javascript";
                
                exchange.getResponseHeaders().set("Content-Type", mime);
                exchange.sendResponseHeaders(200, file.length());
                OutputStream os = exchange.getResponseBody();
                FileInputStream fs = new FileInputStream(file);
                final byte[] buffer = new byte[0x10000];
                int count = 0;
                while ((count = fs.read(buffer)) >= 0) {
                    os.write(buffer,0,count);
                }
                fs.close();
                os.close();
            } else {
                String msg = "404 Not Found";
                exchange.sendResponseHeaders(404, msg.length());
                OutputStream os = exchange.getResponseBody();
                os.write(msg.getBytes());
                os.close();
            }
        }
    }

    // --- Helpers ---

    private static void handleCORS(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
    }

    private static void sendResponse(HttpExchange exchange, int code, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(code, response.length());
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        Scanner s = new Scanner(is).useDelimiter("\\A");
        return s.hasNext() ? s.next() : "";
    }

    // Very basic JSON parser (Assumes flat JSON: {"key":"value", ...})
    private static Map<String, String> parseJson(String json) {
        Map<String, String> map = new HashMap<>();
        json = json.trim();
        if (json.startsWith("{") && json.endsWith("}")) {
            json = json.substring(1, json.length() - 1);
            String[] pairs = json.split(",");
            for (String pair : pairs) {
                String[] entry = pair.split(":", 2);
                if (entry.length == 2) {
                    String key = entry[0].trim().replaceAll("\"", "");
                    String val = entry[1].trim().replaceAll("\"", "");
                    map.put(key, val);
                }
            }
        }
        return map;
    }

    private static PrivateKey getPrivateKey(User user) throws Exception {
        byte[] keyBytes = Base64Util.decode(user.getEncryptedPrivateKey());
        java.security.KeyFactory kf = java.security.KeyFactory.getInstance("RSA");
        return kf.generatePrivate(new java.security.spec.PKCS8EncodedKeySpec(keyBytes));
    }
}
