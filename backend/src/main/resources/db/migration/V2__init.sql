-- StudyBuddy AI: core schema (LLD section 2).
-- Never edit this file after it has been applied; add V3__..., V4__... instead.

-- ========== Identity & organisation ==========
CREATE TABLE schools (
  id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  name        text NOT NULL,
  timezone    text NOT NULL DEFAULT 'Asia/Kolkata',
  created_at  timestamptz NOT NULL DEFAULT now(),
  updated_at  timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE users (
  id                    uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id             uuid NOT NULL REFERENCES schools(id),
  email                 text NOT NULL,
  password_hash         text NOT NULL,
  full_name             text NOT NULL,
  role                  text NOT NULL CHECK (role IN ('ADMIN','TEACHER','STUDENT')),
  status                text NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','DISABLED')),
  must_change_password  boolean NOT NULL DEFAULT false,
  failed_login_count    int NOT NULL DEFAULT 0,
  locked_until          timestamptz,
  last_login_at         timestamptz,
  created_at            timestamptz NOT NULL DEFAULT now(),
  updated_at            timestamptz NOT NULL DEFAULT now(),
  version               bigint NOT NULL DEFAULT 0
);
CREATE UNIQUE INDEX users_email_uq ON users (lower(email));
CREATE INDEX users_school_role_idx ON users (school_id, role);

CREATE TABLE refresh_tokens (
  id           uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id      uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  family_id    uuid NOT NULL,
  token_hash   text NOT NULL UNIQUE,
  expires_at   timestamptz NOT NULL,
  revoked_at   timestamptz,
  replaced_by  uuid REFERENCES refresh_tokens(id),
  user_agent   text,
  ip_address   text,
  created_at   timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX refresh_tokens_user_idx ON refresh_tokens (user_id);
CREATE INDEX refresh_tokens_family_idx ON refresh_tokens (family_id);

CREATE TABLE classrooms (
  id                    uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id             uuid NOT NULL REFERENCES schools(id),
  name                  text NOT NULL,
  grade                 smallint NOT NULL CHECK (grade BETWEEN 1 AND 12),
  academic_year         text NOT NULL,
  join_code             text NOT NULL UNIQUE,
  join_code_expires_at  timestamptz,
  archived_at           timestamptz,
  created_at            timestamptz NOT NULL DEFAULT now(),
  updated_at            timestamptz NOT NULL DEFAULT now(),
  version               bigint NOT NULL DEFAULT 0,
  UNIQUE (school_id, academic_year, name)
);

CREATE TABLE classroom_members (
  classroom_id  uuid NOT NULL REFERENCES classrooms(id) ON DELETE CASCADE,
  user_id       uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  member_role   text NOT NULL CHECK (member_role IN ('TEACHER','STUDENT')),
  joined_at     timestamptz NOT NULL DEFAULT now(),
  PRIMARY KEY (classroom_id, user_id)
);
CREATE INDEX classroom_members_user_idx ON classroom_members (user_id);

-- ========== Catalog ==========
CREATE TABLE subjects (
  id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id   uuid NOT NULL REFERENCES schools(id),
  name        text NOT NULL,
  grade       smallint NOT NULL CHECK (grade BETWEEN 1 AND 12),
  sort_order  int NOT NULL DEFAULT 0,
  archived_at timestamptz,
  created_at  timestamptz NOT NULL DEFAULT now(),
  updated_at  timestamptz NOT NULL DEFAULT now(),
  UNIQUE (school_id, grade, name)
);

CREATE TABLE topics (
  id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  subject_id  uuid NOT NULL REFERENCES subjects(id),
  name        text NOT NULL,
  sort_order  int NOT NULL DEFAULT 0,
  archived_at timestamptz,
  created_at  timestamptz NOT NULL DEFAULT now(),
  updated_at  timestamptz NOT NULL DEFAULT now(),
  UNIQUE (subject_id, name)
);

-- ========== Assessment ==========
CREATE TABLE questions (
  id             uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id      uuid NOT NULL REFERENCES schools(id),
  subject_id     uuid NOT NULL REFERENCES subjects(id),
  topic_id       uuid NOT NULL REFERENCES topics(id),
  created_by     uuid REFERENCES users(id),
  stem           text NOT NULL,
  options        jsonb NOT NULL CHECK (jsonb_typeof(options) = 'array'
                                       AND jsonb_array_length(options) BETWEEN 2 AND 6),
  correct_index  smallint NOT NULL CHECK (correct_index >= 0),
  explanation    text,
  difficulty     text NOT NULL CHECK (difficulty IN ('EASY','MEDIUM','HARD')),
  source         text NOT NULL CHECK (source IN ('MANUAL','AI')),
  status         text NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT','APPROVED','ARCHIVED')),
  created_at     timestamptz NOT NULL DEFAULT now(),
  updated_at     timestamptz NOT NULL DEFAULT now(),
  version        bigint NOT NULL DEFAULT 0,
  CHECK (correct_index < jsonb_array_length(options))
);
CREATE INDEX questions_pick_idx ON questions (subject_id, topic_id, difficulty) WHERE status = 'APPROVED';

CREATE TABLE test_attempts (
  id                  uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  student_id          uuid NOT NULL REFERENCES users(id),
  subject_id          uuid NOT NULL REFERENCES subjects(id),
  topic_id            uuid REFERENCES topics(id),
  difficulty          text CHECK (difficulty IN ('EASY','MEDIUM','HARD')),
  question_count      smallint NOT NULL,
  marks_per_correct   numeric(4,2) NOT NULL DEFAULT 1,
  penalty_per_wrong   numeric(4,2) NOT NULL DEFAULT 0,
  time_limit_seconds  int NOT NULL,
  status              text NOT NULL DEFAULT 'IN_PROGRESS'
                        CHECK (status IN ('IN_PROGRESS','SUBMITTED','EXPIRED')),
  started_at          timestamptz NOT NULL DEFAULT now(),
  deadline_at         timestamptz NOT NULL,
  submitted_at        timestamptz,
  score               numeric(6,2),
  max_score           numeric(6,2) NOT NULL,
  correct_count       smallint,
  wrong_count         smallint,
  skipped_count       smallint,
  created_at          timestamptz NOT NULL DEFAULT now(),
  updated_at          timestamptz NOT NULL DEFAULT now(),
  version             bigint NOT NULL DEFAULT 0
);
CREATE INDEX test_attempts_student_idx ON test_attempts (student_id, started_at DESC);

CREATE TABLE attempt_answers (
  id            uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  attempt_id    uuid NOT NULL REFERENCES test_attempts(id) ON DELETE CASCADE,
  question_id   uuid NOT NULL REFERENCES questions(id),
  topic_id      uuid NOT NULL REFERENCES topics(id),
  position      smallint NOT NULL,
  chosen_index  smallint,
  is_correct    boolean,
  answered_at   timestamptz,
  UNIQUE (attempt_id, position)
);
CREATE INDEX attempt_answers_question_idx ON attempt_answers (question_id);
CREATE INDEX attempt_answers_topic_idx ON attempt_answers (topic_id);

-- ========== Materials ==========
CREATE TABLE materials (
  id            uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id     uuid NOT NULL REFERENCES schools(id),
  subject_id    uuid NOT NULL REFERENCES subjects(id),
  topic_id      uuid REFERENCES topics(id),
  classroom_id  uuid REFERENCES classrooms(id),
  uploaded_by   uuid NOT NULL REFERENCES users(id),
  title         text NOT NULL,
  description   text,
  kind          text NOT NULL CHECK (kind IN ('FILE','LINK')),
  storage_key   text,
  file_name     text,
  content_type  text,
  size_bytes    bigint,
  url           text,
  archived_at   timestamptz,
  created_at    timestamptz NOT NULL DEFAULT now(),
  updated_at    timestamptz NOT NULL DEFAULT now(),
  version       bigint NOT NULL DEFAULT 0,
  CHECK ((kind = 'FILE' AND storage_key IS NOT NULL) OR (kind = 'LINK' AND url IS NOT NULL))
);
CREATE INDEX materials_subject_idx ON materials (subject_id, created_at DESC) WHERE archived_at IS NULL;

-- ========== Homework ==========
CREATE TABLE assignments (
  id            uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  classroom_id  uuid NOT NULL REFERENCES classrooms(id),
  subject_id    uuid NOT NULL REFERENCES subjects(id),
  topic_id      uuid REFERENCES topics(id),
  created_by    uuid NOT NULL REFERENCES users(id),
  title         text NOT NULL,
  instructions  text,
  due_at        timestamptz NOT NULL,
  max_marks     numeric(6,2) NOT NULL DEFAULT 10,
  allow_late    boolean NOT NULL DEFAULT true,
  published_at  timestamptz,
  archived_at   timestamptz,
  created_at    timestamptz NOT NULL DEFAULT now(),
  updated_at    timestamptz NOT NULL DEFAULT now(),
  version       bigint NOT NULL DEFAULT 0
);
CREATE INDEX assignments_classroom_due_idx ON assignments (classroom_id, due_at);

CREATE TABLE submissions (
  id             uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  assignment_id  uuid NOT NULL REFERENCES assignments(id),
  student_id     uuid NOT NULL REFERENCES users(id),
  status         text NOT NULL CHECK (status IN ('SUBMITTED','GRADED')),
  text_answer    text,
  file_key       text,
  file_name      text,
  submitted_at   timestamptz NOT NULL DEFAULT now(),
  is_late        boolean NOT NULL DEFAULT false,
  marks          numeric(6,2),
  feedback       text,
  graded_by      uuid REFERENCES users(id),
  graded_at      timestamptz,
  created_at     timestamptz NOT NULL DEFAULT now(),
  updated_at     timestamptz NOT NULL DEFAULT now(),
  version        bigint NOT NULL DEFAULT 0,
  UNIQUE (assignment_id, student_id)
);
CREATE INDEX submissions_student_idx ON submissions (student_id);

-- ========== Tutor ==========
CREATE TABLE conversations (
  id               uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  student_id       uuid NOT NULL REFERENCES users(id),
  subject_id       uuid REFERENCES subjects(id),
  title            text NOT NULL DEFAULT 'New chat',
  last_message_at  timestamptz NOT NULL DEFAULT now(),
  archived_at      timestamptz,
  created_at       timestamptz NOT NULL DEFAULT now(),
  updated_at       timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX conversations_student_idx ON conversations (student_id, last_message_at DESC);

CREATE TABLE messages (
  id                 uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  conversation_id    uuid NOT NULL REFERENCES conversations(id) ON DELETE CASCADE,
  role               text NOT NULL CHECK (role IN ('USER','ASSISTANT')),
  content            text NOT NULL,
  model              text,
  prompt_tokens      int,
  completion_tokens  int,
  created_at         timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX messages_conversation_idx ON messages (conversation_id, created_at);

-- ========== Learning analytics (append-only) ==========
CREATE TABLE learning_events (
  id           uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id    uuid NOT NULL REFERENCES schools(id),
  student_id   uuid NOT NULL REFERENCES users(id),
  type         text NOT NULL,
  subject_id   uuid REFERENCES subjects(id),
  topic_id     uuid REFERENCES topics(id),
  ref_id       uuid,
  payload      jsonb NOT NULL DEFAULT '{}',
  occurred_at  timestamptz NOT NULL DEFAULT now(),
  local_date   date NOT NULL
);
CREATE INDEX learning_events_student_date_idx ON learning_events (student_id, local_date);
CREATE INDEX learning_events_topic_idx ON learning_events (topic_id, occurred_at);
