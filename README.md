# 🏡 Real Estate Management System

A web-based Real Estate Management System built using **Java 17, Spring Boot, Thymeleaf, and MySQL**. It provides an admin interface to manage property listings, categories, locations, pricing, and availability.

## ✨ Features

- **Property Management** – Add, view, and manage property listings.
- **Category Management** – Organize properties by category.
- **Location Management** – Manage cities and areas.
- **Property Status Tracking** – Track properties as Available, Sold, or Rented.
- **Property Image Upload** – Upload and manage property images.
- **WhatsApp Integration** – Optional WhatsApp Cloud API notifications for admin updates.

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java 17 | Backend programming |
| Spring Boot | Application framework |
| Spring MVC | Web request handling |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| MySQL | Database |
| Thymeleaf | Server-side templates |
| HTML, CSS, Bootstrap | Frontend |
| Maven | Build and dependency management |

## 📁 Project Structure

```text
RealEstateManagement/
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       └── application.properties
│   └── test/
├── uploads/
├── .mvn/
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## ⚙️ Prerequisites

- Java JDK 17
- MySQL Server
- Git

## 🚀 Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/tanmaymohite/RealEstateManagement.git
```

### 2. Navigate to the project

```bash
cd RealEstateManagement
```

### 3. Create the database

Execute this SQL command in MySQL:

```sql
CREATE DATABASE real_estate_db;
```

### 4. Configure environment variables

Configure the following environment variables before running the application:

| Variable | Description |
|---|---|
| `DB_URL` | MySQL connection URL |
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |
| `WHATSAPP_PHONE_NUMBER_ID` | WhatsApp Cloud API phone number ID |
| `WHATSAPP_ACCESS_TOKEN` | WhatsApp Cloud API access token |
| `WHATSAPP_ADMIN_NUMBER` | Admin WhatsApp number |

Never commit actual credentials or API tokens to the repository.

### 5. Run the application

On Windows:

```bash
mvnw.cmd spring-boot:run
```

### 6. Open in browser

```text
http://localhost:8086
```

## 🔔 WhatsApp Integration

The application includes optional WhatsApp Cloud API integration for admin notifications. Configure the required environment variables before enabling notifications.

## 🔮 Future Enhancements

- User authentication and role-based access control
- Advanced property search and filtering
- Dashboard analytics
- Property inquiry and booking management

## 👨‍💻 Author

**Tanmay Mohite**

- GitHub: [tanmaymohite](https://github.com/tanmaymohite)
- LinkedIn: [Tanmay Mohite](https://www.linkedin.com/in/tanmaymohite/)
- Portfolio: [tanmaymohite.github.io](https://tanmaymohite.github.io/)

---

⭐ If you find this project interesting, consider giving it a star!
