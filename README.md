# ERAUTO

My final project for the Java course. A website for car dealerships in Bishkek.

- Site: https://erauto.onrender.com
- GitHub: https://github.com/banlixq/oop-final-erauto

You can filter cars by brand, price, year, fuel, engine and body, see which showroom has them, look at photos and build a route on the map.
With an account you can book a test drive, buy for cash, send a credit request, save favorites and post your own car for sale.
The admin approves requests and listings, and the user gets a notification.

Spring Boot, JdbcTemplate, H2 (local) / PostgreSQL (Render), HTML + CSS + JavaScript. The site has 3 languages: RU, EN, KG.

## Run

```bash
mvn spring-boot:run
```

Or run `EraFinalProjectApplication` in IntelliJ.

- site: http://localhost:8080
- admin: http://localhost:8080/admin.html
- h2 console: http://localhost:8080/h2-console (`jdbc:h2:file:./data/erauto`, user `sa`, no password)

The database is saved in the `data/` folder. If I want the demo data back, I stop the app and delete `data/`.

## Database

`schema.sql` makes 13 tables and `data.sql` fills them. `DataLoader` runs `data.sql` only when the database is empty.

| table | relation |
|---|---|
| brand | 1:N brand → car |
| showroom | 1:N showroom → car |
| showroom_brand | N:M showroom ↔ brand |
| car | N:1 brand, showroom, customer (seller) |
| car_photo | 1:N car → photos |
| feature, car_feature | N:M car ↔ feature |
| customer | 1:N customer → requests, listings |
| favorite | N:M customer ↔ car |
| test_drive, credit_request, purchase | N:1 car, N:1 customer |
| notification | N:1 customer |

## Structure

```
controller -> service -> repository (interface) -> Jdbc...Repository
```

- `model` – entity classes with getters, setters, equals, hashCode, toString
- `repository` – interfaces and JdbcTemplate classes with SQL
- `service` – checks and rules, throws `ResponseStatusException` with a message
- `controller` – REST API
- `config` – admin check for admin URLs

Some rules: price > 0, year from 1990, one test drive per car per day, a sold car can't be booked,
a car can only go to a showroom that sells its brand, first credit payment at least 20%, 6–60 months.

## API

| method | url |
|---|---|
| GET | /api/cars (filter params), /api/cars/{id}, /api/cars/{id}/similar, /api/cars/showrooms, /api/cars/features |
| POST, PUT, DELETE | /api/cars, /api/cars/{id} |
| GET, POST, PUT, DELETE | /api/brands, /api/brands/{id} |
| GET, POST, PUT, DELETE | /api/showrooms, /api/showrooms/{id} |
| GET, POST, PUT, DELETE | /api/test-drives, /api/test-drives/{id} |
| GET, POST, PUT, DELETE | /api/credits, /api/credits/{id}, POST /api/credits/calculate |
| GET, POST, PUT, DELETE | /api/purchases, /api/purchases/{id} |
| GET, PUT | /api/cars/listings, /api/cars/{id}/moderate |
| POST | /api/admin/login, /api/admin/logout |
| POST | /api/account/register, /login, /logout |
| GET, PUT | /api/account/me, /requests, /notifications |
| GET, POST, DELETE | /api/account/favorites/{carId}, /api/account/cars/{id} |

## Deploy

Render builds the `Dockerfile`. The database is Render PostgreSQL, set with `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD`.

Showrooms are made up. Some photos are from Wikimedia Commons, authors are in `photo-credits.json`.
