-- Run once on an existing database created before barcode was removed.
-- This permanently removes the old barcode values and their unique index.
ALTER TABLE products
    DROP INDEX uq_products_barcode,
    DROP COLUMN barcode;
