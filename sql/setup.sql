-- ============================================================
-- Car Dealership - database setup for SQL Server
-- Run this script in SQL Server Management Studio (SSMS),
-- connected with the "sa" login (or any admin login).
-- It is safe to run more than once: nothing is dropped.
-- ============================================================

IF DB_ID('cardealership') IS NULL
    CREATE DATABASE cardealership;
GO

USE cardealership;
GO

IF OBJECT_ID('dbo.cars', 'U') IS NULL
    CREATE TABLE dbo.cars (
        id        INT         NOT NULL PRIMARY KEY,
        brand     VARCHAR(50) NULL,
        model     VARCHAR(50) NULL,
        year_made INT         NULL,
        price     FLOAT       NULL,
        qty       INT         NULL
    );
GO

-- Sample data, inserted only when the table is empty
IF NOT EXISTS (SELECT 1 FROM dbo.cars)
    INSERT INTO dbo.cars (id, brand, model, year_made, price, qty) VALUES
        (1001, 'Volkswagen', 'Golf',    2019, 15900.00, 3),
        (1002, 'BMW',        '320d',    2018, 18500.00, 2),
        (1003, 'Toyota',     'Corolla', 2021, 19900.00, 4),
        (1004, 'Audi',       'A4',      2017, 16750.00, 1),
        (1005, 'Skoda',      'Octavia', 2020, 17200.00, 5);
GO

-- Check:
SELECT * FROM dbo.cars ORDER BY id;
GO
