use zenon_db;

CREATE TABLE transactions (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    step    INT            NOT NULL,
    type    VARCHAR(30)    NOT NULL,
    amount  DECIMAL(15, 2) NOT NULL,

    -- Dados do Cliente de origem
    origin_name           VARCHAR(255) NOT NULL,
    origin_old_balance    DECIMAL(15, 2) NOT NULL,
    origin_new_balance    DECIMAL(15, 2) NOT NULL,

    -- Dados do Cliente de destino
    recipient_name        VARCHAR(255) NOT NULL,
    recipient_old_balance DECIMAL(15, 2) NOT NULL,
    recipient_new_balance DECIMAL(15, 2) NOT NULL,

    is_fraud             TINYINT(1) NOT NULL DEFAULT 0,
    is_flagged_fraud     TINYINT(1) NOT NULL DEFAULT 0

#     created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
#     updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

DESCRIBE zenon_db.transactions;

# RENAME TABLE `TRANSACTIONS` TO `transactions`;

SELECT COUNT(*) FROM transactions;

DELETE FROM transactions;