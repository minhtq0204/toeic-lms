package com.toeic.lms.demo.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

/** Tạo và đọc JWT HS256. Khóa lấy từ app.jwt.secret (biến môi trường JWT_SECRET). */
@Service
public class JwtService {

    static final String CLAIM_ROLE = "role";
    static final String CLAIM_CLASS_ID = "classId";

    private final SecretKey key;
    private final JwtProperties props;
    private final Clock clock;

    public JwtService(JwtProperties props, Clock clock) {
        if (props.secret() == null || props.secret().getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("JWT_SECRET phải có ít nhất 32 byte");
        }
        this.key = Keys.hmacShaKeyFor(props.secret().getBytes(StandardCharsets.UTF_8));
        this.props = props;
        this.clock = clock;
    }

    public IssuedToken issueTeacherToken(Long teacherId) {
        Duration ttl = Duration.ofMinutes(props.teacherTtlMinutes());
        String token = baseBuilder(teacherId, Role.TEACHER, ttl).compact();
        return new IssuedToken(token, ttl.toSeconds());
    }

    public IssuedToken issueStudentToken(Long studentId, Long classId) {
        Duration ttl = Duration.ofMinutes(props.studentTtlMinutes());
        String token = baseBuilder(studentId, Role.STUDENT, ttl)
                .claim(CLAIM_CLASS_ID, classId)
                .compact();
        return new IssuedToken(token, ttl.toSeconds());
    }

    /** Trả về principal nếu token hợp lệ và chưa hết hạn, ngược lại Optional.empty(). */
    public Optional<AuthPrincipal> parse(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .clock(() -> Date.from(clock.instant()))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            Role role = Role.valueOf(claims.get(CLAIM_ROLE, String.class));
            Long id = Long.valueOf(claims.getSubject());
            return Optional.of(switch (role) {
                case TEACHER -> AuthPrincipal.teacher(id);
                case STUDENT -> AuthPrincipal.student(id, claims.get(CLAIM_CLASS_ID, Long.class));
            });
        } catch (JwtException | IllegalArgumentException | NullPointerException e) {
            return Optional.empty();
        }
    }

    private io.jsonwebtoken.JwtBuilder baseBuilder(Long subjectId, Role role, Duration ttl) {
        Instant now = clock.instant();
        return Jwts.builder()
                .subject(String.valueOf(subjectId))
                .claim(CLAIM_ROLE, role.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(ttl)))
                .signWith(key, Jwts.SIG.HS256);
    }

    public record IssuedToken(String token, long expiresInSeconds) {
    }
}
