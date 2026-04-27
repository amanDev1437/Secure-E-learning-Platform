# Secure E-Learning Course and Assessment Platform

Full-stack academic project scaffold for a secure e-learning portal with JWT authentication, role-based dashboards, course and material management, timed exams, automated evaluation, analytics, activity logging, MySQL persistence, and Docker deployment.

## Stack

- Frontend: React, Bootstrap, Vite
- Backend: Spring Boot 3, Spring Security, JWT, Hibernate/JPA
- Database: MySQL 8
- Deployment: Docker, Docker Compose

## Modules

- Authentication and authorization with JWT
- Admin, Instructor, and Student dashboard flows
- Course creation, study material uploads, and course browsing
- Timed MCQ exams with randomized questions and auto-evaluation
- Student report analytics
- Activity logging and file serving
- AES-based encryption for selected stored user fields

## Local run with Docker

```bash
docker-compose up --build
```

Services:

- Frontend: [http://localhost:5173](http://localhost:5173)
- Backend API: [http://localhost:8080/api](http://localhost:8080/api)
- MySQL: `localhost:3306`

Default seeded admin:

- Username: `admin`
- Password: `Admin@123`

## Notes

- For production HTTPS, mount a PKCS12 keystore and set `SSL_ENABLED=true`, `SSL_KEYSTORE`, and `SSL_KEYSTORE_PASSWORD`.
- The backend uses parameterized JPA queries through repositories, BCrypt password hashing, JWT-based auth, CSP headers, and stateless security.
- The frontend stores the JWT in local storage for simplicity in this scaffold; a production deployment should move to an HTTP-only cookie strategy if required by policy.
