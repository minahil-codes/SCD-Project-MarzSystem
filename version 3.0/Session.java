package marz;

public class Session {
    private static String activeUsername = "";
    private static String activeRole = "";

    public static void start(String username, String role) {
        activeUsername = username;
        activeRole = role;
    }
    public static void clear() {
        activeUsername = "";
        activeRole = "";
    }
    public static String  getUsername() { 
        return activeUsername; 
    }
    public static String  getRole(){ 
        return activeRole; 
    }
    public static boolean isActive(){ 
        return !activeUsername.isEmpty(); 
    }
}
