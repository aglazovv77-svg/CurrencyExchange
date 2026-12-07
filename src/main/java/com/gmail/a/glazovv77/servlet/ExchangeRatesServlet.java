package com.gmail.a.glazovv77.servlet;

import com.gmail.a.glazovv77.dto.ErrorResponseDto;
import com.gmail.a.glazovv77.dto.ExchangeRateResponseDto;
import com.gmail.a.glazovv77.exception.ResourceNotFoundException;
import com.gmail.a.glazovv77.exception.DuplicateResourceException;
import com.gmail.a.glazovv77.exception.ValidationException;
import com.gmail.a.glazovv77.mapper.CurrencyMapper;
import com.gmail.a.glazovv77.model.Currency;
import com.gmail.a.glazovv77.model.CurrencyPair;
import com.gmail.a.glazovv77.model.ExchangeRate;
import com.gmail.a.glazovv77.util.JsonUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@WebServlet("/exchangeRates")
public class ExchangeRatesServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {

        try {

            List<ExchangeRate> exchangeRates = exchangeRateDao.findAll();
            List<ExchangeRateResponseDto> responses = new ArrayList<>();

            for (ExchangeRate exchangeRate : exchangeRates) {
                responses.add(buildResponse(exchangeRate));
            }

            JsonUtil.writeJson(response, responses);

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

            JsonUtil.writeJson(
                    response,
                    new ErrorResponseDto("Ошибка сервера"));
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

        try {
            String baseCurrencyCode = request.getParameter("baseCurrencyCode");
            String targetCurrencyCode = request.getParameter("targetCurrencyCode");
            String rateString = request.getParameter("rate");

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

            if (baseCurrencyCode.equals(targetCurrencyCode)) {
                throw new ValidationException("Base currency совпадает с target currency");
            }

            if (!isValidCurrencyCode(baseCurrencyCode) || !isValidCurrencyCode(targetCurrencyCode)) {
                throw new ValidationException("Код валюты должен состоять из 3 латинских букв");
            }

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
            ExchangeRateResponseDto responseDto = buildResponse(savedExchangeRate);

            response.setStatus(HttpServletResponse.SC_CREATED);
            JsonUtil.writeJson(response, responseDto);

        } catch (ValidationException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

            JsonUtil.writeJson(
                    response,
                    new ErrorResponseDto(e.getMessage()));

        } catch (ResourceNotFoundException e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);

            JsonUtil.writeJson(
                    response,
                    new ErrorResponseDto("Ошибка сервера"));

        } catch (DuplicateResourceException e) {
            response.setStatus(HttpServletResponse.SC_CONFLICT);

            JsonUtil.writeJson(
                    response,
                    new ErrorResponseDto(e.getMessage()));

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

            JsonUtil.writeJson(
                    response,
                    new ErrorResponseDto("Ошибка сервера"));
        }
    }

    private ExchangeRateResponseDto buildResponse(ExchangeRate exchangeRate) {

        Currency baseCurrency =
                currencyDao.findById(exchangeRate.getBaseCurrencyId()).orElseThrow();

        Currency targetCurrency =
                currencyDao.findById(exchangeRate.getTargetCurrencyId()).orElseThrow();

        return new ExchangeRateResponseDto(
                exchangeRate.getId(),
                CurrencyMapper.toDto(baseCurrency),
                CurrencyMapper.toDto(targetCurrency),
                exchangeRate.getRate()
        );
    }

    private ExchangeRate buildExchangeRate(Currency baseCurrency,
                                           Currency targetCurrency,
                                           BigDecimal rate) {

        ExchangeRate exchangeRate = new ExchangeRate();

        exchangeRate.setBaseCurrencyId(baseCurrency.getId());
        exchangeRate.setTargetCurrencyId(targetCurrency.getId());
        exchangeRate.setRate(rate);

        return exchangeRate;
    }

    private CurrencyPair getCurrencies(String baseCurrencyCode,
                                       String targetCurrencyCode) {

        Optional<Currency> baseCurrency =
                currencyDao.findByCode(baseCurrencyCode);

        Optional<Currency> targetCurrency =
                currencyDao.findByCode(targetCurrencyCode);

        if (baseCurrency.isEmpty() || targetCurrency.isEmpty()) {
            throw new ResourceNotFoundException("Одна или обе валюты отсутствуют в базе");
        }
        return new CurrencyPair(baseCurrency.get(), targetCurrency.get());
    }

    private boolean isValidCurrencyCode(String code) {
        return code.matches("[A-Z]{3}");
    }
}
