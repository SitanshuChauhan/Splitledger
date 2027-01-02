package com.splitledger.group;

import java.security.SecureRandom;

import org.springframework.stereotype.Component;

/** Makes short random codes like "K7QX2MPA" that people share to join a group. */
@Component
public class InviteCodeGenerator {

    // No 0/O or 1/I, so codes are easy to read out loud
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LENGTH = 8;

    private final SecureRandom random = new SecureRandom();

    public String newCode() {
        StringBuilder code = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) {
            code.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return code.toString();
    }
}
