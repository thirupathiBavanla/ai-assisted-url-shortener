package com.assignment.shortener;

import com.assignment.shortener.service.CodeGenerator;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CodeGeneratorTest {
    private final CodeGenerator generator = new CodeGenerator();

    @Test
    void generatesFixedLengthCodes() {
        String code = generator.next(8);

        assertThat(code).hasSize(8);
        assertThat(code).matches("[A-Za-z0-9]+$");
    }

    @Test
    void generatesUniqueCodesAcrossMultipleCalls() {
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < 50; i++) {
            codes.add(generator.next(8));
        }

        assertThat(codes).hasSize(50);
    }
}
