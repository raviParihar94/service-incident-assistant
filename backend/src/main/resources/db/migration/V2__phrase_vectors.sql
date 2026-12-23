-- The meaning of each fix phrase as numbers. This is only a cache: deleted rows are made again.
CREATE TABLE phrase_vectors (
  phrase TEXT NOT NULL, model TEXT NOT NULL, embedding vector(768) NOT NULL,
  PRIMARY KEY (phrase, model));
