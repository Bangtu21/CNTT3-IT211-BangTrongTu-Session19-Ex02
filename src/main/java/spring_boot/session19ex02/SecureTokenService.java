package spring_boot.session19ex02;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

public class SecureTokenService {
    static final long ACCESS_TOKEN_EXPIRATION_MINUTES = 15;

    private final SecretKey signingKey;

    public SecureTokenService() {
        String secret = System.getenv("JWT_SECRET_KEY");

        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("JWT_SECRET_KEY must be at least 32 characters long");
        }

        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(String username) {
        Instant now = Instant.now();
        Instant expiry = now.plus(ACCESS_TOKEN_EXPIRATION_MINUTES, ChronoUnit.MINUTES);

        return Jwts.builder()
                .subject(username)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(signingKey)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            System.out.println("Token đã hết hạn");
            return false;
        } catch (JwtException e) {
            System.out.println("Token không hợp lệ: " + e.getMessage());
            return false;
        }
    }

    public static void main(String[] args) throws Exception {
        SecureTokenService service = new SecureTokenService();
        String validToken = service.generateAccessToken("testUser");

        System.out.println("=== VALID TOKEN ===");
        System.out.println(validToken);

        System.out.println("Kết quả kiểm tra " + service.validateToken(validToken));

        System.out.println("\n=== ATTACKER TEST ===");

        String fakeSecret = "DifferentSecretKey12345678901234567890";

        SecretKey attackerKey = Keys.hmacShaKeyFor(fakeSecret.getBytes(StandardCharsets.UTF_8));

        String fakeToken = Jwts.builder()
                .subject("admin")
                .issuedAt(new Date())
                .expiration(Date.from(
                        Instant.now()
                                .plus(15, ChronoUnit.MINUTES)))
                .signWith(attackerKey)
                .compact();

        System.out.println("Xác thực thông báo giả: " + service.validateToken(fakeToken));
        System.out.println("\nToken sẽ hết hạn sau 15p...");
        Thread.sleep(15 * 60 * 1000);
        System.out.println("Xác thực sau khi hết hạn: " + service.validateToken(validToken));
    }
}
