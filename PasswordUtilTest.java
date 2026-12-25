package com.bookexchange;

import com.bookexchange.util.PasswordUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void hashesAndVerifiesPassword() {
        String hash = PasswordUtil.hashPassword("SecretPass123!");
        assertTrue(PasswordUtil.verifyPassword("SecretPass123!", hash));
        assertFalse(PasswordUtil.verifyPassword("WrongPassword", hash));
        assertFalse(PasswordUtil.verifyPassword("", hash));
    }

    @Test
    void seededSqlHashesMatchDemoPasswords() {
        String adminHash = "100000:x+SQGJoKYuuCpKle8ppZ3Q==:AUoQYbXg2waTvKAQ3loAqy6g4zVkXFYrf3EweCr8yjE=";
        String student1Hash = "100000:T2uqq3Ko/I9mxOVmpuISzg==:Qn3YWTTRAG9IZVs30MI6UPrvEXjM8jqZQUSvbxFweyQ=";
        assertTrue(PasswordUtil.verifyPassword("Admin@123", adminHash));
        assertTrue(PasswordUtil.verifyPassword("Student@123", student1Hash));
        assertFalse(PasswordUtil.verifyPassword("Student@123", adminHash));
    }
}
