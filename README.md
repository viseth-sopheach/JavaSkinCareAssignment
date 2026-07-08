# JavaSkinCare

A desktop management system for a skincare shop, built with **Java Swing** and **MySQL**. It provides login/registration, product inventory management (CRUD), and an admin panel for managing user accounts.

## Features

- **Authentication** — user registration and login with email/password, including uniqueness and format validation
- **Product management** — add, update, delete, and search skincare products (name, brand, price, quantity)
- **Live search** — filter the product table as you type
- **Admin dashboard** — view all users, change roles (`admin` / `user`), and delete accounts (admin-only, shown conditionally in the sidebar)
- **Role-based UI** — the "Manage Users" view is only available to admin accounts
- **Auto-seeded admin** — a default admin account is created automatically if the `users` table is empty

## Tech Stack

- Java (Swing for UI)
- MySQL (via `mysql-connector-j`)
- JDBC for database access

## Project Structure

```
src/
├── Main.java              # Entry point — launches the Login window
├── Config/
│   └── DBConnection.java  # Manages the MySQL JDBC connection
└── UI/
    ├── Login.java         # Login screen
    ├── Register.java      # Registration screen
    ├── Auth.java          # Authentication & user-management logic
    ├── ProductFrame.java  # Main dashboard: products CRUD + user admin panel
    ├── Sidebar.java       # Left navigation panel
    ├── Navbarr.java       # Top navigation bar
    └── Navbar.java        # Thin wrapper subclass of Navbarr
```

## Getting Started

### Prerequisites

- JDK 17+ (project is configured for JDK 25 in IntelliJ, but should compile on modern JDKs)
- MySQL Server running locally
- [`mysql-connector-j`](https://dev.mysql.com/downloads/connector/j/) on the classpath

### Database Setup

Create a database named `skincare` and the required tables:

```sql
CREATE DATABASE skincare;
USE skincare;

CREATE TABLE users (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    fullname VARCHAR(100) NOT NULL,
    email    VARCHAR(150) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role     VARCHAR(20) NOT NULL DEFAULT 'user'
);

CREATE TABLE products (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(150) NOT NULL,
    brand        VARCHAR(100) NOT NULL,
    price        DOUBLE NOT NULL,
    quantity     INT NOT NULL
);
```

By default, `DBConnection` connects to:

```
jdbc:mysql://localhost:3306/skincare
```

Update `src/Config/DBConnection.java` if your MySQL username, password, or port differ.

### Running the App

1. Clone the repository:
   ```
   git clone https://github.com/viseth-sopheach/JavaSkinCareAssignment.git
   ```
2. Open the project in IntelliJ IDEA (a `SkinCare.iml` and `.idea` config are already included).
3. Add `mysql-connector-j` as a project library if it isn't resolved automatically.
4. Run `Main.java`.

On first launch with an empty `users` table, a default admin account is seeded:

- **Email:** `viseth@gmail.com`
- **Password:** `1234`

## Usage

1. **Register** a new account or **log in** with existing credentials.
2. From the **Products** view, add, update, delete, or search products.
3. Admin users can switch to the **Dashboard/Users** view from the sidebar to manage roles and remove accounts.
4. Use **Logout** (navbar or sidebar) to return to the login screen.

## Notes

- Passwords are currently stored in plain text — this project is intended for learning/assignment purposes, not production use.
- The default MySQL credentials (`root` / empty password) should be updated for any non-local setup.
