package com.gmail.a.glazovv77.servlet;

import com.gmail.a.glazovv77.dto.ErrorResponseDto;
import com.gmail.a.glazovv77.dto.ExchangeRateResponseDto;
import com.gmail.a.glazovv77.exception.ResourceNotFoundException;
import com.gmail.a.glazovv77.exception.DuplicateResourceException;
import com.gmail.a.glazovv77.exception.ValidationException;
import com.gmail.a.glazovv77.util.JsonUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/exchangeRates")
public class ExchangeRatesServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {

        try {

            List<ExchangeRateResponseDto> responseDtos = exchangeRateService.getAllExchangeRates();
            JsonUtil.writeJson(response, responseDtos);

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

            ExchangeRateResponseDto responseDto =
                    exchangeRateService.createExchangeRate(baseCurrencyCode, targetCurrencyCode, rateString);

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
}
