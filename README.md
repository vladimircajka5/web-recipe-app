# Web Recipe App

Web application for managing recipes, ingredients, and shopping lists.

# Development Environment Setup

This guide explains how to configure and run all three components of the Web Recipe App: the Angular frontend, Spring Boot backend, and PostgreSQL database.

## 1. Prerequisites and Versions

Install the following software before running the project:

| Software | Required version |
|---|---|
| Node.js | 26.13.0 |
| npm | 11.20.0 |
| Java JDK | 21 |
| PostgreSQL | 18 |
| Maven | 3.10.1 (provided through Maven Wrapper) |

No separate Maven installation is required.

## 2. PostgreSQL Database Setup

### 2.1. Start PostgreSQL

Make sure your local PostgreSQL server is running.

The default PostgreSQL port is `5432`.

### 2.2. Create the application user and database

1. Connect to your local PostgreSQL instance as the PostgreSQL administrator (`postgres`):

   ```bash
   psql -U postgres -h localhost -p 5432
   ```

2. Create a dedicated application user. Replace the placeholder with a password of your choice:

   ```sql
   CREATE USER recipes_user WITH ENCRYPTED PASSWORD 'your_password_here';
   ```

3. Create the application database and assign ownership to the application user:

   ```sql
   CREATE DATABASE recipes_db OWNER recipes_user;
   ```

**Important:** Use your own local password. Never commit real passwords or other credentials to the repository.

### 2.3. Verify the database connection

Exit the administrator session:

```sql
\q
```

Connect using the application user:

```bash
psql -U recipes_user -h localhost -p 5432 -d recipes_db
```

Run the following query:

```sql
SELECT 1;
```

The expected result is one row containing the value `1`.

Exit the session using `\q`.

### 2.4. Reset an existing local database (one time only)

If you are upgrading from the database schema or sample data used before user registration and JWT authentication, recreate your local development database once. The user schema and demo recipe ownership have changed.

**Warning:** This deletes all existing data in `recipes_db`, including locally created users, recipes and other test records. Back up any data you need before proceeding. Never perform this reset on a shared or production database.

In pgAdmin:

1. Stop the Spring Boot application and close any Query Tool tabs connected to `recipes_db`.
2. Under **Servers → your PostgreSQL server → Databases**, right-click `recipes_db` and select **Delete/Drop**. Confirm the operation (disconnect other sessions if necessary).
3. Right-click **Databases → Create → Database**.
4. Set **Database** to `recipes_db` and **Owner** to `recipes_user`, then save.
5. Keep the existing `recipes_user` login role and its password.
6. Reload Maven dependencies and start Spring Boot with the existing `DB_PASSWORD` configuration. Hibernate creates the tables, and Spring Boot automatically loads `data.sql`.

For subsequent starts, keep the database and use the normal startup procedure. Do not reset it every time.

## 3. Frontend Setup (Angular)

The frontend is located in the `frontend/` directory.

1. Navigate to the frontend directory:

   ```bash
   cd frontend
   ```

2. Install dependencies:

   ```bash
   npm ci
   ```

3. Start the development server:

   ```bash
   npm start
   ```

4. Open the application in your browser:

   http://localhost:4200/

To generate a production build:

```bash
npm run build
```

The build output is generated in `frontend/dist/frontend/`.

## 4. Backend Setup (Spring Boot)

The backend is located in `backend/recipes/`.

Make sure JDK 21 is installed and configured correctly. Set `DB_PASSWORD` to the password of your local `recipes_user` before starting the application or running backend tests.

In IntelliJ IDEA, select **Run → Edit Configurations → Environment variables**, add `DB_PASSWORD`, reload Maven dependencies and run the Spring Boot application.

When using a terminal, set the variable for the current shell session:

**Windows (PowerShell):**

```powershell
$env:DB_PASSWORD = "your_local_password"
```

**Linux/macOS:**

```bash
export DB_PASSWORD='your_local_password'
```

Do not commit actual database passwords.

1. Navigate to the backend directory:

   ```bash
   cd backend/recipes
   ```

2. Run the tests:

   **Windows (PowerShell):**

   ```powershell
   .\mvnw.cmd clean test
   ```

   **Linux/macOS:**

   ```bash
   ./mvnw clean test
   ```

