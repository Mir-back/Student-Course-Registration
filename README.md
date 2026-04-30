# Student Course Registration

Full-stack student course registration project with a Java Spring Boot backend and a React frontend. The backend and frontend are intentionally stored as separate projects in this folder.

## Project Structure

```text
Student Course Registration/
├── backend/   # Java Spring Boot API
└── frontend/  # React + Vite UI
```

## Features

- Anyone can search, filter, and review course details.
- User role can submit course enrollment requests.
- Manager role can approve or reject pending enrollments.
- Admin role can create courses and open or close registration.
- Database tables: `students`, `courses`, `enrollments`.
- Basic Auth security with role-based API access.
- H2 database for local development and testing.

## Demo Accounts

| Role | Username | Password |
| --- | --- | --- |
| Admin | `admin` | `admin123` |
| Manager | `manager` | `manager123` |
| User | `user` | `user123` |

## Backend

Open `backend/` in IntelliJ IDEA as a Maven project.

Run:

```bash
cd backend
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

API base URL:

```text
http://localhost:8080/api
```

H2 console:

```text
http://localhost:8080/h2-console
```

JDBC URL:

```text
jdbc:h2:mem:registrationdb
```

## Frontend

Open `frontend/` in VS Code.

Install and run:

```bash
cd frontend
npm install
npm run dev
```

Frontend URL:

```text
http://localhost:5173
```

If backend uses another URL, create `frontend/.env`:

```text
VITE_API_BASE_URL=http://localhost:8080/api
```

## API Design

| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `GET` | `/api/courses` | Anyone | Search and filter courses |
| `GET` | `/api/courses/{id}` | Anyone | Get course details |
| `POST` | `/api/courses` | Admin | Create course |
| `PUT` | `/api/courses/{id}` | Admin | Update course |
| `DELETE` | `/api/courses/{id}` | Admin | Delete course if no approved enrollments |
| `POST` | `/api/enrollments` | User | Register for course |
| `GET` | `/api/enrollments` | Manager, Admin | View enrollments |
| `PATCH` | `/api/enrollments/{id}/approve` | Manager | Approve enrollment |
| `PATCH` | `/api/enrollments/{id}/reject` | Manager | Reject enrollment |

## Architecture

Backend layers:

- `controller` handles HTTP requests.
- `service` contains business rules.
- `repository` handles database access through Spring Data JPA.
- `domain` contains JPA entities.
- `dto` separates API contracts from database entities.
- `config` contains security, CORS, and seed data.

Frontend:

- React single-page dashboard.
- Public catalog view.
- Role selector for testing admin, manager, and user flows.
- API integration with Basic Auth headers.
- Local fallback catalog if backend is offline.

## Security

- Spring Security protects mutating endpoints.
- Passwords are encoded with BCrypt in the in-memory demo users.
- Stateless HTTP Basic Auth is used for local and classroom evaluation.
- CORS is limited to `http://localhost:5173`.
- Public access is restricted to course search and course details.

## Database

The application uses H2 in-memory database for development:

- `students`: student profile data.
- `courses`: course catalog, capacity, availability, rating summary.
- `enrollments`: links students to courses and stores approval status.

The schema is generated from JPA entities. Seed data is loaded on startup.

## Testing

Backend tests cover:

- Public course search.
- Admin course creation.
- User access restrictions.
- User enrollment request and manager approval.

Run:

```powershell
cd backend
.\mvnw.cmd test
```

Frontend checks:

```powershell
cd frontend
npm install
npm run build
```

## GitHub Upload

Initialize and push from this folder:

```powershell
git init
git add backend frontend README.md .gitignore
git commit -m "Initial student course registration project"
git branch -M main
git remote add origin https://github.com/<your-username>/student-course-registration.git
git push -u origin main
```

Create the GitHub repository first, then replace `<your-username>` with your account name.
