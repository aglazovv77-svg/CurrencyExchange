package com.gmail.a.glazovv77.service;

import com.gmail.a.glazovv77.dao.CurrencyDao;
import com.gmail.a.glazovv77.dao.ExchangeRateDao;
import com.gmail.a.glazovv77.dto.ExchangeRateResponseDto;
import com.gmail.a.glazovv77.exception.DuplicateResourceException;
import com.gmail.a.glazovv77.exception.ResourceNotFoundException;
import com.gmail.a.glazovv77.exception.ValidationException;
import com.gmail.a.glazovv77.mapper.CurrencyMapper;
import com.gmail.a.glazovv77.model.Currency;
import com.gmail.a.glazovv77.model.CurrencyPair;
import com.gmail.a.glazovv77.model.ExchangeRate;
import com.gmail.a.glazovv77.util.ValidationUtil;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class ExchangeRateService {

    private final CurrencyDao currencyDao;
    private final ExchangeRateDao exchangeRateDao;

    public ExchangeRateService(CurrencyDao currencyDao, ExchangeRateDao exchangeRateDao) {
        this.currencyDao = currencyDao;
        this.exchangeRateDao = exchangeRateDao;
    }

    public ExchangeRateResponseDto getExchangeRate(String pair) {

        CurrencyPair currencies = getCurrencies(pair);

        Currency baseCurrency = currencies.baseCurrency();
        Currency targetCurrency = currencies.targetCurrency();

        ExchangeRate exchangeRate = exchangeRateDao
                .findByCurrencies(
                        baseCurrency.getId(),
                        targetCurrency.getId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Обменный курс не найден"));

        return buildResponse(exchangeRate);
    }

    public List<ExchangeRateResponseDto> getAllExchangeRates() {

        return exchangeRateDao.findAll()
                .stream()
                .map(this::buildResponse)
                .toList();
    }

    public ExchangeRateResponseDto createExchangeRate(String baseCurrencyCode,
                                                      String targetCurrencyCode, String rateString) {

        if (baseCurrencyCode != null) {
            baseCurrencyCode = baseCurrencyCode.trim().toUpperCase();
        }

        if (targetCurrencyCode != null) {
            targetCurrencyCode = targetCurrencyCode.trim().toUpperCase();
        }

        if (baseCurrencyCode == null || targetCurrencyCode == null || rateString == null
                || baseCurrencyCode.isBlank() || targetCurrencyCode.isBlank() || rateString.isBlank()) {
            throw new ValidationException("Отсутствует нужное поле формы");
        }

        ValidationUtil.validateCurrencyCode(baseCurrencyCode);
        ValidationUtil.validateCurrencyCode(targetCurrencyCode);
        ValidationUtil.validateDifferentCurrencies(baseCurrencyCode, targetCurrencyCode);

        BigDecimal rate;

        try {
            rate = new BigDecimal(rateString);

        } catch (NumberFormatException e) {
            throw new ValidationException("Rate должен быть числом");
        }

        if (rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Rate должен быть положительным");
        }

        CurrencyPair currencies = getCurrencies(baseCurrencyCode, targetCurrencyCode);

        if (exchangeRateDao.findByCurrencies(
                        currencies.baseCurrency().getId(),
                        currencies.targetCurrency().getId())
                .isPresent()) {
            throw new DuplicateResourceException("Валютная пара уже существует");
        }

        ExchangeRate exchangeRate =
                buildExchangeRate(currencies.baseCurrency(), currencies.targetCurrency(), rate);

        ExchangeRate savedExchangeRate = exchangeRateDao.save(exchangeRate);

        return buildResponse(savedExchangeRate);
    }

    public ExchangeRateResponseDto updateExchangeRate(String pair, BigDecimal rate) {

        CurrencyPair currencies = getCurrencies(pair);
        Currency baseCurrency = currencies.baseCurrency();
        Currency targetCurrency = currencies.targetCurrency();

        exchangeRateDao.updateRate(baseCurrency.getId(), targetCurrency.getId(), rate);

        ExchangeRate updatedExchangeRate =
                exchangeRateDao.findByCurrencies(baseCurrency.getId(), targetCurrency.getId()).orElseThrow();

        return buildResponse(updatedExchangeRate);
    }

    private ExchangeRateResponseDto buildResponse(ExchangeRate exchangeRate) {

        return new ExchangeRateResponseDto(
                exchangeRate.getId(),
                CurrencyMapper.toDto(exchangeRate.getBaseCurrency()),
                CurrencyMapper.toDto(exchangeRate.getTargetCurrency()),
                exchangeRate.getRate()
        );
    }

    private ExchangeRate buildExchangeRate(Currency baseCurrency,
                                           Currency targetCurrency,
                                           BigDecimal rate) {
        return new ExchangeRate(
                null,
                baseCurrency,
                targetCurrency,
                rate);
    }

    private CurrencyPair getCurrencies(String baseCurrencyCode, String targetCurrencyCode) {

        Optional<Currency> baseCurrency =
                currencyDao.findByCode(baseCurrencyCode);

        Optional<Currency> targetCurrency =
                currencyDao.findByCode(targetCurrencyCode);

        if (baseCurrency.isEmpty() || targetCurrency.isEmpty()) {
            throw new ResourceNotFoundException("Одна или обе валюты отсутствуют в базе");
        }
        return new CurrencyPair(baseCurrency.get(), targetCurrency.get());
    }

    private CurrencyPair getCurrencies(String pair) {

        String baseCode = pair.substring(0, 3);
        String targetCode = pair.substring(3, 6);

        return getCurrencies(baseCode, targetCode);
    }
}
