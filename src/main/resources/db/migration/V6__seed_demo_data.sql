DO $$
DECLARE
    demo_user_id BIGINT;
    salary_category_id BIGINT;
    freelance_category_id BIGINT;
    food_category_id BIGINT;
    transport_category_id BIGINT;
    education_category_id BIGINT;
    health_category_id BIGINT;
    shopping_category_id BIGINT;
    entertainment_category_id BIGINT;
BEGIN
    INSERT INTO users (full_name, email, password, role)
    VALUES (
        'Demo User',
        'demo@finance.com',
        '$2a$10$fVVofNKQR3m2r1XC9UE3m.eD5WVdG0m0bLQEjIJnxGVoOLOWwYcRi',
        'USER'
    )
    ON CONFLICT (email) DO UPDATE
        SET full_name = EXCLUDED.full_name,
            password = EXCLUDED.password,
            role = EXCLUDED.role
    RETURNING id INTO demo_user_id;

    INSERT INTO categories (name, type, user_id)
    VALUES
        ('Salary', 'INCOME', demo_user_id),
        ('Freelance', 'INCOME', demo_user_id),
        ('Food', 'EXPENSE', demo_user_id),
        ('Transport', 'EXPENSE', demo_user_id),
        ('Education', 'EXPENSE', demo_user_id),
        ('Health', 'EXPENSE', demo_user_id),
        ('Shopping', 'EXPENSE', demo_user_id),
        ('Entertainment', 'EXPENSE', demo_user_id)
    ON CONFLICT (user_id, name, type) DO NOTHING;

    SELECT id INTO salary_category_id
    FROM categories
    WHERE user_id = demo_user_id AND name = 'Salary' AND type = 'INCOME';

    SELECT id INTO freelance_category_id
    FROM categories
    WHERE user_id = demo_user_id AND name = 'Freelance' AND type = 'INCOME';

    SELECT id INTO food_category_id
    FROM categories
    WHERE user_id = demo_user_id AND name = 'Food' AND type = 'EXPENSE';

    SELECT id INTO transport_category_id
    FROM categories
    WHERE user_id = demo_user_id AND name = 'Transport' AND type = 'EXPENSE';

    SELECT id INTO education_category_id
    FROM categories
    WHERE user_id = demo_user_id AND name = 'Education' AND type = 'EXPENSE';

    SELECT id INTO health_category_id
    FROM categories
    WHERE user_id = demo_user_id AND name = 'Health' AND type = 'EXPENSE';

    SELECT id INTO shopping_category_id
    FROM categories
    WHERE user_id = demo_user_id AND name = 'Shopping' AND type = 'EXPENSE';

    SELECT id INTO entertainment_category_id
    FROM categories
    WHERE user_id = demo_user_id AND name = 'Entertainment' AND type = 'EXPENSE';

    INSERT INTO transactions (amount, description, type, transaction_date, category_id, user_id)
    VALUES
        (12500000.00, 'Monthly salary', 'INCOME', '2026-01-05', salary_category_id, demo_user_id),
        (950000.00, 'Landing page project', 'INCOME', '2026-01-18', freelance_category_id, demo_user_id),
        (1850000.00, 'Groceries and cafes', 'EXPENSE', '2026-01-07', food_category_id, demo_user_id),
        (520000.00, 'Taxi and metro', 'EXPENSE', '2026-01-10', transport_category_id, demo_user_id),
        (700000.00, 'Online Java course', 'EXPENSE', '2026-01-14', education_category_id, demo_user_id),
        (340000.00, 'Pharmacy', 'EXPENSE', '2026-01-22', health_category_id, demo_user_id),
        (1200000.00, 'Winter clothes', 'EXPENSE', '2026-01-25', shopping_category_id, demo_user_id),
        (450000.00, 'Cinema and dinner', 'EXPENSE', '2026-01-28', entertainment_category_id, demo_user_id),

        (12500000.00, 'Monthly salary', 'INCOME', '2026-02-05', salary_category_id, demo_user_id),
        (1350000.00, 'Backend API freelance task', 'INCOME', '2026-02-19', freelance_category_id, demo_user_id),
        (2050000.00, 'Groceries and restaurants', 'EXPENSE', '2026-02-08', food_category_id, demo_user_id),
        (610000.00, 'Fuel and rides', 'EXPENSE', '2026-02-11', transport_category_id, demo_user_id),
        (450000.00, 'Books', 'EXPENSE', '2026-02-15', education_category_id, demo_user_id),
        (280000.00, 'Doctor visit', 'EXPENSE', '2026-02-21', health_category_id, demo_user_id),
        (900000.00, 'Home items', 'EXPENSE', '2026-02-24', shopping_category_id, demo_user_id),
        (520000.00, 'Weekend activities', 'EXPENSE', '2026-02-27', entertainment_category_id, demo_user_id),

        (12500000.00, 'Monthly salary', 'INCOME', '2026-03-05', salary_category_id, demo_user_id),
        (800000.00, 'Small freelance fix', 'INCOME', '2026-03-16', freelance_category_id, demo_user_id),
        (1950000.00, 'Groceries', 'EXPENSE', '2026-03-06', food_category_id, demo_user_id),
        (560000.00, 'Public transport and taxi', 'EXPENSE', '2026-03-10', transport_category_id, demo_user_id),
        (1100000.00, 'English lessons', 'EXPENSE', '2026-03-13', education_category_id, demo_user_id),
        (420000.00, 'Clinic checkup', 'EXPENSE', '2026-03-20', health_category_id, demo_user_id),
        (1350000.00, 'Electronics accessories', 'EXPENSE', '2026-03-23', shopping_category_id, demo_user_id),
        (390000.00, 'Games and subscriptions', 'EXPENSE', '2026-03-26', entertainment_category_id, demo_user_id),

        (12500000.00, 'Monthly salary', 'INCOME', '2026-04-05', salary_category_id, demo_user_id),
        (1650000.00, 'Portfolio landing page', 'INCOME', '2026-04-17', freelance_category_id, demo_user_id),
        (2150000.00, 'Food market', 'EXPENSE', '2026-04-07', food_category_id, demo_user_id),
        (640000.00, 'Transport pass', 'EXPENSE', '2026-04-09', transport_category_id, demo_user_id),
        (750000.00, 'Programming books', 'EXPENSE', '2026-04-12', education_category_id, demo_user_id),
        (300000.00, 'Vitamins', 'EXPENSE', '2026-04-19', health_category_id, demo_user_id),
        (1600000.00, 'Clothes and shoes', 'EXPENSE', '2026-04-23', shopping_category_id, demo_user_id),
        (580000.00, 'Concert tickets', 'EXPENSE', '2026-04-29', entertainment_category_id, demo_user_id),

        (12500000.00, 'Monthly salary', 'INCOME', '2026-05-05', salary_category_id, demo_user_id),
        (1100000.00, 'Bug fix freelance task', 'INCOME', '2026-05-18', freelance_category_id, demo_user_id),
        (2250000.00, 'Groceries and cafes', 'EXPENSE', '2026-05-06', food_category_id, demo_user_id),
        (680000.00, 'Taxi and metro', 'EXPENSE', '2026-05-10', transport_category_id, demo_user_id),
        (920000.00, 'Udemy courses', 'EXPENSE', '2026-05-14', education_category_id, demo_user_id),
        (360000.00, 'Dental care', 'EXPENSE', '2026-05-20', health_category_id, demo_user_id),
        (1450000.00, 'Shopping mall', 'EXPENSE', '2026-05-24', shopping_category_id, demo_user_id),
        (620000.00, 'Restaurants and movies', 'EXPENSE', '2026-05-30', entertainment_category_id, demo_user_id),

        (12500000.00, 'Monthly salary', 'INCOME', '2026-06-05', salary_category_id, demo_user_id),
        (1800000.00, 'API integration project', 'INCOME', '2026-06-12', freelance_category_id, demo_user_id),
        (1680000.00, 'Groceries', 'EXPENSE', '2026-06-06', food_category_id, demo_user_id),
        (430000.00, 'Transport', 'EXPENSE', '2026-06-07', transport_category_id, demo_user_id),
        (600000.00, 'Frontend course', 'EXPENSE', '2026-06-08', education_category_id, demo_user_id),
        (250000.00, 'Medicine', 'EXPENSE', '2026-06-09', health_category_id, demo_user_id),
        (980000.00, 'New keyboard', 'EXPENSE', '2026-06-10', shopping_category_id, demo_user_id),
        (350000.00, 'Streaming and games', 'EXPENSE', '2026-06-11', entertainment_category_id, demo_user_id);

    INSERT INTO budgets (amount_limit, month, year, category_id, user_id)
    VALUES
        (2300000.00, 6, 2026, food_category_id, demo_user_id),
        (800000.00, 6, 2026, transport_category_id, demo_user_id),
        (1000000.00, 6, 2026, education_category_id, demo_user_id),
        (500000.00, 6, 2026, health_category_id, demo_user_id),
        (1500000.00, 6, 2026, shopping_category_id, demo_user_id),
        (700000.00, 6, 2026, entertainment_category_id, demo_user_id)
    ON CONFLICT (user_id, category_id, month, year) DO NOTHING;

    INSERT INTO saving_goals (name, target_amount, current_amount, user_id)
    VALUES
        ('New laptop', 12000000.00, 3000000.00, demo_user_id),
        ('Vacation', 18000000.00, 7500000.00, demo_user_id),
        ('Emergency fund', 30000000.00, 14500000.00, demo_user_id),
        ('Car', 150000000.00, 27500000.00, demo_user_id);
END $$;
