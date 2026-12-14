
INSERT INTO establishment (name, type) VALUES
    -- Рестораны (FOOD)
    ('Додо Пицца', 'RESTAURANT'),
    ('Вкусно и Точка', 'RESTAURANT'),
    ('Якитория', 'RESTAURANT'),
    ('Паста и Точка', 'RESTAURANT'),
    ('Салаты 24', 'RESTAURANT'),
    ('Тайская кухня', 'RESTAURANT'),
    ('Чистая линия', 'RESTAURANT'),
    -- Продуктовые магазины (GROCERY_STORE)
    ('Пятерочка', 'GROCERY_STORE'),
    ('Перекресток', 'GROCERY_STORE'),
    ('Магнит', 'GROCERY_STORE'),
    ('ВкусВилл', 'GROCERY_STORE'),
    -- Аптеки (PHARMACY)
    ('Аптека 36.6', 'PHARMACY'),
    ('ГорЗдрав', 'PHARMACY'),
    ('Ригла', 'PHARMACY'),
    -- Цветочные магазины (FLOWER_SHOP)
    ('Цветочный рай', 'FLOWER_SHOP'),
    ('Цветы 24', 'FLOWER_SHOP'),
    ('Флора', 'FLOWER_SHOP')
ON CONFLICT (name) DO NOTHING;

INSERT INTO users (login, name, password, role, emoji, color, is_active, establishment_id) VALUES
    ('userlogin', 'username', '$2a$10$rCxMoD7AFUJQKOkk7.E/zOtHRBicUO3XO.sqdIN5JrRvnss3bapUK', 'USER', '🐱', '#b8dcc6', true, NULL),
    ('adminlogin', 'adminame', '$2a$10$rCxMoD7AFUJQKOkk7.E/zOtHRBicUO3XO.sqdIN5JrRvnss3bapUK', 'ADMIN', '🍕', '#f7c4a8', true, NULL),
    ('managerlogin', 'managername', '$2a$10$rCxMoD7AFUJQKOkk7.E/zOtHRBicUO3XO.sqdIN5JrRvnss3bapUK', 'MANAGER', '🍔', '#cebce4', true, NULL)
ON CONFLICT (login) DO NOTHING;

INSERT INTO food (name, description, price, stock_quantity, sku, establishment_id, vegetarian, calories, weight, active) VALUES
    ('Пицца Маргарита', 'Классическая пицца с томатами и моцареллой', 450.0, 20, 'FOOD-000001', (SELECT id FROM establishment WHERE name = 'Додо Пицца'), true, 1200, 500, true),
    ('Пицца Пепперони', 'Острая пицца с колбасками пепперони', 550.0, 15, 'FOOD-000002', (SELECT id FROM establishment WHERE name = 'Додо Пицца'), false, 1400, 550, true),
    ('Бургер Чизбургер', 'Сочная котлета, сыр чеддер, огурцы, соус', 300.0, 30, 'FOOD-000003', (SELECT id FROM establishment WHERE name = 'Вкусно и Точка'), false, 850, 250, true),
    ('Картофель фри', 'Хрустящий картофель с солью', 150.0, 50, 'FOOD-000004', (SELECT id FROM establishment WHERE name = 'Вкусно и Точка'), true, 400, 150, true),
    ('Суши Филадельфия', 'Лосось, сливочный сыр, огурец', 600.0, 25, 'FOOD-000005', (SELECT id FROM establishment WHERE name = 'Якитория'), false, 350, 280, true),
    ('Суши Калифорния', 'Краб, авокадо, икра тобико', 500.0, 20, 'FOOD-000006', (SELECT id FROM establishment WHERE name = 'Якитория'), false, 300, 260, true),
    ('Паста Карбонара', 'Спагетти, бекон, сливочный соус, пармезан', 400.0, 18, 'FOOD-000007', (SELECT id FROM establishment WHERE name = 'Паста и Точка'), false, 950, 350, true),
    ('Цезарь с курицей', 'Салат романо, курица, сухарики, пармезан', 350.0, 15, 'FOOD-000008', (SELECT id FROM establishment WHERE name = 'Салаты 24'), false, 450, 250, true),
    ('Том Ям', 'Тайский острый суп с креветками и кокосовым молоком', 480.0, 12, 'FOOD-000009', (SELECT id FROM establishment WHERE name = 'Тайская кухня'), false, 550, 400, true),
    ('Мороженое пломбир', 'Классическое ванильное мороженое', 120.0, 40, 'FOOD-000010', (SELECT id FROM establishment WHERE name = 'Чистая линия'), true, 250, 100, true)
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product (name, description, price, stock_quantity, sku, establishment_id, weight, calories, active) VALUES
    ('Молоко 3.2%', 'Пастеризованное цельное молоко', 85.0, 100, 'PROD-000001', (SELECT id FROM establishment WHERE name = 'Пятерочка'), 900, 580, true),
    ('Хлеб Бородинский', 'Классический ржаной хлеб с кориандром', 45.0, 60, 'PROD-000002', (SELECT id FROM establishment WHERE name = 'Перекресток'), 400, 800, true),
    ('Яйца С1', 'Куриные яйца первой категории, 10 шт', 110.0, 80, 'PROD-000003', (SELECT id FROM establishment WHERE name = 'Пятерочка'), 600, 700, true),
    ('Сыр Гауда', 'Полутвердый сыр, нарезка', 250.0, 40, 'PROD-000004', (SELECT id FROM establishment WHERE name = 'Перекресток'), 200, 750, true),
    ('Куриное филе', 'Охлажденное филе бедра', 320.0, 35, 'PROD-000005', (SELECT id FROM establishment WHERE name = 'Магнит'), 500, 900, true),
    ('Бананы', 'Спелые бананы, весовые', 90.0, 150, 'PROD-000006', (SELECT id FROM establishment WHERE name = 'Магнит'), 1000, 890, true),
    ('Кофе зерновой', 'Арабика средней обжарки', 850.0, 25, 'PROD-000007', (SELECT id FROM establishment WHERE name = 'ВкусВилл'), 250, 300, true),
    ('Шоколад молочный', 'Плитка молочного шоколада', 120.0, 75, 'PROD-000008', (SELECT id FROM establishment WHERE name = 'Пятерочка'), 90, 520, true),
    ('Вода питьевая', 'Негазированная вода 5л', 70.0, 200, 'PROD-000009', (SELECT id FROM establishment WHERE name = 'Перекресток'), 5000, 0, true),
    ('Сметана 20%', 'Сметана из натуральных сливок', 130.0, 50, 'PROD-000010', (SELECT id FROM establishment WHERE name = 'ВкусВилл'), 300, 400, true)
