# ADR-004: Hybrid Redis + Postgres Storage

## Status
Accepted

## Date
2026-02-22

## Context
Dozor requires durable persistence for signals, component state, and incidents. Evaluation windows are read from Postgres.

## Decision
Use Postgres as the system of record. Redis is used only to track dirty components for evaluation.

## Alternatives Considered
- Postgres-only storage
- Redis temporal buckets backed by Postgres
- Time-series database as primary storage

## Trade-Offs
- Pros: one durable source of truth; Redis remains a small, disposable work queue.
- Cons: evaluation window queries depend on Postgres indexes and capacity.

## Consequences
- Redis loss can delay component evaluation, but it does not lose signals or evaluation history.
- Signal retention keeps Postgres storage bounded without changing incident or component state history.
