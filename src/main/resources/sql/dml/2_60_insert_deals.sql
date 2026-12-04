-- Модерация: большинство объявлений одобрено, часть ждёт админа (WAIT)
UPDATE news  SET status = 'AVAILABLE' WHERE id NOT IN (3, 7);
UPDATE tasks SET status = 'AVAILABLE' WHERE id NOT IN (7, 11);
UPDATE items SET status = 'AVAILABLE' WHERE id NOT IN (6, 11);

-- Отклики на задачи (автор не откликается на своё)
INSERT INTO tasks_responses (task_id, user_id) VALUES
(1, 2), (1, 3), (1, 5),   -- DevTools (Misha): три кандидата, исполнитель не выбран
(2, 5),                   -- Готовка (Misha)
(3, 2), (3, 3),           -- Матан (Misha)
(6, 4), (6, 2),           -- Docker (Dmitry): исполнитель Misha
(9, 4),                   -- Английский (Artem)
(10, 4), (10, 5);         -- Шкаф (Slava): исполнитель Dmitry

-- Задачи, за которыми уже закреплён исполнитель
UPDATE tasks SET status = 'IN_PROGRESS', performer_id = 4 WHERE id = 6;
UPDATE tasks SET status = 'IN_PROGRESS', performer_id = 5 WHERE id = 10;

-- Отклики (заявки на бронь) на вещи
INSERT INTO items_responses (item_id, user_id) VALUES
(1, 2), (1, 3),           -- PS5 (Misha)
(2, 5),                   -- Кубик Рубика (Misha)
(4, 2), (4, 5),           -- Демидович (Artem): забронировал Slava
(7, 3), (7, 4),           -- Электрочайник (Slava)
(8, 5), (8, 4),           -- Велосипед (Artem): арендует Dmitry
(10, 3), (10, 4);         -- Утюг (Slava)

-- Вещи, уже закреплённые за пользователем
UPDATE items SET status = 'BOOKED', taker_id = 2 WHERE id = 4;
UPDATE items SET status = 'RENTED', taker_id = 5 WHERE id = 8;
