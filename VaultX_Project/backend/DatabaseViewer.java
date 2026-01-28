package backend;

import java.util.Map;

public class DatabaseViewer {
    public static void main(String[] args) {
        System.out.println("=== Reading Database: database/vaultx.db ===\n");

        VaultXData data = DatabaseService.loadData();

        if (data == null) {
            System.out.println("Failed to load data or database is null.");
            return;
        }

        System.out.println("--- USERS (" + data.users.size() + ") ---");
        for (Map.Entry<String, User> entry : data.users.entrySet()) {
            User u = entry.getValue();
            System.out.println("Username: " + u.getUsername());
            System.out.println("Role:     " + u.getRole());
            System.out.println("Salt:     " + u.getSalt());
            System.out.println("Hash:     " + u.getPasswordHash());
            System.out.println("-");
        }

        System.out.println("\n--- VAULT ENTRIES (" + data.vaultEntries.size() + ") ---");
        for (VaultEntry v : data.vaultEntries) {
            System.out.println("Owner:    " + v.getOwnerUsername());
            System.out.println("Site:     " + v.getSiteName());
            System.out.println("User:     " + v.getUsernameForSite());
            System.out.println("Enc Pwd:  " + v.getEncryptedPassword());
            System.out.println("Enc Key:  " + v.getEncryptedAesKey());
            System.out.println("-");
        }

        System.out.println("\n--- AUDIT LOGS (" + data.auditLogs.size() + ") ---");
        for (AuditLog l : data.auditLogs) {
            System.out.printf("[%s] %s: %s (%s)%n", l.getTimestamp(), l.getUsername(), l.getAction(), l.getDetails());
        }

        System.out.println("\n=== End of Dump ===");
    }
}
