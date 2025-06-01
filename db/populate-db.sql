INSERT IGNORE INTO admin_table (
  admin_ID,
  admin_username,
  admin_password
) VALUES
  (1, 'admin', '69');

INSERT IGNORE INTO bread (
  bread_id,
  bread_name,
  bread_name_swedish,
  bread_description,
  bread_description_swedish,
  bread_price,
  bread_stock,
  bread_diet_restriction,
  bread_image,
  kids_size_bread
) VALUES
  (1, 'Sesame Bun', 'Sesambulle',
   'Soft sesame seed bun', 'Mjuk sesamfröbulle',
   5, 100, NULL, NULL,0),
   (2, 'Whole Wheat Bread', 'Fullkornsbröd',
   'Healthy whole grain bread', 'Hälsosamt fullkornsbröd',
   6, 80, 'Vegan',NULL, 0),
   
  (3, 'Ciabatta Roll', 'Ciabattarulle',
   'Italian-style white bread roll', 'Italiensk stil vit brödrulle',
   7, 60, NULL, NULL,0),
   
  (4, 'Gluten-Free Bun', 'Glutenfri bulle',
   'Soft gluten-free hamburger bun', 'Mjuk glutenfri hamburgarbulle',
   6, 40, 'Gluten-Free', NULL,0),
   
  (5, 'Mini Brioche', 'Mini Brioche',
   'Small, buttery bun perfect for kids', 'Liten, smörig bulle perfekt för barn',
   4, 50, NULL, NULL,1);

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
   'Beef patty, lettuce, and tomato', 'Nötkött, sallad, och tomat',
   50, 20, NULL, 0, '/images/burgers/classic_burger.png'),
  (2, 3, 'Cheese Burger', 'Ostburgare',
   'Beef and cheddar', 'Nötkött och cheddar',
   55, 15, NULL, 0, '/images/burgers/cheese_burger.png'),
  (3, 1, 'Bacon Burger', 'Baconburgare',
  'Beef, bacon, and BBQ sauce', 'Nötkött, bacon, och BBQ-sås',
   60, 10, NULL, 0, '/images/burgers/bacon_burger.png');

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
   20, NULL, 30, 'M', '/images/fries/regular_fries.png'),
  (2, 'Large Fries', 'Stora Pommes',
   'Bigger portion', 'Större portion',
   25, NULL, 25, 'L', '/images/fries/large_fries.png');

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
   15, NULL, 50,
   'Classic Coke', '330 ml', 'Klassisk Coke',
   '/images/drinks/coca_cola.png'),
  (2, 'Fanta',     'Fanta',
   14, NULL, 40,
   'Orange soda', '330 ml', 'Apelsinsoda',
   '/images/drinks/fanta.png'),
  (3, 'Sprite',     'Sprite',
   14, NULL, 45,
   'Lemon-lime soda', '330 ml', 'Citron-lime soda',
   '/images/drinks/sprite.png');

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
   'Burger, fries, and a drink', 'Burgare, pommes, och en dryck',
   NULL, 75, 15, 1, '/images/meals/happy-meal.png'),
  (2, 'Family Meal', 'Familjemåltid',
   '2 burgers, fries, and 2 drinks', '2 burgare, pommes, och 2 drycker',
   NULL, 140, 10, 0, '/images/meals/family-meal.png'),
  (3, 'Juggernaut Meal', 'Långtradaremåltid',
   '5 burgers, cheesy fries, and 4 drinks', '5 burgare, ostiga pommes, and 4 drycker',
   NULL, 69420, 1, 0, '/images/meals/family-meal.png');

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
   30, 40, NULL, '6-pack', '/images/nuggets/chicken_nuggets.png'),
  (2, 'Spicy Nuggets',   'Starka Nuggets',
   'Hot and crispy', 'Starka och krispiga',
   32, 35, NULL, '6-pack', '/images/nuggets/spicy_nuggets.png');

