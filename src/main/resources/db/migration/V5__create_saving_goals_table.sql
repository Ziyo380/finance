CREATE TABLE saving_goals (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    target_amount NUMERIC(15, 2) NOT NULL,
    current_amount NUMERIC(15, 2) NOT NULL DEFAULT 0,
    user_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_saving_goals_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_saving_goals_target_amount_positive
        CHECK (target_amount > 0),

    CONSTRAINT chk_saving_goals_current_amount_not_negative
        CHECK (current_amount >= 0),

    CONSTRAINT chk_saving_goals_current_amount_not_greater_than_target
        CHECK (current_amount <= target_amount)
);
