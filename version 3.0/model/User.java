package marz.model;

public class User {
    private final String username;
    private final String password;
    private final String role;
    private int failedLoginAttempts;

    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.failedLoginAttempts = 0;
    }
    public String getUsername() { 
        return username; 
    }
    public String getPassword(){ 
        return password; 
    }
    public String getRole(){ 
        return role; 
    }
    public int getFailedLoginAttempts() { 
        return failedLoginAttempts; 
    }
    public void incrementFailedAttempts() { 
        failedLoginAttempts++; 
    }
    public void resetFailedAttempts(){ 
        failedLoginAttempts = 0; 
    }
}
