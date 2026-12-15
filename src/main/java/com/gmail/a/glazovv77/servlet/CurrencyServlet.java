package com.gmail.a.glazovv77.servlet;

import com.gmail.a.glazovv77.dto.CurrencyResponseDto;
import com.gmail.a.glazovv77.exception.ValidationException;
import com.gmail.a.glazovv77.service.CurrencyService;
import com.gmail.a.glazovv77.util.JsonUtil;
import com.gmail.a.glazovv77.util.ValidationUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;


@WebServlet("/currency/*")
public class CurrencyServlet extends HttpServlet {

    private CurrencyService currencyService;

    @Override
    public void init() {
        currencyService =
                (CurrencyService)getServletContext().getAttribute("currencyService");
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {

            String code = getCurrencyCode(request);
            CurrencyResponseDto responseDto = currencyService.getCurrencyByCode(code);

            JsonUtil.writeJson(response, responseDto);
    }

    private String getCurrencyCode(HttpServletRequest request) {

        String pathInfo = request.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")) {
            throw new ValidationException("Код валюты отсутствует в адресе");
        }

        String code = pathInfo.substring(1);
        ValidationUtil.validateCurrencyCode(code);

        return code;
    }
}
