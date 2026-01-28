package backend;

import java.io.Serializable;
import java.util.*;

public class VaultXData implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public Map<String, User> users = new HashMap<>();
    public List<VaultEntry> vaultEntries = new ArrayList<>();
    public List<AuditLog> auditLogs = new ArrayList<>();

    public VaultXData() {}
}
