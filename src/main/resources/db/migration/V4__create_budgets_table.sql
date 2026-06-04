CREATE TABLE budgets (
    id BIGSERIAL PRIMARY KEY,
    amount_limit NUMERIC(15, 2) NOT NULL,
    month INT NOT NULL,
    year INT NOT NULL,
    category_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_budgets_category
        FOREIGN KEY (category_id)
        REFERENCES categories(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_budgets_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_budgets_amount_positive
        CHECK (amount_limit > 0),

    CONSTRAINT chk_budgets_month
        CHECK (month BETWEEN 1 AND 12),

    CONSTRAINT uk_budgets_user_category_month_year
        UNIQUE (user_id, category_id, month, year)
);