package backend;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AuditLog implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String timestamp;
    private String username;
    private String action;
    private String details;

    public AuditLog(String username, String action, String details) {
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        this.username = username;
        this.action = action;
        this.details = details;
    }

    public String getTimestamp() { return timestamp; }
    public String getUsername() { return username; }
    public String getAction() { return action; }
    public String getDetails() { return details; }
}