ON CONFLICT (sku) DO NOTHING;

INSERT INTO medicine (name, description, price, stock_quantity, sku, establishment_id, count, active) VALUES
    ('Парацетамол', 'Таблетки 500 мг, 20 шт', 45.0, 300, 'MED-000001', (SELECT id FROM establishment WHERE name = 'Аптека 36.6'),10, true),
    ('Ибупрофен', 'Таблетки 400 мг, 20 шт', 85.0, 250, 'MED-000002', (SELECT id FROM establishment WHERE name = 'Аптека 36.6'), 20, true),
    ('Активированный уголь', 'Таблетки 250 мг, 10 шт', 25.0, 400, 'MED-000003', (SELECT id FROM establishment WHERE name = 'ГорЗдрав'), 10, true),
    ('Аскорбиновая кислота', 'Драже 50 мг, 200 шт', 30.0, 150, 'MED-000004', (SELECT id FROM establishment WHERE name = 'Ригла'), 200, true),
    ('Термометр электронный', 'Измерение температуры за 10 секунд', 550.0, 40, 'MED-000005', (SELECT id FROM establishment WHERE name = 'ГорЗдрав'), 1, true),
    ('Бинт стерильный', 'Ширина 10 см, длина 5 м', 35.0, 100, 'MED-000006', (SELECT id FROM establishment WHERE name = 'Аптека 36.6'), 1, true),
    ('Спрей для носа', 'Сосудосуживающий, 15 мл', 120.0, 80, 'MED-000007', (SELECT id FROM establishment WHERE name = 'Ригла'), 1, true),
    ('Витамин D3', 'Капли 500 МЕ/мл, 10 мл', 450.0, 60, 'MED-000008', (SELECT id FROM establishment WHERE name = 'ГорЗдрав'), 1, true)
ON CONFLICT (sku) DO NOTHING;

INSERT INTO flower (name, description, price, stock_quantity, sku, establishment_id, count, active) VALUES
    ('Роза красная', 'Эквадорская роза 60 см', 150.0, 200, 'FLWR-000001', (SELECT id FROM establishment WHERE name = 'Цветочный рай'), 1, true),
    ('Роза белая', 'Эквадорская роза 50 см', 120.0, 150, 'FLWR-000002', (SELECT id FROM establishment WHERE name = 'Цветочный рай'), 1, true),
    ('Букет из 15 роз', 'Красные и белые розы в упаковке', 2000.0, 20, 'FLWR-000003', (SELECT id FROM establishment WHERE name = 'Цветы 24'), 15, true),
    ('Тюльпаны', 'Голландские тюльпаны, микс', 80.0, 300, 'FLWR-000004', (SELECT id FROM establishment WHERE name = 'Цветы 24'), 1, true),
    ('Хризантема', 'Кустовая хризантема, белая', 110.0, 100, 'FLWR-000005', (SELECT id FROM establishment WHERE name = 'Флора'), 1, true),
    ('Букет весенний', 'Тюльпаны, нарциссы, ирисы', 1500.0, 15, 'FLWR-000006', (SELECT id FROM establishment WHERE name = 'Флора'), 9, true),
    ('Орхидея', 'Орхидея Фаленопсис в горшке', 800.0, 25, 'FLWR-000007', (SELECT id FROM establishment WHERE name = 'Цветочный рай'), 1, true),
    ('Подсолнух', 'Одиночный подсолнух', 100.0, 50, 'FLWR-000008', (SELECT id FROM establishment WHERE name = 'Цветы 24'), 1, true)
ON CONFLICT (sku) DO NOTHING;

CREATE SEQUENCE IF NOT EXISTS seq_product_sku START WITH 10 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS seq_medicine_sku START WITH 8 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS seq_food_sku START WITH 10 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS seq_flower_sku START WITH 8 INCREMENT BY 1;