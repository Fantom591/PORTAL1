package com.mipt.portal1.Controller;

import com.mipt.portal1.model.AnnouncementTableName;
import com.mipt.portal1.model.Feed;
import com.mipt.portal1.model.User;
import com.mipt.portal1.service.AnnouncementService;
import com.mipt.portal1.service.FeedService;
import com.mipt.portal1.util.InputReader;

import java.util.ArrayList;
import java.util.List;

public class ViewController {
    private final User currentUser;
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
        browseFeed(AnnouncementTableName.ITEMS, "ЛЕНТА ВЕЩЕЙ");
    }

    private void openNewsFeed() {
        browseFeed(AnnouncementTableName.NEWS, "ЛЕНТА НОВОСТЕЙ");
    }

    private void openTasksFeed() {
        browseFeed(AnnouncementTableName.TASKS, "ЛЕНТА ЗАДАЧ");
    }

    private void browseFeed(AnnouncementTableName tableName, String feedTitle) {
        final String nextCmd = "next";
        final String prevCmd = "prev";
        final String backCmd = "back";
        Feed feed = FeedService.createFeed(tableName);
        while (true) {
            clearConsole();
            System.out.println("=== " + feedTitle + " ===");
            System.out.println(feed.toString());

            List<String> commands = new ArrayList<>();
            System.out.println("\nКоманды:");
            if(FeedService.hasNext(feed)){
                commands.add(nextCmd);
                System.out.println(nextCmd + " - Следующая страница (Вправо)");
            }
            if(FeedService.hasPrev(feed)){
                commands.add(prevCmd);
                System.out.println(prevCmd + " - Предыдущая страница (Влево)");
            }
            commands.add(backCmd);
            System.out.println(backCmd + " - Назад в главное меню");

            String action = InputReader.readLine("Введите команду:", commands, MAX_CYCLES);
            if (action == null || action.equals(backCmd)) break;
            if(action.equals(nextCmd)) feed = FeedService.next(feed);
            else if(action.equals(prevCmd)) feed = FeedService.prev(feed);
        }
    }

    private void clearConsole() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}