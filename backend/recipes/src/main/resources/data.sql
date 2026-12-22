-- Local development sample data.
-- Hibernate recreates all mapped application tables on every backend startup.
-- Spring Boot runs this script after Hibernate creates the schema.
-- All demo data is restored on every startup; local changes are lost.
-- Recipe ownership: Hornet (6), Shakra (5), HollowKnight (2).
BEGIN;

-- User roles
INSERT INTO roles (name)
VALUES ('ROLE_USER'), ('ROLE_ADMIN')
    ON CONFLICT (name) DO NOTHING;

-- Demo accounts (local development only)
-- Password for all three accounts: 1234567
INSERT INTO app_users (
    username, email, password, enabled, last_password_reset_date,
    profile_picture_url, region, region_latitude, region_longitude, biography
)
VALUES
    ('Hornet', 'hornet@silk.com',
     '$2y$10$9Yqj0XoccgFI8UDQgsBms.PWM5GxC99Mqmz8/AEDIBvOJbTlc/YI.',
     TRUE, CURRENT_TIMESTAMP, '/profile_photos/avatar_one.gif',
     'Novi Sad, Vojvodina, Serbia', 45.255134, 19.845176,
     '"You stand before something that refuses to kneel."'),
    ('HollowKnight', 'hollowknight@silk.com',
     '$2y$10$9Yqj0XoccgFI8UDQgsBms.PWM5GxC99Mqmz8/AEDIBvOJbTlc/YI.',
     TRUE, CURRENT_TIMESTAMP, '/profile_photos/hollow_knight.jpg',
     'Hallownest', NULL, NULL, NULL),
    ('Shakra', 'shakra@silk.com',
     '$2y$10$9Yqj0XoccgFI8UDQgsBms.PWM5GxC99Mqmz8/AEDIBvOJbTlc/YI.',
     TRUE, CURRENT_TIMESTAMP, '/profile_photos/shakra.jpg',
     'Pharloom', NULL, NULL, NULL)
    ON CONFLICT (username) DO NOTHING;

-- Standard user role for all demo accounts
INSERT INTO user_role (user_id, role_id)
SELECT u.id, r.id
FROM app_users u
         CROSS JOIN roles r
WHERE u.username IN ('Hornet', 'HollowKnight', 'Shakra')
  AND u.enabled = TRUE
  AND r.name = 'ROLE_USER'
  AND NOT EXISTS (
    SELECT 1 FROM user_role ur
    WHERE ur.user_id = u.id AND ur.role_id = r.id
);

-- Predefined administrator
INSERT INTO user_role (user_id, role_id)
SELECT u.id, r.id
FROM app_users u
         CROSS JOIN roles r
WHERE u.username = 'Hornet'
  AND u.enabled = TRUE
  AND r.name = 'ROLE_ADMIN'
  AND NOT EXISTS (
    SELECT 1 FROM user_role ur
    WHERE ur.user_id = u.id AND ur.role_id = r.id
);

-- Meal types
INSERT INTO meal_types (name)
VALUES ('Breakfast'), ('Lunch'), ('Dinner'), ('Snack')
    ON CONFLICT (name) DO NOTHING;

-- Dish types
INSERT INTO dish_types (name)
VALUES ('Soup'), ('Main Course'), ('Salad'), ('Dessert'), ('Sandwich')
    ON CONFLICT (name) DO NOTHING;

-- Dietary types
INSERT INTO dietary_types (name)
VALUES ('Regular'), ('Vegetarian'), ('Vegan')
    ON CONFLICT (name) DO NOTHING;

-- Ingredient categories
INSERT INTO ingredient_categories (name)
VALUES ('Vegetables'), ('Fruits'), ('Meat'), ('Dairy'), ('Grains')
    ON CONFLICT (name) DO NOTHING;

-- Allergens
INSERT INTO allergens (name)
VALUES ('Milk'), ('Eggs'), ('Peanuts'), ('Wheat'), ('Soy')
    ON CONFLICT (name) DO NOTHING;

