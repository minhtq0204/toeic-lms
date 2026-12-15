package com.toeic.lms.demo.classroom.service;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Random;

/**
 * Sinh mã tham gia lớp 6 ký tự từ A–Z và 2–9, bỏ 0, O, 1, I để học sinh khỏi đọc nhầm.
 */
@Component
public class JoinCodeGenerator {

    public static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    public static final int LENGTH = 6;

    private final Random random;

    public JoinCodeGenerator() {
        this(new SecureRandom());
    }

    /** Cho phép truyền Random cố định trong test. */
    public JoinCodeGenerator(Random random) {
        this.random = random;
    }

    public String next() {
        char[] code = new char[LENGTH];
        for (int i = 0; i < LENGTH; i++) {
            code[i] = ALPHABET.charAt(random.nextInt(ALPHABET.length()));
        }
        return new String(code);
    }
}
