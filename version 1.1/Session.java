package marz;

/**
 * Session holds the active user's state for the duration of the program run.
 * All writes go through start() and clear() so mutation is traceable.
 *
 * Replaces the old public static MarzSystem.currentUser / currentRole fields,
 * which any class could read AND overwrite directly.
 */
public class Session {

    private static String activeUsername = "";
    private static String activeRole     = "";

    public static void start(String username, String role) {
        activeUsername = username;
        activeRole = role;
    }

    public static void clear() {
        activeUsername = "";
        activeRole = "";
    }

    public static String  getUsername(){ 
        return activeUsername; 
    }
    public static String  getRole(){ 
        return activeRole; 
    }
    public static boolean isActive(){ 
        return !activeUsername.isEmpty(); 
    }
}
