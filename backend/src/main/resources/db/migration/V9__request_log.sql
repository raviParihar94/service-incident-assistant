-- One row for each message to the chat: what was asked, what the bot answered, and how long it took. The text is masked.
CREATE TABLE request_log (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  at TIMESTAMPTZ NOT NULL DEFAULT now(),
  conversation_id UUID REFERENCES conversations ON DELETE CASCADE,
  user_ref TEXT NOT NULL, input TEXT NOT NULL, question TEXT, answer TEXT, details JSONB,
  duration_ms INT NOT NULL, error TEXT);
CREATE INDEX request_log_at ON request_log (at);

-- One row for each call to the local AI. request_id is empty for work in the background, such as reading new incidents.
CREATE TABLE ai_calls (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  at TIMESTAMPTZ NOT NULL DEFAULT now(),
  request_id BIGINT REFERENCES request_log ON DELETE CASCADE,
  purpose TEXT NOT NULL, model TEXT NOT NULL, input_tokens INT NOT NULL, output_tokens INT NOT NULL,
  duration_ms INT NOT NULL, ok BOOLEAN NOT NULL, remembered BOOLEAN NOT NULL);
CREATE INDEX ai_calls_request ON ai_calls (request_id);
