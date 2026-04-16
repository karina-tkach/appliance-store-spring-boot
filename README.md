# Appliance Shop Project

A full-stack appliance store application built with **Java Spring Boot** (backend) and **React** (frontend), supporting **three user roles**: `admin`, `employee`, and `client`.

The project supports multiple profiles, payment via **Stripe**, email notifications, and internationalization.

---

## Features

### Roles & Permissions

**Client**
- Browse appliances and manufacturers
- Search, filter, and paginate appliance listings
- View appliance details
- Add appliances to cart, change quantity, remove items
- Place orders with shipment details
- Pay **cash on delivery** (requires employee confirmation) or **online via Stripe**
- Receive order ticket via email
- View and delete orders with pending status

**Employee**
- CRUD operations on appliances and manufacturers
- View and update order statuses

**Admin**
- Full access to employee features
- Manage users: create, update, delete employees or clients

---

### Backend
- **Java Spring Boot**
- **Spring Security**: stateless JWT authentication with refresh tokens
- Role-based access control
- Password hashing
- AOP for logging
- **JPA** with Flyway for migrations (dev profile)
- SQL scripts for initial data

### Frontend
- **React** with **Tailwind CSS**
- Axios for API requests
- **i18n** for internationalization
- Cart and order management interface

### Profiles
- **dev** → PostgreSQL + Flyway
- **test** → H2 in-memory database

### Payment & Email
- Stripe API integration with webhooks
- Email notifications for orders

---

## Technologies
- **Backend**: Java, Spring Boot, Spring Security, JPA, Flyway, H2/PostgreSQL
- **Frontend**: React, Tailwind CSS, Axios, i18next
- **Other**: Stripe API, Mail Sender, JWT, AOP, Amazon S3

---

## Getting Started

### Prerequisites
- Java 17+
- Maven
- Node.js & npm
- PostgreSQL (for dev profile)
- Stripe CLI (for testing payments)

---

## Project Setup

### 1. Clone the repository:

```bash
git clone <repository-url>
cd appliance-store-test-spring-boot
```

### 2.Configure backend profiles in application.properties:

- dev → PostgreSQL
- test → H2 database

### 3.Environment Configuration

Create a file named env.properties in the backend root directory and add the following configuration values:
````
JWT_SECRET_KEY=

DB_HOST=
DB_PORT=
DB_NAME=
DB_USER=
DB_PASSWORD=

AWS_ACCESS_KEY_ID=
AWS_SECRET_ACCESS_KEY=
AWS_BUCKET_NAME=


MAIL_HOST=
MAIL_PORT=
MAIL_USERNAME=
MAIL_PASSWORD=

STRIPE_PK=
STRIPE_SK=
STRIPE_WEBHOOK_SECRET_KEY=
````
Fill in the values with your PostgreSQL credentials, mail server details, Stripe API keys, and S3 keys and bucket.

### 4.Update database credentials and paths in **start-all.ps1**.

### 5.Install and login to Stripe CLI, get webhook secret and set it in env.properties:
```bash
cd "C:\Users\Admin\Downloads"
stripe.exe login
stripe.exe listen --print-secret
```
### 6.Running the Project.

Run the start-all.ps1 script to launch backend, frontend, PostgreSQL, and Stripe CLI:
```bash
# In PowerShell
C:\Users\Admin\IdeaProjects\appliance-store-test-spring-boot\start-all.ps1
```
This script will:

1. Start PostgreSQL (create DB if it doesn't exist)
2. Launch Stripe CLI and forward webhooks to backend
3. Start React frontend (npm run dev)
4. Launch Spring Boot backend

⚠️ Make sure to edit paths and credentials in the script before running.
