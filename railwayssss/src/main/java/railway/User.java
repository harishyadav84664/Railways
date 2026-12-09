package railway;
public class User {
    private final String username, role;
    public User(String username, String role) { this.username = username; this.role = role; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public boolean isAdmin() { return "ADMIN".equalsIgnoreCase(role); }
}
