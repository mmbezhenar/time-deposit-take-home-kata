INSERT INTO time_deposits (id, plan_type, opened_date, balance) VALUES
    (1, 'basic', '2024-05-31', 10000.00),
    (2, 'basic', '2024-05-30', 10000.00),
    (3, 'student', '2023-07-01', 20000.00),
    (4, 'student', '2023-06-30', 20000.00),
    (5, 'premium', '2024-05-16', 30000.00),
    (6, 'premium', '2024-05-15', 30000.00);

INSERT INTO withdrawals (id, time_deposit_id, amount, date) VALUES
    (1, 3, 500.00, '2023-12-15'),
    (2, 3, 250.00, '2024-06-01'),
    (3, 6, 1000.00, '2024-06-10');
