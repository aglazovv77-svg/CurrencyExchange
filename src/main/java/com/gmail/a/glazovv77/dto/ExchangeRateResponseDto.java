package com.gmail.a.glazovv77.dto;

import com.gmail.a.glazovv77.model.Currency;

import java.math.BigDecimal;

public record ExchangeRateResponseDto(
                    Long id,
                    Currency baseCurrency,
                    Currency targetCurrency,
                    BigDecimal rate
            ) {

}
