package com.mipt.portal1.service;
import com.mipt.portal1.model.*;
import com.mipt.portal1.model.announcement.*;
import com.mipt.portal1.repository.PostgreSQL;

import java.util.ArrayList;
import java.util.List;

public class DealService {
    private final RatingService ratingService = new RatingService();

    public void takeTask(Task task, User worker) {
        if (task.getStatus() != TaskStatus.AVAILABLE) {
            System.out.println("Ошибка: Задание уже в работе или завершено.");
            return;
        }

        if (task.getAuthorId().equals(worker.getID())) {
            System.out.println("Ошибка: Нельзя взять собственное задание.");
            return;
        }

        if (worker.getRating() < task.getRating()) {
            System.out.println("Отказ: Недостаточный рейтинг.");
            return;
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

        PostgreSQL.setTaskPerformer(task.getId(), worker.getID());
        PostgreSQL.updateTaskStatus(task.getId(), TaskStatus.IN_PROGRESS);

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
        PostgreSQL.clearTaskPerformer(task.getId());

        ratingService.fineForDealCancel(worker, task.getTitle());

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



    public void bookItem(Item item, User taker) {
        if (item.getStatus() != ItemStatus.AVAILABLE) {
            System.out.println("Ошибка: Вещь уже забронирована или недоступна.");
            return;
        }

        if (item.getAuthorId().equals(taker.getID())) {
            System.out.println("Ошибка: Нельзя забронировать собственную вещь.");
            return;
        }

        PostgreSQL.addItemResponse(item.getId(), taker.getID());

        Notification notification = new Notification(
                null,
                item.getAuthorId(),
                "Новый запрос на вещь: " + item.getTitle(),
                "Пользователь " + taker.getName() + " (комната " + taker.getRoomNum() + ", контакты: " + taker.getContact() + ") хочет взять вашу вещь.",
                "Новое"
        );
        PostgreSQL.addNotification(notification);

        System.out.println("Вы оставили заявку на вещь: " + item.getTitle());
    }

    public boolean hasItemResponded(Item item, User user) {
        return PostgreSQL.hasItemResponse(item.getId(), user.getID());
    }

    public boolean cancelItemResponse(Item item, User taker) {
        PostgreSQL.removeItemResponse(item.getId(), taker.getID());

        Notification notification = new Notification(
                null,
                item.getAuthorId(),
                "Отзыв запроса на вещь: " + item.getTitle(),
                "Пользователь " + taker.getName() + " отозвал свой запрос на вещь.",
                "Новое"
        );
        PostgreSQL.addNotification(notification);

        System.out.println("Ваш запрос на вещь отозван.");
        return true;
    }

    public List<User> getItemCandidates(Item item) {
        List<Integer> ids = PostgreSQL.getItemResponderIds(item.getId());
        List<User> candidates = new ArrayList<>();
        for (Integer id : ids) {
            candidates.add(PostgreSQL.getUser(id));
        }
        return candidates;
    }

    public boolean selectTaker(Item item, User author, User taker) {
        if (!item.getAuthorId().equals(author.getID())) {
            System.out.println("Ошибка: Выбрать получателя может только владелец вещи.");
            return false;
        }

        List<Integer> responderIds = PostgreSQL.getItemResponderIds(item.getId());
        if (!responderIds.contains(taker.getID())) {
            System.out.println("Ошибка: Этот пользователь не оставлял заявку на вещь.");
            return false;
        }

        PostgreSQL.setItemTaker(item.getId(), taker.getID());
        PostgreSQL.updateItemStatus(item.getId(), ItemStatus.BOOKED);
        item.setTakerId(taker.getID());
        item.setStatus(ItemStatus.BOOKED);

        Notification notification = new Notification(
                null,
                taker.getID(),
                "Вам одобрили вещь: " + item.getTitle(),
                "Владелец " + author.getName() + " (комната " + author.getRoomNum() + ", контакты: " + author.getContact() + ") выбрал вас",
                "Новое"
        );
        PostgreSQL.addNotification(notification);

        System.out.println("Получатель выбран: " + taker.getName());
        return true;
    }

    public boolean cancelItemBooking(Item item, User taker) {
        Integer takerId = item.getTakerId();

        if ((item.getStatus() != ItemStatus.BOOKED && item.getStatus() != ItemStatus.RENTED) || takerId == null || !takerId.equals(taker.getID())) {
            System.out.println("Ошибка: Вы не являетесь текущим арендатором этой вещи.");
            return false;
        }

        PostgreSQL.updateItemStatus(item.getId(), ItemStatus.AVAILABLE);
        PostgreSQL.clearItemTaker(item.getId());
        item.setTakerId(null);
        item.setStatus(ItemStatus.AVAILABLE);

        ratingService.fineForDealCancel(taker, item.getTitle());

        Notification notification = new Notification(
                null,
                item.getAuthorId(),
                "Отказ от бронирования: " + item.getTitle(),
                "Пользователь " + taker.getName() + " отказался от вещи. Она снова свободна.",
                "Новое"
        );
        PostgreSQL.addNotification(notification);

        System.out.println("Вы отказались от вещи «" + item.getTitle() + "».");
        return true;
    }

    public boolean returnItem(Item item, User author) {
        if (!item.getAuthorId().equals(author.getID())) {
            System.out.println("Ошибка: Подтвердить возврат вещи может только ее владелец.");
            return false;
        }

        if (item.getStatus() != ItemStatus.BOOKED && item.getStatus() != ItemStatus.RENTED) {
            System.out.println("Ошибка: Вещь сейчас никем не занята.");
            return false;
        }

        Integer takerId = item.getTakerId();
        PostgreSQL.updateItemStatus(item.getId(), ItemStatus.AVAILABLE);
        PostgreSQL.clearItemTaker(item.getId());
        item.setTakerId(null);
        item.setStatus(ItemStatus.AVAILABLE);

        if (takerId != null) {
            Notification notification = new Notification(
                    null,
                    takerId,
                    "Возврат вещи подтвержден: " + item.getTitle(),
                    "Владелец " + author.getName() + " подтвердил возврат вещи",
                    "Новое"
            );
            PostgreSQL.addNotification(notification);
        }

        System.out.println("Вещь «" + item.getTitle() + "» возвращена и снова доступна.");
        return true;
    }
}
