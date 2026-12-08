package com.gmail.a.glazovv77.dao;

import com.gmail.a.glazovv77.exception.ResourceNotFoundException;
import com.gmail.a.glazovv77.model.Currency;
import com.gmail.a.glazovv77.model.ExchangeRate;
import com.gmail.a.glazovv77.config.ConnectionManager;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcExchangeRateDao implements ExchangeRateDao {

    private static final String SELECT_WITH_CURRENCIES =
            " SELECT er.id AS exchange_rate_id, " +
                    " bc.id AS base_currency_id, " +
                    " bc.code AS base_currency_code, " +
                    " bc.full_name AS base_currency_name, " +
                    " bc.sign AS base_currency_sign, " +
                    " tc.id AS target_currency_id, " +
                    " tc.code AS target_currency_code, " +
                    " tc.full_name AS target_currency_name, " +
                    " tc.sign AS target_currency_sign, " +
                    " er.rate " +
                    " FROM exchange_rates er " +
                    " JOIN currencies bc ON er.base_currency_id = bc.id " +
                    " JOIN currencies tc ON er.target_currency_id = tc.id ";


    private static final String FIND_ALL = SELECT_WITH_CURRENCIES;

    private static final String FIND_BY_CURRENCIES = SELECT_WITH_CURRENCIES +
                    " WHERE er.base_currency_id = ? " +
                    " AND er.target_currency_id = ? ";

    private static final String FIND_BY_ID = SELECT_WITH_CURRENCIES + "WHERE er.id = ? ";

    private static final String SAVE =
            "INSERT INTO exchange_rates" +
                    "       (base_currency_id, " +
                    "       target_currency_id, " +
                    "       rate) " +
                    "       VALUES (?, ?, ?) ";

    private static final String UPDATE_RATE =
            "UPDATE exchange_rates " +
                    "       SET rate = ? " +
                    "       WHERE base_currency_id = ? " +
                    "       AND target_currency_id = ? ";

    @Override
    public List<ExchangeRate> findAll() {

        List<ExchangeRate> exchangeRates =
                new ArrayList<>();

        try (Connection connection = ConnectionManager.get();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(FIND_ALL)) {

            try(ResultSet resultSet = preparedStatement.executeQuery()) {

                while (resultSet.next()) {
                    exchangeRates.add(
                            buildExchangeRate(resultSet)
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return exchangeRates;
    }

    @Override
    public Optional<ExchangeRate> findByCurrencies(
            Long baseCurrencyId,
            Long targetCurrencyId) {

        try (Connection connection = ConnectionManager.get();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(FIND_BY_CURRENCIES)) {

            preparedStatement.setLong(1, baseCurrencyId);
            preparedStatement.setLong(2, targetCurrencyId);

            try(ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {

                    return Optional.of(
                            buildExchangeRate(resultSet)
                    );
                }
            }
            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public ExchangeRate save(ExchangeRate entity) {

        try (Connection connection = ConnectionManager.get();
             PreparedStatement preparedStatement = connection.prepareStatement(
                     SAVE,
                     Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setLong(1, entity.getBaseCurrency().getId());
            preparedStatement.setLong(2, entity.getTargetCurrency().getId());
            preparedStatement.setBigDecimal(3, entity.getRate());

            preparedStatement.executeUpdate();

            try(ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {

                if (!generatedKeys.next()) {
                    throw new RuntimeException("Failed to retrieve generated id");
                }
                return new ExchangeRate(
                        generatedKeys.getLong(1),
                        entity.getBaseCurrency(),
                        entity.getTargetCurrency(),
                        entity.getRate());
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void updateRate(Long baseCurrencyId, Long targetCurrencyId, BigDecimal rate) {

        try (Connection connection = ConnectionManager.get();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(UPDATE_RATE)) {

            preparedStatement.setBigDecimal(1, rate);
            preparedStatement.setLong(2, baseCurrencyId);
            preparedStatement.setLong(3, targetCurrencyId);

            int affectedRows = preparedStatement.executeUpdate();

            if (affectedRows == 0) {
                throw new ResourceNotFoundException("Валютная пара отсутствует в базе");
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<ExchangeRate> findById(Long id) {

        try (Connection connection = ConnectionManager.get();
             PreparedStatement preparedStatement = connection.prepareStatement(FIND_BY_ID)) {

            preparedStatement.setLong(1, id);

            try(ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(
                            buildExchangeRate(resultSet)
                    );
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    private ExchangeRate buildExchangeRate(ResultSet resultSet)
            throws SQLException {

        Currency baseCurrency = new Currency(
                resultSet.getLong("base_currency_id"),
                resultSet.getString("base_currency_code"),
                resultSet.getString("base_currency_name"),
                resultSet.getString("base_currency_sign")
        );

        Currency targetCurrency = new Currency(
                resultSet.getLong("target_currency_id"),
                resultSet.getString("target_currency_code"),
                resultSet.getString("target_currency_name"),
                resultSet.getString("target_currency_sign")
        );

        return new ExchangeRate(
                resultSet.getLong("exchange_rate_id"),
                baseCurrency,
                targetCurrency,
                resultSet.getBigDecimal("rate")
        );
    }
}

