package utils;

public class TokenManager {
    
    private static String authToken;
    
    public static void setToken(String token) {
        authToken = token;
        System.out.println("Token saved: " + token.substring(0, 50) + "...");
    }
    
    public static String getToken() {
        if (authToken == null) {
            throw new RuntimeException("No token available. Run testAddUser first!");
        }
        return authToken;
    }
    
    public static void clearToken() {
        authToken = null;
        System.out.println("Token cleared");
    }
}
