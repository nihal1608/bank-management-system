# 🏦 Bank Management System

A full-stack banking web application built with **Java**, **Spring Boot**, **Spring Security**, **Spring Data JPA**, and **MySQL**. The system enforces role-based authentication and authorization while ensuring secure, transactional account management.

## 🚀 Key Features
* **Role-Based Authentication & Authorization:** Secured endpoints and user workflows using **Spring Security**.
* **Account Management:** Create, view, and manage customer bank accounts with persistent storage.
* **Secure Transactions:** Supports deposits, withdrawals, and fund transfers with transactional integrity managed via **Spring Data JPA** and **MySQL**.
* **MVC Architecture:** Clean separation of concerns across Controller, Service, and Repository layers.

## 🛠️ Tech Stack
* **Backend:** Java, Spring Boot, Spring Security, Spring Data JPA
* **Frontend:** Thymeleaf, HTML5, CSS3
* **Database:** MySQL
* **Build & Version Control:** Maven, Git, GitHub

## ⚙️ Getting Started

### Prerequisites
* Java 17 or higher
* Maven
* MySQL Server

### Installation & Setup
1. **Clone the repository:**
   ```bash
   git clone https://github.com/nihal1608/bank-management-system
   cd bank-management-system/bank-web
   ```

2. **Configure the database:**
   Create a MySQL database and update `src/main/resources/application.properties` with your database credentials:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/bank_db
   spring.datasource.username=your_mysql_username
   spring.datasource.password=your_mysql_password
   spring.jpa.hibernate.ddl-auto=update
   ```

3. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

4. **Access the app:**
   Open your browser and navigate to `http://localhost:8080`.

## 👨‍💻 Author
**Nihal SJ**  
* GitHub: [@nihal1608](https://github.com)
* LinkedIn: [Nihal SJ](https://linkedin.com)
