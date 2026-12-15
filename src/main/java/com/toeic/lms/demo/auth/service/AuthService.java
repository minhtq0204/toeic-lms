package com.toeic.lms.demo.auth.service;

import com.toeic.lms.demo.auth.dto.LoginRequest;
import com.toeic.lms.demo.auth.dto.RegisterRequest;
import com.toeic.lms.demo.auth.dto.TeacherResponse;
import com.toeic.lms.demo.auth.dto.TokenResponse;
import com.toeic.lms.demo.auth.entity.Teacher;
import com.toeic.lms.demo.auth.repository.TeacherRepository;
import com.toeic.lms.demo.common.error.ConflictException;
import com.toeic.lms.demo.common.error.UnauthorizedException;
import com.toeic.lms.demo.common.security.JwtService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    /** Hash giả để thời gian xử lý khi email không tồn tại gần bằng khi sai mật khẩu. */
    private final String dummyHash;

    private final TeacherRepository teacherRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(TeacherRepository teacherRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.teacherRepository = teacherRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.dummyHash = passwordEncoder.encode("dummy-password-for-timing");
    }

    @Transactional
    public TeacherResponse register(RegisterRequest req) {
        String email = normalize(req.email());
        if (teacherRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email đã được đăng ký");
        }
        try {
            Teacher saved = teacherRepository.saveAndFlush(new Teacher(email, passwordEncoder.encode(req.password()), req.fullName().trim()));
            return new TeacherResponse(saved.getId(), saved.getEmail(), saved.getFullName(), saved.getCreatedAt());
        } catch (DataIntegrityViolationException e) {
            // Hai request đăng ký cùng email chạy song song: unique constraint chặn lại.
            throw new ConflictException("Email đã được đăng ký");
        }
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest req) {
        Teacher teacher = teacherRepository.findByEmailIgnoreCase(normalize(req.email())).orElse(null);
        String hash = teacher != null ? teacher.getPasswordHash() : dummyHash;
        boolean matches = passwordEncoder.matches(req.password(), hash);
        if (teacher == null || !matches) {
            // Cùng một lỗi cho email không tồn tại và mật khẩu sai.
            throw new UnauthorizedException("Email hoặc mật khẩu không đúng");
        }
        JwtService.IssuedToken token = jwtService.issueTeacherToken(teacher.getId());
        return new TokenResponse(token.token(), token.expiresInSeconds());
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
