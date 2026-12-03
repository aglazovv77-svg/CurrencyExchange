package com.gmail.a.glazovv77.dao;

import com.gmail.a.glazovv77.model.Currency;

import java.util.Optional;

public interface CurrencyDao extends CrudDao<Currency, Long> {

    Optional<Currency> findByCode(String code);
}
