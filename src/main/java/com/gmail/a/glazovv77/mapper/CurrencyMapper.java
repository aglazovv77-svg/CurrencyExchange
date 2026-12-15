package com.gmail.a.glazovv77.mapper;

import com.gmail.a.glazovv77.dto.CurrencyResponseDto;
import com.gmail.a.glazovv77.model.Currency;
import lombok.experimental.UtilityClass;

@UtilityClass
public class CurrencyMapper {

    public static CurrencyResponseDto toDto(Currency currency) {
        return new CurrencyResponseDto(
                currency.getId(),
                currency.getFullName(),
                currency.getCode(),
                currency.getSign()
        );
    }
}
