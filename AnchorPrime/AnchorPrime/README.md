# Portal Demo - Relationship Portal for Corporate Gift Orders

A full-stack web application for managing corporate gift orders between a client company and a supplier company. The project simulates a real B2B workflow where one side creates requests and the other side manages production, delivery, payment status, alerts, user access, and yearly history.

This repository is a sanitized portfolio version. Company names, credentials, IPs, logos, and operational data were replaced with fictional demo information.

## Overview

Portal Demo was designed for a small business scenario where a supplier hosts the system on its own machine and gives client users a simple browser-based access link. The interface follows a spreadsheet-like workflow, but adds authentication, role-based permissions, automatic calculations, alerts, status control, and historical archiving.

The application can be used from desktop browsers and mobile browsers. It also includes PWA-related behavior for creating a home-screen icon and showing a badge/alert indicator when supported by the browser.

## Key Features

- Email-based authentication
- Open client registration flow
- Supplier administrator profile for managing supplier-side users
- Role-based access control
- Spreadsheet-style order table
- Manual and automatic fields for order control
- Automatic request timestamp and requested month
- Automatic total value calculation
- Order status workflow
- Payment status restricted to supplier-side users
- Update tracking with user and timestamp
- Persistent alerts for new or changed orders
- Mobile-friendly PWA setup
- App badge support when available in the browser
- Desktop shortcut generation scripts
- Yearly history for completed and paid orders
- Local hosting with PostgreSQL and RabbitMQ via Docker Compose

## Business Rules

### Client profile

Client users can:

- Create orders
- Edit order details
- View order status
- Mark orders as pending or delivered, according to business rules
- Use autocomplete suggestions for repeated brands and items

### Supplier profile

Supplier users can:

- View all orders
- Update production status
- Mark orders as paid
- Inform status dates for traceability
- Receive in-app alerts for new or changed orders

### Supplier administrator profile

Supplier administrators can:

- Create supplier-side accesses
- Delete user profiles
- Manage all supplier workflow actions

## Order Fields

The order form follows a spreadsheet-inspired structure:

| Field | Behavior |
| --- | --- |
| Purpose | Manual input by client |
| Requester | Filled automatically from logged user |
| Requested month | Filled automatically |
| Brand | Manual input with autocomplete |
| Item | Manual input with autocomplete |
| Color | Manual input |
| Quantity | Manual input |
| Unit value | Manual input |
| Total value | Automatically calculated |
| Delivery date | Manual input |
| Order status | Controlled by role |
| Payment status | Supplier-only update |
| Updated by / updated at | Filled automatically after changes |

## Tech Stack

### Backend

- Java 17
- Spring Boot
- Spring Security
- JWT authentication
- Spring Data JPA
- Flyway migrations
- PostgreSQL
- RabbitMQ reserved for future notification flows

### Frontend

- HTML
- CSS
- Vanilla JavaScript
- PWA manifest
- Service Worker
- Browser Notification API
- App Badge API when supported

### Infrastructure

- Docker Compose for PostgreSQL and RabbitMQ
- Windows helper scripts for local startup and shortcut generation

## Project Structure

```text
src/main/java/com/portaldemo
  config/          Security, initial demo data, shared config
  controller/      REST endpoints
  dto/             Request/response DTOs
  model/           JPA entities and enums
  repository/      Spring Data repositories
  security/        JWT filter and token service
  service/         Business logic

src/main/resources
  db/migration/    Flyway migrations
  static/          Frontend files, PWA assets, icons and styles
```

## Demo Credentials

```text
Supplier administrator
Email: admin@fornecedor.demo
Password: Demo@12345

Client demo user
Email: cliente@demo.local
Password: Demo@12345
```

These are demo credentials only. In a real deployment, they should be replaced immediately.

## Running Locally

### Requirements

- Java 17 or newer
- Maven
- Docker Desktop

### Start dependencies

```bash
docker compose up -d
```

### Run the application

```bash
mvn spring-boot:run
```

The application will be available at:

```text
http://localhost:8080
```

## Build

```bash
mvn clean package
```

Generated artifacts are ignored by Git and should not be committed.

## Local Network Access

The original business scenario uses a local-network deployment. The supplier machine hosts the system, and client machines access it through the supplier machine IP:

```text
http://SEU-IP-LOCAL:8080/
```

The repository includes helper scripts to create desktop shortcuts for this workflow. For public portfolio usage, review and adapt those scripts to your environment before running them.

## Mobile/PWA Notes

The app can be added to a phone home screen through the browser. It includes support for:

- PWA manifest
- Service worker caching
- Browser notifications when permission is granted
- App badge indicator when supported by the browser

Browser support varies, especially on iOS. Push notifications that work reliably with the app fully closed require HTTPS and a production Web Push setup.

## Security Notes

This is a portfolio/demo version. Before using in production, consider:

- Moving secrets to environment variables
- Replacing demo credentials
- Enforcing HTTPS
- Reviewing CORS and network exposure
- Adding password reset flow
- Adding audit logs for critical operations
- Improving mobile push notification infrastructure
- Adding automated tests

## Portfolio Highlights

This project demonstrates:

- Translating a spreadsheet-based business process into a web application
- Role-based permissions in a B2B workflow
- Practical local deployment concerns
- Frontend UX built for operational daily use
- Data lifecycle management with active orders and historical archive
- Progressive enhancement for mobile alerts and app-like access

## License

This project is published as a portfolio/demo sample. Add a license file before distributing or allowing reuse.
