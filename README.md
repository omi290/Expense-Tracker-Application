# SpendWise – Personal Expense Tracker & Financial Dashboard

SpendWise is a complete, production-quality full-stack personal expense tracker built from scratch using Java 17, Spring Boot 3, and MySQL. It features a modern, responsive UI built with Thymeleaf, Bootstrap 5, and interactive charts via Chart.js.

## 🌟 Features

- **User Authentication:** Secure registration and login using Spring Security and BCrypt password hashing. Each user's financial data is strictly isolated.
- **Transaction Management:** Easily add, edit, delete, and view income and expense transactions.
- **Category Management:** Comes with built-in default categories (Food, Salary, etc.) and allows users to create and manage custom categories.
- **Financial Dashboard:** A beautiful modern dashboard displaying total balances, recent transactions, expense distribution (Doughnut chart), and income vs expense trends (Bar chart).
- **Budget Management:** Set monthly budget limits for expense categories and track spending visually with progress bars that warn you when nearing or exceeding your limits.
- **Responsive UI:** Clean, minimal, and fully responsive layout that works perfectly on both desktop and mobile devices.

## 📸 Screenshots

*(Add screenshots here)*
- Dashboard View
- Transaction List
- Budget Progress

## 🛠 Technology Stack

### Backend
- **Java 17+**
- **Spring Boot 3** (Web, Data JPA, Security, Validation)
- **Spring Security** with BCrypt
- **MySQL Database**
- **Maven** for dependency management

### Frontend
- **Thymeleaf** (Server-side template rendering)
- **Bootstrap 5** (UI Framework)
- **Chart.js** (Data visualization)
- **Vanilla JS & CSS** (Interactivity and Custom Styling)

## 🏗 Architecture Overview

The application follows a clean N-Tier Layered Architecture:
1. **Controllers (Web & REST):** Handle HTTP requests. `WebController` and `AuthController` serve Thymeleaf views, while `*ApiController` classes serve JSON for dynamic frontend interactions (like Chart.js data or AJAX operations).
2. **Services:** Contain core business logic, mapping between Entities and DTOs, and ensuring users only access their own data.
3. **Repositories:** Spring Data JPA interfaces for database access.
4. **Entities:** JPA models (`User`, `Category`, `Transaction`, `Budget`) with defined relationships.

## 🗄 Database Schema

- **Users:** Stores authentication credentials.
- **Categories:** Stores transaction categories. A category can be system-default or custom to a specific user.
- **Transactions:** Records individual income/expense items, linking to a User and a Category.
- **Budgets:** Monthly spending limits for specific expense categories per User.

**Relationships:**
- `User` 1..* `Transactions`
- `User` 1..* `Categories`
- `Category` 1..* `Transactions`
- `User` 1..* `Budgets`

## 🚀 API Documentation

The backend exposes several REST APIs under `/api/**`:

- `GET /api/dashboard/summary` - Fetches aggregated data for charts and overview cards.
- `GET /api/transactions` - Retrieves all transactions for the current user.
- `POST /api/transactions` - Creates a new transaction.
- `PUT /api/transactions/{id}` - Updates an existing transaction.
- `DELETE /api/transactions/{id}` - Deletes a transaction.
- `GET /api/categories` - Retrieves all categories.
- `POST /api/categories` - Creates a custom category.
- `POST /api/budgets` - Sets a new budget limit.

## ⚙️ Installation and Setup

### Prerequisites
- JDK 17 or higher
- Maven 3.6+
- MySQL Server 8.0+

### Database Setup
1. Start your local MySQL server.
2. The application is configured to automatically create the database `spendwise` if it doesn't exist.
3. Verify your MySQL credentials. By default, the application uses:
   - **Username:** `root`
   - **Password:** `root`
   - **Port:** `3306`

*(You can change these in `src/main/resources/application.properties`)*

### Running the Application
1. Clone the repository or navigate to the project directory.
2. Open a terminal and run the following Maven command:
   ```bash
   mvn clean spring-boot:run
   ```
3. Once the application starts, open your browser and navigate to:
   [http://localhost:8080](http://localhost:8080)

4. Create an account and start managing your finances!

## 🔮 Future Improvements

- Add OAuth2 integration (Google/GitHub Login).
- Advanced filtering and PDF export for the Reports module.
- Add recurring transactions.
- Multi-currency support.
- Add unit and integration test coverage.
