package com.mipt.portal1.controller;

import com.mipt.portal1.model.AnnouncementTableName;
import com.mipt.portal1.model.Feed;
import com.mipt.portal1.model.User;
import com.mipt.portal1.model.announcement.Announcement;
import com.mipt.portal1.model.announcement.Item;
import com.mipt.portal1.model.announcement.Task;
import com.mipt.portal1.model.announcement.TaskStatus;
import com.mipt.portal1.repository.PostgreSQL;
import com.mipt.portal1.service.AnnouncementService;
import com.mipt.portal1.service.DealService;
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


    private final DealService dealService = new DealService();

    public void mainMenu() {
        final String itemCmd = "item";
        final String newsCmd = "news";
        final String taskCmd = "task";
        final String addCmd = "add";
        List<String> commands = List.of(itemCmd, newsCmd, taskCmd, addCmd);
        if (!PostgreSQL.isAdmin(currentUser.getID())) {
            while (true) {
                clearConsole();
                System.out.println("=== ГЛАВНОЕ МЕНЮ ===");
                System.out.println(itemCmd + " - Лента вещей");
                System.out.println(newsCmd + " - Лента новостей");
                System.out.println(taskCmd + " - Лента задач");
                System.out.println(addCmd + " - Создать объявление");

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
                }
            }
        } else {
            while (true) {
                clearConsole();
                System.out.println("=== МЕНЮ МОДЕРАТОРА ===");
                System.out.println(itemCmd + " - Список заявок на аренду вещей");
                System.out.println(newsCmd + " - Список заявок на одобрение новостей");
                System.out.println(taskCmd + " - Список заявок на одобрение задач");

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
        final boolean isAdmin = PostgreSQL.isAdmin(currentUser.getID());
        final String nextCmd = "next";
        final String prevCmd = "prev";
        final String backCmd = "back";

        Feed feed = FeedService.createFeed(tableName, isAdmin);
        while (true) {
            clearConsole();
            System.out.println("=== " + feedTitle + " ===");
            System.out.println(feed.toString());

            List<String> commands = new ArrayList<>();
            int announcementsLength = feed.getAnnouncementsLength();
            for (int i = 1; i <= announcementsLength; i++) {
                commands.add(Integer.toString(i));
            }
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
            if (announcementsLength != 0) {
                String tmp = (announcementsLength > 1) ? "1.." + Integer.toString(announcementsLength) : "1";
                System.out.println(tmp + " - Открыть");
            }
            System.out.println(backCmd + " - Назад в главное меню");

            String action = InputReader.readLine("Введите команду:", commands, MAX_CYCLES);
            if (action == null || action.equals(backCmd)) break;
            if (action.equals(nextCmd)) feed = FeedService.next(feed);
            else if (action.equals(prevCmd)) feed = FeedService.prev(feed);
            else {
                boolean modified = openAnnouncement(feed.getAnnouncement(Integer.parseInt(action)), tableName);
                if (modified) {
                    feed = FeedService.createFeed(tableName, isAdmin);
                }
            }
        }
    }

    private void clearConsole() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    private boolean openAnnouncement(Announcement announcement, AnnouncementTableName tableName) {
        if (announcement == null) {
            System.out.println("Объявление не найдено.");
            return false;
        }

        boolean modified = false;
        final String backCmd = "back";
        final String approveCmd = "approve";
        final String rejectCmd = "reject";
        final String takeCmd = "take";
        final String showPerformersCmd = "show";
        final String cancelCmd = "cancel";
        final String bookCmd = "book";
        final String completeCmd = "complete";

        while (true) {
            clearConsole();
            System.out.println("=== ПРОСМОТР ===");
            System.out.println(announcement.toDetailedString());

            boolean isAuthor = currentUser.getID() == announcement.getAuthorId();
            boolean isAdmin = PostgreSQL.isAdmin(currentUser.getID());

            List<String> commands = new ArrayList<>();
            System.out.println("Команды:");

            if (isAdmin){
                commands.add(approveCmd);
                commands.add(rejectCmd);
                System.out.println(approveCmd + " - Одобрить");
                System.out.println(rejectCmd + " - Отклонить и удалить");
            }
            else if (isAuthor){
                if (announcement instanceof Task) {
                    Task task = (Task) announcement;
                    if (task.getStatus() == TaskStatus.AVAILABLE) {
                        commands.add(showPerformersCmd);
                        System.out.println(showPerformersCmd + " - Показать список откликнувшихся и выбрать исполнителя");
                    } else if (task.getStatus() == TaskStatus.IN_PROGRESS) {
                        commands.add(completeCmd);
                        System.out.println(completeCmd + " - Подтвердить выполнение задания");
                    }
                }
            }
            else if (announcement instanceof Task) {
                Task task = (Task) announcement;
                if (!dealService.hasResponded(task, currentUser)){
                    commands.add(takeCmd);
                    System.out.println(takeCmd + " - Откликнуться");
                }
                else {
                    commands.add(cancelCmd);
                    System.out.println(cancelCmd + " - Отменить отклик");
                }
            }
            else if (announcement instanceof Item) {
                commands.add(bookCmd);
                System.out.println(bookCmd + " - Забронировать вещь");
            }

            commands.add(backCmd);
            System.out.println(backCmd + " - Назад в ленту");

            String choice = InputReader.readLine("Введите команду:", commands, MAX_CYCLES);
            if (choice == null || choice.equals(backCmd)) {
                return modified;
            }

            if (isAdmin && choice.equals(approveCmd)) {
                PostgreSQL.approve(announcement.getId(), tableName);
                System.out.println("Объявление одобрено.");
                modified = true;
                return modified;
            }

            if (isAdmin && choice.equals(rejectCmd)) {
                PostgreSQL.delete(announcement.getId(), tableName);
                System.out.println("Объявление удалено.");
                modified = true;
                return modified;
            }

            if (isAuthor && announcement instanceof Task) {
                Task task = (Task) announcement;
                if (choice.equals(showPerformersCmd) && task.getStatus() == TaskStatus.AVAILABLE) {
                    List<User> candidates = dealService.getTaskCandidates(task);
                    if (candidates.isEmpty()) {
                        System.out.println("Откликов пока нет.");
                        InputReader.readLine("Введите команду:", List.of(backCmd), MAX_CYCLES);
                    } else {
                        System.out.println("=== Откликнувшиеся ===");
                        List<String> candidateCommands = new ArrayList<>();
                        for (int i = 0; i < candidates.size(); i++) {
                            User candidate = candidates.get(i);
                            String num = Integer.toString(i + 1);
                            candidateCommands.add(num);
                            System.out.println(num + " - " + candidate.getName() +
                                    " (комната " + candidate.getRoomNum() +
                                    ", рейтинг " + candidate.getRating() +
                                    ", контакт: " + candidate.getContact() + ")");
                        }
                        candidateCommands.add(backCmd);
                        System.out.println(backCmd + " - Назад");

                        String selectedNum = InputReader.readLine("Выберите номер кандидата:", candidateCommands, MAX_CYCLES);
                        if (selectedNum != null && !selectedNum.equals(backCmd)) {
                            User chosenWorker = candidates.get(Integer.parseInt(selectedNum) - 1);
                            if (dealService.selectPerformer(task, currentUser, chosenWorker)) {
                                modified = true;
                            }
                            InputReader.readLine("Введите команду:", List.of(backCmd), MAX_CYCLES);
                        }
                    }
                } else if (choice.equals(completeCmd) && task.getStatus() == TaskStatus.IN_PROGRESS) {
                    if (dealService.completeTask(task, currentUser)) {
                        modified = true;
                    }
                    InputReader.readLine("Введите команду:", List.of(backCmd), MAX_CYCLES);
                }
            }
            else if (announcement instanceof Task) {
                Task task = (Task) announcement;
                if (task.getStatus() == TaskStatus.AVAILABLE) {
                    if (!dealService.hasResponded(task, currentUser)) {
                        commands.add(takeCmd);
                        System.out.println(takeCmd + " - Откликнуться");
                    } else {
                        commands.add(cancelCmd);
                        System.out.println(cancelCmd + " - Отменить отклик");
                    }
                }
            }
//          else if (!isAuthor && announcement instanceof Item && choice.equals(bookCmd)) {
//                dealService.bookItem((Item) announcement, currentUser);
//                InputReader.readLine("Введите команду:", List.of(backCmd), MAX_CYCLES);
//          }
        }
    }
}