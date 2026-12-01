# Vehicle Maintenance Logbook

A small web app for keeping track of maintenance on a company's fleet vehicles. You can register vehicles, log the service work done on them, and follow each job from pending to completed.

I made this as a university project for a web development course. It's a prototype, so it runs on a local H2 database and comes with two demo accounts.

## Features

- List, add, edit and delete vehicles
- See the full service history of a single vehicle
- List, add, edit and delete service records, and filter them by status
- Move a service record through its statuses: Pending, In progress, Completed
- Log in with one of two roles:
  - **admin** can do everything
  - **user** can view everything and change the status of a service record

A few rules are checked on the server:

- A service dated in the future can't be marked as completed.
- A vehicle's year of manufacture can't be in the future.
- License plates are stored in one consistent format, so `abc-123` and `ABC-123` count as the same vehicle, and the same plate can't be registered twice.
- Changing a vehicle's license plate keeps its service history attached.
- Deleting a vehicle also deletes its service history.

## Built with

- Java 26 and Spring Boot 3.5
- Spring Security with HTTP Basic login and BCrypt password hashing
- JDBI for database access, with plain SQL
- H2 database, saved to a file
- Plain HTML, CSS and JavaScript on the frontend, no framework or build step

## Running it

You need JDK 26 and Maven.

```bash
mvn spring-boot:run
```

Then open http://localhost:8080 in your browser.

The database is created in a `data/` folder the first time the app starts, and the example vehicles and service records are loaded automatically. Data you add is kept between restarts.

### Demo accounts

| Username | Password | Role  |
|----------|----------|-------|
| admin    | admin123 | Admin |
| user     | user123  | User  |

The passwords are stored as BCrypt hashes. These accounts are only meant for trying the app out locally.

### Database console

While logged in as admin, you can look at the database directly at http://localhost:8080/h2-console. Use the JDBC URL `jdbc:h2:file:./data/appdb`, username `sa` and an empty password.

## API

The frontend uses a JSON REST API, which you can also call directly with HTTP Basic authentication.

| Method | URL | What it does |
|--------|-----|--------------|
| GET | `/api/me` | The logged-in user and their role |
| GET | `/api/vehicles` | All vehicles |
| GET | `/api/vehicles/{plate}` | One vehicle |
| GET | `/api/vehicles/{plate}/service-records` | A vehicle's service history |
| POST | `/api/vehicles` | Add a vehicle |
| PUT | `/api/vehicles/{plate}` | Update a vehicle |
| DELETE | `/api/vehicles/{plate}` | Delete a vehicle and its history |
| GET | `/api/service-records?status=PENDING` | All service records, optionally filtered by status |
| GET | `/api/service-records/{id}` | One service record |
| POST | `/api/service-records` | Add a service record |
| PUT | `/api/service-records/{id}` | Update a service record |
| PATCH | `/api/service-records/{id}/status` | Change only the status |
| DELETE | `/api/service-records/{id}` | Delete a service record |

Changing data requires the admin account, except for the status change, which both roles can do.