3. Start the Spring Boot application:

   **Windows (PowerShell):**

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

   **Linux/macOS:**

   ```bash
   ./mvnw spring-boot:run
   ```

The backend starts on:

http://localhost:8080/

## 5. Local Development Ports

| Component | Local URL / Port |
|---|---|
| Angular frontend | http://localhost:4200 |
| Spring Boot backend | http://localhost:8080 |
| PostgreSQL database | localhost:5432 |

## 6. Development Environment Verification

After completing the setup, verify that:

- PostgreSQL server is running.
- Database `recipes_db` exists.
- Application user `recipes_user` can connect to the database.
- `SELECT 1;` executes successfully using the application user.
- Backend tests pass successfully.
- Spring Boot backend starts on port `8080`.
- Angular frontend starts on port `4200`.
- Angular production build completes successfully.

## 7. Backend Persistence and Sample Data

The backend uses Spring Boot, Spring Data JPA, Hibernate and PostgreSQL.

### Database configuration

| Setting | Value |
|---|---|
| Database | `recipes_db` |
| Database user | `recipes_user` |
| Database port | `5432` |
| Database password | `DB_PASSWORD` environment variable |

Hibernate uses `spring.jpa.hibernate.ddl-auto=update` to create and update database tables during local development. Spring Boot initializes the sample data after the schema is available (`spring.jpa.defer-datasource-initialization=true` and `spring.sql.init.mode=always`).

### Sample data

The development seed script is located at:

`backend/recipes/src/main/resources/data.sql`

It runs automatically when the backend starts. There is no need to execute it manually in pgAdmin. It provides three activated demo accounts, user roles, 13 recipes, ratings, recipe ingredients, measurement units, ingredient classifications and allergen associations. The inserts are designed to avoid duplicates on normal sequential restarts with the same seed distribution, and existing account credentials are not overwritten.

If you already have the previous seed distribution, follow the one-time reset procedure in section 2.4 before starting the updated backend. Simply restarting an old database can create duplicate demo recipes under different authors.

### Demo accounts

| Username | Email | Password | Roles | Seed recipes |
|---|---|---|---|---:|
| Hornet | `hornet@example.invalid` | `1234567` | `ROLE_USER`, `ROLE_ADMIN` | 6 |
| HollowKnight | `hollowknight@example.invalid` | `1234567` | `ROLE_USER` | 2 |
| Shakra | `shakra@example.invalid` | `1234567` | `ROLE_USER` | 5 |

These are test credentials for local development only. All three demo accounts are already activated. Newly registered accounts remain inactive until the account activation feature is implemented.

## 8. Authentication

The application uses Spring Security, BCrypt password hashing and signed JSON Web Tokens (JWTs).

- Registration validates required fields, password confirmation, email format and identifier uniqueness. Passwords are stored as BCrypt hashes.
- Activated users can sign in with their username or email and password.
- The backend issues a JWT valid for 30 minutes (1,800,000 milliseconds).
- The Angular authentication service holds the current user's identity, and the HTTP interceptor attaches the JWT to backend API requests using the `Authorization: Bearer <token>` header.
- The backend identifies the author of a newly created recipe from the authenticated principal. Profile updates are restricted to the profile owner.
- Angular route guards restrict access to recipe creation and profile editing. Public profiles and recipe pages remain accessible to guests.

### JWT configuration

A shared development-only signing key is provided as the default value in `application.properties`. No additional environment configuration is needed to run the application locally. An optional `JWT_SECRET` environment variable can override the default; use a securely generated Base64-encoded key of at least 64 random bytes for HS512.

The default key and demo credentials are public development fixtures and must never be used in a deployed or production environment.

### Current scope

The current implementation provides registration, login, logout, JWT authentication and ownership checks for recipe creation and profile editing. The token is stored in memory, so refreshing the frontend clears the current login. Logging out clears the locally stored JWT and authentication state and redirects the user to the homepage. Persistent authentication, email activation, password management and complete role-based access control are separate tasks. Administrator roles exist in the database, but administrator-only endpoint authorization is not yet fully enforced.

## 9. REST API

