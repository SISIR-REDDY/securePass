package backend;



public class AccessControl {
    
    public enum Action {
        VIEW, ADD, DELETE, AUDIT
    }

    public static boolean isAllowed(Role subjectRole, Action action, boolean isOwner) {
        // Access Control Matrix Logic
        switch (subjectRole) {
            case ADMIN:
                // Admin can delete/audit, but NOT view/add user passwords (Privacy)
                if (action == Action.DELETE || action == Action.AUDIT) return true;
                return false; 
                
            case USER:
                // User can do everything on their OWN data, but cannot Audit logic (typically)
                // In this simplified model, Users can manage their own passwords.
                if (isOwner && action != Action.AUDIT) return true;
                return false;
                
            case AUDITOR:
                // Auditor can ONLY Audit
                if (action == Action.AUDIT) return true;
                return false;
                
            default:
                return false;
        }
    }
}
