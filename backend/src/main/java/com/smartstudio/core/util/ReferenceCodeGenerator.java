package com.smartstudio.core.util;

import java.time.Year;
import java.util.UUID;

public final class ReferenceCodeGenerator {

    private ReferenceCodeGenerator() {}

    public static String generate(String prefix) {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return prefix + "-" + Year.now().getValue() + "-" + suffix;
    }
}
