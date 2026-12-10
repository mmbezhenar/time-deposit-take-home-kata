# AI usage

## Agent setup

One agent: Claude Code, Anthropic's coding agent, running in a terminal inside this repository
with access to the shell, the files, Docker and the GitHub CLI. There was no multi-agent
orchestration. The agent started a helper sub-agent once, to look up how Claude Code reports
usage; that sub-agent wrote no code.

How I steered it:

- **Rules file.** A local `CLAUDE.md`, not committed, with the hard constraints (the calculator's
  results are frozen; characterization tests come first and are never edited to make a refactor
  pass; exactly two endpoints; assumptions only in `ASSUMPTIONS.md`) and my code style (no
  comments, no `var`, polymorphism instead of `switch`, business rules in the model, records for
  immutable data, PostgreSQL naming).
- **Plan first.** The agent analysed the brief and the starter and wrote a plan, which I approved
  before any code changed.
- **Small pull requests.** Each step went through its own pull request in this fork with CI on it.
  I reviewed each one, asked for changes where I disagreed, and merged it myself.
- **Decisions stayed with me.** Among them: Java 17 as the build target with Spring Boot 4, Spring
  JDBC rather than JPA, the interest rules in the domain model with one class per plan, the Maven
  module layout, and which tests are worth having.

What the agent did to check its own work, beyond running the tests:

- wrote the characterization tests against the untouched starter and only then refactored;
- seeded defects one at a time to see that a test fails for each, and removed the tests that
  caught nothing the others did not;
- ran the original and the refactored calculator side by side on three million random deposits,
  with no differences;
- checked every resolved dependency against the OSV vulnerability database;
- started the service against PostgreSQL and called both endpoints, also with 100,000 deposits.

## Models

Claude Fable 5.2 (`claude-fable-5-2`) for all the work. The helper sub-agent ran on Claude
Haiku 5.5.

## Cost

A Claude Max 20x subscription, so nothing was charged per token. Approximate token counts from
the local session transcripts, over about 360 model calls:

| | Tokens |
|---|---:|
| Input, not cached | under 1 thousand |
| Output | 1.1 million |
| Cache writes | 1.7 million |
| Cache reads | 77 million |

Where it went, from the same transcripts: about 80% of the output is the model's reasoning, not
code; the context grew to about 365 thousand tokens four times before it was compacted; reading
and searching the code took about 40 thousand tokens in total, around 1% of the cost. I used the
top model for every step on purpose: I wanted the best result I could get, and it is my own
subscription. On a team budget I would lower the effort for mechanical steps such as the module
split and the docs, and start a fresh session for every pull request.
