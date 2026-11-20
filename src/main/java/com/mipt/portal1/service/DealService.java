package com.mipt.portal1.service;
import com.mipt.portal1.model.*;
import com.mipt.portal1.model.announcement.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DealService {
    private final Map<Integer, Integer> taskPerformers = new HashMap<>();
    private final List<Notification> notifications = new ArrayList<>();

    public boolean takeTask(Task task, User worker) {
        if (task.getStatus() != TaskStatus.AVAILABLE) {
            System.out.println("Ошибка: Задание уже в работе или завершено.");
            return false;
        }

        if (task.getAuthorId().equals(worker.getID())) {
            System.out.println("Ошибка: Нельзя взять собственное задание.");
            return false;
        }

        if (worker.getRating() < task.getRating()) {
            System.out.println("Отказ: Недостаточный рейтинг.\n");
            return false;
        }

        task.setStatus(TaskStatus.IN_PROGRESS);
        taskPerformers.put(task.getId(), worker.getID());

        Notification notification = new Notification(
                null,
                task.getAuthorId(),
                "Новый исполнитель: " + task.getTitle(),
                "Пользователь " + worker.getName() + " (комната " + worker.getRoomNum() + ", контакты: " + worker.getContact() + ") взялся за ваше задание.",
                "Новое"
        );

        notifications.add(notification);

        System.out.println("Вы успешно взяли задание: " + task.getTitle());
        return true;
    }


    public boolean completeTask(Task task, User author) {
        if (!task.getAuthorId().equals(author.getID())) {
            System.out.println("Ошибка: Завершить задание может только его автор.");
            return false;
        }

        if (task.getStatus() != TaskStatus.IN_PROGRESS) {
            System.out.println("Ошибка: Задание еще не взято в работу или уже закрыто.");
            return false;
        }

        task.setStatus(TaskStatus.COMPLETED);
        Integer workerId = taskPerformers.get(task.getId());

        if (workerId != null) {
            Notification notification = new Notification(
                    null,
                    workerId,
                    "Задание выполнено: " + task.getTitle(),
                    "Автор " + author.getName() + " подтвердил выполнение вашего задания!",
                    "Новое"
            );
            notifications.add(notification);
        }

        System.out.println("Задание «" + task.getTitle() + "» отмечено завершенным.");
        return true;
    }

    public boolean cancelTask(Task task, User worker) {
        Integer currentWorkerId = taskPerformers.get(task.getId());

        if (task.getStatus() != TaskStatus.IN_PROGRESS || currentWorkerId == null || !currentWorkerId.equals(worker.getID())) {
            System.out.println("Ошибка: Вы не являетесь текущим исполнителем этого задания.");
            return false;
        }

        task.setStatus(TaskStatus.AVAILABLE);
        taskPerformers.remove(task.getId());

        Notification notification = new Notification(
                null,
                task.getAuthorId(),
                "Отказ от задания: " + task.getTitle(),
                "Исполнитель " + worker.getName() + " отказался от задания. Оно снова открыто.",
                "Новое"
        );

        notifications.add(notification);

        System.out.println("Вы отказались от задания «" + task.getTitle() + "».");
        return true;
    }
}
