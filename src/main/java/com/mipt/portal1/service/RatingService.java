package com.mipt.portal1.service;

import com.mipt.portal1.model.Notification;
import com.mipt.portal1.model.Review;
import com.mipt.portal1.model.ReviewCategory;
import com.mipt.portal1.model.User;
import com.mipt.portal1.model.announcement.Item;
import com.mipt.portal1.model.announcement.ItemStatus;
import com.mipt.portal1.model.announcement.Task;
import com.mipt.portal1.model.announcement.TaskStatus;
import com.mipt.portal1.repository.PostgreSQL;

import java.time.LocalDateTime;

public class RatingService {
    private static final int CANCEL_DEAL_FINE= -5;
    private static final int MODERATION_REJECT_FINE = -3;

    public int calculateRatingDelta(int mark) {
        return switch (mark) {
            case 5 -> 10;
            case 4 -> 5;
            case 3 -> 0;
            case 2 -> -5;
            case 1 -> -10;
            default -> 0;
        };
    }


    public boolean leaveTaskReview(Task task, User author, int mark, String comment) {
        if (task.getStatus() != TaskStatus.COMPLETED) {
            System.out.println("Ошибка: Отзыв можно оставить только после завершения задания.");
            return false;
        }
        if (!task.getAuthorId().equals(author.getID())) {
            System.out.println("Ошибка: Оставить отзыв по заданию может только его автор.");
            return false;
        }
        Integer performerId = task.getPerformerId();
        if (performerId == null) {
            System.out.println("Ошибка: У задания не указан исполнитель.");
            return false;
        }

        return saveReview(author, performerId, ReviewCategory.TASK, task.getId(), task.getTitle(), mark, comment);
    }


    public boolean leaveItemReview(Item item, User taker, int mark, String comment) {
        if (item.getStatus() != ItemStatus.BOOKED && item.getStatus() != ItemStatus.RENTED) {
            System.out.println("Ошибка: Отзыв можно оставить только по активной брони/аренде.");
            return false;
        }
        Integer takerId = item.getTakerId();
        if (takerId == null || !takerId.equals(taker.getID())) {
            System.out.println("Ошибка: Оставить отзыв может только пользователь, взявший эту вещь.");
            return false;
        }

        return saveReview(taker, item.getAuthorId(), ReviewCategory.ITEM, item.getId(), item.getTitle(), mark, comment);
    }

    public void fineForDealCancel(User user, String announcementTitle) {
        applyRatingChange(user.getID(), CANCEL_DEAL_FINE, "Штраф за отказ от сделки: " + announcementTitle, "Вы отказались от уже подтверждённой сделки «" + announcementTitle + "». Списано рейтинга: " + CANCEL_DEAL_FINE);
    }

    public void fineForModerationReject(int authorId, String announcementTitle) {
        applyRatingChange(authorId, MODERATION_REJECT_FINE, "Штраф при модерации: " + announcementTitle, "Объявление «" + announcementTitle + "» не прошло модерацию. Изменение рейтинга: " + MODERATION_REJECT_FINE);
    }

    private boolean saveReview(User fromUser, int toUserId, ReviewCategory category, int announcementId, String announcementTitle, int mark, String comment) {
        if (mark < 1 || mark > 5) {
            System.out.println("Ошибка: Оценка должна быть от 1 до 5.");
            return false;
        }
        if (fromUser.getID() == toUserId) {
            System.out.println("Ошибка: Нельзя оставить отзыв самому себе.");
            return false;
        }
        if (PostgreSQL.hasReview(fromUser.getID(), category, announcementId)) {
            System.out.println("Ошибка: Вы уже оставили отзыв по этому объявлению.");
            return false;
        }

        int delta = calculateRatingDelta(mark);
        Review review = new Review(null, fromUser.getID(), toUserId, category, announcementId, mark, delta, comment, LocalDateTime.now()
        );

        PostgreSQL.addReview(review);

        String commentText = (comment == null || comment.isBlank()) ? "Без комментария" : comment;
        applyRatingChange(toUserId, delta, "Новый отзыв: " + announcementTitle, "Пользователь " + fromUser.getName() + " поставил вам " + mark + "/5 (" + String.format("%+d", delta) + " рейтинга). Комментарий: " + commentText);
        System.out.println("Отзыв сохранён! Изменение рейтинга получателя: " + String.format("%+d", delta));
        return true;
    }

    private void applyRatingChange(int userId, int delta, String notifTitle, String notifMessage) {
        if (delta != 0) {
            PostgreSQL.addUserRating(userId, delta);
        }
        Notification notification = new Notification(
                null,
                userId,
                notifTitle,
                notifMessage,
                "Новое"
        );
        PostgreSQL.addNotification(notification);
    }
}