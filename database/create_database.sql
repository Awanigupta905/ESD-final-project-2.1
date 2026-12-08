-- Academic ERP 2.1 schema and upgrade script (MySQL 8.0+).
-- Run this single file for a fresh install or an existing 2.1 database.
CREATE DATABASE IF NOT EXISTS academic_erp_21
  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE academic_erp_21;

CREATE TABLE IF NOT EXISTS app_users (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(160) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL,
  email VARCHAR(254) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_app_users_email (email),
  CONSTRAINT ck_app_users_role CHECK (role IN ('ADMIN', 'USER'))
);

CREATE TABLE IF NOT EXISTS specialisations (
  id BIGINT NOT NULL AUTO_INCREMENT,
  code VARCHAR(20) NOT NULL,
  name VARCHAR(120) NOT NULL,
  description VARCHAR(1000),
  program_year TINYINT NOT NULL,
  credits_required SMALLINT NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  CONSTRAINT uq_specialisation_code UNIQUE (code),
  CONSTRAINT ck_specialisation_year CHECK (program_year BETWEEN 1 AND 8),
  CONSTRAINT ck_specialisation_credits CHECK (credits_required BETWEEN 0 AND 200)
);

CREATE TABLE IF NOT EXISTS courses (
  id BIGINT NOT NULL AUTO_INCREMENT,
  course_code VARCHAR(30) NOT NULL,
  name VARCHAR(160) NOT NULL,
  description VARCHAR(1000),
  academic_year VARCHAR(40) NOT NULL,
  term VARCHAR(24) NOT NULL,
  faculty VARCHAR(160) NOT NULL,
  credits SMALLINT NOT NULL,
  capacity SMALLINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uq_course_code_21 UNIQUE (course_code),
  CONSTRAINT ck_course_credits_21 CHECK (credits >= 0),
  CONSTRAINT ck_course_capacity_21 CHECK (capacity >= 0)
);

CREATE TABLE IF NOT EXISTS specialisation_courses (
  specialisation_id BIGINT NOT NULL,
  course_id BIGINT NOT NULL,
  PRIMARY KEY (specialisation_id, course_id),
  CONSTRAINT fk_sc_specialisation_21 FOREIGN KEY (specialisation_id)
    REFERENCES specialisations(id) ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_sc_course_21 FOREIGN KEY (course_id)
    REFERENCES courses(id) ON UPDATE CASCADE ON DELETE CASCADE,
  KEY ix_sc_course_21 (course_id)
);

-- Preserve the optional name lookup index from earlier schema setups.
SET @ddl = IF(
  (SELECT COUNT(*) FROM information_schema.statistics
   WHERE table_schema = DATABASE() AND table_name = 'specialisations'
     AND index_name = 'ix_specialisations_name_21') = 0,
  'CREATE INDEX ix_specialisations_name_21 ON specialisations(name)',
  'SELECT 1'
);
PREPARE schema_stmt FROM @ddl;
EXECUTE schema_stmt;
DEALLOCATE PREPARE schema_stmt;

-- Upgrade the earlier schema that stored one specialisation_id on each course.
-- Copy those associations before dropping the old foreign key and column.
SET @ddl = IF(
  (SELECT COUNT(*) FROM information_schema.columns
   WHERE table_schema = DATABASE() AND table_name = 'courses'
     AND column_name = 'specialisation_id') > 0,
  'INSERT IGNORE INTO specialisation_courses(specialisation_id, course_id)
   SELECT specialisation_id, id FROM courses WHERE specialisation_id IS NOT NULL',
  'SELECT 1'
);
PREPARE schema_stmt FROM @ddl;
EXECUTE schema_stmt;
DEALLOCATE PREPARE schema_stmt;

SET @ddl = IF(
  (SELECT COUNT(*) FROM information_schema.table_constraints
   WHERE constraint_schema = DATABASE() AND table_name = 'courses'
     AND constraint_name = 'fk_course_specialisation_21') > 0,
  'ALTER TABLE courses DROP FOREIGN KEY fk_course_specialisation_21',
  'SELECT 1'
);
PREPARE schema_stmt FROM @ddl;
EXECUTE schema_stmt;
DEALLOCATE PREPARE schema_stmt;

SET @ddl = IF(
  (SELECT COUNT(*) FROM information_schema.statistics
   WHERE table_schema = DATABASE() AND table_name = 'courses'
     AND index_name = 'ix_courses_specialisation_21') > 0,
  'ALTER TABLE courses DROP INDEX ix_courses_specialisation_21',
  'SELECT 1'
);
PREPARE schema_stmt FROM @ddl;
EXECUTE schema_stmt;
DEALLOCATE PREPARE schema_stmt;

SET @ddl = IF(
  (SELECT COUNT(*) FROM information_schema.columns
   WHERE table_schema = DATABASE() AND table_name = 'courses'
     AND column_name = 'specialisation_id') > 0,
  'ALTER TABLE courses DROP COLUMN specialisation_id',
  'SELECT 1'
);
PREPARE schema_stmt FROM @ddl;
EXECUTE schema_stmt;
DEALLOCATE PREPARE schema_stmt;
