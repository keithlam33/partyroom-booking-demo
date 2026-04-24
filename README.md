# Wooden Studio Booking Platform

Full-stack booking platform for a party room business, built with Spring Boot, Vue 3, PostgreSQL, and Docker.

This repository is prepared as a portfolio version for GitHub and CV use. The current content, credentials, and business data are demo-only.

## Demo

- Demo video: add your video link here
- Screenshots: add `docs/screenshots/` images here later

Suggested screenshots:

- booking page
- guest booking lookup page
- member center
- admin pending booking review
- admin calendar dashboard

## Project Summary

This project simulates a real booking workflow from both customer and admin perspectives.

### Customer / Guest Flow

- check room availability by date
- select guest count, start time, and duration
- receive live pricing quotation
- create a booking without account registration
- upload payment proof
- look up booking details by booking reference
- cancel pending booking directly

### Member Flow

- register and log in with email and password
- update profile data
- view bookings linked to the same email
- cancel pending bookings from member center

### Admin Flow

- log in as admin
- create manual bookings
- review pending payment submissions
- preview uploaded payment proof files
- confirm bookings
- cancel pending or confirmed bookings
- view confirmed bookings in a calendar-style management page

## Key Highlights

- Built a complete full-stack booking workflow using Spring Boot and Vue 3
- Implemented role-based access control with Spring Security and JWT
- Designed booking conflict prevention using 30-minute booking block records
- Supported overnight sessions and 24/7 room operation
- Added guest booking, member account flow, and admin approval flow in one platform
- Implemented payment proof upload and admin preview workflow
- Dockerized the full local environment with PostgreSQL, backend, and frontend services

## Tech Stack

### Backend

- Java 17
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- PostgreSQL
- JWT
- Lombok

### Frontend

- Vue 3
- Vite
- JavaScript
- CSS

### DevOps / Tooling

- Docker
- Docker Compose
- Maven
- Git
- GitHub

## Architecture

### Frontend

- Vue SPA for customer booking flow, member center, and admin dashboard
- integrates with backend REST APIs
- serves demo room photos and pricing images through frontend static assets

### Backend

- Spring Boot REST API for authentication, booking, pricing, room info, reviews, and admin actions
- layered architecture with controller, service, repository, DTO, and entity separation
- Spring Security + JWT for authentication and role-based authorization

### Database

- PostgreSQL stores users, member profiles, bookings, booking blocks, pricing rules, holidays, promotions, reviews, room settings, and payment proofs
- booking conflicts are handled through booking block records instead of a single simple time slot field

## Main Features

- guest booking flow without account registration
- member registration and login
- JWT-based authentication
- live booking quotation
- booking availability checking
- booking conflict prevention
- payment proof upload
- booking lookup by public reference
- customer cancellation for pending bookings
- admin confirmation and cancellation workflow
- manual admin booking
- email-linked booking visibility after later registration
- calendar-based admin booking management

## Folder Structure

```text
PartyRoom-project/
|- backend/                # Spring Boot REST API
|- frontend/               # Vue 3 + Vite SPA
|- docs/                   # schema draft / screenshots / project notes
|- docker-compose.yml      # local multi-container setup
|- docker_env_setup.sh     # Git Bash rebuild helper
|- setup.ps1               # PowerShell rebuild helper
|- .env.example            # backend / docker sample environment variables
`- README.md
```

## Getting Started

### Option 1: Docker Compose

1. Copy `.env.example` to `.env`
2. Run:

```powershell
docker compose up -d --build
```

3. Open:

- Frontend: `http://localhost:4173`
- Backend: `http://localhost:8080`
- PostgreSQL host port: `5540`

### Option 2: Helper Scripts

PowerShell:

```powershell
.\setup.ps1
```

Git Bash:

```bash
bash docker_env_setup.sh
```

## Environment Variables

Copy `.env.example` to `.env` before running the project locally.

```powershell
Copy-Item .env.example .env

Important variables:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`
- `JWT_EXPIRATION_MINUTES`
- `PAYMENT_PROOF_DIR`
- `PAYMENT_HOLD_MINUTES`
- `APP_CORS_ALLOWED_ORIGINS`
- `SERVER_PORT`
- `FRONTEND_PORT`
- `BOOTSTRAP_ADMIN_EMAIL`
- `BOOTSTRAP_ADMIN_PASSWORD`

Frontend local override:

- create `frontend/.env.local`
- set `VITE_API_BASE_URL=http://localhost:8080`

## Admin Bootstrap

The backend can automatically create an admin account at startup if:

- `BOOTSTRAP_ADMIN_EMAIL` is provided
- `BOOTSTRAP_ADMIN_PASSWORD` is provided
- the email does not already exist in the database

This makes local demo setup easier.

## Skills Demonstrated

### Backend Skills

- REST API design
- layered architecture
- DTO design and mapping
- authentication and authorization
- entity relationship design
- booking conflict handling
- file upload handling
- environment-based configuration
- Dockerized backend deployment setup

### Frontend Skills

- Vue component-based UI development
- SPA workflow design
- state handling for booking flow
- form handling and validation
- API integration
- role-based UI rendering
- responsive layout design

## Portfolio Presentation Tips

Recommended demo video structure:

1. customer selects date, guest count, time, and duration
2. customer receives live quotation
3. customer creates booking and uploads payment proof
4. customer looks up booking by reference
5. member registers with the same email and sees booking history
6. admin logs in, reviews proof, confirms booking, and checks calendar

## CV Positioning

Suggested one-line CV description:

`Built a full-stack booking platform for a party room business using Spring Boot, Vue 3, PostgreSQL, JWT authentication, and Docker, including customer booking flow, admin approval workflow, pricing logic, payment proof upload, and calendar-based booking management.`

Suggested skills to list from this project:

- Java
- Spring Boot
- Spring Security
- RESTful API
- PostgreSQL
- JPA / Hibernate
- Vue.js
- Docker
- JWT
- Full-stack development
- role-based access control
- booking / scheduling system design

## Future Improvements

- add automated tests for booking and pricing services
- add production deployment config
- add real payment gateway integration
- add email or admin notification flow
- clean up remaining text encoding issues in some Vue files
- refactor pricing management into a cleaner admin-editable module

## Public GitHub Notes

Before making the repository public:

- do not commit real `.env`
- do not commit uploaded payment proof files
- do not commit real customer data
- do not commit production credentials
- keep this repository as a demo / portfolio version

