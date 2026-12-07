package com.gmail.a.glazovv77.mapper;

import com.gmail.a.glazovv77.dto.CurrencyResponseDto;
import com.gmail.a.glazovv77.model.Currency;

public class CurrencyMapper {

    private CurrencyMapper() {
    }

    public static CurrencyResponseDto toDto(Currency currency) {
        return new CurrencyResponseDto(
                currency.getId(),
                currency.getFullName(),
                currency.getCode(),
                currency.getSign()
        );
    }
}
