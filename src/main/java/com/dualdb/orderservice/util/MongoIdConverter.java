package com.dualdb.orderservice.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility class to convert MongoDB ObjectId strings to Long values
 * for compatibility with MySQL Long IDs
 */
public class MongoIdConverter {
    
    /**
     * Converts MongoDB ObjectId string to Long
     * Uses hash-based conversion to ensure consistent numeric representation
     * 
     * @param objectId MongoDB ObjectId string
     * @return Long value representing the ObjectId
     */
    public static Long toLong(String objectId) {
        if (objectId == null || objectId.isEmpty()) {
            return null;
        }
        
        try {
            // Try to parse as Long first (for backward compatibility)
            return Long.parseLong(objectId);
        } catch (NumberFormatException e) {
            // If it's an ObjectId string, convert using hash
            return convertObjectIdToLong(objectId);
        }
    }
    
    /**
     * Converts MongoDB ObjectId to Long using hash-based approach
     * This ensures consistent conversion for ObjectId strings
     */
    private static Long convertObjectIdToLong(String objectId) {
        try {
            // Use MD5 hash and take first 8 bytes to create a Long
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hash = md.digest(objectId.getBytes(StandardCharsets.UTF_8));
            
            // Convert first 8 bytes to long
            long result = 0;
            for (int i = 0; i < 8 && i < hash.length; i++) {
                result = (result << 8) | (hash[i] & 0xFF);
            }
            
            // Ensure positive value, handling Long.MIN_VALUE edge case
            // Math.abs(Long.MIN_VALUE) returns Long.MIN_VALUE (still negative)
            // So we handle it explicitly
            if (result == Long.MIN_VALUE) {
                return Long.MAX_VALUE;  // Use MAX_VALUE as fallback for MIN_VALUE
            }
            return result < 0 ? -result : result;
        } catch (NoSuchAlgorithmException e) {
            // Fallback to hashCode if MD5 is not available
            // Note: hashCode() returns int, casting to long makes it safe for Math.abs
            // Integer.MIN_VALUE (-2,147,483,648) cast to long is not Long.MIN_VALUE
            int hashCode = objectId.hashCode();
            long hashCodeLong = (long) hashCode;
            // Safe: hashCodeLong can never be Long.MIN_VALUE when cast from int
            return hashCodeLong < 0 ? -hashCodeLong : hashCodeLong;
        }
    }
    
    /**
     * Converts Long back to String (for MongoDB operations)
     * Note: This is a one-way conversion, original ObjectId cannot be recovered
     */
    public static String toString(Long id) {
        return id != null ? String.valueOf(id) : null;
    }
}
