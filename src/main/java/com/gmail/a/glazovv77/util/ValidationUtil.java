package com.gmail.a.glazovv77.util;

import com.gmail.a.glazovv77.exception.ValidationException;

public final class ValidationUtil {

    private ValidationUtil() {
    }

    public static void validateCurrencyCode(String code) {

        if (code == null || code.isBlank()) {
            throw new ValidationException(
                    "Код валюты отсутствует"
            );
        }

        if (!code.matches("[A-Z]{3}")) {
            throw new ValidationException(
                    "Код валюты должен состоять из 3 латинских букв"
            );
        }
    }

    public static void validateDifferentCurrencies(
            String baseCode,
            String targetCode
    ) {

        if (baseCode.equalsIgnoreCase(targetCode)) {
            throw new ValidationException(
                    "Валюты должны быть разными"
            );
        }
    }
}