-- Recipe 1: Tomato Soup
INSERT INTO recipes (
    name, description, author_id, meal_type_id, dish_type_id,
    dietary_type_id, servings, preparation_time,
    main_photo_url, creation_date, origin_story
)
SELECT
    'Tomato Soup', 'Simple homemade tomato soup',
    u.id, mt.id, dt.id, diet.id,
    4, 30, '/recipe_photos/tomato_soup.jpg',
    TIMESTAMP '2026-08-10 12:00:00', NULL
FROM app_users u
         JOIN meal_types mt ON mt.name = 'Lunch'
         JOIN dish_types dt ON dt.name = 'Soup'
         JOIN dietary_types diet ON diet.name = 'Vegan'
WHERE u.username = 'Hornet'
  AND NOT EXISTS (
    SELECT 1 FROM recipes r
    WHERE r.name = 'Tomato Soup' AND r.author_id = u.id
);

-- Recipe 2: Vegetable Pasta
INSERT INTO recipes (
    name, description, author_id, meal_type_id, dish_type_id,
    dietary_type_id, servings, preparation_time,
    main_photo_url, creation_date, origin_story
)
SELECT
    'Vegetable Pasta', 'Pasta with fresh vegetables',
    u.id, mt.id, dt.id, diet.id,
    2, 25, '/recipe_photos/vegetable_pasta.jpg',
    TIMESTAMP '2026-08-30 12:00:00', NULL
FROM app_users u
         JOIN meal_types mt ON mt.name = 'Dinner'
         JOIN dish_types dt ON dt.name = 'Main Course'
         JOIN dietary_types diet ON diet.name = 'Vegetarian'
WHERE u.username = 'Hornet'
  AND NOT EXISTS (
    SELECT 1 FROM recipes r
    WHERE r.name = 'Vegetable Pasta' AND r.author_id = u.id
);

-- Recipe 3: Chicken and Rice
INSERT INTO recipes (
    name, description, author_id, meal_type_id, dish_type_id,
    dietary_type_id, servings, preparation_time,
    main_photo_url, creation_date, origin_story
)
SELECT
    'Chicken and Rice', 'Chicken served with cooked rice',
    u.id, mt.id, dt.id, diet.id,
    3, 45, '/recipe_photos/chicken_rice.jpg',
    TIMESTAMP '2026-07-25 12:00:00', NULL
FROM app_users u
         JOIN meal_types mt ON mt.name = 'Lunch'
         JOIN dish_types dt ON dt.name = 'Main Course'
         JOIN dietary_types diet ON diet.name = 'Regular'
WHERE u.username = 'HollowKnight'
  AND NOT EXISTS (
    SELECT 1 FROM recipes r
    WHERE r.name = 'Chicken and Rice' AND r.author_id = u.id
);

-- Recipe 4: Fruit Salad
INSERT INTO recipes (
    name, description, author_id, meal_type_id, dish_type_id,
    dietary_type_id, servings, preparation_time,
    main_photo_url, creation_date, origin_story
)
SELECT
    'Fruit Salad', 'Fresh mixed seasonal fruits',
    u.id, mt.id, dt.id, diet.id,
    2, 10, '/recipe_photos/fruit_salad.jpg',
    TIMESTAMP '2026-09-04 12:00:00', NULL
FROM app_users u
         JOIN meal_types mt ON mt.name = 'Snack'
         JOIN dish_types dt ON dt.name = 'Salad'
         JOIN dietary_types diet ON diet.name = 'Vegan'
WHERE u.username = 'HollowKnight'
  AND NOT EXISTS (
    SELECT 1 FROM recipes r
    WHERE r.name = 'Fruit Salad' AND r.author_id = u.id
);

-- Recipe 5: Banana Pancakes
INSERT INTO recipes (
    name, description, author_id, meal_type_id, dish_type_id,
    dietary_type_id, servings, preparation_time,
    main_photo_url, creation_date, origin_story
)
SELECT
    'Banana Pancakes', 'Homemade pancakes with bananas',
    u.id, mt.id, dt.id, diet.id,
    4, 20, '/recipe_photos/banana_pancakes.jpg',
    TIMESTAMP '2026-09-15 12:00:00', NULL
