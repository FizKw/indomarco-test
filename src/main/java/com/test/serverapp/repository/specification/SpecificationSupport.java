package com.test.serverapp.repository.specification;

import java.util.Locale;

final class SpecificationSupport {

    private SpecificationSupport() {
    }

    static String containsPattern(String value) {
        return "%" + value.trim()
                .toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_") + "%";
    }
}
