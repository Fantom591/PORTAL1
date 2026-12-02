CREATE TYPE ITEMS_CATEGORY AS ENUM ('учёба', 'спорт', 'игры','инструменты','музыка','техника');
CREATE TYPE NEWS_CATEGORY AS ENUM('учёба', 'спорт', 'игры', 'развлечение','важное','еда','объявления');
CREATE TYPE TASKS_CATEGORY AS ENUM('учёба','еда','ремонт','помощь');
CREATE TYPE PAYMENT_TYPE AS ENUM ('платно', 'бесплатно', 'бартер');
CREATE TYPE RENT_CONDITION AS ENUM ('даром', 'аренда', 'продажа');

CREATE TABLE users (
id SERIAL PRIMARY KEY,
name VARCHAR(32),
email VARCHAR(32),
password_hash VARCHAR(128),
room_num INTEGER,
contact VARCHAR(32),
rating DOUBLE PRECISION,
description TEXT,
is_admin BOOLEAN DEFAULT false,
salt VARCHAR(16));