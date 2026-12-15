UPDATE news  SET status = 'AVAILABLE' WHERE id NOT IN (3, 7);
UPDATE tasks SET status = 'AVAILABLE' WHERE id NOT IN (7, 11);
UPDATE items SET status = 'AVAILABLE' WHERE id NOT IN (6, 11);

INSERT INTO tasks_responses (task_id, user_id) VALUES
(1, 2), (1, 3), (1, 5),
(2, 5),
(3, 2), (3, 3),
(6, 4), (6, 2),
(9, 4),
(10, 4), (10, 5);

UPDATE tasks SET status = 'IN_PROGRESS', performer_id = 4 WHERE id = 6;
UPDATE tasks SET status = 'IN_PROGRESS', performer_id = 5 WHERE id = 10;

INSERT INTO items_responses (item_id, user_id) VALUES
(1, 2), (1, 3),
(2, 5),
(4, 2), (4, 5),
(7, 3), (7, 4),
(8, 5), (8, 4),
(10, 3), (10, 4);

UPDATE items SET status = 'BOOKED', taker_id = 2 WHERE id = 4;
UPDATE items SET status = 'RENTED', taker_id = 5 WHERE id = 8;
