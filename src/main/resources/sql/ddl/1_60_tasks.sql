

CREATE TABLE tasks (
id SERIAL PRIMARY KEY,
author_id INTEGER,
FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE,
title VARCHAR(128),
description TEXT,
category TASKS_CATEGORY,
status VARCHAR(32) DEFAULT 'WAIT',
rating DOUBLE PRECISION,
payment_type PAYMENT_TYPE,
created_at TIMESTAMP DEFAULT NOW());

ALTER TABLE tasks
ADD COLUMN performer_id INTEGER,
ADD FOREIGN KEY (performer_id) REFERENCES users(id);