FROM app_users u
         JOIN meal_types mt ON mt.name = 'Breakfast'
         JOIN dish_types dt ON dt.name = 'Dessert'
         JOIN dietary_types diet ON diet.name = 'Vegetarian'
WHERE u.username = 'Hornet'
  AND NOT EXISTS (
    SELECT 1 FROM recipes r
    WHERE r.name = 'Banana Pancakes' AND r.author_id = u.id
);

-- Additional demo recipes for homepage pagination
INSERT INTO recipes (
    name, description, author_id, meal_type_id, dish_type_id,
    dietary_type_id, servings, preparation_time, creation_date
)
SELECT sample.recipe_name, sample.description, author.id, meal.id, dish.id,
       diet.id, sample.servings, sample.preparation_time, sample.creation_date
FROM (VALUES
          ('Tomato Rice', 'Shakra', 'Rice cooked with tomato and onion',
           'Lunch', 'Main Course', 'Vegan', 2, 25, TIMESTAMP '2026-09-20 12:00:00'),
          ('Chicken Pasta', 'Shakra', 'Pasta with chicken and onion',
           'Dinner', 'Main Course', 'Regular', 3, 30, TIMESTAMP '2026-09-24 12:00:00'),
          ('Creamy Tomato Pasta', 'Shakra', 'Pasta in a creamy tomato sauce',
           'Dinner', 'Main Course', 'Vegetarian', 2, 25, TIMESTAMP '2026-09-28 12:00:00'),
          ('Apple and Banana Bowl', 'Shakra', 'Sliced apple and banana served with milk',
           'Breakfast', 'Salad', 'Vegetarian', 1, 10, TIMESTAMP '2026-10-02 12:00:00'),
          ('Tomato and Onion Salad', 'Shakra', 'Fresh sliced tomato and onion',
           'Lunch', 'Salad', 'Vegan', 2, 10, TIMESTAMP '2026-10-06 12:00:00'),
          ('Apple Pancakes', 'Hornet', 'Pancakes made with sliced apples',
           'Breakfast', 'Dessert', 'Vegetarian', 3, 25, TIMESTAMP '2026-10-10 12:00:00'),
          ('Pariser Sandwich', 'Hornet', 'Bread with sliced Pariser sausage and cheese',
           'Lunch', 'Sandwich', 'Regular', 1, 5, TIMESTAMP '2026-10-14 12:00:00')
     ) AS sample(recipe_name, author_name, description, meal_type, dish_type, dietary_type,
                 servings, preparation_time, creation_date)
         JOIN meal_types meal ON meal.name = sample.meal_type
         JOIN dish_types dish ON dish.name = sample.dish_type
         JOIN dietary_types diet ON diet.name = sample.dietary_type
         JOIN app_users author ON author.username = sample.author_name
WHERE NOT EXISTS (
    SELECT 1
    FROM recipes existing
    WHERE existing.name = sample.recipe_name
      AND existing.author_id = author.id
);

-- Recipe 13: Silken Muffin
INSERT INTO recipes (
    name, description, author_id, meal_type_id, dish_type_id,
    dietary_type_id, servings, preparation_time,
    main_photo_url, creation_date, origin, origin_country,
    origin_region, origin_city, origin_latitude, origin_longitude,
    origin_story
)
SELECT
    'Silken Muffin',
    'A scarlet silk-inspired muffin worthy of Hornet herself.',
    author.id, meal.id, dish.id, diet.id,
    6, 60, '/recipe_photos/silken_muffin.jpg',
    TIMESTAMP '2026-11-28 12:00:00',
    'Kyoto, Kyoto Prefecture, Japan',
    'Japan',
    'Kyoto Prefecture',
    'Kyoto',
    35.011575,
    135.768144,
    NULL
FROM app_users author
         JOIN meal_types meal ON meal.name = 'Snack'
         JOIN dish_types dish ON dish.name = 'Dessert'
         JOIN dietary_types diet ON diet.name = 'Vegan'
