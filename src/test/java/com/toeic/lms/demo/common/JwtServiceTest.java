package com.toeic.lms.demo.common;

import com.toeic.lms.demo.common.security.AuthPrincipal;
import com.toeic.lms.demo.common.security.JwtProperties;
import com.toeic.lms.demo.common.security.JwtService;
import com.toeic.lms.demo.common.security.Role;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final JwtProperties PROPS =
            new JwtProperties("test-secret-key-that-is-at-least-32-bytes-long-ok", 60, 240);
    private static final Instant NOW = Instant.parse("2026-12-15T10:00:00Z");

    private JwtService at(Instant t) {
        return new JwtService(PROPS, Clock.fixed(t, ZoneOffset.UTC));
    }

    @Test
    void teacherTokenRoundTrip() {
        var issued = at(NOW).issueTeacherToken(5L);
        assertThat(issued.expiresInSeconds()).isEqualTo(3600);
        assertThat(at(NOW).parse(issued.token())).contains(AuthPrincipal.teacher(5L));
    }

    @Test
    void studentTokenCarriesStudentAndClass() {
        var p = at(NOW).parse(at(NOW).issueStudentToken(9L, 3L).token()).orElseThrow();
        assertThat(p.role()).isEqualTo(Role.STUDENT);
        assertThat(p.studentId()).isEqualTo(9L);
        assertThat(p.classId()).isEqualTo(3L);
    }

    @Test
    void expiredTokenIsRejected() {
        String token = at(NOW).issueTeacherToken(5L).token();
        assertThat(at(NOW.plus(Duration.ofMinutes(61))).parse(token)).isEmpty();
    }

    @Test
    void tokenSignedWithOtherKeyIsRejected() {
        var other = new JwtService(new JwtProperties("another-secret-key-also-at-least-32-bytes!!", 60, 240),
                Clock.fixed(NOW, ZoneOffset.UTC));
        assertThat(at(NOW).parse(other.issueTeacherToken(1L).token())).isEmpty();
    }

    @Test
    void shortSecretFailsFast() {
        assertThatThrownBy(() -> new JwtService(new JwtProperties("short", 60, 240), Clock.systemUTC()))
                .isInstanceOf(IllegalStateException.class);
    }
}
