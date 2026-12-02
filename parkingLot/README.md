# Parking Lot Web Application (`parkingLot`)

> [!NOTE]
> This repository is made for school (Software Engineering laboratory / academic coursework).

A Jakarta EE 11 web application running on Eclipse GlassFish 8, introducing Jakarta Servlets, Bootstrap 5 UI integration, Jakarta Persistence (JPA / EclipseLink), and MySQL database connectivity.

---

## ✨ Features

- **Enterprise Jakarta Beans (EJB) & Business Logic:**
    - **Stateless Session Beans:** `CarsBean` and `UsersBean` annotated with `@Stateless` encapsulating database query logic via `EntityManager`.
    - **Data Transfer Objects (DTO):** `CarDto` and `UserDto` decoupling presentation from persistent entities.
    - **Contexts and Dependency Injection (CDI):** Servlets link directly to EJBs using `@Inject`.
- **Jakarta Persistence (JPA) & MySQL:**
    - **Entity Model:** `User` (`com.parking.parkinglot.entities.User`) and `Car` (`com.parking.parkinglot.entities.Car`).
    - **Relational Mapping:** `@OneToMany` bidirectional association (`User.cars` <-> `Car.owner` via `owner_id` foreign key).
    - **Auto Schema Generation:** Configured in `persistence.xml` with `jakarta.persistence.schema-generation.database.action` = `create-or-extend-tables`, creating physical tables (`users`, `cars`) upon application deployment.
    - **Connection Pooling & JNDI:** GlassFish JDBC connection pool `ParkingLotConnectionPool` connecting to MySQL database `ParkingLot` with user `ParkingLotUser`, exposed via JNDI resource `jdbc/ParkingLotResource`.
- **Jakarta Servlets:** Implements `Cars` (`/Cars`) and `Users` (`/Users`) servlets injecting session beans and forwarding data attributes to protected views.
- **JSP Standard Tag Library (JSTL):** Integrated JSTL 3.0 (`c:forEach`) iterating dynamically over lists of DTOs in views.
- **Bootstrap 5 UI:** Integrated Bootstrap 5.3.3 styling into `src/WEB-INF/tags/pageTemplate.tag`.
- **Reusable View Components:**
    - **Navigation Bar:** `src/WEB-INF/pages/menu.jsp` (fixed-top responsive dark navbar with dynamic active page highlighting).
    - **Footer:** `src/WEB-INF/pages/footer.jsp` (consistent centered footer).
- **Internal & Public Pages:**
    - **Cars Page:** `src/WEB-INF/pages/cars.jsp` (grid listing cars, parking spots, users, and available spot counter).
    - **Users Page:** `src/WEB-INF/pages/users.jsp` (grid listing registered usernames and email addresses).
    - **Welcome Page:** `src/index.jsp`.
    - **About Page:** `src/about.jsp`.
- **Container & Tooling:** Runs on Eclipse GlassFish 8, MySQL 8, and OpenJDK 21, managed via a self-bootstrapping Gradle wrapper with automated deployment, hot reload, and `.env` configuration.

---

## 🛠️ Environment & Prerequisites

- **Operating Environment:** Standard Linux environment (or OS compatible with JDK 21).
- **Java:** OpenJDK 21
- **Application Server:** Eclipse GlassFish 8 (must be installed manually or provided via deployment mechanism)
- **Build Tool:** Gradle (wrapper `./gradlew` included)
- **Host IDE Support:** IntelliJ IDEA running on host OS accessing the WSL2 filesystem (`\\wsl.localhost\...`).

---

## ⚙️ Environment Configuration (`.env` & `.env.template`)

System and developer-specific configurations are handled through `.env` (derived from `.env.template`):

| Variable                   | Default Value                                          | Description                                |
| :------------------------- | :----------------------------------------------------- | :----------------------------------------- |
| `APP_NAME`                 | `webapp`                                               | WAR archive name and default context path. |
| `APP_CONTEXT_PATH`         | `/webapp`                                              | Base web context path.                     |
| `HTTP_HOST`                | `localhost`                                            | Host where server is reachable.            |
| `HTTP_PORT`                | `8080`                                                 | GlassFish HTTP listener port.              |
| `ADMIN_PORT`               | `4848`                                                 | GlassFish admin console port.              |
| `GLASSFISH_HOME`           | `/opt/glassfish8`                                      | Eclipse GlassFish installation root.       |
| `GLASSFISH_DOMAIN`         | `domain1`                                              | Target GlassFish domain name.              |
| `GLASSFISH_DOMAINS_DIR`    | `/opt/glassfish8/glassfish/domains`                    | Custom domains directory.                  |
| `GLASSFISH_AUTODEPLOY_DIR` | `/opt/glassfish8/glassfish/domains/domain1/autodeploy` | Custom autodeploy directory.               |
| `GLASSFISH_ASADMIN`        | `/opt/glassfish8/glassfish/bin/asadmin`                | Path to `asadmin` binary CLI.              |
| `GLASSFISH_ADMIN_USER`     | `admin`                                                | GlassFish admin username.                  |
| `GLASSFISH_ADMIN_PASSWORD` | _(blank)_                                              | GlassFish admin password.                  |
| `JAVA_HOME`                | `/usr/lib/jvm/java-21-openjdk-amd64`                   | OpenJDK 21 installation path.              |

