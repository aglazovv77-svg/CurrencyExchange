package com.gmail.a.glazovv77.listener;

import com.gmail.a.glazovv77.dao.CurrencyDao;
import com.gmail.a.glazovv77.dao.ExchangeRateDao;
import com.gmail.a.glazovv77.dao.JdbcCurrencyDao;
import com.gmail.a.glazovv77.dao.JdbcExchangeRateDao;
import com.gmail.a.glazovv77.service.ExchangeService;
import com.gmail.a.glazovv77.config.ConnectionManager;
import com.gmail.a.glazovv77.config.DatabaseInitializer;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class AppContextListener implements ServletContextListener {

    private final CurrencyDao currencyDao = new JdbcCurrencyDao();
    private final ExchangeRateDao exchangeRateDao = new JdbcExchangeRateDao();
    private final ExchangeService exchangeService = new ExchangeService(currencyDao, exchangeRateDao);

    @Override
    public void contextInitialized(ServletContextEvent sce) {

        DatabaseInitializer.initialize();

        ServletContext context = sce.getServletContext();

        context.setAttribute("currencyDao", currencyDao);
        context.setAttribute("exchangeRateDao", exchangeRateDao);
        context.setAttribute("exchangeService", exchangeService);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ConnectionManager.getHikariDataSource().close();
    }
}