package com.gmail.a.glazovv77.servlet;

import com.gmail.a.glazovv77.dao.JdbcCurrencyDao;
import com.gmail.a.glazovv77.dao.JdbcExchangeRateDao;
import com.gmail.a.glazovv77.service.ExchangeService;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServlet;

public abstract class BaseServlet extends HttpServlet {

    protected JdbcCurrencyDao currencyDao;
    protected JdbcExchangeRateDao exchangeRateDao;
    protected ExchangeService exchangeService;

    @Override
    public void init() {

        ServletContext context = getServletContext();

        currencyDao = (JdbcCurrencyDao) context.getAttribute("currencyDao");
        exchangeRateDao = (JdbcExchangeRateDao) context.getAttribute("exchangeRateDao");
        exchangeService = (ExchangeService)context.getAttribute("exchangeService");
    }
}
