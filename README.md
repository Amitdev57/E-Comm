# Watch Store E-commerce

A fullstack e-commerce application for selling watches built with Spring Boot and Thymeleaf.

## Features

- User authentication (login/register)
- List watches on home page
- Product details page
- Shopping cart functionality
- Responsive design with Bootstrap
- MySQL database integration

## Prerequisites

- Java 11 or higher
- Maven 3.6+
- MySQL 8.0+

## Database Setup

### 1. Install MySQL

**Windows:**
- Download MySQL from https://dev.mysql.com/downloads/mysql/
- Run the installer and follow the setup wizard
- Set root password to "password" (or update application.properties accordingly)

**macOS (using Homebrew):**
```bash
brew install mysql
brew services start mysql
mysql_secure_installation
```

**Linux (Ubuntu/Debian):**
```bash
sudo apt update
sudo apt install mysql-server
sudo mysql_secure_installation
```

### 2. Create Database

Start MySQL and create the database:

```sql
mysql -u root -p
-- Enter password: password

CREATE DATABASE IF NOT EXISTS watchstore;
EXIT;
```

### 3. Configure Application

The application is already configured to use MySQL. If you used a different password or username, update `src/main/resources/application.properties`:

```properties
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password
```

## Running the Application

1. Ensure Java and Maven are installed
2. Ensure MySQL is running
3. Run `mvn spring-boot:run`
4. Open http://localhost:8080

## User Registration

Users can register with the following information:
- First Name & Last Name
- Username & Email
- Phone Number
- Address (Street, City, State, ZIP Code)
- Password

All user data is stored in the MySQL database and can be viewed in the `users` table.

## Database Tables

The application creates the following tables:
- `users` - User accounts and profiles
- `watch` - Product catalog
- `cart_item` - Shopping cart items

## Viewing User Data

After users register, you can view their information in the MySQL database:

```bash
mysql -u root -p watchstore
```

Then run the queries in `view-users.sql` to see:
- All registered users with their complete profile information
- User count statistics
- Recent registrations

## Database Schema

The application automatically creates the following tables:
- `users` - User accounts with profile information
- `watch` - Product catalog
- `cart_item` - Shopping cart items

## Default Admin User

- Username: admin
- Password: password
- Email: admin@watchstore.com
- Role: ADMIN

Uses H2 in-memory database.

H2 console at http://localhost:8082/h2-console

## Default User

- Username: admin
- Password: password