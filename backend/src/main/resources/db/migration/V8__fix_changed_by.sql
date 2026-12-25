-- Who saved the present text. Neither this person nor the first author can approve the fix.
ALTER TABLE fixes ADD COLUMN changed_by TEXT;
UPDATE fixes SET changed_by = created_by;