INSERT IGNORE INTO dessert (
  dessert_id,
  dessert_name,
  dessert_name_swedish,
  dessert_description,
  dessert_description_swedish,
  dessert_price,
  dessert_stock,
  dessert_diet_restriction,
  dessert_image
) VALUES
  (1, 'Mango Ice Cream', 'Mangoglass',
   '2 scoops of ice cream made from sweet Brazilian mangos.',
   '2 kulor glass gjord på söta brasilianska mango.',
   20, 100, NULL, '/images/dessert/mango-ice-cream.png');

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
   5, 100, NULL, '/images/sauce/bbq_sauce.png'),
  (2, 'Ketchup',   'Ketchup',
   'Tomato ketchup',      'Tomatketchup',
   4, 120, NULL, '/images/sauce/ketchup.png'),
  (3, 'Mayonnaise','Majonnäs',
   'Creamy mayo',         'Krämig majonnäs',
   5, 110, NULL, '/images/sauce/mayo.png');

INSERT IGNORE INTO translations (
  en_name,
  sv_name
) VALUES
  ('Back', 'Tillbaka'),
  ('Home', 'Hem'),
  ('Dine In', 'Ät på plats'),
  ('Kiosk', 'Kiosken'),
  ('Search', 'Söka'),
  ('Takeout', 'Ta med'),
  ('Welcome to Le Guin’s Burgers!',
   'Välkommen till Le Guins Burgare!'),
  ('Burger Menu', 'Burgarmeny'),
  ('Drinks Menu', 'Dryckesmeny'),
  ('Fries Menu', 'Pommesmeny'),
  ('Dessert Menu', 'Dessertmeny'),
  ('Meal Menu', 'Måltidsmeny'),
  ('Nuggets Menu', 'Nuggetsmeny'),
  ('Sauce Menu', 'Såsmeny'),
  ('Burgers', 'Burgare'),
  ('Drinks', 'Drycker'),
  ('Fries', 'Pommes'),
  ('Dessert', 'Efterrätt'),
  ('Desserts', 'Efterrätter'),
  ('Meal', 'Måltid'),
  ('Meals', 'Måltider'),
  ('Nuggets', 'Nuggets'),
  ('Burger', 'Burgare'),
  ('Sauce', 'Sås'),
  ('Sauces', 'Såser'),
  ('Menu Categories', 'Menykategorier'),
  ('Help Requested', 'Hjälp begärd'),
  ('Add to cart', 'Lägg till i varukorgen'),
  ('Details for ‘%s’', 'Detaljer för ”%s”'),
  ('Price: %,d kr', 'Pris: %,d kr'),
  ('Dietary Restrictions: %s', 'Kostrestriktioner: %s'),
  ('Stock: %,d', 'Stock: %,d'),
  ('Description: %s', 'Beskrivning: %s'),
  ('Add to Cart', 'Lägg i varukorgen'),
  ('Added to Cart!', 'Tallagd i varukorgen!'),
  ('View Cart', 'Visa varukorgen'),
  ('Cart', 'Varukorgen'),
  ('Final Price', 'Slutpris'),
  ('%,d', '%,d'),
  ('%,d kr', '%,d kr'),
  ('Coupon', 'Kupong'),
  ('Checkout', 'Kassa'),
  ('Modify', 'Ändra'),
  ('Admin', 'Admin'),
  ('Card', 'Kort'),
  ('Cash', 'Kontanter'),
  ('Estimated Time: %d min', 'Beräknad tid: %d min'),
  ('Order #: %04d', 'Ordernummer: %04d'),
  ('Thank you! Please pay at the counter.',
   'Tack! Vänligen betala vid disken.'),
  ('Thank you! Follow the instructions on the terminal.',
   'Tack! Följ instruktionerna på terminalen.'),
  ('Total: %,d kr', 'Totalt: %,d kr'),
  ('Total Price: %,d kr', 'Totalpris: %,d kr'),
  ('Order Summary', 'Ordersammanfattning'),
  ('We don’t compete, we complete!', 'Vi tävlar ej, vi fullföljer!'),
  ('A staff member has been notified and will assist you shortly.',
   'En medarbetare har blivit informerad och kommer att hjälpa dig inom kort.'),
  ('© 2025 Le Guin’s Burgers. All rights reserved.',
   '© 2025 Le Guins Burgare. Alla rättigheter förbehållna.');
  INSERT IGNORE INTO vegetable (
  vegetable_id,
  vegetable_name,
  vegetable_name_swedish,
  vegetable_description,
  vegetable_description_swedish,
  vegetable_price,
  vegetable_stock,
  vegetable_diet_restriction,
  vegetable_image
) VALUES
  (1, 'Lettuce', 'Sallad',
   'Fresh green lettuce leaves', 'Färska gröna salladsblad',
   1, 200, 'Vegan', NULL),

  (2, 'Tomato', 'Tomat',
   'Juicy tomato slices', 'Saftiga tomatskivor',
   1, 180, 'Vegan', NULL),

  (3, 'Red Onion', 'Rödlök',
   'Crisp red onion rings', 'Krispiga rödlöksringar',
   1, 150, 'Vegan', NULL),

  (4, 'Pickles', 'Inlagd gurka',
   'Tangy pickle slices', 'Syrliga gurkskivor',
   1, 170, 'Vegan', NULL),

  (5, 'Grilled Mushrooms', 'Grillade champinjoner',
   'Savory grilled mushrooms', 'Smakrika grillade champinjoner',
   2, 100, 'Vegan', NULL);
   
