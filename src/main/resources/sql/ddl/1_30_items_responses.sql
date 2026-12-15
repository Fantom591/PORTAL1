CREATE TABLE items_responses (
item_id Integer,
user_id Integer,
FOREIGN KEY (item_id) REFERENCES items(id) ON DELETE CASCADE,
FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
PRIMARY KEY(item_id,user_id));