---

## 🚀 Running and Managing the Application

Run commands from the project root using the Gradle wrapper:

### 1. Build the WAR

```bash
./gradle/wrapper/gradlew war
```

Outputs the archive to `out/libs/<APP_NAME>.war`.

### 2. Start the GlassFish Server

```bash
./gradle/wrapper/gradlew runServer
```

Builds, deploys to GlassFish `autodeploy`, and runs the server in foreground mode.

### 3. Hot Reload

```bash
./gradle/wrapper/gradlew hotReload
```

Rebuilds and redeploys changes without restarting the server.

---

## 🌐 Endpoints

Once the server is running (default port `8080` and context `/webapp`):

| Description                 | URL                                                                              |
| :-------------------------- | :------------------------------------------------------------------------------- |
| **Welcome Page**            | [http://localhost:8080/webapp/index.jsp](http://localhost:8080/webapp/index.jsp) |
| **About Page**              | [http://localhost:8080/webapp/about.jsp](http://localhost:8080/webapp/about.jsp) |
| **Cars Page (Servlet)**     | [http://localhost:8080/webapp/Cars](http://localhost:8080/webapp/Cars)           |
| **Users Page (Servlet)**    | [http://localhost:8080/webapp/Users](http://localhost:8080/webapp/Users)         |
| **Base URL**                | [http://localhost:8080/webapp/](http://localhost:8080/webapp/)                   |
| **GlassFish Admin Console** | [http://localhost:4848/](http://localhost:4848/)                                 |

---

## 📋 Intended Notices vs. Real Errors

To clearly separate harmless coursework notices from genuine failures:

| Log Notice                                                                        | Source              | Classification          | Meaning & Action                                                                                                                                                                            |
| :-------------------------------------------------------------------------------- | :------------------ | :---------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `java.sql.SQLException: Duplicate foreign key constraint name 'FK_cars_owner_id'` | EclipseLink / MySQL | **Intended (Harmless)** | Per Lab 5, `create-or-extend-tables` checks existing constraints on startup. MySQL rejects adding duplicate constraint names, and EclipseLink continues deploying normally. Safe to ignore. |
| `RAR8068: Using default datasource: __ds_jdbc_ra for pool`                        | GlassFish           | **Intended (Harmless)** | GlassFish internal resource adapter used for custom JDBC connection pools.                                                                                                                  |
| `Connection refused: ...:3306`                                                    | MySQL               | 🚨 **Real Error**       | MySQL database is stopped. Run `sudo service mysql start`.                                                                                                                                  |
| `Access denied for user 'ParkingLotUser'`                                         | MySQL               | 🚨 **Real Error**       | User password or schema privilege issue in MySQL.                                                                                                                                           |
| `Port 8080/4848 already in use`                                                   | GlassFish / OS      | 🚨 **Real Error**       | Conflicting background process blocking ports.                                                                                                                                              |

---

## 📁 Project Structure

```
parkingLot/
├── .env.template                             # Tracked environment variable defaults
├── .env                                      # Dev/user-specific settings (gitignored)
└── gradle/wrapper/                           # Gradle wrapper files
├── src/
│   ├── WEB-INF/
│   │   ├── pages/
│   │   │   ├── cars.jsp                      # Protected Cars view (JSTL table)
│   │   │   ├── users.jsp                     # Protected Users view (JSTL table)
│   │   │   ├── footer.jsp                    # Footer component
│   │   │   └── menu.jsp                      # Responsive Bootstrap navbar
│   │   └── tags/
│   │       └── pageTemplate.tag              # Base Bootstrap template tag
│   ├── com/parking/parkinglot/
│   │   ├── common/
│   │   │   ├── CarDto.java                   # Data Transfer Object for Car
│   │   │   └── UserDto.java                  # Data Transfer Object for User
│   │   ├── ejb/
│   │   │   ├── CarsBean.java                 # Stateless Session Bean for Cars
│   │   │   └── UsersBean.java                # Stateless Session Bean for Users
│   │   ├── entities/
│   │   │   ├── Car.java                      # JPA Entity for cars table
│   │   │   └── User.java                     # JPA Entity for users table
│   │   └── servlets/
│   │       ├── Cars.java                     # Jakarta EE Servlet (/Cars)
│   │       └── Users.java                    # Jakarta EE Servlet (/Users)
│   ├── main/resources/META-INF/
│   │   └── persistence.xml                   # JPA persistence unit configuration
│   ├── about.jsp                             # About page
│   └── index.jsp                             # Welcome page
├── build.gradle                              # Gradle build script with lifecycle tasks
├── settings.gradle                           # Gradle project settings
├── .gitignore                                # Git ignore configuration
└── README.md                                 # Project documentation
```
