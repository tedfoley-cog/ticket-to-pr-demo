-- Seed data. Runs after Hibernate creates the schema (defer-datasource-initialization=true).

INSERT INTO accounts (id, account_number, holder_name, balance) VALUES
  (1, 'ACCT-1001', 'Ada Lovelace',   1875.40),
  (2, 'ACCT-1002', 'Grace Hopper',    420.00),
  (3, 'ACCT-1003', 'Alan Turing',    9650.12);

INSERT INTO transactions (id, account_id, txn_date, description, merchant_name, amount) VALUES
  (1, 1, DATE '2026-01-05', 'Monthly grocery run',     'Whole Foods Market', -82.15),
  (2, 1, DATE '2026-01-09', 'Coffee',                  'Blue Bottle Coffee', -6.50),
  (3, 1, DATE '2026-01-15', 'Salary deposit',          'Acme Payroll',       2400.00),
  (4, 1, DATE '2026-02-02', 'Streaming subscription',  'Netflix',            -15.99),
  (5, 2, DATE '2026-01-11', 'Hardware store',          'Home Depot',         -134.20),
  (6, 2, DATE '2026-01-22', 'Refund',                  'Home Depot',          24.00),
  (7, 2, DATE '2026-02-04', 'Lunch',                   'Blue Bottle Coffee', -18.75),
  (8, 3, DATE '2026-01-03', 'Cloud hosting',           'Acme Cloud',         -210.00),
  (9, 3, DATE '2026-01-30', 'Consulting income',       'Acme Payroll',       5000.00),
  (10, 3, DATE '2026-02-08', 'Office supplies',        'Staples',            -47.88);
