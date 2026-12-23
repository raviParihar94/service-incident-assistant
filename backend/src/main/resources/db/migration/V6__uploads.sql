-- Kaunse tickets kis Excel upload se aaye. Galat file aa jaaye to sirf uske tickets hataye ja sakte hain.
CREATE TABLE uploads (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  created_by TEXT NOT NULL, created_at TIMESTAMPTZ NOT NULL DEFAULT now());
ALTER TABLE tickets ADD COLUMN upload_id BIGINT REFERENCES uploads;
