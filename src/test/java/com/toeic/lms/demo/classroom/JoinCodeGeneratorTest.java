package com.toeic.lms.demo.classroom;

import com.toeic.lms.demo.classroom.service.JoinCodeGenerator;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class JoinCodeGeneratorTest {

    private final JoinCodeGenerator generator = new JoinCodeGenerator(new Random(42));

    @Test
    void codeHasLengthSix() {
        assertThat(generator.next()).hasSize(6);
    }

    @Test
    void codeUsesOnlyAllowedCharacters() {
        for (int i = 0; i < 1_000; i++) {
            String code = generator.next();
            assertThat(code).matches("[A-HJ-NP-Z2-9]{6}");
            assertThat(code).doesNotContain("0", "O", "1", "I");
        }
    }

    @Test
    void thousandCodesAreUnique() {
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < 1_000; i++) {
            codes.add(generator.next());
        }
        assertThat(codes).hasSize(1_000);
    }

    @Test
    void sameSeedGivesSameCodes() {
        var a = new JoinCodeGenerator(new Random(7));
        var b = new JoinCodeGenerator(new Random(7));
        assertThat(a.next()).isEqualTo(b.next());
    }
}
