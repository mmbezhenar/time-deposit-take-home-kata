# Working rules for the AI agent

This repository is a solution to the Ikigai time deposit take-home. The brief is `README.md`; the
solution lives in `java/`.

## Rules that must never be broken

- `TimeDepositCalculator.updateBalance` runs in production. The same inputs must keep producing the
  same balances. Where the README prose and the starter code disagree, the code wins.
- Characterization tests are written before any refactoring and are not edited to make a refactor
  pass. They assert literal expected values and never re-implement the calculation.
- The API has exactly two endpoints: list all time deposits and update all balances. OpenAPI and
  Swagger UI resources do not count; nothing else is exposed.
- Assumptions are recorded only in `ASSUMPTIONS.md`.
- No pushes, branches or pull requests in `ikigai-digital/time-deposit-take-home-kata`.

## How to work

- Plan first and wait for approval before changing files.
- One small step per pull request against `main` of this fork. The author reviews and merges.
- Run `mvn verify` in `java/` before every commit and report failures as they are.
- Conventional commit messages, one logical change per commit.
- Tests check behaviour and outcomes: fakes for ports and Testcontainers for the database instead
  of mocks. Every test must be able to catch a real defect; boundaries are tested on both sides.
- No speculative abstractions, no dead code, no unused dependencies.

## Architecture

Hexagonal. `domain` and `application` are plain Java with no Spring or JDBC imports. Adapters
(`adapter.in.rest`, `adapter.out.persistence`) depend inward and never on each other. The OpenAPI
contract is written by hand and the API interface is generated from it.

## Stack

Java 17, Maven, Spring Boot, Spring JDBC, Flyway, PostgreSQL, Testcontainers.
