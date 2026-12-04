# CareSlot - Appointment Booking

A clinic appointment booking app. Patients register, pick a doctor, a day and a free time slot, and book. Two people can never book the same slot.

## Tech
- Backend: Java 21, Spring Boot 3, Spring Data JPA, Spring Security + JWT, MySQL, JUnit
- Front end: React (Vite)
- Deployment: Docker + Render (API), Vercel (React), TiDB Cloud (MySQL)

## How double booking is prevented
Each booked appointment stores a `slotKey` like `3|2026-12-01|10:30`. The database has a UNIQUE rule on this column, so if two people press Book at the same moment, only one save succeeds. Cancelling sets the key to null, which frees the slot.

## Roles
- **Patient:** registers, books and cancels appointments.
- **Doctor:** has a login created by the admin, sees their own schedule, marks visits Completed or No-show.
- **Admin:** manages doctors and working hours, creates doctor logins, sees all bookings and statistics.

## Folders
- `backend/` Spring Boot API
- `frontend/` React site (set `VITE_API_URL` to the API address)
