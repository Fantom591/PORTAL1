
CREATE TABLE reviews (
    id SERIAL PRIMARY KEY,
    from_user_id INTEGER REFERENCES users(id) ON DELETE CASCADE,
    to_user_id INTEGER REFERENCES users(id) ON DELETE CASCADE,
    category VARCHAR(20) CHECK (category IN ('TASK', 'ITEM')),
    announcement_id INTEGER,
    mark INTEGER CHECK (mark BETWEEN 1 AND 5),
    rating_delta INTEGER,
    comment TEXT,
    created_at TIMESTAMP DEFAULT NOW()
);