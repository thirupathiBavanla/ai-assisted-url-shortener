package com.assignment.shortener.service;

import java.security.SecureRandom;
import org.springframework.stereotype.Component;

@Component
public class CodeGenerator {
    private static final char[] ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz"
            .toCharArray();
    private final SecureRandom random = new SecureRandom();

    public String next(int length) {
        StringBuilder b = new StringBuilder(length);
        for (int i = 0; i < length; i++)
            b.append(ALPHABET[random.nextInt(ALPHABET.length)]);
        return b.toString();
    }
}
