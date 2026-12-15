-- Reference data every environment needs: the school, Class 8 subjects and a starter topic list.
-- Teachers can add, rename or archive topics later from the app.
-- The school id is fixed so code and config can refer to it.

INSERT INTO schools (id, name, timezone)
VALUES ('00000000-0000-0000-0000-000000000001', 'Advaith International Academy', 'Asia/Kolkata');

INSERT INTO subjects (school_id, name, grade, sort_order) VALUES
  ('00000000-0000-0000-0000-000000000001', 'Mathematics',    8, 1),
  ('00000000-0000-0000-0000-000000000001', 'Science',        8, 2),
  ('00000000-0000-0000-0000-000000000001', 'English',        8, 3),
  ('00000000-0000-0000-0000-000000000001', 'Social Science', 8, 4);

-- Helper: insert topics for a subject by name, keeping the listed order.
INSERT INTO topics (subject_id, name, sort_order)
SELECT s.id, t.name, t.ord
FROM subjects s
JOIN (VALUES
  ('Mathematics', 'Rational Numbers', 1),
  ('Mathematics', 'Linear Equations', 2),
  ('Mathematics', 'Squares and Square Roots', 3),
  ('Mathematics', 'Cubes and Cube Roots', 4),
  ('Mathematics', 'Exponents and Powers', 5),
  ('Mathematics', 'Algebraic Expressions and Identities', 6),
  ('Mathematics', 'Factorisation', 7),
  ('Mathematics', 'Comparing Quantities', 8),
  ('Mathematics', 'Direct and Inverse Proportions', 9),
  ('Mathematics', 'Quadrilaterals', 10),
  ('Mathematics', 'Mensuration', 11),
  ('Mathematics', 'Data Handling', 12),
  ('Science', 'Crop Production and Management', 1),
  ('Science', 'Microorganisms', 2),
  ('Science', 'Cell Structure and Functions', 3),
  ('Science', 'Reproduction in Animals', 4),
  ('Science', 'Force and Pressure', 5),
  ('Science', 'Friction', 6),
  ('Science', 'Sound', 7),
  ('Science', 'Light', 8),
  ('Science', 'Combustion and Flame', 9),
  ('Science', 'Chemical Effects of Electric Current', 10),
  ('Science', 'Photosynthesis and Plant Nutrition', 11),
  ('English', 'Reading Comprehension', 1),
  ('English', 'Grammar: Tenses', 2),
  ('English', 'Grammar: Active and Passive Voice', 3),
  ('English', 'Grammar: Reported Speech', 4),
  ('English', 'Vocabulary', 5),
  ('English', 'Writing: Letters and Essays', 6),
  ('Social Science', 'History: Colonialism and the Freedom Struggle', 1),
  ('Social Science', 'Geography: Resources', 2),
  ('Social Science', 'Geography: Agriculture and Industries', 3),
  ('Social Science', 'Civics: The Constitution', 4),
  ('Social Science', 'Civics: Parliament and the Judiciary', 5),
  ('Social Science', 'Map Skills', 6)
) AS t(subject, name, ord) ON t.subject = s.name AND s.grade = 8
WHERE s.school_id = '00000000-0000-0000-0000-000000000001';
