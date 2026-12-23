-- The result of every accuracy check, to show whether a change helped.
CREATE TABLE accuracy_runs (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  accuracy INT NOT NULL, report JSONB NOT NULL, run_by TEXT NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now());
