-- Categories
MERGE INTO categories (id, name, description, image_url) KEY(id) VALUES
(1, 'Signature Pizzas', 'Our chef''s special creations', '/images/categories/signature.jpg'),
(2, 'Classic Pizzas',   'Traditional favorites',         '/images/categories/classic.jpg'),
(3, 'Vegetarian',       'Fresh vegetable toppings',      '/images/categories/vegetarian.jpg'),
(4, 'Seafood',          'Premium seafood selections',     '/images/categories/seafood.jpg');

MERGE INTO pizzas (id, name, description, price_small, price_medium, price_large, image_url, category_id, available, featured, ingredients) KEY(id) VALUES
(1, 'Burrata',          'Fresh burrata cheese with cherry tomatoes and basil pesto',     189000, 289000, 389000, '/images/pizzas/burrata.jpg',    1, true, true,  'Burrata cheese, Cherry tomatoes, Basil pesto, Olive oil'),
(2, 'Parma Ham',        'Thin-sliced Parma ham with rocket and parmesan',                199000, 299000, 399000, '/images/pizzas/parma.jpg',      1, true, true,  'Parma ham, Rocket, Parmesan, Mozzarella'),
(3, 'Margherita',       'Classic tomato sauce, mozzarella, and fresh basil',             129000, 189000, 259000, '/images/pizzas/margherita.jpg', 2, true, false, 'Tomato sauce, Mozzarella, Fresh basil'),
(4, 'Pepperoni',        'Spicy pepperoni with mozzarella cheese',                        149000, 219000, 299000, '/images/pizzas/pepperoni.jpg',  2, true, true,  'Pepperoni, Mozzarella, Tomato sauce'),
(5, 'Quattro Formaggi', 'Four cheese blend: mozzarella, gorgonzola, parmesan, ricotta', 169000, 249000, 339000, '/images/pizzas/quattro.jpg',    2, true, false, 'Mozzarella, Gorgonzola, Parmesan, Ricotta'),
(6, 'Garden Fresh',     'Seasonal vegetables with herb-infused olive oil',               139000, 209000, 279000, '/images/pizzas/garden.jpg',     3, true, false, 'Bell peppers, Mushrooms, Onions, Olives, Artichokes'),
(7, 'Truffle Mushroom', 'Mixed mushrooms with truffle oil and parmesan',                 179000, 269000, 369000, '/images/pizzas/truffle.jpg',    3, true, true,  'Mixed mushrooms, Truffle oil, Parmesan, Garlic'),
(8, 'Seafood Delight',  'Shrimp, squid, and mussels with garlic butter',                219000, 329000, 449000, '/images/pizzas/seafood.jpg',    4, true, false, 'Shrimp, Squid, Mussels, Garlic butter'),
(9, 'Salmon & Cream',   'Smoked salmon with cream cheese and capers',                    209000, 309000, 419000, '/images/pizzas/salmon.jpg',     4, true, true,  'Smoked salmon, Cream cheese, Capers, Red onion');

ALTER TABLE pizzas     ALTER COLUMN id RESTART WITH 10;
ALTER TABLE categories ALTER COLUMN id RESTART WITH 10;

MERGE INTO users (id, email, password, full_name, phone, role, created_at) KEY(id) VALUES
(1, 'admin@pizzashop.com', '$2a$12$9A.zakH5Uh0G8HtPLNAwquomg4I9d3/vfwg1AKvrp0lzjPp/35QT.', 'Admin User', '0123456789', 'ADMIN', CURRENT_TIMESTAMP);


ALTER TABLE users ALTER COLUMN id RESTART WITH 10;

-- User PHU (dùng đăng nhập bằng khuôn mặt)
-- password: phu123 (có thể đăng nhập thủ công bằng email + password nếu cần)
MERGE INTO users (id, email, password, full_name, phone, role, created_at) KEY(id) VALUES
(2, 'phu@pizzashop.com', '$2a$10$8K1p/a0dhrxSA8kCZUFHyOdLIqCB0dJYYlXNI/4bFGNw8Hm6pJk4.', 'Nguyen Van Phu', '0909000111', 'CUSTOMER', CURRENT_TIMESTAMP);
