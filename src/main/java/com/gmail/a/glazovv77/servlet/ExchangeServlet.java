package com.gmail.a.glazovv77.servlet;

import com.gmail.a.glazovv77.dto.ErrorResponseDto;
import com.gmail.a.glazovv77.dto.ExchangeResponseDto;
import com.gmail.a.glazovv77.exception.ResourceNotFoundException;
import com.gmail.a.glazovv77.exception.ValidationException;
import com.gmail.a.glazovv77.util.JsonUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/exchange")
public class ExchangeServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {

        try {
            String from = request.getParameter("from");
            String to = request.getParameter("to");
            String amountString = request.getParameter("amount");

            ExchangeResponseDto responseDto = exchangeService.exchange(from, to, amountString);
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
}
