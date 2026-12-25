package com.bookexchange;

import com.bookexchange.util.TokenUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TokenUtilTest {
    private static final String SECRET = "UnitTestSecretKey123456";

    @Test
    void createsAndVerifiesValidToken() {
        String token = TokenUtil.createToken(42L, "STUDENT", 24, SECRET);
        TokenUtil.TokenPayload payload = TokenUtil.verifyToken(token, SECRET);
        assertNotNull(payload);
        assertEquals(42L, payload.userId());
        assertEquals("STUDENT", payload.role());
    }

    @Test
    void rejectsTamperedOrExpiredToken() {
        String token = TokenUtil.createToken(7L, "ADMIN", 24, SECRET);
        assertNull(TokenUtil.verifyToken(token + "tamper", SECRET));
        assertNull(TokenUtil.verifyToken(token, "WrongSecret"));

        String expired = TokenUtil.createToken(7L, "ADMIN", -1, SECRET);
        assertNull(TokenUtil.verifyToken(expired, SECRET));
    }
}
