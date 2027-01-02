-- cash on delivery was the only method
ALTER TABLE orders
    ADD COLUMN payment_method VARCHAR(20) NOT NULL DEFAULT 'CASH_ON_DELIVERY',
    ADD CONSTRAINT orders_payment_method_check CHECK (payment_method IN ('CASH_ON_DELIVERY'));
