package com.toeic.lms.demo.auth.controller;

import com.toeic.lms.demo.auth.dto.LoginRequest;
import com.toeic.lms.demo.auth.dto.RegisterRequest;
import com.toeic.lms.demo.auth.dto.TeacherResponse;
import com.toeic.lms.demo.auth.dto.TokenResponse;
import com.toeic.lms.demo.auth.dto.StudentJoinRequest;
import com.toeic.lms.demo.auth.dto.StudentTokenResponse;
import com.toeic.lms.demo.auth.service.AuthService;
import com.toeic.lms.demo.auth.service.StudentJoinService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth")
public class AuthController {

    private final AuthService authService;
    private final StudentJoinService studentJoinService;

    public AuthController(AuthService authService, StudentJoinService studentJoinService) {
        this.authService = authService;
        this.studentJoinService = studentJoinService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Giáo viên đăng ký bằng email và mật khẩu")
    public TeacherResponse register(@Valid @RequestBody RegisterRequest req) {
        return authService.register(req);
    }

    @PostMapping("/login")
    @Operation(summary = "Giáo viên đăng nhập, trả về access token")
    public TokenResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @PostMapping("/student-join")
    @Operation(summary = "Học sinh vào lớp bằng mã lớp và tên, nhận token hết hạn sau 4 giờ")
    public StudentTokenResponse studentJoin(@Valid @RequestBody StudentJoinRequest req) {
        return studentJoinService.join(req);
    }
}
