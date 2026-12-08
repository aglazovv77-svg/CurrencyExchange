package com.gmail.a.glazovv77.service;

import com.gmail.a.glazovv77.dao.CurrencyDao;
import com.gmail.a.glazovv77.dao.ExchangeRateDao;
import com.gmail.a.glazovv77.dto.ExchangeResponseDto;
import com.gmail.a.glazovv77.exception.ExchangeRateNotFoundException;
import com.gmail.a.glazovv77.exception.ResourceNotFoundException;
import com.gmail.a.glazovv77.exception.ValidationException;
import com.gmail.a.glazovv77.mapper.CurrencyMapper;
import com.gmail.a.glazovv77.model.Currency;
import com.gmail.a.glazovv77.model.ExchangeRate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

public class ExchangeService {

    private static final int EXCHANGE_RATE_SCALE = 6;
    private static final int MONEY_SCALE = 2;

    private final CurrencyDao currencyDao;
    private final ExchangeRateDao exchangeRateDao;

    public ExchangeService(CurrencyDao currencyDao, ExchangeRateDao exchangeRateDao) {
        this.currencyDao = currencyDao;
        this.exchangeRateDao = exchangeRateDao;
    }

    public ExchangeResponseDto exchange(String from, String to, String amountString) {

        validateParameters(from, to, amountString);
        validateCurrencies(from, to);

        BigDecimal amount = parseAmount(amountString);

        Currency baseCurrency = getCurrency(from);
        Currency targetCurrency = getCurrency(to);

        BigDecimal rate = findExchangeRate(baseCurrency, targetCurrency);

        return buildExchangeResponse(baseCurrency, targetCurrency, amount, rate);
    }

    public BigDecimal findExchangeRate(Currency baseCurrency, Currency targetCurrency) {

        Optional<ExchangeRate> directExchangeRate = findDirectExchangeRate(baseCurrency, targetCurrency);

            if (directExchangeRate.isPresent()) {
                return directExchangeRate.get().getRate();
            }

        Optional<ExchangeRate> reverseExchangeRate = findReverseExchangeRate(baseCurrency, targetCurrency);

            if (reverseExchangeRate.isPresent()) {
                return BigDecimal.ONE.divide(
                        reverseExchangeRate.get().getRate(), EXCHANGE_RATE_SCALE, RoundingMode.HALF_UP);
            }

        Currency usdCurrency = getUsdCurrency();

        Optional<ExchangeRate> usdToBase = exchangeRateDao.findByCurrencies(usdCurrency.getId(), baseCurrency.getId());
        Optional<ExchangeRate> usdToTarget = exchangeRateDao.findByCurrencies(usdCurrency.getId(), targetCurrency.getId());

        if (usdToBase.isPresent() && usdToTarget.isPresent()) {

            return usdToTarget.get()
                    .getRate()
                    .divide(usdToBase.get().getRate(),
                            EXCHANGE_RATE_SCALE,
                            RoundingMode.HALF_UP);
        }
        throw new ExchangeRateNotFoundException("Обменный курс не найден");
    }

    private BigDecimal parseAmount(String amountString) {

        try {
            BigDecimal amount = new BigDecimal(amountString);

            if (amount.compareTo(BigDecimal.ZERO) < 0) {
                throw new ValidationException("Некорректная сумма");
            }
            return amount;

        } catch (NumberFormatException e) {
            throw new ValidationException("Некорректная сумма");
        }
    }

    private ExchangeResponseDto buildExchangeResponse(
            Currency baseCurrency, Currency targetCurrency, BigDecimal amount, BigDecimal rate) {

        BigDecimal convertedAmount = amount.multiply(rate);
        rate = rate.setScale(EXCHANGE_RATE_SCALE, RoundingMode.HALF_UP);
        amount = amount.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        convertedAmount = convertedAmount.setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        return new ExchangeResponseDto(
                CurrencyMapper.toDto(baseCurrency),
                CurrencyMapper.toDto(targetCurrency),
                rate,
                amount,
                convertedAmount);
    }

    private void validateParameters(String from, String to, String amountString) {

        if (from == null || to == null || amountString == null) {
            throw new ValidationException("Отсутствуют обязательные параметры");
        }

        if (from.isBlank() || to.isBlank() || amountString.isBlank()) {
            throw new ValidationException("Обязательные поля не могут быть пустыми");
        }
    }

    private void validateCurrencies(String from, String to) {

        if (from.equalsIgnoreCase(to)) {
            throw new ValidationException("Валюты должны быть разными");
        }
    }

    private Currency getCurrency(String code) {
        return currencyDao.findByCode(code.toUpperCase()).orElseThrow(
                        () -> new ResourceNotFoundException("Валюта не найдена"));
    }

    private Optional<ExchangeRate> findDirectExchangeRate(Currency baseCurrency, Currency targetCurrency) {
        return exchangeRateDao.findByCurrencies(baseCurrency.getId(), targetCurrency.getId());
    }

    private Optional<ExchangeRate> findReverseExchangeRate(Currency baseCurrency, Currency targetCurrency) {
        return exchangeRateDao.findByCurrencies(targetCurrency.getId(), baseCurrency.getId());
    }

    private Currency getUsdCurrency() {
        return currencyDao.findByCode("USD").orElseThrow();
    }
}
