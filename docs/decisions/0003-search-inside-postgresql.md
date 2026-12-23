# 3. Keep all search inside PostgreSQL

**Status:** Accepted

## Situation

People describe one problem in many ways. "irn not genrate" has a spelling mistake. "government invoice number not received" shares no word with the stored problem. An error code should match exactly.

## Options

1. **Keywords only.** Simple, but misses different words.
2. **A separate vector database** next to PostgreSQL.
3. **PostgreSQL with two extensions:** `pg_trgm` for similar spelling and `pgvector` for similar meaning.

## Decision

Option 3, in a fixed order: error code, then spelling, then meaning.

A second database would need its own backup, access rules and a way to stay in step with the tickets. With one database, a ticket and its search data follow the same rules. The present size does not justify more.

## Cost

- Searches scan all rows today. That is fine for hundreds of tickets, and not tested for tens of thousands.
- If search load grows far beyond the rest, it cannot be scaled alone. That would be the reason to look at this again.
