package com.gmail.a.glazovv77.util;

import com.gmail.a.glazovv77.exception.ValidationException;
import lombok.experimental.UtilityClass;

import java.math.BigDecimal;

@UtilityClass
public final class ValidationUtil {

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

    public static void validateDifferentCurrencies(String baseCode, String targetCode) {

        if (baseCode.equalsIgnoreCase(targetCode)) {
            throw new ValidationException(
                    "Валюты должны быть разными"
            );
        }
    }

    public static BigDecimal validateRate(String rateString) {

        try {
            BigDecimal rate = new BigDecimal(rateString);

            if (rate.compareTo(BigDecimal.ZERO) <= 0) {
                throw new ValidationException("Rate должен быть положительным");
            }
            return rate;

        } catch (NumberFormatException e) {
            throw new ValidationException("Rate должен быть числом");
        }
    }

    public static BigDecimal validateAmount(String amountString) {

        try {
            BigDecimal amount = new BigDecimal(amountString);

            if (amount.compareTo(BigDecimal.ZERO) < 0) {
                throw new ValidationException("Поле amount должно содержать положительное число");
            }
            return amount;

        } catch (NumberFormatException e) {
            throw new ValidationException("Поле amount должно содержать число");
        }
    }

    public static void validateExchangeParameters(String from, String to, String amountString) {

        if (from == null || to == null || amountString == null) {
            throw new ValidationException("Отсутствуют обязательные параметры");
        }

        if (from.isBlank() || to.isBlank() || amountString.isBlank()) {
            throw new ValidationException("Обязательные поля не могут быть пустыми");
        }
    }

    public static String validateCurrencyPair(String pathInfo) {

        if (pathInfo == null) {
            throw new ValidationException("Коды валют пары отсутствуют в адресе");
        }

        if (!pathInfo.matches("/[A-Z]{6}")) {
            throw new ValidationException("Коды валют должны состоять из шести заглавных букв латинского алфавита");
        }

        String pair = pathInfo.substring(1);
        String baseCode = pair.substring(0, 3);
        String targetCode = pair.substring(3, 6);

        validateDifferentCurrencies(baseCode, targetCode);

        return pair;
    }

    public static void validateRequiredFields(String... fields) {

        for (String field : fields) {

            if (field == null || field.isBlank()) {
                throw new ValidationException("Отсутствует нужное поле формы");
            }
        }
    }

    public static void validateCurrency(String code, String name, String sign) {

        ValidationUtil.validateRequiredFields(code, name, sign);
        ValidationUtil.validateCurrencyCode(code);
    }
}
