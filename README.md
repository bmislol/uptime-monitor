# Uptime Monitoring Service 🚀

A simple web application built with Spring Boot to monitor the uptime of specified web endpoints and display their status in a dynamic web UI.

---

## How it Works ⚙️

This project consists of four main components:

1.  **Backend API (Spring Boot):**
    * Manages users and the web endpoints they want to monitor.
    * Provides RESTful APIs for creating and viewing users and endpoints (`/api/users`, `/api/endpoints`).
    * Connects to a PostgreSQL database for persistent storage using Spring Data JPA.

2.  **Scheduler Service (Spring Boot):**
    * Runs automatically in the background (configured for every 10 seconds for testing).
    * Fetches all monitored endpoints from the database.
    * Sends an HTTP GET request to each endpoint's URL.
    * Records the status (UP/DOWN), response time, and check time into a **`status_logs`** table.
    * Updates the **`last_checked_at`** and **`last_status`** fields on the **`endpoints`** table.

3.  **Database (PostgreSQL):**
    * Stores information about **`users`**, **`endpoints`**, and the **`status_logs`** from each check.
    * Utilizes foreign key constraints to maintain data integrity.

4.  **Frontend UI (HTML, CSS, JavaScript):**
    * A simple single-page dashboard served directly by Spring Boot's static content hosting.
    * Allows adding new users and endpoints via forms.
    * Displays the status of endpoints for a selected user, with status indicators (UP/DOWN/PENDING).
    * Includes automatic refresh (polling every 45 seconds) to update statuses.
    * Features a light/dark theme toggle (Catppuccin-inspired) with preferences saved in `localStorage`.

---

## Setup Instructions 🛠️

### Prerequisites

* **Java JDK:** Version 21 or higher installed. Ensure `JAVA_HOME` environment variable is correctly set.
* **Maven:** Installed (preferably via SDKMAN!). Verify with `mvn --version`.
* **PostgreSQL:** Installed and the database service is running.

---

### 1. Clone the Repository

Clone this project to your local machine:

```bash
git clone [https://github.com/bmislol/uptime-monitor](https://github.com/bmislol/uptime-monitor)
cd uptime-monitor

2. Set Up PostgreSQL Database

Create a dedicated database user and the database for the application.

a. Log in to psql as the postgres superuser: bash sudo -i -u postgres psql

b. Create a new database user (replace placeholders with your desired credentials): sql CREATE USER your_db_user WITH PASSWORD 'your_secure_password';

c. Create the application database, owned by your new user: sql CREATE DATABASE uptimeDB OWNER your_db_user;

d. Grant all necessary privileges on the new database to your user: sql GRANT ALL PRIVILEGES ON DATABASE uptimeDB TO your_db_user;

e. Exit psql and the postgres user session: sql \q exit

3. Create Database Schema (Optional - Manual Alternative to ddl-auto)

If you prefer to create the tables manually instead of letting Hibernate (ddl-auto=update) do it automatically, connect to your uptimeDB database as your_db_user and run the following SQL commands:
SQL

-- Create the users table first
CREATE TABLE users (
    user_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE -- Added UNIQUE constraint for username
);

-- Create the endpoints table, linking to users
CREATE TABLE endpoints (
    endpoint_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id_fk INT NOT NULL,
    name VARCHAR(255) NOT NULL, -- Increased name length
    url TEXT NOT NULL,         -- Made URL not null
    created_at TIMESTAMP,
    last_checked_at TIMESTAMP,
    last_status VARCHAR(50),
    CONSTRAINT fk_user
        FOREIGN KEY(user_id_fk)
        REFERENCES users(user_id)
        ON DELETE CASCADE -- If a user is deleted, delete their endpoints too
);

-- Create the status_logs table, linking to endpoints
CREATE TABLE status_logs (
    log_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    endpoint_id_fk INT NOT NULL,
    checked_at TIMESTAMP NOT NULL,
    http_status_code INT,
    response_time_ms INT,
    is_up BOOLEAN NOT NULL,
    CONSTRAINT fk_endpoint
        FOREIGN KEY(endpoint_id_fk)
        REFERENCES endpoints(endpoint_id)
        ON DELETE CASCADE -- If an endpoint is deleted, delete its logs too
);

Note: If you run these commands, you should ideally set spring.jpa.hibernate.ddl-auto=validate or none in application.properties later to prevent Hibernate from trying to modify the schema. For this project, leaving it as update is fine.

4. Configure Application Properties

The application requires database connection details specified in src/main/resources/application.properties. For security, it's recommended to use environment variables for credentials.

Ensure your application.properties file contains the following structure:
Properties

# PostgreSQL Database Settings
spring.datasource.url=jdbc:postgresql://localhost:5432/uptimeDB
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

# This will automatically create/update the database schema based on your JPA entities
spring.jpa.hibernate.ddl-auto=update

# Optional: Hibernate dialect (usually detected automatically by Spring Boot)
# spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

5. Set Environment Variables

Before running the application, you must set the environment variables referenced in application.properties. Open your terminal in the project's root directory and execute:
Bash

# Replace 'your_db_user' and 'your_secure_password' with the actual credentials created in Step 2
export DB_USERNAME='your_db_user'
export DB_PASSWORD='your_secure_password'

Note: These variables are only set for the current terminal session. To make them persistent across sessions, add the export lines to your shell configuration file (e.g., ~/.bashrc, ~/.zshrc) and restart your terminal or run source ~/.bashrc (or the equivalent for your shell).

6. Build the Project (Optional but Recommended)

This step compiles the code, runs tests, and downloads all necessary dependencies.
Bash

mvn clean install

7. Run the Application

Use the Spring Boot Maven plugin to start the backend server:
Bash

mvn spring-boot:run

The server will start on http://localhost:8080. If you haven't created the tables manually (Step 3), Hibernate will automatically create the users, endpoints, and status_logs tables in your uptimeDB database now.

Usage Guide 📖

    Access the UI: Open your web browser and navigate to http://localhost:8080.

    Add Users/Endpoints: Use the forms provided in the UI to create new users and add endpoints associated with them.

    View Status: Select a user from the "Endpoint Status" dropdown. The dashboard will display the monitored endpoints for that user, showing their latest status (UP/DOWN/PENDING), last check time, and response time. The status display automatically refreshes every 45 seconds.

    API Testing (Optional): Use tools like Postman or curl to interact directly with the backend REST API. Key endpoints include:

        POST /api/users (Body: {"username": "new_user"})

        GET /api/users

        POST /api/users/{userId}/endpoints (Body: {"name": "Example", "url": "https://example.com"})

        GET /api/users/{userId}/endpoints

        GET /api/endpoints (Gets all endpoints for all users)

        DELETE /api/endpoints/{endpointId}

Technologies Used 💻

    Backend: Java 21, Spring Boot 3.x (Web, Data JPA, Scheduler)

    Database: PostgreSQL

    ORM: Hibernate

    Build Tool: Maven

    Frontend: HTML5, CSS3 (with CSS Variables for theming), Vanilla JavaScript (ES6+ async/await, fetch API)