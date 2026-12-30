-- Title, solution and steps in one text, for the search by meaning. The app fills it, because it knows which notes say nothing.
ALTER TABLE tickets ADD COLUMN full_text TEXT;
