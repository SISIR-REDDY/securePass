package backend;

import java.io.*;
import java.util.*;

public class DatabaseService {

    private static final String DB_FILE = "database/vaultx.db";

    public static VaultXData loadData() {
        File file = new File(DB_FILE);
        if (!file.exists()) return new VaultXData();

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (VaultXData) ois.readObject();
        } catch (Exception e) {
            System.out.println("Warning: initializing new database.");
            return new VaultXData();
        }
    }

    public static void saveData(VaultXData data) {
        // Ensure directory exists
        File dbFile = new File(DB_FILE);
        if (dbFile.getParentFile() != null) {
            dbFile.getParentFile().mkdirs();
        }

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(dbFile))) {
            oos.writeObject(data);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
