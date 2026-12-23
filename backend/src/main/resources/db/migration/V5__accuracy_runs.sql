-- Har accuracy jaanch ka nateeja, taaki dikhe ki badlaav se sudhaar hua ya nahi.
CREATE TABLE accuracy_runs (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  accuracy INT NOT NULL, report JSONB NOT NULL, run_by TEXT NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now());
