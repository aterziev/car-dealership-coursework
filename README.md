# Car Dealership – Java Swing + JDBC + SQL Server

**Студент:** Ангел Терзиев, **факултетен номер:** 24180003, **група:** 1970

Курсов проект по „Основи на програмирането“: графично приложение (Swing),
което работи с база данни на Microsoft SQL Server чрез JDBC. Проектът е
изграден върху шаблона `SampleCoursework` от Задание UI 6.

| | Шаблон (UI 6) | Този проект |
|---|---|---|
| База данни | `ebookshop` | `cardealership` |
| Таблица | `books` (id, title, author, price, qty) | `cars` (id, **brand**, **model**, **year_made**, price, qty) |
| Тема | Книжарница | Автокъща |

## Функционалност
- Показване на всички автомобили в таблица (сортиране с клик върху заглавие на колона)
- **Data → Create new** – форма за добавяне на автомобил
- **Data → Delete row** – изтриване на избрания ред (с потвърждение)
- **Data → Refresh table** – презареждане на данните от базата
- **Help → About** – тема, имена и факултетен номер
- Темата, имената и факултетният номер се виждат и в заглавието на прозореца,
  и в надпис най-горе в главния прозорец

## Структура на проекта
```
CarDealershipCoursework/
  src/CarDealershipCoursework.java   цялото приложение
  sql/setup.sql                      създава базата, таблицата и примерни данни
  lib/                               тук се поставя JDBC драйверът (.jar)
  db.properties.example              шаблон за настройките за връзка
  .gitignore
  README.md
```

## Стартиране
1. **База данни:** в SQL Server Management Studio (SSMS) се свържете с `sa`,
   отворете `sql/setup.sql` и натиснете **Execute**. Скриптът може да се
   пуска многократно без вреда.
2. **Настройки за връзка:** копирайте `db.properties.example` като
   `db.properties` (в основната папка на проекта) и въведете паролата на `sa`.
   Файлът `db.properties` е в `.gitignore` и не се качва в GitHub.
3. **JDBC драйвер:** изтеглете „Microsoft JDBC Driver for SQL Server“ (zip) от
   https://learn.microsoft.com/en-us/sql/connect/jdbc/microsoft-jdbc-driver-for-sql-server
   и копирайте `mssql-jdbc-12.6.1.jre11.jar` (от папка `jars`) в папка `lib`.
4. **Стартиране:** във Visual Studio Code отворете папката на проекта
   (File → Open Folder), отворете `src/CarDealershipCoursework.java` и натиснете **Run**.

## Настройка на SQL Server (Задание UI 7)
- SQL Server Configuration Manager → SQL Server Network Configuration →
  Protocols for SQLEXPRESS: **Named Pipes** и **TCP/IP** = *Enabled*.
- SSMS → Server Properties → Security → **SQL Server and Windows Authentication mode**.
- Security → Logins → **sa**: зададена парола; *Permission to connect* = **Grant**,
  *Login* = **Enabled**.
- Рестартирайте услугата „SQL Server (SQLEXPRESS)“.
- При нужда разрешете TCP порт **1433** във файървола на Windows.

## Разлики от шаблона
- Настройките за връзка се четат от `db.properties` (хранилището е публично –
  паролата не е в кода).
- Цената се обработва като `double` (шаблонът използва `float`, който записва
  например 14.99 като 14.9899997).
- Таблицата се обновява автоматично след добавяне и изтриване.
- Изтриването проверява дали е избран ред, иска потвърждение и работи
  правилно и след сортиране.
- Клетките на таблицата са само за четене (промените няма да се запишат в базата).
- Добавени са Help → About и надписът с тема / име / факултетен номер.
