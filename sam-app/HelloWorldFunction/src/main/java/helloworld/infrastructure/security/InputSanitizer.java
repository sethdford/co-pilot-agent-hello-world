package helloworld.infrastructure.security;

import org.owasp.encoder.Encode;
import java.util.regex.Pattern;

public class InputSanitizer {
    private static final Pattern UNSAFE_CHARS = Pattern.compile("[<>\"'%;()&+]");
    private static final Pattern SQL_INJECTION = Pattern.compile("(?i)(select|insert|update|delete|from|where|union|join|into|drop)\\s");
    
    public static String sanitize(String input) {
        if (input == null) {
            return null;
        }
        
        // First pass: Remove potentially dangerous characters
        String sanitized = UNSAFE_CHARS.matcher(input).replaceAll("");
        
        // Second pass: Check for SQL injection patterns
        if (SQL_INJECTION.matcher(sanitized).find()) {
            throw new SecurityException("Potential SQL injection detected");
        }
        
        // Third pass: HTML encode the output
        return Encode.forHtml(sanitized);
    }
    
    public static String sanitizeForJson(String input) {
        if (input == null) {
            return null;
        }
        return Encode.forJavaScript(input);
    }
    
    public static String sanitizeForXml(String input) {
        if (input == null) {
            return null;
        }
        return Encode.forXml(input);
    }
    
    public static String sanitizeForUrl(String input) {
        if (input == null) {
            return null;
        }
        return Encode.forUriComponent(input);
    }
}