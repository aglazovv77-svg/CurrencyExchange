package com.gmail.a.glazovv77.servlet;

import com.gmail.a.glazovv77.dto.ExchangeResponseDto;
import com.gmail.a.glazovv77.exception.CurrencyNotFoundException;
import com.gmail.a.glazovv77.exception.ValidationException;
import com.gmail.a.glazovv77.model.Currency;
import com.gmail.a.glazovv77.util.ErrorUtil;
import com.gmail.a.glazovv77.util.JsonUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;


@WebServlet("/exchange")
public class ExchangeServlet extends BaseServlet {

    private static final int EXCHANGE_RATE_SCALE = 6;
    private static final int MONEY_SCALE = 2;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {

        try {
            String from = request.getParameter("from");
            String to = request.getParameter("to");
            String amountString = request.getParameter("amount");

            validateParameters(from, to, amountString);
            validateCurrencies(from, to);

            BigDecimal amount = parseAmount(amountString);

            Currency baseCurrency = getCurrency(from);
            Currency targetCurrency = getCurrency(to);

            BigDecimal rate = exchangeService.findExchangeRate(baseCurrency, targetCurrency);

            if (rate.compareTo(BigDecimal.ZERO) == 0) {
                throw new CurrencyNotFoundException("Exchange rate not found");
            }

            ExchangeResponseDto responseDto =
                    buildExchangeResponse(baseCurrency, targetCurrency, amount, rate);

            JsonUtil.writeJson(response, responseDto);

        } catch (ValidationException e) {

            ErrorUtil.sendError(
                    response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());

        } catch (CurrencyNotFoundException e) {

            ErrorUtil.sendError(
                    response, HttpServletResponse.SC_NOT_FOUND, e.getMessage());

        } catch (Exception e) {
            e.printStackTrace();
            ErrorUtil.sendError(
                    response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Server error");
        }
    }

    private BigDecimal parseAmount(String amountString) {

        try {
            BigDecimal amount = new BigDecimal(amountString);

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new ValidationException("Invalid amount");
            }

            return amount;

        } catch (NumberFormatException e) {
            throw new ValidationException("Invalid amount");
        }
    }

    private ExchangeResponseDto buildExchangeResponse(
            Currency baseCurrency, Currency targetCurrency, BigDecimal amount, BigDecimal rate) {

        BigDecimal convertedAmount = amount.multiply(rate);
        rate = rate.setScale(EXCHANGE_RATE_SCALE, RoundingMode.HALF_UP);
        amount = amount.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        convertedAmount = convertedAmount.setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        return new ExchangeResponseDto(
                baseCurrency,
                targetCurrency,
                rate,
                amount,
                convertedAmount);
    }

    private void validateParameters(String from, String to, String amountString) {

        if (from == null || to == null || amountString == null) {
            throw new ValidationException("Missing required parameters");
        }

        if (from.isBlank() || to.isBlank() || amountString.isBlank()) {
            throw new ValidationException("Required fields cannot be empty");
        }
    }

    private void validateCurrencies(String from, String to) {

        if (from.equalsIgnoreCase(to)) {
            throw new ValidationException("Currencies must be different");
        }
    }

    private Currency getCurrency(String code) {
        return currencyDao.findByCode(code.toUpperCase())
                .orElseThrow(
                        () -> new CurrencyNotFoundException("Currency not found"));
    }
}
