package com.gmail.a.glazovv77.servlet;

import com.gmail.a.glazovv77.exception.DuplicateResourceException;
import com.gmail.a.glazovv77.exception.ValidationException;
import com.gmail.a.glazovv77.model.Currency;
import com.gmail.a.glazovv77.util.ErrorUtil;
import com.gmail.a.glazovv77.util.JsonUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/currencies")
public class CurrenciesServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        try {

            List<Currency> currencies = currencyDao.findAll();
            JsonUtil.writeJson(response, currencies);

        } catch (Exception e) {
            e.printStackTrace();

            ErrorUtil.sendError(
                    response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Ошибка сервера");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response) throws IOException {

        try {
            String code = request.getParameter("code");
            String name = request.getParameter("name");
            String sign = request.getParameter("sign");

            if (code != null) {
                code = code.trim().toUpperCase();
            }

            if (code == null || name == null || sign == null
                    || code.isBlank()
                    || name.isBlank()
                    || sign.isBlank()) {

                throw new ValidationException("Отсутствует нужное поле формы");
            }

            if (!code.matches("[A-Z]{3}")) {
                throw new ValidationException("Код валюты должен состоять из 3 латинских букв");
            }

            if (currencyDao.findByCode(code).isPresent()) {
                throw new DuplicateResourceException("Валюта с таким кодом уже существует");
            }

            Currency currency = buildCurrency(code, name, sign);

            Currency savedCurrency = currencyDao.save(currency);
            response.setStatus(HttpServletResponse.SC_CREATED);
            JsonUtil.writeJson(response, savedCurrency);

        } catch (ValidationException e) {
            ErrorUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());

        } catch (DuplicateResourceException e) {
            ErrorUtil.sendError(response, HttpServletResponse.SC_CONFLICT, e.getMessage());

        } catch (Exception e) {
            e.printStackTrace();

            ErrorUtil.sendError(
                    response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Ошибка сервера");
        }
    }

    private Currency buildCurrency(String code, String name, String sign) {

        Currency currency = new Currency();

        currency.setCode(code);
        currency.setFullName(name);
        currency.setSign(sign);

        return currency;
    }
}
