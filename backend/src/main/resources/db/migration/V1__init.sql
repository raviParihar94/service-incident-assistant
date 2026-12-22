CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE TABLE categories (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  name TEXT NOT NULL, owning_team TEXT);
CREATE UNIQUE INDEX categories_name ON categories (lower(name));

CREATE TABLE screens (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  screen_code TEXT UNIQUE, name TEXT NOT NULL, menu_path TEXT);
CREATE UNIQUE INDEX screens_name ON screens (lower(name));

CREATE TABLE tickets (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  ticket_no TEXT NOT NULL UNIQUE, category_id BIGINT NOT NULL REFERENCES categories,
  title TEXT NOT NULL, description TEXT, clean_text TEXT NOT NULL, status TEXT NOT NULL,
  resolution_notes TEXT, created_at DATE NOT NULL, resolved_at DATE,
  source TEXT NOT NULL CHECK (source IN ('SYNTHETIC','REAL')), embedding vector(768));
CREATE INDEX tickets_category ON tickets (category_id);

CREATE TABLE glossary (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  word TEXT NOT NULL UNIQUE, meaning TEXT NOT NULL);

CREATE TABLE fixes (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  category_id BIGINT NOT NULL REFERENCES categories, screen_id BIGINT NOT NULL REFERENCES screens,
  problem TEXT NOT NULL, phrases TEXT[] NOT NULL DEFAULT '{}', search_phrases TEXT[] NOT NULL,
  checklist TEXT, status TEXT NOT NULL CHECK (status IN ('DRAFT','APPROVED')),
  audience TEXT NOT NULL DEFAULT 'ALL' CHECK (audience IN ('ALL','INTERNAL')),
  created_by TEXT NOT NULL, approved_by TEXT, approved_at TIMESTAMPTZ,
  version INT NOT NULL DEFAULT 1, created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  CHECK (status <> 'APPROVED' OR approved_by IS NOT NULL));
CREATE UNIQUE INDEX one_approved_fix ON fixes (lower(problem), screen_id) WHERE status = 'APPROVED';

CREATE TABLE fix_steps (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  fix_id BIGINT NOT NULL REFERENCES fixes ON DELETE CASCADE, step_no INT NOT NULL,
  instruction TEXT NOT NULL, question TEXT NOT NULL, explanation TEXT,
  options JSONB NOT NULL, UNIQUE (fix_id, step_no));

CREATE TABLE known_errors (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  screen_id BIGINT NOT NULL REFERENCES screens, fix_id BIGINT NOT NULL REFERENCES fixes ON DELETE CASCADE,
  error_code TEXT NOT NULL, error_text TEXT);

CREATE TABLE faqs (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  category_id BIGINT NOT NULL REFERENCES categories, question TEXT NOT NULL, answer TEXT,
  status TEXT NOT NULL DEFAULT 'DRAFT', audience TEXT NOT NULL DEFAULT 'ALL', embedding vector(768));

CREATE TABLE conversations (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(), user_ref TEXT NOT NULL, state TEXT NOT NULL,
  problem_text TEXT, category_id BIGINT REFERENCES categories, screen_id BIGINT REFERENCES screens,
  screen_sure BOOLEAN NOT NULL DEFAULT TRUE, help_screen_id BIGINT REFERENCES screens,
  problem TEXT, error_code TEXT, fix_id BIGINT REFERENCES fixes ON DELETE SET NULL, fix_version INT,
  current_step INT NOT NULL DEFAULT 0, steps_shown INT NOT NULL DEFAULT 0, misses INT NOT NULL DEFAULT 0,
  tried JSONB NOT NULL DEFAULT '[]', confidence TEXT, created_at TIMESTAMPTZ NOT NULL DEFAULT now());
CREATE INDEX conversations_user ON conversations (user_ref, created_at DESC);

CREATE TABLE messages (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  conversation_id UUID NOT NULL REFERENCES conversations ON DELETE CASCADE,
  role TEXT NOT NULL, masked_text TEXT, payload JSONB NOT NULL, model_version TEXT,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now());
CREATE INDEX messages_conversation ON messages (conversation_id, id);

CREATE TABLE feedback (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  conversation_id UUID NOT NULL REFERENCES conversations ON DELETE CASCADE,
  is_correct BOOLEAN NOT NULL, correct_category_id BIGINT REFERENCES categories,
  comment TEXT, created_at TIMESTAMPTZ NOT NULL DEFAULT now());
