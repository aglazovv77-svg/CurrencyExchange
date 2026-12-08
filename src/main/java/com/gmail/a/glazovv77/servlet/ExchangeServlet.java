package com.gmail.a.glazovv77.servlet;

import com.gmail.a.glazovv77.dto.ExchangeResponseDto;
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

            String from = request.getParameter("from");
            String to = request.getParameter("to");
            String amountString = request.getParameter("amount");

            ExchangeResponseDto responseDto = exchangeService.exchange(from, to, amountString);
            JsonUtil.writeJson(response, responseDto);
    }
}