WHERE author.username = 'Hornet'
  AND NOT EXISTS (
    SELECT 1 FROM recipes existing
    WHERE existing.name = 'Silken Muffin'
      AND existing.author_id = author.id
);

-- Recent ratings determine the ranking. Older ratings exercise the cutoff.
INSERT INTO ratings (recipe_id, user_id, rating_value, created_at, updated_at)
SELECT recipe.id,
       reviewer.id,
       sample.score,
       LOCALTIMESTAMP - sample.days_ago * INTERVAL '1 day',
    LOCALTIMESTAMP - sample.days_ago * INTERVAL '1 day'
FROM (VALUES
    ('Banana Pancakes', 'Hornet', 'HollowKnight', 3, 7),
    ('Banana Pancakes', 'Hornet', 'Shakra', 5, 45),
    ('Vegetable Pasta', 'Hornet', 'HollowKnight', 3, 14),
    ('Vegetable Pasta', 'Hornet', 'Shakra', 4, 3),
    ('Tomato Soup', 'Hornet', 'HollowKnight', 5, 45),
    ('Tomato Rice', 'Shakra', 'HollowKnight', 4, 12),
    ('Chicken Pasta', 'Shakra', 'HollowKnight', 5,  9),
    ('Creamy Tomato Pasta', 'Shakra', 'HollowKnight', 4,  7),
    ('Apple and Banana Bowl', 'Shakra', 'HollowKnight', 3,  5),
    ('Tomato and Onion Salad', 'Shakra', 'HollowKnight', 4,  4),
    ('Apple Pancakes', 'Hornet', 'HollowKnight', 5,  2),
    ('Silken Muffin', 'Hornet', 'HollowKnight', 5, 0)
    ) AS sample(recipe_name, author_name, reviewer_name, score, days_ago)
    JOIN app_users reviewer ON reviewer.username = sample.reviewer_name
    JOIN recipes recipe ON recipe.name = sample.recipe_name
    JOIN app_users author ON author.id = recipe.author_id
    AND author.username = sample.author_name
    ON CONFLICT (recipe_id, user_id) DO NOTHING;

-- Measurement units
INSERT INTO measurement_units (name, abbreviation)
VALUES ('Gram', 'g'),
       ('Milliliter', 'ml'),
       ('Piece', 'pcs')
    ON CONFLICT (abbreviation) DO NOTHING;

-- Category for salt and other seasonings
INSERT INTO ingredient_categories (name)
VALUES ('Spices')
    ON CONFLICT (name) DO NOTHING;

-- Shared ingredient catalog
INSERT INTO ingredients (name, category_id, default_unit_id, kind)
SELECT sample.ingredient_name, category.id, unit.id, 'GENERIC'
FROM (VALUES
          ('Tomato',      'Vegetables', 'g'),
          ('Onion',       'Vegetables', 'pcs'),
          ('Salt',        'Spices',     'g'),
          ('Pasta',       'Grains',     'g'),
          ('Chicken',     'Meat',       'g'),
          ('Rice',        'Grains',     'g'),
          ('Banana',      'Fruits',     'pcs'),
          ('Apple',       'Fruits',     'pcs'),
          ('Wheat Flour', 'Grains',     'g'),
          ('Milk',        'Dairy',      'ml'),
          ('Bread',   'Grains', 'g'),
          ('Pariser', 'Meat',   'g'),
          ('Cheese',  'Dairy', 'g')
     ) AS sample(ingredient_name, category_name, unit_abbreviation)
         JOIN ingredient_categories category ON category.name = sample.category_name
         JOIN measurement_units unit ON unit.abbreviation = sample.unit_abbreviation
WHERE NOT EXISTS (
    SELECT 1
    FROM ingredients existing
    WHERE existing.name = sample.ingredient_name
      AND existing.kind = 'GENERIC'
);


-- Reset the seed history, which is managed by SQL rather than Hibernate.
DROP TABLE IF EXISTS app_seed_history;

