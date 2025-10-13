# 📘 Learning Management System (LMS)

A full-stack, production-grade Learning Management System built with **Spring Boot**, **React.js**, and **MySQL**. Supports role-based access for **Admins**, **Instructors**, and **Students**, with features like course enrollment, secure content delivery, billing, and analytics.

![Java](https://img.shields.io/badge/Java-ED8B00?logo=java&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?logo=spring&logoColor=white)
![React](https://img.shields.io/badge/React-61DAFB?logo=react&logoColor=black)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?logo=mysql&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-000000?logo=jsonwebtokens&logoColor=white)
![Swagger](https://img.shields.io/badge/Swagger-85EA2D?logo=swagger&logoColor=black)

## ✨ Features

- 🔐 **JWT-based authentication** with role-based authorization (Admin / Instructor / Student)
- 📚 **Course management**: Create, publish, and manage courses with multi-format content (PDF, MP4, DOCX)
- 🛒 **Enrollment workflow** with coupon-based discounts & subscription billing logic
- 📊 **Instructor dashboard** with real-time analytics (completion rates, active learners, revenue)
- 🔒 **Secure file access**: Students can only view materials from enrolled courses
- 📝 **Progress tracking**: Track course completion per student
- 📄 **Swagger API docs** for all REST endpoints
- 🧪 **Unit & integration tested** core business logic
- 🛡️ **Production-ready security**: CSRF protection, input sanitization, BCrypt password encoding

## 🗃️ Tech Stack

- **Backend**: Java 17, Spring Boot, Spring Security, JWT, Hibernate JPA, MySQL
- **Frontend**: React.js, Axios, React Hooks, CSS Modules
- **Tools**: Maven, Git, Swagger UI, Postman
- **Architecture**: RESTful APIs, MVC, Layered (Controller → Service → Repository)

## 🚀 Getting Started

### Prerequisites
- JDK 17+
- Node.js (v16+)
- MySQL 8.0+
- Maven

### Backend Setup
1. Clone the repo:
   ```bash
   git clone https://github.com/shivrami/learning-management-system.git
