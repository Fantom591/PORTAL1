CREATE TYPE news_category AS ENUM ('учёба', 'спорт', 'игры', 'развлечение');

CREATE TABLE news (
id SERIAL PRIMARY KEY,
author_id INTEGER,
FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE,
title VARCHAR(128),
description TEXT,
status VARCHAR(32) DEFAULT 'WAIT',
created_at TIMESTAMP DEFAULT NOW(),
category news_category);