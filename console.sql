CREATE TABLE IF NOT EXISTS currencies
(
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    code      TEXT NOT NULL UNIQUE,
    full_name TEXT NOT NULL,
    sign      TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS exchange_rates
(
    id                 INTEGER PRIMARY KEY AUTOINCREMENT,
    base_currency_id   INTEGER NOT NULL,
    target_currency_id INTEGER NOT NULL,
    rate               DECIMAL NOT NULL,

    UNIQUE (base_currency_id, target_currency_id),

    FOREIGN KEY (base_currency_id)
        REFERENCES currencies (id),

    FOREIGN KEY (target_currency_id)
        REFERENCES currencies (id)
);

INSERT INTO currencies(code, full_name, sign)
VALUES ('USD', 'US Dollar', '$'),
       ('EUR', 'Euro', '€'),
       ('RUB', 'Russian Ruble', '₽'),
       ('GBP', 'British Pound', '£'),
       ('CHF', 'Swiss Franc', 'CHF'),
       ('JPY', 'Japanese Yen', '¥'),
       ('CNY', 'Chinese Yuan', '¥'),
       ('HKD', 'Hong Kong Dollar', 'HK$'),
       ('SGD', 'Singapore Dollar', 'S$'),
       ('AUD', 'Australian Dollar', 'A$'),
       ('NZD', 'New Zealand Dollar', 'NZ$'),
       ('CAD', 'Canadian Dollar', 'C$'),
       ('NOK', 'Norwegian Krone', 'kr'),
       ('SEK', 'Swedish Krona', 'kr'),
       ('DKK', 'Danish Krone', 'kr'),
       ('PLN', 'Polish Zloty', 'zł'),
       ('CZK', 'Czech Koruna', 'Kč'),
       ('HUF', 'Hungarian Forint', 'Ft'),
       ('TRY', 'Turkish Lira', '₺'),
       ('BRL', 'Brazilian Real', 'R$'),
       ('ARS', 'Argentine Peso', '$'),
       ('CLP', 'Chilean Peso', '$'),
       ('MXN', 'Mexican Peso', '$'),
       ('ZAR', 'South African Rand', 'R'),
       ('INR', 'Indian Rupee', '₹'),
       ('KRW', 'South Korean Won', '₩'),
       ('AED', 'UAE Dirham', 'د.إ'),
       ('SAR', 'Saudi Riyal', '﷼'),
       ('ILS', 'Israeli Shekel', '₪'),
       ('KZT', 'Kazakhstani Tenge', '₸');

SELECT *
FROM currencies;

INSERT INTO exchange_rates(base_currency_id, target_currency_id, rate)
VALUES (1, 2, 0.92),     -- USD -> EUR
       (1, 3, 90.50),    -- USD -> RUB
       (1, 4, 0.79),     -- USD -> GBP
       (1, 5, 0.88),     -- USD -> CHF
       (1, 6, 151.00),   -- USD -> JPY
       (1, 7, 7.25),     -- USD -> CNY
       (1, 8, 7.81),     -- USD -> HKD
       (1, 9, 1.34),     -- USD -> SGD
       (1, 10, 1.52),    -- USD -> AUD
       (1, 11, 1.67),    -- USD -> NZD
       (1, 12, 1.36),    -- USD -> CAD
       (1, 13, 10.60),   -- USD -> NOK
       (1, 14, 10.80),   -- USD -> SEK
       (1, 15, 6.90),    -- USD -> DKK
       (1, 16, 3.95),    -- USD -> PLN
       (1, 17, 22.50),   -- USD -> CZK
       (1, 18, 365.00),  -- USD -> HUF
       (1, 19, 39.00),   -- USD -> TRY
       (1, 20, 5.45),    -- USD -> BRL
       (1, 21, 970.00),  -- USD -> ARS
       (1, 22, 980.00),  -- USD -> CLP
       (1, 23, 18.10),   -- USD -> MXN
       (1, 24, 18.55),   -- USD -> ZAR
       (1, 25, 83.20),   -- USD -> INR
       (1, 26, 1370.00), -- USD -> KRW
       (1, 27, 3.67),    -- USD -> AED
       (1, 28, 3.75),    -- USD -> SAR
       (1, 29, 3.65),    -- USD -> ILS
       (1, 30, 495.00); -- USD -> KZT

SELECT *
FROM exchange_rates;

DELETE
FROM currencies
WHERE id = 32;


