package com.gmail.a.glazovv77.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class ExchangeRate {

    private final Long id;
    private final Currency baseCurrency;
    private final Currency targetCurrency;
    private final BigDecimal rate;
}
