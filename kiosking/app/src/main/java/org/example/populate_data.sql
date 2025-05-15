USE mydb;

-- 1. admin_table
INSERT IGNORE INTO admin_table (admin_ID, admin_username, admin_password) VALUES
                                                                              (1, 'admin1', 'password1'),
                                                                              (2, 'admin2', 'password2');
-- 1) Buns
INSERT IGNORE INTO bread (
    bread_id,
    bread_name,
    bread_name_swedish,
    bread_description,
    bread_description_swedish,  -- correct name
    bread_price,
    bread_stock,
    bread_diet_restriction,
    kids_size_bread
) VALUES
    (1, 'Sesame Bun', 'Sesambulle',
     'Soft sesame seed bun', 'Mjuk sesamfröbulle',
     5.00, 100, NULL, 0);

-- 2) Burgers
INSERT IGNORE INTO burger (
    burger_id,
    bread_id,
    burger_name,
    burger_name_swedish,
    burger_description,
    burger_description_swedish,
    burger_price,
    burger_stock,
    burger_diet_restriction,
    kids_size_burger,
    burger_image
) VALUES
      (1, 1, 'Classic Burger', 'Klassisk Burgare',
       'Beef patty, lettuce, tomato', 'Nötkött, sallad, tomat',
       50.00, 20, NULL, 0, '/images/burgers/classic_burger.png'),
      (2, 1, 'Cheese Burger', 'Ostburgare',
       'Beef & cheddar', 'Nötkött & cheddar',
       55.00, 15, NULL, 0, '/images/burgers/cheese_burger.png'),
      (3, 1, 'Bacon Burger', 'Baconburgare',
       'Beef, bacon & BBQ', 'Nötkött, bacon & BBQ',
       60.00, 10, NULL, 0, '/images/burgers/bacon_burger.png');

-- 3) Fries
INSERT IGNORE INTO fries (
    fries_id,
    fries_name,
    fries_name_swedish,
    fries_description,
    fries_description_swedish,
    fries_price,
    fries_diet_restriction,
    fries_stock,
    fries_size,
    fries_image
) VALUES
      (1, 'Regular Fries', 'Vanliga Pommes',
       'Crispy golden fries', 'Krispiga gyllene pommes',
       20.00, NULL, 30, 'M', '/images/fries/regular_fries.png'),
      (2, 'Large Fries', 'Stora Pommes',
       'Bigger portion', 'Större portion',
       25.00, NULL, 25, 'L', '/images/fries/large_fries.png');

-- 4) Drinks
INSERT IGNORE INTO drink (
    drink_id,
    drink_name,
    drink_name_swedish,
    drink_price,
    drink_diet_restriction,
    drink_stock,
    drink_description,
    drink_size,
    drink_description_swedish,
    drink_image
) VALUES
      (1, 'Coca-Cola',  'Coca-Cola',
       15.00, NULL, 50,
       'Classic Coke', '330', 'Klassisk Coke',
       '/images/drinks/coca_cola.png'),
      (2, 'Fanta',      'Fanta',
       14.00, NULL, 40,
       'Orange soda', '330', 'Apelsinsoda',
       '/images/drinks/fanta.png'),
      (3, 'Sprite',     'Sprite',
       14.00, NULL, 45,
       'Lemon-lime soda', '330', 'Citron-lime soda',
       '/images/drinks/sprite.png');

-- 5) Meals
INSERT IGNORE INTO meal (
    meal_id,
    meal_name,
    meal_name_swedish,
    meal_description,
    meal_description_swedish,
    meal_diet_restriction,
    meal_price,
    meal_stock,
    kids_size_meal,
    meal_image
) VALUES
      (1, 'Happy Meal',  'Lycklig Måltid',
       'Burger, fries & drink', 'Burgare, pommes & dryck',
       NULL, 75.00, 15, 1, '/images/meals/happy_meal.png'),
      (2, 'Family Meal', 'Familjemåltid',
       '2 burgers, fries & 2 drinks', '2 burgare, pommes & 2 drycker',
       NULL, 140.00, 10, 0, '/images/meals/family_meal.png'),
      (3, 'Juggernaut Meal', 'Långtradaremåltid',
       '5 burgers, cheesy fries, & 4 drinks', '5 burgare, ostiga pommes, 4 drycker',
       NULL, 69420, 1, 0, '/images/meals/family_meal.png');

-- 6) Nuggets
INSERT IGNORE INTO nugget (
    nugget_id,
    nugget_name,
    nugget_name_swedish,
    nugget_description,
    nugget_description_swedish,
    nugget_price,
    nugget_stock,
    nugget_diet_restriction,
    nugget_size,
    nugget_image
) VALUES
      (1, 'Chicken Nuggets', 'Kycklingnuggets',
       'Breaded chicken pieces', 'Panerade kycklingbitar',
       30.00, 40, NULL, '6-pack', '/images/nuggets/chicken_nuggets.png'),
      (2, 'Spicy Nuggets',   'Starka Nuggets',
       'Hot & crispy', 'Starka och krispiga',
       32.00, 35, NULL, '6-pack', '/images/nuggets/spicy_nuggets.png');

-- 7) Sauces
INSERT IGNORE INTO sauce (
    sauce_id,
    sauce_name,
    sauce_name_swedish,
    sauce_description,
    sauce_description_swedish,
    sauce_price,
    sauce_stock,
    sauce_diet_restriction,
    sauce_image
) VALUES
      (1, 'BBQ Sauce', 'BBQ-sås',
       'Sweet barbecue sauce', 'Söt barbecuesås',
       5.00, 100, NULL, '/images/sauce/bbq_sauce.png'),
      (2, 'Ketchup',   'Ketchup',
       'Tomato ketchup',      'Tomatketchup',
       4.00, 120, NULL, '/images/sauce/ketchup.png'),
      (3, 'Mayonnaise','Majonnäs',
       'Creamy mayo',         'Krämig majonnäs',
       5.00, 110, NULL, '/images/sauce/mayo.png');

-- 8) Translations
INSERT IGNORE INTO translations (
    en_name,
    sv_name
) VALUES
      ('Back', 'Tillbaka'),
      ('Dine In', 'Ät på plats'),
      ('Kiosk', 'Kiosken'),
      ('Search', 'Söka'),
      ('Takeout', 'Ta med'),
      ('Welcome to Le Guin’s Burgers!', 'Välkommen till Le Guins Burgarna!'),
      ('Burger Menu', 'Burgarmeny'),
      ('Drinks Menu', 'Dryckesmeny'),
      ('Fries Menu', 'Pommesmeny'),
      ('Dessert Menu', 'Dessertmeny'),
      ('Meal Menu', 'Måltidsmeny'),
      ('Nuggets Menu', 'Nuggetsmeny'),
      ('Sauce Menu', 'Såsmeny'),
      ('© 2025 Le Guin’s Burgers. All rights reserved.',
       '© 2025 Le Guins Burgarna. Alla rättigheter förbehållna.');
