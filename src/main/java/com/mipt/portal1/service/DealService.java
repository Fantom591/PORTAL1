package com.mipt.portal1.service;
import com.mipt.portal1.model.*;
import com.mipt.portal1.model.announcement.*;
import com.mipt.portal1.repository.PostgreSQL;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DealService {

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
            System.out.println("Отказ: Недостаточный рейтинг.");
            return false;
        }

        PostgreSQL.addTaskResponse(task.getId(), worker.getID());

        Notification notification = new Notification(
                null,
                task.getAuthorId(),
                "Новый исполнитель: " + task.getTitle(),
                "Пользователь " + worker.getName() + " (комната " + worker.getRoomNum() + ", контакты: " + worker.getContact() + ") взялся за ваше задание.",
                "Новое"
        );

        PostgreSQL.addNotification(notification);

        System.out.println("Вы откликнулись на задание: " + task.getTitle());
        return true;
    }

    public boolean hasResponded(Task task, User user) {
        return PostgreSQL.hasTaskResponse(task.getId(), user.getID());
    }

    public boolean cancelResponse(Task task, User worker) {
        PostgreSQL.removeTaskResponse(task.getId(), worker.getID());

        Notification notification = new Notification(
                null,
                task.getAuthorId(),
                "Отзыв отклика: " + task.getTitle(),
                "Пользователь " + worker.getName() + " отозвал свой отклик на задание.",
                "Новое"
        );
        PostgreSQL.addNotification(notification);

        System.out.println("Ваш отклик отозван.");
        return true;
    }

    public List<User> getTaskCandidates(Task task) {
        List<Integer> ids = PostgreSQL.getTaskResponderIds(task.getId());
        List<User> candidates = new ArrayList<>();
        for (Integer id : ids) {
            candidates.add(PostgreSQL.getUser(id));
        }
        return candidates;
    }

    public boolean selectPerformer(Task task, User author, User worker) {
        if (!task.getAuthorId().equals(author.getID())) {
            System.out.println("Ошибка: Выбрать исполнителя может только автор задачи.");
            return false;
        }

        List<Integer> responderIds = PostgreSQL.getTaskResponderIds(task.getId());
        if (!responderIds.contains(worker.getID())) {
            System.out.println("Ошибка: Этот пользователь не откликался на задачу.");
            return false;
        }

        PostgreSQL.assignTaskPerformer(task.getId(), worker.getID(), TaskStatus.IN_PROGRESS);
        PostgreSQL.clearTaskResponses(task.getId());
        task.setStatus(TaskStatus.IN_PROGRESS);

        Notification notification = new Notification(
                null,
                worker.getID(),
                "Вас выбрали исполнителем: " + task.getTitle(),
                "Автор " + author.getName() + " (комната " + author.getRoomNum() + ", контакты: " + author.getContact() + ") выбрал вас исполнителем!",
                "Новое"
        );
        PostgreSQL.addNotification(notification);

        System.out.println("Исполнитель выбран: " + worker.getName());
        return true;
    }


    public boolean cancelTask(Task task, User worker) {
        Integer performerId = task.getPerformerId();

        if (task.getStatus() != TaskStatus.IN_PROGRESS || performerId == null || !performerId.equals(worker.getID())) {
            System.out.println("Ошибка: Вы не являетесь текущим исполнителем этого задания.");
            return false;
        }

        PostgreSQL.updateTaskStatus(task.getId(), TaskStatus.AVAILABLE);
        PostgreSQL.setPerformerId(task.getId(), null);

        Notification notification = new Notification(
                null,
                task.getAuthorId(),
                "Отказ от задания: " + task.getTitle(),
                "Исполнитель " + worker.getName() + " отказался от задания. Оно снова открыто.",
                "Новое"
        );

        PostgreSQL.addNotification(notification);

        System.out.println("Вы отказались от задания «" + task.getTitle() + "».");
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

        PostgreSQL.updateTaskStatus(task.getId(), TaskStatus.COMPLETED);
        Integer performerId = task.getPerformerId();

        if (performerId != null) {
            Notification notification = new Notification(
                    null,
                    performerId,
                    "Задание выполнено: " + task.getTitle(),
                    "Автор " + author.getName() + " подтвердил выполнение вашего задания!",
                    "Новое"
            );
            PostgreSQL.addNotification(notification);
        }

        System.out.println("Задание «" + task.getTitle() + "» отмечено завершенным.");
        return true;
    }
}
