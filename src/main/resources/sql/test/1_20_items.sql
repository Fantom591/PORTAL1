CREATE TABLE items (
id SERIAL PRIMARY KEY,
author_id INTEGER,
FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE,
title VARCHAR(64),
description TEXT,
status VARCHAR(32) DEFAULT 'WAIT',
created_at TIMESTAMP DEFAULT NOW(),
rent_condition TEXT,
location TEXT);

ALTER TABLE items
ADD COLUMN performer_id INTEGER,
ADD FOREIGN KEY (performer_id) REFERENCES users(id);