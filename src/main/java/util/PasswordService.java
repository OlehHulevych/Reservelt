package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PasswordService {
    public static String hashPassword(String password) throws NoSuchAlgorithmException {
        if(password==null){
            return null;
        }
        try{
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for(byte b:hash){
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        }
        catch (Exception e){
            System.err.println(e.getMessage());
        }
        return null;
    }

    public static boolean verifyPassword(String password, String hashedPassword) throws NoSuchAlgorithmException {
        return hashPassword(password).equals(hashedPassword);
    }
}
