package com.mipt.portal1.service;

import com.mipt.portal1.model.NewsCategory;
import com.mipt.portal1.repository.PostgreSQL;
import com.mipt.portal1.model.User;
import com.mipt.portal1.model.announcement.*;
import com.mipt.portal1.util.InputReader;

import java.time.LocalDateTime;

public class AnnouncementService {

    private static final int MAX_CYCLES = 5;
    private static final String DEFAULT_REGEX = "^.+$";

    public static int createAnnouncement(User user) {
        String message = "Введите тип объявление для создания (item, news или task):";
        String choice = InputReader.readLine(message, "^(item|news|task)$", MAX_CYCLES);
        if (choice == null) {
            return -1;
        }
        switch (choice.toLowerCase()) {
            case "item":
                return createItem(user);
            case "news":
                return createNews(user);
            case "task":
                return createTask(user);
            default:
                return -1;
        }
    }

    public static int createItem(User user) {
        String title = InputReader.readLine("Введите заголовок вещи:", DEFAULT_REGEX, MAX_CYCLES);
        if (title == null) return -1;
        String description = InputReader.readText("Введите описание вещи:", 10);
        if (description.trim().isEmpty()) return -1;
        String rentCondition = InputReader.readLine("Введите условия аренды:",DEFAULT_REGEX, MAX_CYCLES);
        if (rentCondition == null) return -1;
        String location = InputReader.readLine("Введите локацию (где забрать):", DEFAULT_REGEX, MAX_CYCLES);
        if (location == null) return -1;
        Item item = new Item(null, user.getID(), title, description, ItemStatus.WAIT, LocalDateTime.now(), rentCondition, location, null);
        return PostgreSQL.addAnnouncement(item);
    }

    public static int createNews(User user) {
        String title = InputReader.readLine("Введите заголовок новости:", DEFAULT_REGEX, MAX_CYCLES);
        if (title == null) return -1;
        System.out.println("Введите категорию: ");
        System.out.println("1 - игры ");
        System.out.println("2 - учёба ");
        System.out.println("3 - спорт");
        System.out.println("4 - развлечение");
        String com = InputReader.readLine("","[1-4]",MAX_CYCLES);
        NewsCategory cat=NewsCategory.GAMES;
        String description = InputReader.readText("Введите текст новости:", 20);
        if (description.trim().isEmpty()) return -1;
        switch (com){
            case "1":
                cat=NewsCategory.GAMES;
                break;
            case "2":
                cat=NewsCategory.STUDY;
                break;
            case "3":
                cat=NewsCategory.SPORT;
                break;
            case "4":
                cat=NewsCategory.ENTERTAINMENT;
                break;

        }
        News news = new News(null, user.getID(), title, description, LocalDateTime.now(),cat);
        return PostgreSQL.addAnnouncement(news);
    }

    public static int createTask(User user) {
        String title = InputReader.readLine("Введите заголовок задачи:", DEFAULT_REGEX, MAX_CYCLES);
        if (title == null) return -1;
        String description = InputReader.readText("Введите описание задачи:", 10);
        if (description.trim().isEmpty()) return -1;
        String category = InputReader.readLine("Введите категорию задачи:", DEFAULT_REGEX, MAX_CYCLES);
        if (category == null) return -1;
        String paymentType = InputReader.readLine("Введите тип оплаты:", DEFAULT_REGEX, MAX_CYCLES);
        if (paymentType == null) return -1;
        String ratingStr = InputReader.readLine("Введите минимальный необходимый рейтинг (натуральное число число):", "^([1-9][0-9]+)$", MAX_CYCLES);
        if (ratingStr == null) return -1;
        int rating = Integer.parseInt(ratingStr);
        Task task = new Task(null, user.getID(), title, description, TaskStatus.WAIT, LocalDateTime.now(), category, paymentType, rating, null);
        return PostgreSQL.addAnnouncement(task);
    }
}