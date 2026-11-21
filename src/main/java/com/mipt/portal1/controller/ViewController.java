package com.mipt.portal1.controller;

import com.mipt.portal1.model.AnnouncementTableName;
import com.mipt.portal1.model.Feed;
import com.mipt.portal1.model.User;
import com.mipt.portal1.repository.PostgreSQL;
import com.mipt.portal1.service.AnnouncementService;
import com.mipt.portal1.service.FeedService;
import com.mipt.portal1.service.UserService;
import com.mipt.portal1.util.InputReader;

import java.util.ArrayList;
import java.util.List;

public class ViewController {
    private User currentUser;
    private static final int MAX_CYCLES = 5;

    public ViewController(User currentUser) {
        this.currentUser = currentUser;
    }

    public void mainMenu() {
        final String itemCmd = "item";
        final String newsCmd = "news";
        final String taskCmd = "task";
        final String addCmd = "add";
        final String profCmd = "prof";
        List<String> commands = List.of(itemCmd, newsCmd, taskCmd, addCmd, profCmd);

        if (!PostgreSQL.isAdmin(currentUser.getID())) {
            while (currentUser!=null) {
                clearConsole();
                System.out.println("=== ГЛАВНОЕ МЕНЮ ===");
                System.out.println(itemCmd + " - Лента вещей");
                System.out.println(newsCmd + " - Лента новостей");
                System.out.println(taskCmd + " - Лента задач");
                System.out.println(addCmd + " - Создать объявление");
                System.out.println(profCmd + " - Просмотр и редактирование профиля");

                String choice = InputReader.readLine("Введите команду:", commands, MAX_CYCLES);
                if (choice == null) {
                    clearConsole();
                    System.out.println("Завершение работы...");
                    break;
                }

                switch (choice) {
                    case itemCmd:
                        openItemsFeed();
                        break;
                    case newsCmd:
                        openNewsFeed();
                        break;
                    case taskCmd:
                        openTasksFeed();
                        break;
                    case addCmd:
                        clearConsole();
                        AnnouncementService.createAnnouncement(currentUser);
                        break;
                    case profCmd:
                        clearConsole();
                        currentUser = UserService.modify(currentUser);
                        break;
                }
            }
        } else {
            while (currentUser!=null) {
                clearConsole();
                System.out.println("=== МЕНЮ МОДЕРАТОРА ===");
                System.out.println(itemCmd + " - Список заявок на аренду вещей");
                System.out.println(newsCmd + " - Список заявок на одобрение новостей");
                System.out.println(taskCmd + " - Список заявок на одобрение задач");
                System.out.println(profCmd + " - Просмотр и редактирование профиля");

                String choice = InputReader.readLine("Введите команду:", commands, MAX_CYCLES);
                if (choice == null) {
                    clearConsole();
                    System.out.println("Завершение работы...");
                    break;
                }

                switch (choice) {
                    case itemCmd:
                        openItemsFeed();
                        break;
                    case newsCmd:
                        openNewsFeed();
                        break;
                    case taskCmd:
                        openTasksFeed();
                        break;
                    case profCmd:
                        clearConsole();
                        UserService.modify(currentUser);
                        break;
                }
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
        if (!PostgreSQL.isAdmin(currentUser.getID())) {
            final String nextCmd = "next";
            final String prevCmd = "prev";
            final String backCmd = "back";
            Feed feed = FeedService.createFeed(tableName, false);
            while (true) {
                clearConsole();
                System.out.println("=== " + feedTitle + " ===");
                System.out.println(feed.toString());

                List<String> commands = new ArrayList<>();
                System.out.println("\nКоманды:");
                if (FeedService.hasNext(feed)) {
                    commands.add(nextCmd);
                    System.out.println(nextCmd + " - Следующая страница (Вправо)");
                }
                if (FeedService.hasPrev(feed)) {
                    commands.add(prevCmd);
                    System.out.println(prevCmd + " - Предыдущая страница (Влево)");
                }
                commands.add(backCmd);
                System.out.println(backCmd + " - Назад в главное меню");

                String action = InputReader.readLine("Введите команду:", commands, MAX_CYCLES);
                if (action == null || action.equals(backCmd)) break;
                if (action.equals(nextCmd)) feed = FeedService.next(feed);
                else if (action.equals(prevCmd)) feed = FeedService.prev(feed);
            }
        } else {
            final String nextCmd = "next";
            final String prevCmd = "prev";
            final String backCmd = "back";
            Feed feed = FeedService.createFeed(tableName, true);
            while (true) {
                clearConsole();
                System.out.println("=== " + feedTitle + " ===");
                System.out.println(feed.toString());

                List<String> commands = new ArrayList<>();
                commands.add("1");
                commands.add("2");
                commands.add("3");
                commands.add("4");
                commands.add("5");
                System.out.println("\nКоманды:");
                if (FeedService.hasNext(feed)) {
                    commands.add(nextCmd);
                    System.out.println(nextCmd + " - Следующая страница (Вправо)");
                }
                if (FeedService.hasPrev(feed)) {
                    commands.add(prevCmd);
                    System.out.println(prevCmd + " - Предыдущая страница (Влево)");
                }
                commands.add(backCmd);
                System.out.println(backCmd + " - Назад в главное меню");

                String action = InputReader.readLine("Введите команду:", commands, MAX_CYCLES);
                if (action == null || action.equals(backCmd)) break;
                if (action.equals(nextCmd)) feed = FeedService.next(feed);
                else if (action.equals(prevCmd)) feed = FeedService.prev(feed);
                else {
                    int id = feed.getId(Integer.parseInt(action));
                    System.out.println("Чтобы подтвердить нажми +");
                    System.out.println("Чтобы удалить нажми -");
                    String com = InputReader.readLine("Введите команду: ", "^[+-]$", 3);
                    if ("+".equals(com)) {
                        PostgreSQL.approve(id, tableName);
                        feed = FeedService.createFeed(tableName, true);
                    } else if ("-".equals(com)) {
                        PostgreSQL.deleteAnnouncement(id, tableName);
                        feed = FeedService.createFeed(tableName, true);
                    }
                }
            }
        }
    }

    private void clearConsole() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}