INSERT IGNORE INTO meat (
  meat_id,
  meat_name,
  meat_name_swedish,
  meat_description,
  meat_description_swedish,
  meat_price,
  meat_stock,
  meat_diet_restriction,
  meat_image,
  kids_size_meat
) VALUES
  (1, 'Beef Patty', 'Nötfärsbiff',
   'Classic grilled beef patty', 'Klassisk grillad nötfärsbiff',
   6, 120, 'None', NULL,0),

  (2, 'Chicken Breast', 'Kycklingbröst',
   'Grilled chicken breast filet', 'Grillad kycklingbröstfilé',
   6, 100, 'None', NULL,0),

  (3, 'Pulled Pork', 'Pulled pork',
   'Slow-cooked pulled pork', 'Långkokt pulled pork',
   7, 80, 'None', NULL,0),

  (4, 'Plant-Based Patty', 'Växtbaserad biff',
   'Vegan-friendly plant-based meat alternative', 'Växtbaserat köttalternativ för veganer',
   7, 90, 'Vegan', NULL,0),

  (5, 'Bacon', 'Bacon',
   'Crispy smoked bacon strips', 'Krispiga rökta baconstrimlor',
   2, 150, 'None',NULL,0);
   
INSERT IGNORE INTO burger_meat (
  burger_id,
  meat_id,
  burger_meat_count
) VALUES
  -- Classic Burger: 1 Beef Patty
  (1, 1, 1),

  -- Cheese Burger: 1 Beef Patty
  (2, 1, 1),

  -- Bacon Burger: 1 Beef Patty + 1 Bacon
  (3, 1, 1),
  (3, 5, 1);

INSERT IGNORE INTO burger_vegetable (
  burger_id,
  vegetable_id,
  burger_vegetable_count
) VALUES
  -- Classic Burger
  (1, 1, 1),  -- Lettuce
  (1, 2, 1),  -- Tomato

  -- Cheese Burger
  (2, 1, 1),  -- Lettuce
  (2, 2, 1),  -- Tomato
  (2, 3, 1),  -- Red Onion

  -- Bacon Burger
  (3, 2, 2),  -- Tomatoes
  (3, 5, 3);  -- Grilled Mushrooms

INSERT IGNORE INTO burger_sauce (
  burger_id,
  sauce_id,
  burger_sauce_count
) VALUES
  -- Classic Burger
  (1, 2, 1),  -- Ketchup
  (1, 3, 1),  -- Mayonnaise

  -- Cheese Burger
  (2, 2, 1),  -- Ketchup

  -- Bacon Burger
  (3, 1, 2)  -- BBQ Sauce

   