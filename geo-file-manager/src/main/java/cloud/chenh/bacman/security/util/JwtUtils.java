package cloud.chenh.bacman.security.util;


import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import org.apache.commons.lang3.time.DateUtils;

import java.util.Date;

public class JwtUtils {

    /**
     * JWT 过期时间（毫秒），默认7天
     */
    private static final Integer EXPIRE_AFTER_MS = 7 * 24 * 60 * 60 * 1000;

    private static final String CLAIM_NAME = "username";

    private static JWTVerifier getVerifier(String username, String password) {
        return JWT.require(Algorithm.HMAC256(password)).withClaim(CLAIM_NAME, username).build();
    }

    public static String build(String username, String password) {
        try {
            Date expireAt = DateUtils.addMilliseconds(new Date(), EXPIRE_AFTER_MS);
            Algorithm algorithm = Algorithm.HMAC256(password);
            return JWT.create().withClaim(CLAIM_NAME, username).withExpiresAt(expireAt).sign(algorithm);
        } catch (Exception e) {
            return null;
        }
    }

    public static Boolean verify(String token, String username, String password) {
        try {
            getVerifier(username, password).verify(token);
            return true;
        } catch (Exception exception) {
            return false;
        }
    }

    public static String getUsername(String token) {
        try {
            DecodedJWT jwt = JWT.decode(token);
            return jwt.getClaim(CLAIM_NAME).asString();
        } catch (Exception e) {
            return null;
        }
    }

}
