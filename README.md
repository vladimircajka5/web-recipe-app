# Web Recipe App

Web application for managing recipes, ingredients, and shopping lists.

# Development Environment Setup

This guide explains how to configure and run the local development environment: the Angular frontend, Spring Boot backend, PostgreSQL database and Mailpit email server.

## 1. Prerequisites and Versions

Install the following software before running the project:

| Software | Required version |
|---|---|
| Node.js | 26.13.0 |
| npm | 11.20.0 |
| Java JDK | 21 |
| PostgreSQL | 18 |
| Maven | 3.10.1 (provided through Maven Wrapper) |
| Mailpit | [Install Mailpit](https://mailpit.axllent.org/docs/install/) |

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

### 2.4. Automatic local development database reset

Hibernate recreates the application tables on every backend startup (`spring.jpa.hibernate.ddl-auto=create`). Spring Boot then loads `backend/recipes/src/main/resources/data.sql` automatically. No manual schema alterations or seed script execution are required.

**Warning:** Every backend restart deletes local application data, including registered accounts and refresh sessions, and restores the sample data. This configuration is for individual local development databases only, never shared or production databases.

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

### Local email setup (Mailpit)

Run Mailpit in a separate terminal and leave it running:

```bash
mailpit
```

On Windows, if Mailpit is not on PATH, run `.\mailpit.exe` in PowerShell from its installation directory.

The backend uses `localhost:1025` for SMTP. Open http://localhost:8025 to view received emails. No real email account, SMTP credentials or extra environment variables are required for local email testing.

Mailpit must be running when testing email-related functionality, including account activation. The default SMTP host and port can be overridden with `MAIL_HOST` and `MAIL_PORT`.

### Recipe media configuration

Recipe images and uploaded MP4 videos are stored in PostgreSQL with the recipe data.

No separate upload directory or media server is required.

The backend accepts JPEG/PNG images up to 5 MB, MP4 files up to 25 MB and up to 10 additional recipe photos. The multipart request limit is 100 MB.

The default media URL base is `http://localhost:8080`; set `BACKEND_URL` if running at another address before creating recipes.

Restarting the development backend also resets uploaded media.

## 5. Local Development Ports

| Component | Local URL / Port |
|---|---|
| Angular frontend | http://localhost:4200 |
| Spring Boot backend | http://localhost:8080 |
| PostgreSQL database | localhost:5432 |
| Mailpit SMTP server | localhost:1025 |
| Mailpit web inbox | http://localhost:8025 |

## 6. Development Environment Verification

After the initial setup, start the local services in this order:

1. PostgreSQL.
2. Mailpit (in a separate terminal, for email-related functionality).
3. Spring Boot backend (with `DB_PASSWORD` configured).
4. Angular frontend.

Open http://localhost:4200 to use the application.

Verify that:

- PostgreSQL server is running.
- Database `recipes_db` exists.
- Application user `recipes_user` can connect to the database.
- `SELECT 1;` executes successfully using the application user.
- Backend tests pass successfully.
- Spring Boot backend starts on port `8080`.
- Angular frontend starts on port `4200`.
- Mailpit is running on ports `1025` (SMTP) and `8025` (web inbox) when testing email functionality.
- Angular production build completes successfully.

## 7. Sample Data and Demo Accounts

The seed script provides activated demo users, recipes, ratings, ingredients, classifications, allergen associations, a sample comment and content reports.

| Username | Email | Password | Roles |
|---|---|---|---|
| Hornet | `hornet@silk.com` | `1234567` | `ROLE_USER`, `ROLE_ADMIN` |
| HollowKnight | `hollowknight@silk.com` | `1234567` | `ROLE_USER` |
| Shakra | `shakra@silk.com` | `1234567` | `ROLE_USER` |

These credentials are for local development only. In development mode, the login form is prefilled with `Hornet` and `1234567`; both fields remain editable.

## 8. Authentication and Authorization

Spring Security uses BCrypt and JWT access tokens (30 minutes). Angular stores access and refresh tokens in `localStorage` and restores authentication on startup. The HTTP interceptor adds `Authorization: Bearer <token>` to protected API requests. Logout revokes the refresh session; issued access tokens remain valid until expiration. Refresh sessions have no fixed expiration or rotation in the current development implementation.

### JWT configuration

`application.properties` provides a development-only signing key. No additional configuration is needed locally. To override it, set `JWT_SECRET` to a Base64-encoded key of at least 64 random bytes (HS512). Never use the default key or demo credentials in production.

### Authorization integration guidelines

- Use `authGuard` for authenticated routes, `profileOwnerGuard` for owner-only profile routes, and `canActivate: [authGuard, roleGuard]` with `data: { roles: ['ROLE_ADMIN'] }` for role-restricted routes. The `/admin` route is already protected.
- Use `AuthService.currentUser()` to display actions according to permissions. Frontend guards and hidden links do not replace backend authorization.
- Enforce permissions in `WebSecurityConfig` or with `@PreAuthorize("hasRole('ADMIN')")`. Administrative API operations require `ROLE_ADMIN`; public classification reads remain accessible. Keep specific request matchers before broader ones.
- Obtain user identity from the authenticated principal and verify ownership of private resources. Do not trust client-supplied user IDs as proof of identity. Return HTTP 401 for unauthenticated requests to protected resources and 403 for insufficient permissions.

## 9. Notification Infrastructure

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

### Category request submissions

After a category request is successfully committed, each enabled user
with ROLE_ADMIN receives a separate persisted notification.

Notifications are delivered through the shared WebSocket infrastructure
and remain available in history when an administrator is offline.
Each recipient manages their own read/unread state.

Notification links use `/admin/category-requests?requestId={id}` and open
the corresponding request details dialog, including when the administrator
is already on the category request page.

The event key `category-request:{id}:submitted` prevents duplicate
notifications for the same request and recipient.

### Category request decisions

After an administrative decision is committed, the requester receives
a persisted notification for acceptance, rejection or alternative
categorization.

Notifications use the event key `category-request:{id}:decision` to
prevent duplicates for the same request and recipient.

The notification links to `/ingredient-category-requests/{id}`.
Offline recipients can access it through notification history after
signing in.

Open request details refresh automatically when the corresponding
decision notification arrives and after a successful WebSocket
reconnection. Details display the decision, administrator and decision
date, together with the created or alternative category where applicable.

### Scope

Real-time delivery is best effort. Notifications remain stored when the
recipient is offline.

Notification history and read/unread management are available through
the REST API and user and administrator views.

Administrator notifications for new category requests and requester
notifications about administrative decisions are integrated.

No additional Spring profile is required for the shared notification
infrastructure.