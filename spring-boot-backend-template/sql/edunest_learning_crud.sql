-- Run all statements in the same SQL console. ROLLBACK discards the practice data.
USE `edunest_Learning`;
START TRANSACTION;

-- CREATE a student account and profile. These accounts are SQL-only practice records.
-- Application signup should store a password hash from the backend's password encoder.
INSERT INTO login_details (name, email, password, role)
VALUES ('Demo Student', CONCAT('student-', UUID(), '@example.test'), 'sql-demo-disabled', 'STUDENT');
SET @student_id = LAST_INSERT_ID();

INSERT INTO student_profiles (user_id, phone, education)
VALUES (@student_id, '9000000000', 'Computer Science');

-- CREATE a teacher account and profile. Approval defaults to PENDING.
INSERT INTO login_details (name, email, password, role)
VALUES ('Demo Teacher', CONCAT('teacher-', UUID(), '@example.test'), 'sql-demo-disabled', 'TEACHER');
SET @teacher_id = LAST_INSERT_ID();

INSERT INTO teacher_profiles (user_id, qualification, expertise)
VALUES (@teacher_id, 'MSc', 'Databases');
SET @teacher_profile_id = LAST_INSERT_ID();

-- READ the student account and profile together.
SELECT a.id, a.name, a.email, s.phone, s.education
FROM login_details AS a
JOIN student_profiles AS s ON s.user_id = a.id
WHERE a.id = @student_id;

-- READ the pending teacher profile.
SELECT t.id AS profile_id, a.name, t.approval_status
FROM teacher_profiles AS t
JOIN login_details AS a ON a.id = t.user_id
WHERE t.id = @teacher_profile_id;

-- UPDATE student details and approve the example teacher.
UPDATE student_profiles SET education = 'Software Engineering' WHERE user_id = @student_id;
UPDATE teacher_profiles SET approval_status = 'APPROVED' WHERE id = @teacher_profile_id;

INSERT INTO courses (teacher_id, title, price)
VALUES (@teacher_id, 'Intro to SQL', 0.00);
SET @course_id = LAST_INSERT_ID();

-- READ the updated data.
SELECT user_id, education FROM student_profiles WHERE user_id = @student_id;
SELECT id, approval_status FROM teacher_profiles WHERE id = @teacher_profile_id;
SELECT c.id, c.title, c.price, a.name AS teacher
FROM courses AS c
JOIN login_details AS a ON a.id = c.teacher_id
WHERE c.id = @course_id;

-- DELETE dependent rows before deleting the parent accounts.
DELETE FROM courses WHERE id = @course_id;
DELETE FROM teacher_profiles WHERE id = @teacher_profile_id;
DELETE FROM student_profiles WHERE user_id = @student_id;
DELETE FROM login_details WHERE id IN (@student_id, @teacher_id);

ROLLBACK;
