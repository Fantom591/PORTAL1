CREATE TABLE items (
id SERIAL PRIMARY KEY,
author_id INTEGER,
FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE,
title VARCHAR(64),
description TEXT,
status VARCHAR(32) DEFAULT 'WAIT',
created_at TIMESTAMP DEFAULT NOW(),
rent_condition RENT_CONDITION,
location TEXT,
category ITEMS_CATEGORY,
rating INTEGER);

ALTER TABLE items
ADD COLUMN taker_id INTEGER,
ADD FOREIGN KEY (taker_id) REFERENCES users(id);