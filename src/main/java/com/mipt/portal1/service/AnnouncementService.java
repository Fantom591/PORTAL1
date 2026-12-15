package com.mipt.portal1.service;

import com.mipt.portal1.model.User;
import com.mipt.portal1.model.announcement.*;
import com.mipt.portal1.model.categories.*;
import com.mipt.portal1.repository.PostgreSQL;
import com.mipt.portal1.util.InputReader;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
        System.out.println("Введите условия аренды:");
        List<String> list = RentCondition.getAll();
        RentCondition rentCondition = RentCondition.getFromDB(InputReader.readLine("", list, MAX_CYCLES));
        System.out.println("Введите категорию предметы:");
        list = ItemsCategory.getAll();
        ItemsCategory category = ItemsCategory.getFromDB(InputReader.readLine("", list, MAX_CYCLES));
        if (rentCondition == null) return -1;
        String location = InputReader.readLine("Введите локацию (где забрать):", DEFAULT_REGEX, MAX_CYCLES);
        if (location == null) return -1;
        String rating=InputReader.readLine("Введите необходимый для откликаа рейтинг: ","[0-9]*",MAX_CYCLES);
        if(rating==null) return -1;
        Item item = new Item(null, user.getID(), title, description, ItemStatus.WAIT, LocalDateTime.now(), rentCondition, location, null, category,Integer.parseInt(rating));
        return PostgreSQL.addAnnouncement(item);
    }
    
    public static int createNews(User user) {
        String title = InputReader.readLine("Введите заголовок новости:", DEFAULT_REGEX, MAX_CYCLES);
        if (title == null) return -1;
        System.out.println("Введите категорию новости:");
        List<String> list = NewsCategory.getAll();
        NewsCategory category = NewsCategory.getFromDB(InputReader.readLine("", list, MAX_CYCLES));
        if (category == null) return -1;
        String description = InputReader.readText("Введите текст новости:", 20);
        if (description.trim().isEmpty()) return -1;
        News news = new News(null, user.getID(), title, description, LocalDateTime.now(), category);
        return PostgreSQL.addAnnouncement(news);
    }
    
    public static int createTask(User user) {
        String title = InputReader.readLine("Введите заголовок задачи:", DEFAULT_REGEX, MAX_CYCLES);
        if (title == null) return -1;
        String description = InputReader.readText("Введите описание задачи:", 10);
        if (description.trim().isEmpty()) return -1;
        System.out.println("Введите категорию задачи:");
        List<String> list = TasksCategory.getAll();
        TasksCategory category = TasksCategory.getFromDB(InputReader.readLine("", list, MAX_CYCLES));
        if (category == null) return -1;
        System.out.println("Введите тип оплаты:");
        list = PaymentType.getAll();
        PaymentType paymentType = PaymentType.getFromDB(InputReader.readLine("", DEFAULT_REGEX, MAX_CYCLES));
        if (paymentType == null) return -1;
        String ratingStr = InputReader.readLine("Введите минимальный необходимый рейтинг (натуральное число):", "^([1-9][0-9]*)$", MAX_CYCLES);
        if (ratingStr == null) return -1;
        int rating = Integer.parseInt(ratingStr);
        Task task = new Task(null, user.getID(), title, description, TaskStatus.WAIT, LocalDateTime.now(), category, paymentType, rating, null);
        return PostgreSQL.addAnnouncement(task);
    }
}