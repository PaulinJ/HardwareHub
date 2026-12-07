# HardwareHub

A hardware store web app built with Jakarta EE. Customers register, browse and search items, and add them to a cart. Admins add, update and remove stock and view inventory and sales reports.

The back end is a JAX-RS REST API on GlassFish 7 with MySQL. The front end is JSP pages that call the API with `fetch`.

## Stack

Java 11+, Jakarta EE 10 (JAX-RS, Servlet), GlassFish 7, MySQL 8 / MariaDB, JDBC, jBCrypt, Maven, JSP

## Security

- Passwords are hashed with BCrypt (cost 12). The database never holds a plain password.
- After login the user id and role live in the server-side session. The browser only holds the session cookie, so it can't claim to be someone else or an admin.
- Admin routes check the role from the session and return 403 for customers.
- The session cookie is `HttpOnly` and `SameSite=Strict`, and a new session is started at every login.
- Every query uses `PreparedStatement`.
- Database login details come from environment variables, not the source code.

## Run it locally

1. Install JDK 17, Maven, GlassFish 7 and XAMPP (or any MySQL 8 / MariaDB server).
2. Start MySQL in XAMPP.
3. Import `database/schema.sql` in phpMyAdmin, or run `mysql -u root < database/schema.sql`. This creates `hardwarehub_db` with tables and demo data.
4. If your database user is not `root` with an empty password, set these environment variables before starting GlassFish:
   - `HARDWAREHUB_DB_URL` (default `jdbc:mysql://localhost:3306/hardwarehub_db?useSSL=false&serverTimezone=UTC`)
   - `HARDWAREHUB_DB_USER` (default `root`)
   - `HARDWAREHUB_DB_PASSWORD` (default empty)
5. Build the app with `mvn clean package`.
6. Deploy `target/hardwarehub.war` to GlassFish (admin console on port 4848, or run it from NetBeans).
7. Open `http://localhost:8080/hardwarehub/`.

### Demo accounts

| Username | Password | Role |
| --- | --- | --- |
| admin | Admin@Demo2026 | admin |
| customer | Customer@Demo2026 | customer |

These are for local testing only.

## API

All routes start with `/webresources`. Everything except login and register needs a logged-in session.

| Method | Route | Who | What it does |
| --- | --- | --- | --- |
| POST | `/auth/register` | anyone | Create a customer account (password 8+ characters) |
| POST | `/auth/login` | anyone | Log in and start a session |
| POST | `/auth/logout` | logged in | End the session |
| GET | `/main` | logged in | Current user's name and role |
| GET | `/items` | logged in | List all items |
| GET | `/items/{id}` | logged in | One item |
| GET | `/search?q=drill` | logged in | Search by name or description |
| GET | `/cart` | logged in | Current user's cart with total |
| POST | `/cart` | logged in | Add an item (`itemId`) to the cart |
| POST | `/admin/items` | admin | Add an item |
| PUT | `/admin/items/{id}` | admin | Update an item |
| DELETE | `/admin/items/{id}` | admin | Delete an item |
| GET | `/reports/inventory` | admin | All items with availability |
| GET | `/reports/sales` | admin | Quantity sold and revenue per item |
| GET | `/reports/summary` | admin | Totals across the store |

Request bodies are form-encoded (`application/x-www-form-urlencoded`). Responses are JSON.

## Project layout

```
src/main/java/com/paulincingomba/hardwarehub/
  auth/        session helper (who is logged in, are they admin)
  db/          database connection
  filter/      CORS filter
  model/       Item, CartItem, User
  resources/   REST endpoints
  response/    login and registration JSON responses
src/main/webapp/   JSP pages and CSS
database/schema.sql
```
