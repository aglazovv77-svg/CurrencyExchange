package com.gmail.a.glazovv77.service;

import com.gmail.a.glazovv77.dao.CurrencyDao;
import com.gmail.a.glazovv77.dto.CurrencyResponseDto;
import com.gmail.a.glazovv77.exception.DuplicateResourceException;
import com.gmail.a.glazovv77.exception.ResourceNotFoundException;
import com.gmail.a.glazovv77.exception.ValidationException;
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

        code = normalizeCode(code);
        validateCurrency(code, name, sign);

        if (currencyDao.findByCode(code).isPresent()) {
            throw new DuplicateResourceException("Валюта с таким кодом уже существует");
        }

        Currency currency = new Currency(null, code, name, sign);
        Currency savedCurrency = currencyDao.save(currency);

        return CurrencyMapper.toDto(savedCurrency);
    }

    public CurrencyResponseDto getCurrencyByCode(String code) {

        code = normalizeCode(code);
        ValidationUtil.validateCurrencyCode(code);

        Currency currency = currencyDao.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Валюта не найдена"));

        return CurrencyMapper.toDto(currency);
    }

    private String normalizeCode(String code) {

        if (code == null) {
            return null;
        }
        return code.trim().toUpperCase();
    }

    private void validateCurrency(String code, String name, String sign) {

        if (code == null || name == null || sign == null
                || code.isBlank()
                || name.isBlank()
                || sign.isBlank()) {

            throw new ValidationException("Отсутствует нужное поле формы");
        }
        ValidationUtil.validateCurrencyCode(code);
    }


}