The backend runs at `http://localhost:8080` by default.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/signup` | Register an inactive account |
| GET | `/api/auth/check-username?username=...` | Check whether a username is unavailable |
| GET | `/api/auth/check-email?email=...` | Check whether an email is unavailable |
| POST | `/api/auth/login` | Authenticate and obtain a JWT |
| GET | `/api/auth/me` | Get the authenticated user's identity and roles |
| GET | `/api/users/{id}` | Get a public user profile and published recipe count |
| GET | `/api/users/{id}/recipes` | Get recipes published by a user |
| PUT | `/api/users/{id}` | Update the authenticated user's own profile |
| GET | `/api/recipes` | Get recipes |
| GET | `/api/recipes/{id}` | Get a recipe by ID |
| POST | `/api/recipes` | Create a recipe as the authenticated user |
| GET | `/api/meal-types` | Get meal types |
| GET | `/api/dish-types` | Get dish types |
| GET | `/api/dietary-types` | Get dietary types |
| GET | `/api/ingredient-categories` | Get ingredient categories |
| GET | `/api/allergens` | Get allergens |

The uniqueness endpoints return `true` for an unavailable identifier and `false` for an available identifier. Successful API responses use JSON. Protected requests without valid authentication return HTTP 401; attempts to update another user's profile return HTTP 403. Requests for nonexistent profiles or recipes return HTTP 404.

## 10. Testing

Run the existing backend tests using the Maven Wrapper as described in section 4. PostgreSQL must be running and `DB_PASSWORD` must be available to the test process.

To manually verify authentication, open `http://localhost:4200/login` and sign in with any of the demo accounts. Verify sign-in by username and email, rejection of invalid credentials and inactive accounts, token transmission, access to protected routes, correct recipe authorship and profile ownership. Use the browser's Network tab or an HTTP client to inspect API responses.


## 11. Notification Infrastructure

Notifications are persisted in the `notifications` table and delivered
through STOMP over WebSocket after the persistence transaction commits.

### Backend integration

Backend features create notifications through
`INotificationService.createNotification`, providing the recipient ID,
notification type, title, message, internal target URL and event key.

An event key identifies one business event. The combination of recipient
and event key is unique. Repeated calls return the existing notification
without changing it or sending another real-time message.

Notification creation uses a separate transaction. Business features
should invoke it after their own successful transaction commits, following
the existing category request event pattern.

### WebSocket connection

- Endpoint: `ws://localhost:8080/ws/notifications`
- Authentication: `Authorization: Bearer <token>` in the STOMP CONNECT frame.
- Client subscription: `/user/queue/notifications`
- Clients can subscribe only to their own notification destination.
- Client SEND operations are rejected.

The allowed development origin is `http://localhost:4200`.

### Frontend integration

`NotificationSocketService` follows the current authentication state,
connects after sign-in, disconnects on sign-out and retries interrupted
connections. It exposes connection state, connection errors and the latest
received notification.

New notifications appear briefly in `NotificationToast`, with a link to
the related content.

### Notification history and read status

Authenticated users can access their notifications through the
Notifications navigation link.

- `/notifications` provides the user overview.
- `/admin/notifications` provides the administrator overview and requires
  the administrator role.
- Both views display only notifications addressed to the signed-in user.

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/notifications?page=0&size=10` | Get the recipient's notification history |
| PATCH | `/api/notifications/{id}/read` | Update notification read status |

History is ordered by creation date descending, then ID descending.
Page numbering starts at zero; page size must be between 1 and 50.

The PATCH body contains a required boolean:
`{"read": true}` or `{"read": false}`.

Missing or invalid read status returns HTTP 400. Updating a nonexistent
notification or another recipient's notification returns HTTP 404.

The interface supports pagination, read/unread controls, links to related
content and loading, empty and error states. The open list refreshes after
new WebSocket notifications and successful reconnections.

### Scope

Real-time delivery is best effort. Notifications remain stored when the
recipient is offline.

Notification history and read/unread management are available through
the REST API and user and administrator views.

Category request submission and decision notifications are connected
separately in S3.3.3.5 and S3.3.3.6.

No additional Spring profile is required for the shared notification
infrastructure.