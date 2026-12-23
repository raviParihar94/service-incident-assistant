-- Which tickets came from which Excel upload, so the tickets of a wrong file can be removed.
CREATE TABLE uploads (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  created_by TEXT NOT NULL, created_at TIMESTAMPTZ NOT NULL DEFAULT now());
ALTER TABLE tickets ADD COLUMN upload_id BIGINT REFERENCES uploads;
