package com.gmail.a.glazovv77.servlet;

import com.gmail.a.glazovv77.exception.CurrencyNotFoundException;
import com.gmail.a.glazovv77.exception.ValidationException;
import com.gmail.a.glazovv77.model.Currency;
import com.gmail.a.glazovv77.util.ErrorUtil;
import com.gmail.a.glazovv77.util.JsonUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;


@WebServlet("/currency/*")
public class CurrencyServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {

        try {

            String code = getCurrencyCode(request);

            Currency currency = currencyDao.findByCode(code)
                    .orElseThrow(() -> new CurrencyNotFoundException("Валюта не найдена"));

            JsonUtil.writeJson(response, currency);

        } catch (ValidationException e) {
            ErrorUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());

        } catch (CurrencyNotFoundException e) {
            ErrorUtil.sendError(response, HttpServletResponse.SC_NOT_FOUND, e.getMessage());

        } catch (Exception e) {
            e.printStackTrace();

            ErrorUtil.sendError(
                    response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Ошибка сервера");
        }
    }

    private String getCurrencyCode(HttpServletRequest request) {

        String pathInfo = request.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")) {
            throw new ValidationException(
                    "Код валюты отсутствует в адресе"
            );
        }

        String code = pathInfo.substring(1).toUpperCase();

        if (!code.matches("[A-Z]{3}")) {
            throw new ValidationException(
                    "Код валюты должен состоять из 3 латинских букв"
            );
        }
        return code;
    }
}
