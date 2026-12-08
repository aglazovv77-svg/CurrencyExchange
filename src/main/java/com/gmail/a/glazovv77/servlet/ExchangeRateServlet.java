package com.gmail.a.glazovv77.servlet;

import com.gmail.a.glazovv77.dto.ExchangeRateResponseDto;
import com.gmail.a.glazovv77.exception.ValidationException;
import com.gmail.a.glazovv77.util.JsonUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/exchangeRate/*")
public class ExchangeRateServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {

            String pair = getPair(request);

            ExchangeRateResponseDto responseDto = exchangeRateService.getExchangeRate(pair);
            JsonUtil.writeJson(response, responseDto);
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

            String pair = getPair(request);
            BigDecimal rate = getRate(request);

            ExchangeRateResponseDto responseDto = exchangeRateService.updateExchangeRate(pair, rate);

            response.setStatus(HttpServletResponse.SC_OK);
            JsonUtil.writeJson(response, responseDto);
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
