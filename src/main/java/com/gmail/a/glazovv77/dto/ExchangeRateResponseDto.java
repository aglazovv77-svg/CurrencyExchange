package com.gmail.a.glazovv77.dto;

import java.math.BigDecimal;

public record ExchangeRateResponseDto(
                    Long id,
                    CurrencyResponseDto baseCurrency,
                    CurrencyResponseDto targetCurrency,
                    BigDecimal rate
            ) {
}
