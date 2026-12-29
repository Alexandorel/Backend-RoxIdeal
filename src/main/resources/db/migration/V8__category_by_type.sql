-- categories describe what a product is; the maker goes in brand
UPDATE categories
   SET name = 'Finisaje decorative', slug = 'finisaje', title = 'Tencuieli și vopsele decorative'
 WHERE slug = 'sanmarco';

-- these were product types, not makers; real brands are filled in from the admin panel
UPDATE products SET brand = NULL
 WHERE brand IN ('Riflaje', 'Riflaje acustice', 'Accesorii');
