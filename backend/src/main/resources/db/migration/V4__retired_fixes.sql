-- RETIRED: replaced by a newer approved fix. DRAFT now only means "waiting for approval".
ALTER TABLE fixes DROP CONSTRAINT fixes_status_check;
ALTER TABLE fixes ADD CONSTRAINT fixes_status_check CHECK (status IN ('DRAFT','APPROVED','RETIRED'));
