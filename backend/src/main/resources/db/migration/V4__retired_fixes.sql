-- RETIRED: naye approved fix ne jiski jagah le li. DRAFT ka matlab ab sirf "manzoori baaki".
ALTER TABLE fixes DROP CONSTRAINT fixes_status_check;
ALTER TABLE fixes ADD CONSTRAINT fixes_status_check CHECK (status IN ('DRAFT','APPROVED','RETIRED'));
