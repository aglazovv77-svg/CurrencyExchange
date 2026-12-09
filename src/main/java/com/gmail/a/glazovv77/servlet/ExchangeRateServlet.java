package com.gmail.a.glazovv77.servlet;

import com.gmail.a.glazovv77.dto.ExchangeRateResponseDto;
import com.gmail.a.glazovv77.exception.ValidationException;
import com.gmail.a.glazovv77.service.ExchangeRateService;
import com.gmail.a.glazovv77.util.JsonUtil;
import com.gmail.a.glazovv77.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/exchangeRate/*")
public class ExchangeRateServlet extends HttpServlet {

    private ExchangeRateService exchangeRateService;

    @Override
    public void init() {

        exchangeRateService =
                (ExchangeRateService) getServletContext()
                        .getAttribute("exchangeRateService");
    }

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
        return ValidationUtil.validateCurrencyPair(pathInfo);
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

        return ValidationUtil.validateRate(rateString);
    }
}
