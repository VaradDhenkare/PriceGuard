# Price Guard

Price Guard tracks recurring subscriptions, billing dates, billing history, and alerts. The backend is Spring Boot; the frontend uses vanilla HTML, CSS, and JavaScript from the root-level `frontend/` folder.

## Requirements

- Java 21 (the Windows setup script installs Eclipse Temurin 21 with `winget` if it is missing)
- Docker Desktop with its engine running (PostgreSQL runs in Docker)
- Windows PowerShell for the automated setup
- Internet access on the first run to download Maven and container images

## Run on Windows

1. Start Docker Desktop and wait for its engine to be ready.
2. Open PowerShell in the project root (the directory containing `pom.xml`).
3. Run:

   ```powershell
   .\setup.ps1
   ```

   If PowerShell blocks the script, allow it for this terminal only and run it again:

   ```powershell
   Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
   .\setup.ps1
   ```

On the first run, the script creates a local `.env` file with random database and JWT secrets, starts PostgreSQL, downloads the configured Maven version through the Maven Wrapper, and launches Spring Boot. Keep `.env` so the app can reconnect to the same database volume. It is excluded from Git.

Open the frontend at **http://localhost:8080/**. The API uses the same origin. Swagger UI is at **http://localhost:8080/swagger-ui.html**.

The app runs in the foreground. Press `Ctrl+C` to stop it. The database container and its data remain available; stop the container with:

```powershell
docker compose stop db
```

To start the app again, run `.\setup.ps1`. To remove the database container but preserve its data, use `docker compose down`. **Do not** use `docker compose down -v` unless you intend to delete the database volume and all stored data.

## Frontend files

Edit `frontend/index.html`, `frontend/styles.css`, and `frontend/app.js`. Maven copies these files into the Spring Boot static-resource location when building, so they are served at `/`. Do not edit generated files under `target/`.

## Build and tests

The Maven Wrapper downloads Maven automatically:

```powershell
.\mvnw.cmd clean compile
```

The Spring context test connects to PostgreSQL. Start the database and load the local environment values before running tests in a separate PowerShell window:

```powershell
docker compose up -d --wait db
Get-Content .env | ForEach-Object {
    if ($_ -match '^([A-Z_]+)=(.*)$') {
        Set-Item -Path "Env:$($matches[1])" -Value $matches[2]
    }
}
.\mvnw.cmd test
```

## Manual setup on macOS/Linux

Install Java 21 and Docker. On the first run, create `.env`; on later runs, reuse that file so the password continues to match the existing database volume:

```sh
if [ ! -f .env ]; then
  printf 'DB_PASSWORD=%s\nAPP_JWT_SECRET=%s\n' "$(openssl rand -base64 24)" "$(openssl rand -base64 32)" > .env
fi
set -a
. ./.env
set +a
docker compose up -d --wait db
./mvnw spring-boot:run
```

Keep `.env` for later runs. Docker Compose reads it for PostgreSQL; Spring Boot also needs the values exported in the shell where Maven is run.

## API overview

All data endpoints require `Authorization: Bearer <token>`. Register or log in to receive a token and `userId`.

- `POST /api/auth/register` and `POST /api/auth/login`
- `GET` / `POST /api/subscriptions/user/{userId}`
- `GET` / `PUT` / `DELETE /api/subscriptions/{id}`
- `GET` / `POST /api/subscriptions/{id}/billing`
- `GET /api/alerts/user/{userId}`
- `GET /api/alerts/user/{userId}/unread-count`
- `PUT /api/alerts/{id}/read`

Billing-cycle values are `MONTHLY`, `QUARTERLY`, and `YEARLY`; dates use `YYYY-MM-DD`. See Swagger UI for request and response schemas.

## GitHub

The root `.gitignore` excludes build output, IDE files, local logs, and `.env` credentials. Before pushing, review `git status` and confirm `.env` and local build files are not staged. Never commit production credentials or JWT signing keys.
