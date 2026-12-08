-- Academic ERP 2.1 sample specialisations and courses (MySQL 8.0+).
-- Run after create_database.sql. This script is safe to rerun.
USE academic_erp_21;

INSERT INTO specialisations(code, name, description, program_year, credits_required) VALUES
  ('TS', 'Theory & Systems', 'Theory, algorithms, and systems research areas.', 1, 20),
  ('DS', 'Data Science', 'Data analytics, machine learning, and statistical methods.', 1, 20),
  ('AI', 'Artificial Intelligence', 'Intelligent systems and applied AI.', 2, 18)
ON DUPLICATE KEY UPDATE description = VALUES(description);

INSERT INTO courses(course_code, name, description, academic_year, term, faculty, credits, capacity)
VALUES
  ('CSE510', 'Advanced Algorithms', 'Design and analysis of advanced algorithms', '2026', 'Fall 2026', 'Dr. Meera Nair', 4, 60),
  ('CSE534', 'Distributed Systems', 'Architectures for distributed applications', '2026', 'Fall 2026', 'Dr. Meera Nair', 4, 50),
  ('CSE522', 'Machine Learning', 'Foundations of statistical learning', '2026', 'Fall 2026', 'Prof. Rahul Menon', 4, 55),
  ('CSE545', 'Data Mining', 'Methods for discovering patterns in data', '2026', 'Spring 2027', 'Prof. Rahul Menon', 3, 45),
  ('CSE560', 'Intelligent Agents', 'Reasoning and planning for intelligent agents', '2027', 'Spring 2027', 'Dr. Asha Rao', 3, 40)
ON DUPLICATE KEY UPDATE name = VALUES(name), description = VALUES(description),
  faculty = VALUES(faculty), academic_year = VALUES(academic_year), term = VALUES(term),
  credits = VALUES(credits), capacity = VALUES(capacity);

INSERT IGNORE INTO specialisation_courses(specialisation_id, course_id)
SELECT specialisations.id, courses.id
FROM specialisations
JOIN (
  SELECT 'CSE510' course_code, 'TS' specialisation_code
  UNION ALL SELECT 'CSE534', 'TS'
  UNION ALL SELECT 'CSE522', 'DS'
  UNION ALL SELECT 'CSE545', 'DS'
  UNION ALL SELECT 'CSE560', 'AI'
) seed ON seed.specialisation_code = specialisations.code
JOIN courses ON courses.course_code = seed.course_code;
