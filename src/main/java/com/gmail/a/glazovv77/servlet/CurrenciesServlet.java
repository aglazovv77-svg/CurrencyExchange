package com.gmail.a.glazovv77.servlet;

import com.gmail.a.glazovv77.dto.CurrencyResponseDto;
import com.gmail.a.glazovv77.service.CurrencyService;
import com.gmail.a.glazovv77.util.JsonUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/currencies")
public class CurrenciesServlet extends HttpServlet {

    private CurrencyService currencyService;

    @Override
    public void init() {
        currencyService =
                (CurrencyService)getServletContext().getAttribute("currencyService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

            List<CurrencyResponseDto> currencyResponseDtos = currencyService.getAllCurrencies();

            JsonUtil.writeJson(response, currencyResponseDtos);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                HttpServletResponse response) throws IOException {

            String code = request.getParameter("code");
            String name = request.getParameter("name");
            String sign = request.getParameter("sign");

            CurrencyResponseDto responseDto = currencyService.createCurrency(code, name, sign);

            response.setStatus(HttpServletResponse.SC_CREATED);
            JsonUtil.writeJson(response, responseDto);
    }
}