CREATE TABLE IF NOT EXISTS app_seed_history (
                                                seed_key VARCHAR(255) PRIMARY KEY
    );

-- Initial allergen associations for demo ingredients
WITH first_run AS (
INSERT INTO app_seed_history (seed_key)
VALUES ('ingredient-allergens-demo-v1')
ON CONFLICT (seed_key) DO NOTHING
    RETURNING seed_key
    )
INSERT INTO ingredient_allergens (ingredient_id, allergen_id)
SELECT ingredient.id, allergen.id
FROM (VALUES
          ('Milk',        'Milk'),
          ('Cheese',      'Milk'),
          ('Wheat Flour', 'Wheat'),
          ('Bread',       'Wheat'),
          ('Pasta',       'Wheat')
     ) AS sample(ingredient_name, allergen_name)
         JOIN ingredients ingredient
              ON ingredient.name = sample.ingredient_name
                  AND ingredient.kind = 'GENERIC'
         JOIN allergens allergen
              ON allergen.name = sample.allergen_name
WHERE EXISTS (SELECT 1 FROM first_run)
    ON CONFLICT DO NOTHING;


-- Ingredients for the demo recipes
INSERT INTO recipe_ingredients (
    recipe_id, ingredient_id, quantity, unit_id, ingredient_position
)
SELECT recipe.id, ingredient.id, sample.quantity, unit.id, sample.list_position
FROM (VALUES
          ('Tomato Soup', 'Hornet',       'Tomato',      500, 'g',   1),
          ('Tomato Soup', 'Hornet',       'Onion',         1, 'pcs', 2),
          ('Tomato Soup', 'Hornet',       'Salt',        NULL, NULL, 3),

          ('Vegetable Pasta', 'Hornet',   'Pasta',       200, 'g',   1),
          ('Vegetable Pasta', 'Hornet',   'Tomato',      200, 'g',   2),
          ('Vegetable Pasta', 'Hornet',   'Onion',         1, 'pcs', 3),
          ('Vegetable Pasta', 'Hornet',   'Salt',        NULL, NULL, 4),

          ('Chicken and Rice', 'HollowKnight',  'Chicken',     300, 'g',   1),
          ('Chicken and Rice', 'HollowKnight',  'Rice',        200, 'g',   2),
          ('Chicken and Rice', 'HollowKnight',  'Onion',         1, 'pcs', 3),
          ('Chicken and Rice', 'HollowKnight',  'Salt',        NULL, NULL, 4),

          ('Fruit Salad', 'HollowKnight',       'Banana',        2, 'pcs', 1),
          ('Fruit Salad', 'HollowKnight',       'Apple',         1, 'pcs', 2),

          ('Banana Pancakes', 'Hornet',   'Banana',      1.5, 'pcs', 1),
          ('Banana Pancakes', 'Hornet',   'Wheat Flour', 150, 'g',   2),
          ('Banana Pancakes', 'Hornet',   'Milk',        175, 'ml',  3),

          ('Tomato Rice', 'Shakra',            'Rice',        150, 'g',   1),
          ('Tomato Rice', 'Shakra',            'Tomato',      250, 'g',   2),
          ('Tomato Rice', 'Shakra',            'Onion',         1, 'pcs', 3),
          ('Tomato Rice', 'Shakra',            'Salt',        NULL, NULL, 4),

          ('Chicken Pasta', 'Shakra',          'Pasta',       250, 'g',   1),
          ('Chicken Pasta', 'Shakra',          'Chicken',     300, 'g',   2),
          ('Chicken Pasta', 'Shakra',          'Onion',         1, 'pcs', 3),

          ('Creamy Tomato Pasta', 'Shakra',    'Pasta',       200, 'g',   1),
          ('Creamy Tomato Pasta', 'Shakra',    'Tomato',      200, 'g',   2),
          ('Creamy Tomato Pasta', 'Shakra',    'Milk',        150, 'ml',  3),

          ('Apple and Banana Bowl', 'Shakra',  'Apple',         1, 'pcs', 1),
          ('Apple and Banana Bowl', 'Shakra',  'Banana',        1, 'pcs', 2),
          ('Apple and Banana Bowl', 'Shakra',  'Milk',        100, 'ml',  3),

          ('Tomato and Onion Salad', 'Shakra', 'Tomato',      300, 'g',   1),
          ('Tomato and Onion Salad', 'Shakra', 'Onion',       0.5, 'pcs', 2),

          ('Apple Pancakes', 'Hornet',         'Apple',         2, 'pcs', 1),
          ('Apple Pancakes', 'Hornet',         'Wheat Flour',  180, 'g',   2),
          ('Apple Pancakes', 'Hornet',         'Milk',        200, 'ml',  3),

          ('Pariser Sandwich', 'Hornet', 'Bread',   80, 'g', 1),
          ('Pariser Sandwich', 'Hornet', 'Pariser', 60, 'g', 2),
          ('Pariser Sandwich', 'Hornet', 'Cheese',  40, 'g', 3)
     ) AS sample(recipe_name, author_name, ingredient_name, quantity, unit_abbreviation, list_position)
         JOIN recipes recipe ON recipe.name = sample.recipe_name
         JOIN app_users author ON author.id = recipe.author_id AND author.username = sample.author_name
         JOIN ingredients ingredient ON ingredient.id = (
    SELECT MIN(candidate.id)
    FROM ingredients candidate
    WHERE candidate.name = sample.ingredient_name
      AND candidate.kind = 'GENERIC'
)
         LEFT JOIN measurement_units unit ON unit.abbreviation = sample.unit_abbreviation
