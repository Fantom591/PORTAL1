CREATE TABLE tasks_responses (
task_id Integer,
user_id Integer,
FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE,
FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
PRIMARY KEY(task_id,user_id));

