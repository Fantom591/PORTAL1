package com.mipt.portal1.Controller;

import com.mipt.portal1.model.Feed;
import com.mipt.portal1.model.User;
import com.mipt.portal1.model.announcement.Announcement;
import com.mipt.portal1.service.AnnouncementService;
import com.mipt.portal1.util.InputReader;

import java.util.List;

public class ViewController {
    private final User currentUser;
    private static final int PAGE_LIMIT = 5;
    private static final int MAX_CYCLES = 5;

    public ViewController(User currentUser) {
        this.currentUser = currentUser;
    }

    public void mainMenu() {
        while (true) {
            clearConsole();
            System.out.println("=== ГЛАВНОЕ МЕНЮ ===");
            System.out.println("item - Лента вещей");
            System.out.println("news - Лента новостей");
            System.out.println("task - Лента задач");
            System.out.println("add - Создать объявление");
            System.out.println("exit - Выйти из программы");

            String choice = InputReader.readLine("Введите команду:", "^(item|news|task|add|exit)$", MAX_CYCLES);
            if (choice == null || choice.equalsIgnoreCase("exit")) {
                clearConsole();
                System.out.println("Завершение работы...");
                break;
            }

            String lowerChoice = choice.toLowerCase();
            switch (lowerChoice) {
                case "item":
                    openItemsFeed();
                    break;
                case "news":
                    openNewsFeed();
                    break;
                case "task":
                    openTasksFeed();
                    break;
                case "add":
                    clearConsole();
                    AnnouncementService.createAnnouncement(currentUser);
                    break;
            }
        }
    }

    private void openItemsFeed() {
        browseFeed("items", "ЛЕНТА ВЕЩЕЙ");
    }

    private void openNewsFeed() {
        browseFeed("news", "ЛЕНТА НОВОСТЕЙ");
    }

    private void openTasksFeed() {
        browseFeed("tasks", "ЛЕНТА ЗАДАЧ");
    }

    private void browseFeed(String tableName, String feedTitle) {
        int currentFirstId = 0;

        while (true) {
            clearConsole();
            System.out.println("=== " + feedTitle + " ===");
            List<Announcement> announcements = PostgreSQL.getNextPage(currentFirstId, PAGE_LIMIT, tableName);

            if (announcements.isEmpty()) {
                System.out.println("Записей не найдено.");
            } else {
                Feed feed = new Feed(announcements);
                System.out.print(feed);
            }

            System.out.println("\nКоманды:");
            System.out.println("next - Следующая страница (Вправо)");
            System.out.println("prev - Предыдущая страница (Влево)");
            System.out.println("back - Назад в главное меню");

            String action = InputReader.readLine("Введите команду:", "^(next|prev|back)$", MAX_CYCLES);
            if (action == null || action.equalsIgnoreCase("back")) break;

            String lowerAction = action.toLowerCase();
            if (lowerAction.equals("next")) {
                if (!announcements.isEmpty()) currentFirstId = announcements.get(announcements.size() - 1).getId();
                else System.out.println("Достигнут конец ленты.");
            } else if (lowerAction.equals("prev")) {
                if (!announcements.isEmpty() && announcements.get(0).getId() > 1) {
                    List<Announcement> prevPage = PostgreSQL.getPreviousPage(announcements.get(0).getId(), PAGE_LIMIT, tableName);
                    if (!prevPage.isEmpty()) currentFirstId = prevPage.get(0).getId() - 1;
                } else currentFirstId = 0;
            }
        }
    }

    private void clearConsole() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}