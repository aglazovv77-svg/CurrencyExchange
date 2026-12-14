package com.gmail.a.glazovv77.service;

import com.gmail.a.glazovv77.dao.CurrencyDao;
import com.gmail.a.glazovv77.dto.CurrencyResponseDto;
import com.gmail.a.glazovv77.exception.DuplicateResourceException;
import com.gmail.a.glazovv77.exception.ResourceNotFoundException;
import com.gmail.a.glazovv77.mapper.CurrencyMapper;
import com.gmail.a.glazovv77.model.Currency;
import com.gmail.a.glazovv77.util.ValidationUtil;

import java.util.List;

public class CurrencyService {

    private final CurrencyDao currencyDao;

    public CurrencyService(CurrencyDao currencyDao) {
        this.currencyDao = currencyDao;
    }

    public List<CurrencyResponseDto> getAllCurrencies() {
        return currencyDao.findAll().
                stream()
                .map(CurrencyMapper::toDto)
                .toList();
    }

    public CurrencyResponseDto createCurrency(String code, String name, String sign) {

        String normalizedCode = normalizeCode(code);
        ValidationUtil.validateCurrency(normalizedCode, name, sign);

        if (currencyDao.findByCode(normalizedCode).isPresent()) {
            throw new DuplicateResourceException("Валюта с таким кодом уже существует");
        }

        Currency currency = new Currency(null, normalizedCode, name, sign);
        Currency savedCurrency = currencyDao.save(currency);

        return CurrencyMapper.toDto(savedCurrency);
    }

    public CurrencyResponseDto getCurrencyByCode(String code) {

        String normalizedCode = normalizeCode(code);
        ValidationUtil.validateCurrencyCode(normalizedCode);

        Currency currency = currencyDao.findByCode(normalizedCode)
                .orElseThrow(() -> new ResourceNotFoundException("Валюта не найдена"));

        return CurrencyMapper.toDto(currency);
    }

    private String normalizeCode(String code) {

        if (code == null) {
            return null;
        }
        return code.trim();
    }
}
