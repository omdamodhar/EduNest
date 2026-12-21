# EduNest starter

This project contains the Spring Boot and MySQL foundation for EduNest. Build the account APIs first and connect React once you can test the APIs independently.

## 1. Run the starter in IntelliJ

1. Open the folder that contains `pom.xml` and set the Project SDK to Java 21.
2. Make sure your local MySQL server is running. Open `.env` next to `pom.xml` and fill in `EDUNEST_DB_USER` and `EDUNEST_DB_PASSWORD`.
3. Open `src/main/java/com/edunest/SpringBootBackendTemplateApplication.java`. Click the green arrow next to `main`, then click **Run**. Keep the project root as the run configuration's working directory.
4. Look for `Started SpringBootBackendTemplateApplication` in the Run panel.

The default development database is `edunest_learning`. Override it with `EDUNEST_DB_NAME` if needed. Hibernate uses `ddl-auto=update` to create or update the tables in this practice database while you learn. The earlier `EduNest` database can be kept for reference. Use versioned migrations before sharing or deploying the app.

## 2. Create the packages

In IntelliJ's Project panel, expand `src/main/java`. Right-click `com.edunest` and choose **New → Package**. Create these packages under `com.edunest`.

| Package | Files to add | Responsibility |
|---|---|---|
| `controller` | `AccountController.java`, `AdminTeacherController.java` | Receive HTTP requests, validate input, and return responses. |
| `service` | `AccountService.java` | Apply signup, login, and approval rules. |
| `repository` | `AccountRepository.java` | Read and save accounts through Spring Data JPA. |
| `dto` | `SignupRequest.java`, `LoginRequest.java`, `AccountResponse.java` | Define the fields the API accepts and returns. |

The existing `entity` package maps Java objects to database tables. Put Spring Security setup and the admin startup component in the existing `config` package.

## 3. Build student signup

1. In `repository/AccountRepository.java`, extend `JpaRepository<LoginDetails, Long>` and add `Optional<LoginDetails> findByEmail(String email)`. Spring Data generates the email lookup from the method name.
2. In `dto/SignupRequest.java`, create a public record with `name`, `email`, and `password`. Use Jakarta validation for required fields, email format, and length limits. In `dto/AccountResponse.java`, return fields such as `id`, `name`, `email`, and `role`. Keep the password and its hash out of the response.
3. Add a `PasswordEncoder` bean in `config` using Spring Security's BCrypt-based encoder. If you add the Spring Security starter now, define the filter chain as well. Allow the public signup endpoints while keeping other endpoints protected. Keep CSRF enabled for the session-based login you will add later.
4. Implement `registerStudent` in `service/AccountService.java`. Normalize the email, check for duplicates, hash the password, assign `STUDENT`, and attach a `StudentProfile` to the account. Set both sides of the relationship. Use `@Transactional` and save the account and profile together. The unique email constraint in MySQL is the final check for concurrent signups.
5. In `controller/AccountController.java`, add `POST /api/auth/students`. Use `@Valid @RequestBody SignupRequest`, call the service, and return `201 Created` with an `AccountResponse`. Map duplicate email to `409 Conflict`.

**Checkpoint.** Send JSON with `name`, `email`, and `password` from IntelliJ HTTP Client or Postman. Check that you get `201`, that MySQL has both the account and profile, and that a second signup with the same email returns `409`.

## 4. Build teacher signup

1. Add a `teacherApproved` boolean to `LoginDetails.java` and default new teacher accounts to `false`.
2. Reuse the signup DTO and shared registration logic. Expose a separate service method, `registerTeacher`, that assigns `TEACHER` and creates a `TeacherProfile`.
3. Add `POST /api/auth/teachers` to `AccountController.java`. Return `201` and include the approval status in `AccountResponse`. Assign the role in the backend based on the endpoint.

**Checkpoint.** Register a teacher with a different email. Confirm the role is `TEACHER`, the profile is linked, and approval is false.

## 5. Build login and logout

1. Create `dto/LoginRequest.java` with email and password. Add `POST /api/auth/login` to `AccountController.java`.
2. Find the account by normalized email and compare the submitted password with the stored hash using `PasswordEncoder.matches`. Return `401` for bad credentials. After verifying the password, return `403` with an approval message for a pending teacher.
3. Use Spring Security's HTTP session to hold the signed-in identity and role. Establish a fresh session on successful login and let Spring Security handle logout and session invalidation. An authenticated `GET /api/auth/me` can return the current account to React after a refresh.
4. Add a public `GET /api/auth/csrf` endpoint that supplies the current CSRF token. For local API testing, keep the session cookie from this request and send the token in the indicated header on each state-changing request. Fetch a fresh token after login or logout.

**Checkpoint.** The student can log in, the pending teacher gets the approval message, and logging out ends access to `/api/auth/me`.

## 6. Add the admin approval flow

1. In `config`, add an `ApplicationRunner` that reads `EDUNEST_ADMIN_EMAIL` and `EDUNEST_ADMIN_PASSWORD` from local configuration and calls the service to create the first admin. Hash the password, preserve an existing admin account, and reject an email that already belongs to another role. Keep admin creation out of public signup.
2. In `AccountRepository.java`, add a query method that lists teacher accounts whose approval flag is false.
3. In `service/AccountService.java`, add a transactional `approveTeacher(id)` method. Find the account, verify it has the teacher role, set its approval flag to true, and return its updated status.
4. In `controller/AdminTeacherController.java`, add `GET /api/admin/teachers` to list pending teachers and `POST /api/admin/teachers/{id}/approve` to approve one. Require the `ADMIN` role for `/api/admin/**` in Spring Security.

**Checkpoint.** A student gets `403` on the approval endpoint. The admin approves the teacher. The teacher then signs in using the same credentials.

## 7. Connect React

After the API checkpoints pass, start the React frontend and build four screens or views for student signup, teacher signup, login, and the admin approval list. During local development, configure Vite to proxy `/api` to Spring Boot on port 8080. Make the frontend render the API result and keep the authorization rules in Spring Boot.


## Run the account APIs

See [API testing](API-TESTING.md) for the implemented endpoints and the Swagger and Postman walkthrough.
