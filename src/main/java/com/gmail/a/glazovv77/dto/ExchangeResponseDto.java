package com.gmail.a.glazovv77.dto;

import com.gmail.a.glazovv77.model.Currency;

import java.math.BigDecimal;

public record ExchangeResponseDto(
                    Currency baseCurrency,
                    Currency targetCurrency,
                    BigDecimal rate,
                    BigDecimal amount,
                    BigDecimal convertedAmount
            ) {

}
