# Modern Java Web MVC Project with MySQL

A clean, modern **Spring Boot MVC** application with **MySQL integration**.

This project demonstrates a classic server-rendered Java web application with layered architecture:

- Spring Boot MVC controllers
- Thymeleaf pages
- Spring Data JPA repositories
- Service layer with transactions
- Jakarta Bean Validation
- Flyway database migrations
- MySQL via Docker Compose
- Actuator health endpoint

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Web Framework | Spring Boot 4.1.0 |
| MVC | Spring MVC via `spring-boot-starter-webmvc` |
| Views | Thymeleaf |
| Persistence | Spring Data JPA / Hibernate |
| Database | MySQL 8.4 |
| Migration | Flyway |
| Validation | Jakarta Bean Validation |
| Build Tool | Maven |

## Project Structure

```text
modern-java-mvc-mysql
├── docker-compose.yml
├── pom.xml
├── README.md
└── src
    └── main
        ├── java
        │   └── com/example/modernmvcmysql
        │       ├── ModernJavaMvcMysqlApplication.java
        │       ├── controller
        │       │   ├── HomeController.java
        │       │   └── ProductController.java
        │       ├── exception
        │       │   ├── DuplicateSkuException.java
        │       │   ├── GlobalExceptionHandler.java
        │       │   └── ProductNotFoundException.java
        │       ├── model
        │       │   └── Product.java
        │       ├── repository
        │       │   └── ProductRepository.java
        │       └── service
        │           └── ProductService.java
        └── resources
            ├── application.yml
            ├── db/migration/V1__create_products_table.sql
            ├── static/css/app.css
            └── templates
                ├── index.html
                ├── error/404.html
                └── products
                    ├── detail.html
                    ├── form.html
                    └── list.html
```

## Prerequisites

Install these locally:

- Java 21+
- Maven 3.9+
- Docker Desktop or Docker Engine

Check versions:

```bash
java -version
mvn -version
docker --version
```

## Run Locally

### 1. Start MySQL

```bash
docker compose up -d
```

### 2. Run the Spring Boot app

```bash
mvn spring-boot:run
```

### 3. Open the app

```text
http://localhost:8080
```

Useful URLs:

```text
http://localhost:8080/products
http://localhost:8080/products/new
http://localhost:8080/actuator/health
```

## MySQL Defaults

The Docker Compose file creates a MySQL database with these credentials:

| Property | Value |
|---|---|
| Host | localhost |
| Port | 3306 |
| Database | modern_mvc_mysql |
| User | modern_user |
| Password | modern_password |
| Root Password | root_password |

JDBC URL used by the application:

```text
jdbc:mysql://localhost:3306/modern_mvc_mysql?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
```

## Environment Variables

You can override database configuration without editing code:

```bash
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=modern_mvc_mysql
export DB_USER=modern_user
export DB_PASSWORD=modern_password
mvn spring-boot:run
```

On Windows PowerShell:

```powershell
$env:DB_HOST="localhost"
$env:DB_PORT="3306"
$env:DB_NAME="modern_mvc_mysql"
$env:DB_USER="modern_user"
$env:DB_PASSWORD="modern_password"
mvn spring-boot:run
```

## What the App Does

The app manages products with full CRUD support:

- List products
- Search products by name or SKU
- Create products
- View product details
- Update products
- Delete products
- Validate form inputs
- Prevent duplicate SKU values

## Database Migration

Flyway runs this migration automatically when the application starts:

```text
src/main/resources/db/migration/V1__create_products_table.sql
```

It creates the `products` table and inserts sample products.

## Build JAR

```bash
mvn clean package
java -jar target/modern-java-mvc-mysql-1.0.0.jar
```

## Stop MySQL

```bash
docker compose down
```

To remove the database volume also:

```bash
docker compose down -v
```

Use `-v` only when you want to delete all local MySQL data created by this project.

## Common Issues

### Port 3306 already in use

Another MySQL service is already running. Either stop that service or change the host port in `docker-compose.yml`:

```yaml
ports:
  - "3307:3306"
```

Then run the app with:

```bash
DB_PORT=3307 mvn spring-boot:run
```

### Access denied for user

If you changed MySQL credentials after the container was already created, remove the old volume:

```bash
docker compose down -v
docker compose up -d
```

### Flyway validation error

Flyway tracks applied migrations. Do not edit an already-applied migration in a real project. Create a new migration file instead, for example:

```text
V2__add_category_to_products.sql
```

For local practice only, you can reset the database:

```bash
docker compose down -v
docker compose up -d
mvn spring-boot:run
```
