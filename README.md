# CareSlot - Appointment Booking

A clinic appointment booking app. Patients register, pick a doctor, a day and a free time slot, and book. Two people can never book the same slot.

## Tech
- Backend: Java 21, Spring Boot 3, Spring Data JPA, Spring Security + JWT, MySQL, Swagger, JUnit
- Front end: React (Vite)
- Deployment: Docker + Render (API), Vercel (React), TiDB Cloud (MySQL)

## How double booking is prevented
Each booked appointment stores a `slotKey` like `3|2026-12-01|10:30`. The database has a UNIQUE rule on this column, so if two people press Book at the same moment, only one save succeeds. Cancelling sets the key to null, which frees the slot.

## Folders
- `backend/` Spring Boot API (API docs at `/swagger-ui/index.html`)
- `frontend/` React site (set `VITE_API_URL` to the API address)
