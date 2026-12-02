--liquibase formatted sql

--changeset dev:1
CREATE TABLE teachers (
                          id BIGSERIAL PRIMARY KEY,
                          first_name VARCHAR(100) NOT NULL,
                          last_name VARCHAR(100) NOT NULL
);
--rollback DROP TABLE teachers;

--changeset dev:2
CREATE TABLE courses (
                         id BIGSERIAL PRIMARY KEY,
                         name VARCHAR(255) NOT NULL,
                         description TEXT,
                         teacher_id BIGINT NOT NULL REFERENCES teachers(id)
);
--rollback DROP TABLE courses;

--changeset dev:3
CREATE TABLE groups (
                        id BIGSERIAL PRIMARY KEY,
                        name VARCHAR(100) NOT NULL UNIQUE
);
--rollback DROP TABLE groups;

--changeset dev:4
CREATE TABLE students (
                          id BIGSERIAL PRIMARY KEY,
                          first_name VARCHAR(100) NOT NULL,
                          last_name VARCHAR(100) NOT NULL
);
--rollback DROP TABLE students;

--changeset dev:5
CREATE TABLE student_groups (
                                student_id BIGINT NOT NULL REFERENCES students(id) ON DELETE CASCADE,
                                group_id BIGINT NOT NULL REFERENCES groups(id) ON DELETE CASCADE,
                                PRIMARY KEY (student_id, group_id)
);
--rollback DROP TABLE student_groups;

--changeset dev:6
CREATE TABLE schedules (
                           id BIGSERIAL PRIMARY KEY,
                           group_id BIGINT NOT NULL REFERENCES groups(id),
                           teacher_id BIGINT NOT NULL REFERENCES teachers(id),
                           course_id BIGINT NOT NULL REFERENCES courses(id),
                           start_time TIMESTAMP NOT NULL,
                           end_time TIMESTAMP NOT NULL
);
--rollback DROP TABLE schedules;
