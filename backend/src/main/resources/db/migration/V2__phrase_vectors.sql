-- Fix ke har vaakya ka "matlab" numbers mein. Ye sirf cache hai: mitane par dobara ban jaata hai.
CREATE TABLE phrase_vectors (
  phrase TEXT NOT NULL, model TEXT NOT NULL, embedding vector(768) NOT NULL,
  PRIMARY KEY (phrase, model));