WHERE NOT EXISTS (
    SELECT 1
    FROM recipe_ingredients existing
    WHERE existing.recipe_id = recipe.id
      AND existing.ingredient_position = sample.list_position
);

-- Fill missing photos for demo recipes
UPDATE recipes r
SET main_photo_url = photo.url
    FROM (VALUES
    ('Tomato Soup', 'Hornet',            '/recipe_photos/tomato_soup.jpg'),
    ('Vegetable Pasta', 'Hornet',        '/recipe_photos/vegetable_pasta.jpg'),
    ('Chicken and Rice', 'HollowKnight',       '/recipe_photos/chicken_rice.jpg'),
    ('Fruit Salad', 'HollowKnight',            '/recipe_photos/fruit_salad.jpg'),
    ('Banana Pancakes', 'Hornet',        '/recipe_photos/banana_pancakes.jpg'),
    ('Tomato Rice', 'Shakra',            '/recipe_photos/tomato_rice.jpg'),
    ('Chicken Pasta', 'Shakra',          '/recipe_photos/chicken_pasta.jpg'),
    ('Creamy Tomato Pasta', 'Shakra',    '/recipe_photos/creamy_tomato_pasta.jpg'),
    ('Apple and Banana Bowl', 'Shakra',  '/recipe_photos/apple_banana_bowl.jpg'),
    ('Tomato and Onion Salad', 'Shakra', '/recipe_photos/tomato_onion_salad.jpg'),
    ('Apple Pancakes', 'Hornet',         '/recipe_photos/apple_pancakes.jpg'),
    ('Silken Muffin', 'Hornet',          '/recipe_photos/silken_muffin.jpg'),
    ('Pariser Sandwich', 'Hornet',       '/recipe_photos/pariser_sandwich.jpg')
) AS photo(recipe_name, author_name, url)
CROSS JOIN app_users author
WHERE r.author_id = author.id
  AND author.username = photo.author_name
  AND r.name = photo.recipe_name
  AND r.main_photo_url IS NULL
  AND r.main_photo_removed_at IS NULL;

