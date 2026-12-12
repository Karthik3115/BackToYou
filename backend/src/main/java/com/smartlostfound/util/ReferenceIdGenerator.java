package com.smartlostfound.util;

import java.security.SecureRandom;
import java.time.Year;

public final class ReferenceIdGenerator {

    private static final String ALPHANUM = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private ReferenceIdGenerator() {
    }

    public static String generate(String prefix) {
        StringBuilder code = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            code.append(ALPHANUM.charAt(RANDOM.nextInt(ALPHANUM.length())));
        }
        return prefix + "-" + Year.now().getValue() + "-" + code;
    }
}
