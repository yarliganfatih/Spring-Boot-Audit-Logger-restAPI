package com.draft.restapi.common.masking;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MaskUtilsTest {

    @BeforeEach
    void resetSettings() {
        MaskUtils.configure(new MaskingProperties());
    }

    @Test
    void testMaskJsonField() {
        String json = "{\"email\":\"abcd@test.com\", \"password\":\"secret\", \"username\":\"admin\"}";

        assertTrue(MaskUtils.maskJsonField(json, "password").contains("\"password\":\"******\""));
        assertTrue(MaskUtils.maskJsonField(json, "username").contains("\"username\":\"******\""));
        assertTrue(MaskUtils.maskJsonField(json, "email").contains("\"email\":\"******\""));

        assertEquals(json, MaskUtils.maskJsonField(json, "missing"));

        // auto-masking can cover authorization token in json
        String authJson = "{\"authorization\":\"Bearer eyJhbGciOiJIUzI1NiJ9\"}";
        assertTrue(MaskUtils.maskJsonField(authJson, "authorization").contains("\"authorization\":\"******\""));

        String spacedJson = "{\"password\"  :   \"mySecret123\"}";
        assertTrue(MaskUtils.maskJsonField(spacedJson, "password").contains("\"password\"  :   \"******\""));
        assertNull(MaskUtils.maskJsonField(null, "password"));
    }

    @Test
    void testMaskJsonField_withExactMatch() {
        String json = "{\"userEmail\":\"a@test.com\", \"user-email\":\"b@test.com\", \"user_email\":\"c@test.com\"}";

        String masked = MaskUtils.maskJsonField(json, "user-email", true);

        assertFalse(masked.contains("\"userEmail\":\"******\""));
        assertTrue(masked.contains("\"user-email\":\"******\""));
        assertFalse(masked.contains("\"user_email\":\"******\""));
    }

    @Test
    void testMaskJsonField_withFuzzyMatch() {
        String json = "{\"userEmail\":\"a@test.com\", \"user-email\":\"b@test.com\", \"user_email\":\"c@test.com\"}";

        String masked = MaskUtils.maskJsonField(json, "user-email", false);

        assertTrue(masked.contains("\"userEmail\":\"******\""));
        assertTrue(masked.contains("\"user-email\":\"******\""));
        assertTrue(masked.contains("\"user_email\":\"******\""));
    }

    @Test
    void testMaskSensitiveJsonStringsContainingEscapedQuotes() {
        String json = "{\"password\":\"before\\\"after\"}";

        String masked = MaskUtils.maskJsonField(json, "password");

        assertEquals("{\"password\":\"******\"}", masked);
        assertFalse(masked.contains("before"));
        assertFalse(masked.contains("after"));
    }

    @Test
    void testMaskJsonFields() {
        String json = "{\"email\":\"abcd@test.com\", \"password\":\"secret\", \"username\":\"admin\"}";

        String masked = MaskUtils.maskJsonFields(json);

        assertTrue(masked.contains("\"password\":\"******\""));
        assertTrue(masked.contains("\"username\":\"admin\""));
        assertTrue(masked.contains("\"email\":\"******\""));
        assertEquals("", MaskUtils.maskJsonFields(""));
        assertNull(MaskUtils.maskJsonFields(null));
    }

    @Test
    void testMaskJsonFields_withWildcardAndExclusion() {
        String json = "{\"api-key\":\"secretToken\", \"key\":\"commonToken\"}";
        String masked = MaskUtils.maskJsonFields(json);

        assertTrue(masked.contains("\"api-key\":\"******\""));
        assertTrue(masked.contains("\"key\":\"commonToken\""));
    }

    @Test
    void testMaskNumericSensitiveJsonValues() {
        String json = "{\"pin\":123456,\"username\":\"admin\"}";
        String masked = MaskUtils.maskJsonFields(json);

        assertTrue(masked.contains("\"pin\":\"******\""));
        assertTrue(masked.contains("\"username\":\"admin\""));
        assertFalse(masked.contains("123456"));
    }

    @Test
    void testMaskLogField() {
        String log = "UserDto(email:abcd@test.com, password:secret, username:admin)";

        assertTrue(MaskUtils.maskLogField(log, "password").contains("password:******"));
        assertTrue(MaskUtils.maskLogField(log, "username").contains("username:******"));
        assertTrue(MaskUtils.maskLogField(log, "email").contains("email:******"));

        String spacedLog = "password  :   mySecret123 another word ...";
        assertEquals("password  :   ****** another word ...", MaskUtils.maskLogField(spacedLog, "password"));
        assertNull(MaskUtils.maskLogField(null, "password"));
    }
    
    @Test
    void testMaskLogField_caseAuthorization() {
        // developer should mask authorization token in plain text logs
        String authLog = "authorization:Bearer eyJhbGciOiJIUzI1NiJ9";
        assertEquals("authorization:****** eyJhbGciOiJIUzI1NiJ9",
                MaskUtils.maskLogField(authLog, "authorization"));

        // auto-masking can cover authorization token in quoted logs
        String authLogQuoted = "authorization:'Bearer eyJhbGciOiJIUzI1NiJ9'";
        assertEquals("authorization:'******'",
                MaskUtils.maskLogField(authLogQuoted, "authorization"));
    }

    @Test
    void testMaskLogField_withExactMatch() {
        String log = "userEmail:a@test.com, user-email:b@test.com, user_email:c@test.com";
        String masked = MaskUtils.maskLogField(log, "user-email", true);

        assertFalse(masked.contains("userEmail:******"));
        assertTrue(masked.contains("user-email:******"));
        assertFalse(masked.contains("user_email:******"));
    }

    @Test
    void testMaskLogField_withFuzzyMatch() {
        String log = "userEmail:a@test.com, user-email:b@test.com, user_email:c@test.com";
        String masked = MaskUtils.maskLogField(log, "user-email", false);

        assertTrue(masked.contains("userEmail:******"));
        assertTrue(masked.contains("user-email:******"));
        assertTrue(masked.contains("user_email:******"));
    }

    @Test
    void testMaskLogField_caseLogWithQuotes() {
        // Test with key 'value' format
        assertTrue(MaskUtils.maskLogField(
                "authorization 'Bearer jwtToken'", "authorization").contains("authorization '******'"));

        // Test with key "value" format
        assertTrue(MaskUtils.maskLogField(
                "authorization \"Bearer jwtToken\"", "authorization").contains("authorization \"******\""));
    }

    @Test
    void testMaskLogFields() {
        // Test with key:value format
        String colonLog = "UserDto(email:abcd@test.com, password:secret, username:admin)";
        String maskedColon = MaskUtils.maskLogFields(colonLog);
        assertTrue(maskedColon.contains("password:******"));
        assertTrue(maskedColon.contains("username:admin"));
        assertTrue(maskedColon.contains("email:******"));

        // Test with key=value format
        String equalsLog = "UserDto(email=abcd@test.com, password=secret, username=admin)";
        String maskedEquals = MaskUtils.maskLogFields(equalsLog);
        assertTrue(maskedEquals.contains("password=******"));
        assertTrue(maskedEquals.contains("username=admin"));
        assertTrue(maskedEquals.contains("email=******"));

        assertEquals("", MaskUtils.maskLogFields(""));
        assertNull(MaskUtils.maskLogFields(null));
    }

    @Test
    void testMaskLogFields_withWildcardAndExclusion() {
        String log = "apiKey=secretToken, key:commonToken";
        String masked = MaskUtils.maskLogFields(log);

        assertTrue(masked.contains("apiKey=******"));
        assertTrue(masked.contains("key:commonToken"));
    }

    @Test
    void testMaskLogFields_caseLogWithQuotes() {
        String singleQuoted = "UserDto(email 'abcd@test.com' password 'password with blank' username 'admin')";
        String maskedSingle = MaskUtils.maskLogFields(singleQuoted);
        assertTrue(maskedSingle.contains("password '******'"));
        assertTrue(maskedSingle.contains("username 'admin'"));
        assertTrue(maskedSingle.contains("email '******'"));

        String doubleQuoted = "UserDto(email \"abcd@test.com\" password \"password with blank\" username \"admin\")";
        String maskedDouble = MaskUtils.maskLogFields(doubleQuoted);
        assertTrue(maskedDouble.contains("password \"******\""));
        assertTrue(maskedDouble.contains("username \"admin\""));
        assertTrue(maskedDouble.contains("email \"******\""));

        assertEquals("User authorization: '******' is verified.",
                MaskUtils.maskLogFields("User authorization: 'Bearer jwtToken' is verified."));
    }

    @Test
    void testMaskValueAndFieldValue() {
        assertNull(MaskUtils.maskValue(null));
        assertEquals("", MaskUtils.maskValue(""));
        assertEquals("******", MaskUtils.maskValue("secret"));
        assertEquals("******", MaskUtils.maskValue("12345689"));
        assertEquals("******", MaskUtils.maskValue("abcd@test.com"));
        assertEquals("******", MaskUtils.maskValue("Bearer eyJhbGciOiJIUzI1NiJ9"));
        assertEquals("******", MaskUtils.maskFieldValue("email", "a@test.com"));
        assertEquals("visible", MaskUtils.maskFieldValue("username", "visible"));
        assertEquals("visible", MaskUtils.maskFieldValue("key", "visible"));
    }

    @Test
    void testConfiguredSensitiveAndExcludedFieldNames() {
        String[] sensitiveFields = {
                "cookie", "password", "first-name", "access-token", "encrypted-access-token",
                "apiKey", "customer-phone-number", "email", "authorization", "eMail", "e_mail",
                "email-address", "user-email", "user-email-address", "user_email", "userEmail"
        };
        for (String field : sensitiveFields) {
            assertEquals("******", MaskUtils.maskFieldValue(field, "secret"), field);
        }

        String[] excludedFields = {"key", "primary-key", "foreign-key", "cache-key", "idempotency-key"};
        for (String field : excludedFields) {
            assertEquals("visible", MaskUtils.maskFieldValue(field, "visible"), field);
        }
    }
}
