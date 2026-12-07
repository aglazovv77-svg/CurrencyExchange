package com.gmail.a.glazovv77.dao;

import com.gmail.a.glazovv77.model.ExchangeRate;
import com.gmail.a.glazovv77.config.ConnectionManager;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcExchangeRateDao implements ExchangeRateDao {

    private static final String FIND_ALL = "SELECT * FROM exchange_rates";

    private static final String FIND_BY_CURRENCIES = " SELECT * FROM exchange_rates " +
            "          WHERE base_currency_id = ? " +
            "          AND target_currency_id = ?";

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

    public static final String FIND_BY_ID =
            "SELECT * FROM exchange_rates " +
                    "      WHERE id = ? ";


    @Override
    public List<ExchangeRate> findAll() {

        List<ExchangeRate> exchangeRates =
                new ArrayList<>();

        try (Connection connection = ConnectionManager.get();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(FIND_ALL)) {

            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                exchangeRates.add(
                        buildExchangeRate(resultSet)
                );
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

            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {

                return Optional.of(
                        buildExchangeRate(resultSet)
                );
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

            preparedStatement.setLong(1, entity.getBaseCurrencyId());
            preparedStatement.setLong(2, entity.getTargetCurrencyId());
            preparedStatement.setBigDecimal(3, entity.getRate());

            preparedStatement.executeUpdate();

            try(ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {

                if (!generatedKeys.next()) {
                    throw new RuntimeException("Failed to retrieve generated id");
                }
                return new ExchangeRate(
                        generatedKeys.getLong(1),
                        entity.getBaseCurrencyId(),
                        entity.getTargetCurrencyId(),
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

            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<ExchangeRate> findById(Long id) {

        try (Connection connection = ConnectionManager.get();
            PreparedStatement preparedStatement = connection.prepareStatement(FIND_BY_ID)) {

            preparedStatement.setLong(1, id);

            ResultSet resultSet = preparedStatement.executeQuery();

            if(resultSet.next()) {
                return Optional.of(
                        buildExchangeRate(resultSet)
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    private ExchangeRate buildExchangeRate(ResultSet resultSet)
            throws SQLException {

        return new ExchangeRate(
                resultSet.getLong("id"),
                resultSet.getLong("base_currency_id"),
                resultSet.getLong("target_currency_id"),
                resultSet.getBigDecimal("rate")
        );
    }
}

