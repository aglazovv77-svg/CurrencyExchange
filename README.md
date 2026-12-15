# Currency Exchange REST API

A REST API for managing currencies, exchange rates, and currency conversion.

This project was developed as part of a Java Backend learning course and demonstrates working with Servlets, JDBC, SQLite, connection pooling, and layered application architecture.

## Technologies

- Java 17
- Servlet API 4.0.1 (javax.servlet)
- Maven
- JDBC
- SQLite
- HikariCP 6.3.0
- Jackson 2.23.0
- Apache Tomcat 9.0.122

## Environment

- JDK 17
- Apache Tomcat 9.0.122

## Environment Variables

These variables are required for application startup.

The application uses the following environment variables:

| Variable | Description |
|-----------|-------------|
| DB_PATH | Path to SQLite database |
| DB_POOL_SIZE | HikariCP connection pool size |

For Tomcat deployment these variables are configured in:

```bash
/opt/apache-tomcat-9.0.122/bin/setenv.sh
```

Example:

```bash
#!/bin/sh

export DB_PATH=data/currency_exchange.db
export DB_POOL_SIZE=5
```

## Deploy

Build WAR:

```bash
mvn clean package
```

Generated artifact:

```text
target/CurrencyExchange.war
```

Copy WAR to server:

```bash
cp target/CurrencyExchange.war /opt/apache-tomcat-9.0.122/webapps/

Restart Tomcat:

```bash
cd /opt/apache-tomcat-9.0.122/bin

./shutdown.sh
./startup.sh
```

## Architecture

```text
Servlets
    ↓
Services
    ↓
DAO Interfaces
    ↓
JDBC DAO Implementations
    ↓
ConnectionManager (HikariCP)
    ↓
SQLite
```

## Features

- Create and manage currencies
- Create and update exchange rates
- Retrieve exchange rates
- Convert amounts between currencies
- REST-style endpoints
- Layered architecture
- DAO pattern
- Generic CRUD DAO abstraction
- DAO interfaces and JDBC implementations
- Custom exception handling
- JDBC persistence
- HikariCP connection pool
- JSON responses

## Run Project

1. Clone repository

2. Configure Apache Tomcat 9.0.122

3. Configure environment variables

4. Start Tomcat

5. Open:

```text
http://localhost:8080/CurrencyExchange/
```

The database is initialized automatically on application startup.

## Database

The project uses SQLite as the database engine.

Database connections are managed through HikariCP connection pooling.

Database schema is initialized automatically during application startup via `DatabaseInitializer`.

Database file:

```text
data/currency_exchange.db
```

## API Endpoints

Base URL:

```text
http://localhost:8080/CurrencyExchange
```

### Currency Management

| Method | Endpoint |
|----------|----------|
| GET | `/currencies` |
| GET | `/currency/{code}` |
| POST | `/currencies` |

### Exchange Rate Management

| Method | Endpoint |
|----------|----------|
| GET | `/exchangeRates` |
| GET | `/exchangeRate/{pair}` |
| POST | `/exchangeRates` |
| PATCH | `/exchangeRate/{pair}` |

### Currency Conversion

| Method | Endpoint |
|----------|----------|
| GET | `/exchange?from={base}&to={target}&amount={amount}` |

## Example Request

```http
GET /exchange?from=USD&to=RUB&amount=100
```

## Example Response

```json
{
  "baseCurrency": {
    "id": 1,
    "code": "USD",
    "fullName": "US Dollar",
    "sign": "$"
  },
  "targetCurrency": {
    "id": 2,
    "code": "RUB",
    "sign": "₽"
  },
  "rate": 95.50,
  "amount": 100,
  "convertedAmount": 9550.00
}
```

## Project Structure

```text
src/main/java/com/gmail/a/glazovv77
├── dao
│   ├── CrudDao
│   ├── CurrencyDao
│   ├── ExchangeRateDao
│   ├── JdbcCurrencyDao
│   └── JdbcExchangeRateDao
├── dto
├── exception
├── listener
├── model
├── service
├── servlet
└── util
```

## Screenshots

### API Home Page

![Currency Exchange API](currency-exchange-home-page.png)

## Author

Alexey Glazov