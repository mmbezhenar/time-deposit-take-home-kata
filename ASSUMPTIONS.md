# Assumptions

Each entry says what the brief leaves open, what I assumed, and why.

## Calculator and model

- **May the starter classes change?** The brief freezes the behaviour of
  `TimeDepositCalculator.updateBalance` and says nothing about the classes themselves. I assumed
  they may change as long as the method keeps its signature and its results. Both classes moved to
  new packages (`domain.model` and `application.service`), the interest rules moved from the
  calculator into `TimeDeposit` and one class per plan, `TimeDeposit` gained its withdrawals, and
  its two setters are gone. The brief also asks for an extensible design; the characterization
  tests were written and green on the untouched starter first.
- **Edge cases the prose does not spell out.** I pinned what the code does: plan names match
  exactly and any other value earns nothing; the interest date is set whenever the unrounded
  interest is above zero, even if it rounds to 0.00; a negative balance accrues negative interest
  and leaves the date alone. The brief says the code wins.
- **Type of money.** The balance stays a `Double`, as in the starter, and is stored as
  `NUMERIC(19, 2)`. Changing the arithmetic could move a result by a cent.
- **Type of a withdrawal amount.** A `BigDecimal`, not a `Double` like the balance. The balance is
  a `Double` only because the calculator works on it; nothing calculates with a withdrawal, so it
  keeps the exact value of its `Decimal` column.
- **Do withdrawals affect interest?** No. The calculator never looks at them, so they are stored
  and returned and nothing else.
- **Is the update idempotent?** No. Every call adds another month of interest. The starter writes
  `lastInterestAppliedDate` but never reads it, and a guard against a second run would change the
  calculator's results.

## API

- **Paths and verbs.** `GET /api/v1/time-deposits` and
  `POST /api/v1/time-deposits/update-balances`. The update is a `POST` because it is not
  idempotent, and it answers `204` without a body: the list endpoint shows the result.
- **The date parameter.** An optional `asOfDate` query parameter in ISO format. Without it the
  service uses its own current date in its default time zone.
- **Shape of a withdrawal in the response.** The brief lists `withdrawals` as a field of a deposit,
  so they are nested, each with `amount` and `date`. The withdrawal's own id and `timeDepositId`
  are left out: nesting already says which deposit it belongs to.
- **Balance in the response.** A JSON number with two decimal places, like the amount of a
  withdrawal. A `Double` written as it is would turn 12345678.90 into `1.23456789E7`.
- **Ordering and paging.** Deposits come ordered by id, withdrawals by their id, with no paging:
  the brief asks for all time deposits.
- **Invalid input.** Not handled beyond what the framework does (a malformed date gets a `400`).
  The brief says it is not required.
- **Authentication.** There is none. The brief names no users or roles, so both endpoints are
  open; a real deployment would at least restrict the update.
- **What counts as an endpoint.** The Swagger UI page and the contract file are documentation.
  There is no health endpoint.

## Persistence

- **Table and column names.** The brief writes them in camelCase (`timeDeposits`, `planType`). I
  used the PostgreSQL convention, snake_case without quoted identifiers (`time_deposits`,
  `plan_type`), and kept the types and constraints of the brief.
- **Ids.** `INTEGER` primary keys as in the brief, supplied by whoever inserts the rows. Nothing
  generates them because no endpoint creates deposits.
- **Seeding.** The demo deposits are a Flyway migration in its own location, `db/demo`, switched
  on in `application.yml`; a real deployment would leave that location out. Their dates are fixed
  around 2024-06-30 so that the walkthrough in the README always gives the same numbers.
- **Transactions and concurrency.** The update reads every deposit, calculates in memory and
  writes back with one `UPDATE` statement, so a run is stored whole or not at all. Two runs that
  overlap read the same balances and together add one month of interest instead of two; I assumed
  one caller at a time. The fix would be a transaction that locks the rows it reads; the brief
  does not ask for it. The list endpoint reads deposits and withdrawals with two queries that do
  not share a snapshot.
- **Volume.** All deposits fit in memory. With 100,000 deposits and 300,000 withdrawals both
  endpoints answer in under a second on a laptop.
- **Database credentials.** They are in `application.yml` for local use and match `compose.yaml`.
  `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` override
  them.
- **Logging.** One line per update with the date and two counters. No balances, amounts or
  deposit ids: financial data does not belong in logs.

## Stack and repository

- **Java version.** The brief names JDK 17 for the starter and allows any tools. The build targets
  Java 17, so it runs on the JDK the brief names and on anything newer; I checked JDK 17 and
  JDK 25. Spring Boot is 4.2, so every dependency is on a supported release with no known
  vulnerabilities.
- **Database.** The brief says "a database". I used PostgreSQL 18; the Flyway version that Spring
  Boot manages is not yet verified against PostgreSQL 19.
- **Other starters.** The brief says to pick exactly one, so the other four are removed from this
  fork and the repository holds only the solution.
- **How far to take the architecture.** "Embrace Hexagonal Architecture" leaves the form open. Each
  layer is a Maven module, so the compiler enforces the dependency direction.
- **Swagger.** The contract is written by hand and Swagger UI serves that same file. The controller
  interface is generated from it, so paths and parameters cannot drift from the code. The response
  records are written by hand; the component tests pin their JSON.
