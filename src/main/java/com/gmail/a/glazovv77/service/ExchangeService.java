package com.gmail.a.glazovv77.service;

import com.gmail.a.glazovv77.dao.CurrencyDao;
import com.gmail.a.glazovv77.dao.ExchangeRateDao;
import com.gmail.a.glazovv77.model.Currency;
import com.gmail.a.glazovv77.model.ExchangeRate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

public class ExchangeService {

    private static final int EXCHANGE_RATE_SCALE = 6;

    private final CurrencyDao currencyDao;
    private final ExchangeRateDao exchangeRateDao;

    public ExchangeService(CurrencyDao currencyDao, ExchangeRateDao exchangeRateDao) {
        this.currencyDao = currencyDao;
        this.exchangeRateDao = exchangeRateDao;
    }

    public BigDecimal findExchangeRate(Currency baseCurrency, Currency targetCurrency) {

        Optional<ExchangeRate> directExchangeRate =
                findDirectExchangeRate(baseCurrency, targetCurrency);

        if (directExchangeRate.isPresent()) {
            return directExchangeRate.get().getRate();
        }

        Optional<ExchangeRate> reverseExchangeRate =
                findReverseExchangeRate(baseCurrency, targetCurrency);

        if (reverseExchangeRate.isPresent()) {

            return BigDecimal.ONE.divide(
                    reverseExchangeRate.get().getRate(), EXCHANGE_RATE_SCALE, RoundingMode.HALF_UP);
        }

        Currency usdCurrency = getUsdCurrency();

        Optional<ExchangeRate> usdToBase =
                exchangeRateDao.findByCurrencies(usdCurrency.getId(), baseCurrency.getId());

        Optional<ExchangeRate> usdToTarget =
                exchangeRateDao.findByCurrencies(usdCurrency.getId(), targetCurrency.getId());

        if (usdToBase.isPresent() && usdToTarget.isPresent()) {

            return usdToTarget.get()
                    .getRate()
                    .divide(
                            usdToBase.get().getRate(),
                            EXCHANGE_RATE_SCALE,
                            RoundingMode.HALF_UP
                    );
        }

        return BigDecimal.ZERO;
    }

    private Optional<ExchangeRate> findDirectExchangeRate(Currency baseCurrency, Currency targetCurrency) {
        return exchangeRateDao.findByCurrencies(baseCurrency.getId(), targetCurrency.getId());
    }

    private Optional<ExchangeRate> findReverseExchangeRate(Currency baseCurrency, Currency targetCurrency) {
        return exchangeRateDao.findByCurrencies(targetCurrency.getId(), baseCurrency.getId());
    }

    private Currency getUsdCurrency() {
        return currencyDao
                .findByCode("USD")
                .orElseThrow();
    }
}
