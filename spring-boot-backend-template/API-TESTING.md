# Test EduNest in Swagger or Postman

Start MySQL. Set the database credentials and the first admin's credentials in the root `.env` file.

```dotenv
EDUNEST_DB_USER=root
EDUNEST_DB_PASSWORD=
EDUNEST_ADMIN_EMAIL=admin@example.test
EDUNEST_ADMIN_PASSWORD=
```

Fill in your database password and choose an admin password of at least eight characters. Spring Boot creates the first admin on startup when a password is configured. An existing admin retains its password. Run `SpringBootBackendTemplateApplication` from IntelliJ with the project root as the working directory.

## Send the CSRF token

- **Swagger**. Open <http://localhost:8080/swagger-ui.html>. Run `GET /api/auth/csrf` through **Try it out → Execute**. Copy the returned `token`, click **Authorize**, and paste it into the `csrf` field. The browser handles the session cookie.
- **Postman**. Send `GET http://localhost:8080/api/auth/csrf`. Keep Postman's cookie jar enabled and use the same host and port for every request. On POST, PUT, and DELETE requests, send the returned `token` as an `X-CSRF-TOKEN` header. For requests with JSON, select **Body → raw → JSON**.
- Sign-in and sign-out change the session. Run `GET /api/auth/csrf` again afterward and replace the saved token before sending another POST, PUT, or DELETE. In Swagger, clear the old value in **Authorize** before setting the new one.

## Walk through signup and approval

| Step | Request | Expected result |
|---|---|---|
| 1 | `POST /api/students/signup` with the student JSON below | `201`. Creates the account and student profile. |
| 2 | `POST /api/auth/login` with the student's email and password | `200`. The student can also call `GET /api/auth/me`. |
| 3 | `GET /api/admin/teachers/pending` while signed in as the student | `403`. |
| 4 | Refresh the CSRF token, call `POST /api/auth/logout`, and fetch a fresh token | `204` on logout. |
| 5 | `POST /api/teachers/signup` with the teacher JSON below | `201` with `approvalStatus: PENDING`. |
| 6 | `POST /api/auth/login` with the teacher's email and password | `403` with the approval message. |
| 7 | `POST /api/auth/login` with your configured admin credentials | `200`. |
| 8 | `GET /api/admin/teachers/pending` | `200`. Copy the teacher's `profileId`. |
| 9 | Refresh the CSRF token, then call `POST /api/admin/teachers/{profileId}/approve` with an empty body | `200` with `approvalStatus: APPROVED`. |
| 10 | Call `POST /api/auth/logout`, fetch a fresh token, and log in with the same teacher credentials | `200` on teacher login. |

When repeating the test, use new email addresses. A duplicate email returns `409`.

**Student signup**

```json
{
  "name": "Demo Student",
  "email": "student@example.test",
  "password": "StudentDemo123!",
  "phone": "9000000000",
  "education": "Computer Science",
  "address": "Pune"
}
```

**Teacher signup**

```json
{
  "name": "Demo Teacher",
  "email": "teacher@example.test",
  "password": "TeacherDemo123!",
  "qualification": "MSc",
  "expertise": "Databases",
  "experience": 3,
  "bio": "I teach introductory SQL."
}
```

**Login**

```json
{
  "email": "teacher@example.test",
  "password": "TeacherDemo123!"
}
```

The source follows the `controller → service → serviceimpl → repository` structure. DTOs define the request and response fields. The approval endpoint uses the teacher profile ID, and approval is stored in `teacher_profiles.approval_status`.


## Test course CRUD as an approved teacher

1. Sign in as an approved teacher. Fetch a new token from `GET /api/auth/csrf` and set it in **Authorize → csrf**.
2. In Swagger, expand **Teacher Courses**, then **POST /api/courses → Try it out**. Send the JSON below and copy the `id` from the `201 Created` response.
3. Repeat with a different title and a price of `499.00` to create a paid course. The response includes `free: false`.
4. Run **GET /api/courses** to list your courses or **GET /api/courses/{id}** to fetch one by ID.
5. Use **PUT /api/courses/{id}** with the full course body and a changed title or price. Include `"status": "PUBLISHED"` to publish. An omitted status keeps its current value on update and defaults to `DRAFT` on creation.
6. Use **DELETE /api/courses/{id}**. Expect `204 No Content`. A subsequent GET for that ID returns `404`.

```json
{
  "title": "Intro to SQL",
  "description": "Learn queries and joins.",
  "price": 0.00,
  "duration": "3 hours"
}
```

Use your current CSRF token for POST, PUT, and DELETE while your session stays active. A student receives `403` on the course management endpoints. A different approved teacher receives `404` for someone else's course ID.
