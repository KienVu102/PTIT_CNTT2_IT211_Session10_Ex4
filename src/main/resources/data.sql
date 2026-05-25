-- Dữ liệu mẫu: Đơn hàng (Orders)
INSERT INTO orders (total_amount, discount_amount, final_amount) VALUES (1000000, 0, 1000000);
INSERT INTO orders (total_amount, discount_amount, final_amount) VALUES (2500000, 0, 2500000);
INSERT INTO orders (total_amount, discount_amount, final_amount) VALUES (500000, 0, 500000);

-- Dữ liệu mẫu: Khuyến mãi (Promotions)
INSERT INTO promotions (code, discount_percent, is_active) VALUES ('SUMMER2024', 10, true);
INSERT INTO promotions (code, discount_percent, is_active) VALUES ('VIP50', 50, true);
INSERT INTO promotions (code, discount_percent, is_active) VALUES ('OLD_CODE', 20, false);