-- Demo comments and content reports for the freshly recreated schema.
WITH first_run AS (
INSERT INTO app_seed_history (seed_key)
VALUES ('content-reports-demo-v1')
ON CONFLICT (seed_key) DO NOTHING
    RETURNING seed_key
    ),
    demo_comment AS (
INSERT INTO comments (recipe_id, author_id, text, created_at, updated_at)
SELECT recipe.id, comment_author.id,
    'Sample comment for the content moderation demo.',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM first_run
    JOIN app_users AS comment_author ON comment_author.username = 'Hornet'
    JOIN app_users AS recipe_author ON recipe_author.username = 'HollowKnight'
    JOIN recipes AS recipe
    ON recipe.author_id = recipe_author.id AND recipe.name = 'Chicken and Rice'
WHERE recipe.removed_at IS NULL
    RETURNING id
    ),
    demo_reports AS (
SELECT reporter.id AS reporter_id,
    sample.target_type,
    recipe.id AS target_id,
    sample.reason,
    sample.status,
    sample.rejection_reason
FROM first_run
    CROSS JOIN (VALUES
    ('Hornet', 'Vegetable Pasta', 'RECIPE', 'NEW',
    'Demo: Please review this recipe.', NULL),
    ('Shakra', 'Tomato Rice', 'PHOTO', 'NEW',
    'Demo: The main photo may be unrelated to the recipe.', NULL),
    ('Shakra', 'Chicken Pasta', 'RECIPE', 'ACCEPTED',
    'Demo: The report was accepted and the recipe was kept online.', NULL),
    ('Hornet', 'Banana Pancakes', 'RECIPE', 'REJECTED',
    'Demo: The preparation time appears to be inaccurate.',
    'The stated preparation time is consistent with the recipe.'),
    ('Hornet', 'Apple Pancakes', 'RECIPE', 'WITHDRAWN',
    'Demo: This report was withdrawn by the reporter.', NULL)
    ) AS sample(recipe_author, recipe_name, target_type, status, reason, rejection_reason)
    JOIN app_users AS reporter ON reporter.username = 'HollowKnight'
    JOIN app_users AS author ON author.username = sample.recipe_author
    JOIN recipes AS recipe
    ON recipe.name = sample.recipe_name AND recipe.author_id = author.id
WHERE recipe.removed_at IS NULL
  AND (
    sample.target_type <> 'PHOTO'
   OR NULLIF(BTRIM(recipe.main_photo_url), '') IS NOT NULL
    )

UNION ALL

SELECT reporter.id, 'COMMENT', demo_comment.id,
    'Demo: Please review this comment.', 'NEW', NULL
FROM demo_comment
    JOIN app_users AS reporter ON reporter.username = 'HollowKnight'
    )
INSERT INTO reports (
    reporter_id, target_type, target_id, photo_key, reason, status, rejection_reason, created_at
)
SELECT reporter_id, target_type, target_id, '', reason, status, rejection_reason, CURRENT_TIMESTAMP
FROM demo_reports
ON CONFLICT (reporter_id, target_type, target_id, photo_key) DO NOTHING;

-- Preserve the author's region for existing demo recipes
UPDATE recipes r
SET author_region = u.region,
    author_region_latitude = u.region_latitude,
    author_region_longitude = u.region_longitude
    FROM app_users u
WHERE r.author_id = u.id
  AND r.author_region IS NULL;


-- Branded demo ingredient
INSERT INTO ingredients (
    name, category_id, default_unit_id, kind
)
SELECT
    'Barilla Pasta',
    category_id,
    default_unit_id,
    'BRANDED'
FROM ingredients
WHERE name = 'Pasta'
  AND kind = 'GENERIC'
  AND NOT EXISTS (
    SELECT 1
    FROM ingredients
    WHERE name = 'Barilla Pasta'
      AND kind = 'BRANDED'
);

-- Allergen associations for the branded demo ingredient
INSERT INTO ingredient_allergens (
    ingredient_id, allergen_id
)
SELECT branded.id, association.allergen_id
FROM ingredients branded
         JOIN ingredients generic
              ON generic.name = 'Pasta'
                  AND generic.kind = 'GENERIC'
         JOIN ingredient_allergens association
              ON association.ingredient_id = generic.id
WHERE branded.name = 'Barilla Pasta'
  AND branded.kind = 'BRANDED'
    ON CONFLICT DO NOTHING;


COMMIT;
