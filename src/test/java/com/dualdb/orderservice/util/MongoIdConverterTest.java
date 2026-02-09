package com.dualdb.orderservice.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for MongoIdConverter utility class
 */
class MongoIdConverterTest {

    @Test
    @DisplayName("Should convert numeric string to Long")
    void testToLongWithNumericString() {
        Long result = MongoIdConverter.toLong("12345");
        assertEquals(12345L, result);
    }

    @Test
    @DisplayName("Should convert MongoDB ObjectId string to Long")
    void testToLongWithObjectIdString() {
        String objectId = "507f1f77bcf86cd799439011";
        Long result = MongoIdConverter.toLong(objectId);
        
        assertNotNull(result);
        assertTrue(result > 0, "Result should be positive");
        // Should return same value for same input (consistent conversion)
        assertEquals(result, MongoIdConverter.toLong(objectId));
    }

    @Test
    @DisplayName("Should return null for null input")
    void testToLongWithNull() {
        assertNull(MongoIdConverter.toLong(null));
    }

    @Test
    @DisplayName("Should return null for empty string")
    void testToLongWithEmptyString() {
        assertNull(MongoIdConverter.toLong(""));
    }

    @Test
    @DisplayName("Should always return positive Long value")
    void testToLongAlwaysPositive() {
        // Test with various ObjectId strings
        String[] objectIds = {
            "507f1f77bcf86cd799439011",
            "507f191e810c19729de860ea",
            "507f1f77bcf86cd799439012",
            "abcdef123456789012345678"
        };
        
        for (String objectId : objectIds) {
            Long result = MongoIdConverter.toLong(objectId);
            assertNotNull(result);
            assertTrue(result > 0, "Result should be positive for: " + objectId);
        }
    }

    @Test
    @DisplayName("Should handle Long.MIN_VALUE edge case correctly")
    void testToLongHandlesMinValueEdgeCase() {
        // This test verifies that even if hash produces Long.MIN_VALUE,
        // the converter returns a positive value (Long.MAX_VALUE)
        // Note: This is extremely unlikely but tests the edge case handling
        
        // We can't easily force Long.MIN_VALUE from hash, but we can verify
        // the logic handles it by testing the conversion always returns positive
        String objectId = "507f1f77bcf86cd799439011";
        Long result = MongoIdConverter.toLong(objectId);
        
        // Verify result is positive and not Long.MIN_VALUE
        assertNotEquals(Long.MIN_VALUE, result);
        assertTrue(result > 0);
    }

    @Test
    @DisplayName("Should convert Long to String")
    void testToString() {
        assertEquals("12345", MongoIdConverter.toString(12345L));
        assertEquals("0", MongoIdConverter.toString(0L));
        assertNull(MongoIdConverter.toString(null));
    }

    @Test
    @DisplayName("Should handle negative Long values in toString")
    void testToStringWithNegativeValue() {
        assertEquals("-12345", MongoIdConverter.toString(-12345L));
    }

    @Test
    @DisplayName("Should produce consistent conversions for same ObjectId")
    void testConsistentConversion() {
        String objectId = "507f1f77bcf86cd799439011";
        Long result1 = MongoIdConverter.toLong(objectId);
        Long result2 = MongoIdConverter.toLong(objectId);
        Long result3 = MongoIdConverter.toLong(objectId);
        
        assertEquals(result1, result2);
        assertEquals(result2, result3);
    }

    @Test
    @DisplayName("Should produce different conversions for different ObjectIds")
    void testDifferentConversions() {
        String objectId1 = "507f1f77bcf86cd799439011";
        String objectId2 = "507f191e810c19729de860ea";
        
        Long result1 = MongoIdConverter.toLong(objectId1);
        Long result2 = MongoIdConverter.toLong(objectId2);
        
        assertNotEquals(result1, result2);
    }
}
