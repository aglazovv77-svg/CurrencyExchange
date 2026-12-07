package com.gmail.a.glazovv77.servlet;

import com.gmail.a.glazovv77.dto.ErrorResponseDto;
import com.gmail.a.glazovv77.dto.ExchangeRateResponseDto;
import com.gmail.a.glazovv77.exception.ResourceNotFoundException;
import com.gmail.a.glazovv77.exception.ValidationException;
import com.gmail.a.glazovv77.mapper.CurrencyMapper;
import com.gmail.a.glazovv77.model.Currency;
import com.gmail.a.glazovv77.model.CurrencyPair;
import com.gmail.a.glazovv77.model.ExchangeRate;
import com.gmail.a.glazovv77.util.JsonUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Optional;


@WebServlet("/exchangeRate/*")
public class ExchangeRateServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {

        try {
            String pair = getPair(request);
            CurrencyPair currencies = getCurrencies(pair);

            Currency baseCurrency = currencies.baseCurrency();
            Currency targetCurrency = currencies.targetCurrency();

            ExchangeRate exchangeRate = exchangeRateDao
                    .findByCurrencies(
                            baseCurrency.getId(),
                            targetCurrency.getId())
                    .orElseThrow(
                            () -> new ResourceNotFoundException("Обменный курс не найден"));

            ExchangeRateResponseDto responseDto =
                    buildResponse(exchangeRate);
            JsonUtil.writeJson(response, responseDto);

        } catch (ValidationException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

            JsonUtil.writeJson(
                    response,
                    new ErrorResponseDto(e.getMessage())
            );

        } catch (ResourceNotFoundException e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);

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

    @Override
    protected void service(HttpServletRequest request,
                           HttpServletResponse response) throws ServletException, IOException {

        if ("PATCH".equalsIgnoreCase(request.getMethod())) {
            processPatchRequest(request, response);
            return;
        }
        super.service(request, response);
    }

    private void processPatchRequest(HttpServletRequest request,
                                     HttpServletResponse response) throws IOException {

        try {

            String pair = getPair(request);
            BigDecimal rate = getRate(request);

            CurrencyPair currencies = getCurrencies(pair);
            Currency baseCurrency = currencies.baseCurrency();
            Currency targetCurrency = currencies.targetCurrency();

            exchangeRateDao.findByCurrencies(baseCurrency.getId(), targetCurrency.getId())
                    .orElseThrow(
                            () -> new ResourceNotFoundException("Валютная пара отсутствует в базе"));

            exchangeRateDao.updateRate(baseCurrency.getId(),
                    targetCurrency.getId(),
                    rate);

            ExchangeRate updatedExchangeRate = exchangeRateDao
                    .findByCurrencies(baseCurrency.getId(),
                            targetCurrency.getId()).orElseThrow();

            ExchangeRateResponseDto responseDto =
                    buildResponse(updatedExchangeRate);

            response.setStatus(HttpServletResponse.SC_OK);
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

    private CurrencyPair getCurrencies(String pair) {

        String baseCode = pair.substring(0, 3);
        String targetCode = pair.substring(3, 6);

        Optional<Currency> baseCurrency =
                currencyDao.findByCode(baseCode);

        Optional<Currency> targetCurrency =
                currencyDao.findByCode(targetCode);

        if (baseCurrency.isEmpty() || targetCurrency.isEmpty()) {
            throw new ResourceNotFoundException("Валюта не найдена");
        }
        return new CurrencyPair(baseCurrency.get(), targetCurrency.get());
    }

    private String getPair(HttpServletRequest request) {

        String pathInfo = request.getPathInfo();

        if (pathInfo == null) {
            throw new ValidationException("Коды валют пары отсутствуют в адресе");
        }


        String pair = pathInfo.replace("/", "").toUpperCase();

        if (pair.length() != 6) {
            throw new ValidationException("Некорректная валютная пара");
        }
        return pair;
    }

    private BigDecimal getRate(HttpServletRequest request) throws IOException {

        String requestBody = request.getReader().readLine();

        if (requestBody == null || requestBody.isBlank()) {
            throw new ValidationException("Отсутствует нужное поле формы");
        }

        String[] parts = requestBody.split("=");

        if (parts.length < 2 || parts[1].isBlank()) {
            throw new ValidationException("Отсутствует нужное поле формы");
        }

        String rateString = parts[1];

        BigDecimal rate;

        try {
            rate = new BigDecimal(rateString);

        } catch (NumberFormatException e) {
            throw new ValidationException("Rate должен быть числом");
        }

        if (rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Rate должен быть положительным");
        }

        return rate;
    }
}
