package com.gmail.a.glazovv77.dto;

import java.math.BigDecimal;

public record ExchangeResponseDto(
                    CurrencyResponseDto baseCurrency,
                    CurrencyResponseDto targetCurrency,
                    BigDecimal rate,
                    BigDecimal amount,
                    BigDecimal convertedAmount
            ) {

}
