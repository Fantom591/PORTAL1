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