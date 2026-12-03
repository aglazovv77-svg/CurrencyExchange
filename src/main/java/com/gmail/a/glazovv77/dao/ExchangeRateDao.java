package com.gmail.a.glazovv77.dao;

import com.gmail.a.glazovv77.model.ExchangeRate;

import java.math.BigDecimal;
import java.util.Optional;

public interface ExchangeRateDao extends CrudDao<ExchangeRate, Long> {

    Optional<ExchangeRate> findByCurrencies(
            Long baseCurrencyId,
            Long targetCurrencyId
    );

    void updateRate(
            Long baseCurrencyId,
            Long targetCurrencyId,
            BigDecimal rate
    );
}
