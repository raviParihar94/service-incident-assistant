# 2. Run models on our own server

**Status:** Accepted

## Situation

Ticket text can contain customer names, vehicle numbers and business details. Permission to send it to another company was not available.

## Options

1. **A cloud AI service.** Better models, little to operate. Needs a data agreement and careful removal of personal data.
2. **Local open models.** Data stays inside. Smaller models, and we operate them.

## Decision

Local models through Ollama. Embeddings use `nomic-embed-text`: 768 numbers per text, 274 MB, about 0.06 seconds per question on a laptop GPU.

Price was not the reason. Embedding short tickets with a paid service would also be cheap. Control over the data was.

The rest of the code sees only two interfaces, `MeaningEncoder` and `StepRewriter`, so a cloud model can be added without touching the chat.

## Cost

- `nomic-embed-text` was the model at hand, not the winner of a comparison. It is mainly an English model, and tests show weak results for mixed Hindi and English. Comparing multilingual models is the next step.
- A larger language model would need a GPU server.
