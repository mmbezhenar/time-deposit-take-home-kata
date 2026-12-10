CREATE TABLE time_deposits (
    id INTEGER PRIMARY KEY,
    plan_type TEXT NOT NULL,
    opened_date DATE NOT NULL,
    last_interest_applied_date DATE,
    balance NUMERIC(19, 2) NOT NULL
);

CREATE TABLE withdrawals (
    id INTEGER PRIMARY KEY,
    time_deposit_id INTEGER NOT NULL REFERENCES time_deposits (id),
    amount NUMERIC(19, 2) NOT NULL,
    date DATE NOT NULL
);
