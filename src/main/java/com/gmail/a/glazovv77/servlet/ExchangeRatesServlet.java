package com.gmail.a.glazovv77.servlet;

import com.gmail.a.glazovv77.dto.ExchangeRateResponseDto;
import com.gmail.a.glazovv77.service.ExchangeRateService;
import com.gmail.a.glazovv77.util.JsonUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/exchangeRates")
public class ExchangeRatesServlet extends HttpServlet {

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

            List<ExchangeRateResponseDto> responseDtos = exchangeRateService.getAllExchangeRates();
            JsonUtil.writeJson(response, responseDtos);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

        String baseCurrencyCode = request.getParameter("baseCurrencyCode");
        String targetCurrencyCode = request.getParameter("targetCurrencyCode");
        String rateString = request.getParameter("rate");

        ExchangeRateResponseDto responseDto =
                exchangeRateService.createExchangeRate(baseCurrencyCode, targetCurrencyCode, rateString);

        response.setStatus(HttpServletResponse.SC_CREATED);
        JsonUtil.writeJson(response, responseDto);
    }
}
