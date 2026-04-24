# Wooden Studio Booking Platform


## Demo

- Demo video: https://youtu.be/nXkQVY1dj-k?si=0Tt2F1Cf8l_eikXP


## Overview

Wooden Studio Booking Platform is a full-stack reservation system for a party room business. The platform is designed to support the complete booking process from the customer side and the operations side, instead of only showing a simple booking form. Users can check availability, receive pricing quotations based on booking conditions, submit bookings, upload payment proof, and follow the booking status through the same platform.

This project simulates a real booking workflow from both customer and admin perspectives.
The system supports three user perspectives. Guests can create bookings without registering an account, which reflects a common real-world small business workflow. Members can register, log in, maintain their profile, and view bookings associated with the same email address. Administrators can manage pending bookings, review uploaded payment proofs, confirm or cancel bookings, create manual bookings, and monitor confirmed reservations through the admin interface.

From a system design perspective, the platform coordinates frontend booking flows, backend business validation, authentication and role-based access control, and database persistence. The backend handles booking rules, pricing logic, schedule validation, file upload processing, and admin actions. The database stores users, member profiles, bookings, booking blocks, pricing rules, promotions, room settings, reviews, and payment proof records. Booking conflicts are controlled through booking block records so overlapping reservations are prevented consistently.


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

## Tech Stack

- Java 17
- Spring Boot
- Spring Data JPA
- Hibernate
- PostgreSQL
- JWT
- Lombok
- Restful API
- Maven
- Vue.js
- Vite
- JavaScript
- CSS
- AJAX with fetch
- Docker
- Docker Compose
- Node.js
- npm
- Git
- GitHub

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

Recommended: run this project with Docker Desktop and Git Bash.

1. Clone the repository:

```bash
git clone https://github.com/keithlam33/partyroom-booking-demo.git
cd partyroom-booking-demo
```

2. Copy the sample environment file:

```bash
cp .env.example .env
```

3. Start the project:

```bash
bash docker_env_setup.sh
```

4. Open:

- Frontend: `http://localhost:4173`
- Backend: `http://localhost:8080`
- PostgreSQL host port: `5540`

If the repository is already on your computer, update it first:

```bash
git pull origin main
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


