package com.mipt.portal1.controller;

import com.mipt.portal1.model.*;
import com.mipt.portal1.model.announcement.*;
import com.mipt.portal1.model.categories.*;
import com.mipt.portal1.model.searchTools.SearchCondition;
import com.mipt.portal1.model.searchTools.Sorting;
import com.mipt.portal1.repository.PostgreSQL;
import com.mipt.portal1.service.*;
import com.mipt.portal1.util.ConsoleUI;
import com.mipt.portal1.util.InputReader;

import java.util.ArrayList;
import java.util.List;

import static java.lang.IO.println;

public class ViewController {
    private User currentUser;
    private static final int MAX_CYCLES = 5;

    public ViewController(User currentUser) {
        this.currentUser = currentUser;
    }
    
    private final DealService dealService = new DealService();
    private final RatingService ratingService = new RatingService();

    public void mainMenu() {
        final String itemCmd = "item";
        final String newsCmd = "news";
        final String taskCmd = "task";
        final String addCmd = "add";
        final String profCmd = "prof";
        final String idCmd = "id";
        final String notifCmd = "notif";
        List<String> commands = List.of(itemCmd, newsCmd, taskCmd, addCmd, profCmd, idCmd, notifCmd);
        
        if (!PostgreSQL.isAdmin(currentUser.getID())) {
            while (currentUser != null) {
                ConsoleUI.header("ГЛАВНОЕ МЕНЮ");
                ConsoleUI.cmd(itemCmd, "Лента вещей");
                ConsoleUI.cmd(newsCmd, "Лента новостей");
                ConsoleUI.cmd(taskCmd, "Лента задач");
                ConsoleUI.cmd(addCmd, "Создать объявление");
                ConsoleUI.cmd(profCmd, "Профиль");
                ConsoleUI.cmd(idCmd, "Поиск по ID");
                ConsoleUI.cmd(notifCmd, "Уведомления");
                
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
                        openProfile();
                        break;
                    case idCmd:
                        lookupProfileById();
                        break;
                    case notifCmd:
                        openNotificationsFeed();
                        break;
                }
                clearConsole();
            }
        } else {
            while (currentUser != null) {
                ConsoleUI.header("МЕНЮ МОДЕРАТОРА");
                ConsoleUI.cmd(itemCmd, "Список заявок на аренду вещей");
                ConsoleUI.cmd(newsCmd, "Список заявок на одобрение новостей");
                ConsoleUI.cmd(taskCmd, "Список заявок на одобрение задач");
                ConsoleUI.cmd(profCmd, "Профиль");
                ConsoleUI.cmd(idCmd, "Поиск по ID");
                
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
                        currentUser = UserService.modify(currentUser);
                        break;
                    case idCmd:
                        lookupProfileById();
                        break;
                }
                clearConsole();
            }
        }
    }
    
    private void openProfile() {
        final String editCmd = "edit";
        final String myCmd = "my";
        final String respCmd = "resp";
        final String revCmd = "reviews";
        final String backCmd = "back";
        while (currentUser != null) {
            clearConsole();
            ConsoleUI.header("ПРОФИЛЬ");
            System.out.println(currentUser);
            ConsoleUI.cmd(editCmd, "Редактировать профиль");
            ConsoleUI.cmd(myCmd, "Мои объявления");
            ConsoleUI.cmd(respCmd, "Мои отклики");
            ConsoleUI.cmd(revCmd, "Отзывы обо мне");
            ConsoleUI.cmd(backCmd, "Назад");
            String choice = InputReader.readLine("Введите команду:", List.of(editCmd, myCmd, respCmd, revCmd, backCmd), MAX_CYCLES);
            if (choice == null || choice.equals(backCmd)) return;
            if (choice.equals(editCmd)) {
                clearConsole();
                currentUser = UserService.modify(currentUser);
                continue;
            }
            if (choice.equals(revCmd)) {
                openReviewsFeed(currentUser);
                continue;
            }
            List<FeedableTables> tables = choice.equals(myCmd)
                ? List.of(FeedableTables.ITEMS, FeedableTables.TASKS, FeedableTables.NEWS)
                : List.of(FeedableTables.ITEMS, FeedableTables.TASKS);
            ConsoleUI.section("Раздел");
            tables.forEach(tb -> ConsoleUI.cmd(tb.getTableName(), switch (tb) { case ITEMS -> "Вещи"; case TASKS -> "Задачи"; default -> "Новости"; }));
            String t = InputReader.readLine("Выберите раздел:", tables.stream().map(FeedableTables::getTableName).toList(), MAX_CYCLES);
            if (t == null) continue;
            browseList(FeedableTables.valueOf(t.toUpperCase()), choice.equals(myCmd));
        }
    }
    
    private void browseList(FeedableTables tableName, boolean own) {
        final String backCmd = "back";
        while (true) {
            List<Feedable> list = own
                ? PostgreSQL.getUserAnnouncements(tableName, currentUser.getID())
                : PostgreSQL.getRespondedAnnouncements(tableName, currentUser.getID());
            Feed feed = new Feed(list, tableName, false, new Sorting(), new SearchCondition(), 1, list.size());
            clearConsole();
            ConsoleUI.header("" + (own ? "МОИ ОБЪЯВЛЕНИЯ" : "МОИ ОТКЛИКИ") + ": " + tableName + "");
            System.out.println(feed);
            List<String> commands = new ArrayList<>();
            for (int i = 1; i <= list.size(); i++) commands.add(Integer.toString(i));
            if (!list.isEmpty()) ConsoleUI.cmd("1.." + list.size(), "Открыть");
            commands.add(backCmd);
            ConsoleUI.cmd(backCmd, "Назад");
            String action = InputReader.readLine("Введите команду:", commands, MAX_CYCLES);
            if (action == null || action.equals(backCmd)) return;
            openAnnouncement((Announcement) feed.getAnnouncement(Integer.parseInt(action)), tableName);
        }
    }
    
    private void openNotificationsFeed() {
        browseFeed(FeedableTables.NOTIFICATIONS, "УВЕДОМЛЕНИЯ");
    }

    private void openReviewsFeed(User targetUser) {
        browseFeed(FeedableTables.REVIEWS, "ОТЗЫВЫ: " + targetUser.getName(), targetUser.getID());
    }

    private void lookupProfileById() {
        final boolean isAdmin = PostgreSQL.isAdmin(currentUser.getID());
        final String revCmd = "reviews";
        final String deleteCmd = "delete";
        final String backCmd = "back";

        while (true) {
            clearConsole();
            String idInput = InputReader.readLine("Введите id:", "\\d+", MAX_CYCLES);
            if (idInput == null) {
                return;
            }

            User user = PostgreSQL.getUser(Integer.parseInt(idInput));
            if (user == null) {
                ConsoleUI.error("Такого пользователя не существует");
                InputReader.readLine("Введите команду:", List.of(backCmd), MAX_CYCLES);
                continue;
            }

            while (true) {
                clearConsole();
                ConsoleUI.header("ПРОФИЛЬ ПОЛЬЗОВАТЕЛЯ");
                System.out.println(user);

                List<String> commands = new ArrayList<>();
                ConsoleUI.section("Команды");
                commands.add(revCmd);
                ConsoleUI.cmd(revCmd, "Отзывы о пользователе");

                if (isAdmin) {
                    commands.add(deleteCmd);
                    ConsoleUI.cmd(deleteCmd, "Удалить пользователя");
                }

                commands.add(backCmd);
                ConsoleUI.cmd(backCmd, "Назад к поиску");

                String choice = InputReader.readLine("Введите команду:", commands, MAX_CYCLES);
                if (choice == null || choice.equals(backCmd)) {
                    break;
                }
                if (choice.equals(revCmd)) {
                    openReviewsFeed(user);
                } else if (isAdmin && choice.equals(deleteCmd)) {
                    UserService.delete(user);
                    ConsoleUI.success("Пользователь удалён.");
                    InputReader.readLine("Введите команду:", List.of(backCmd), MAX_CYCLES);
                    break;
                }
            }
        }
    }
    
    private void openItemsFeed() {
        browseFeed(FeedableTables.ITEMS, "ЛЕНТА ВЕЩЕЙ");
    }
    
    private void openNewsFeed() {
        browseFeed(FeedableTables.NEWS, "ЛЕНТА НОВОСТЕЙ");
    }
    
    private void openTasksFeed() {
        browseFeed(FeedableTables.TASKS, "ЛЕНТА ЗАДАЧ");
    }
    
    record SearchItems(Sorting sort, SearchCondition cond) {
    }

    private void browseFeed(FeedableTables tableName, String feedTitle) {
        browseFeed(tableName, feedTitle, currentUser.getID());
    }

    private void browseFeed(FeedableTables tableName, String feedTitle, int targetUserId) {
        final boolean isAdmin = PostgreSQL.isAdmin(currentUser.getID());
        final String searchCmd = "search";
        final String nextCmd = "next";
        final String prevCmd = "prev";
        final String backCmd = "back";

        var sort = new Sorting();
        var cond = new SearchCondition();

        Feed feed = FeedService.createFeed(tableName, isAdmin, targetUserId, sort, cond);
        while (true) {
            clearConsole();
            int currentPage = FeedService.getCurrentPage(feed);
            int totalPages = FeedService.getTotalPages(feed, targetUserId);
            ConsoleUI.header(feedTitle + " (Стр. " + currentPage + "/" + totalPages + ")");
            System.out.println(feed.toString());

            List<String> commands = new ArrayList<>();
            int announcementsLength = feed.getAnnouncementsLength();
            if (announcementsLength != 0) {
                String tmp = (announcementsLength > 1) ? "1.." + announcementsLength : "1";
                ConsoleUI.cmd(tmp, "Открыть");
            }
            for (int i = 1; i <= announcementsLength; i++) {
                commands.add(Integer.toString(i));
            }
            ConsoleUI.section("Команды");
            if (tableName != FeedableTables.NOTIFICATIONS && tableName != FeedableTables.REVIEWS) {
                ConsoleUI.cmd(searchCmd, "Открыть поиск");
                commands.add(searchCmd);
            }
            if (FeedService.hasNext(feed, targetUserId)) {
                commands.add(nextCmd);
                ConsoleUI.cmd(nextCmd, "Следующая страница (Вправо)");
            }
            if (FeedService.hasPrev(feed, targetUserId)) {
                commands.add(prevCmd);
                ConsoleUI.cmd(prevCmd, "Предыдущая страница (Влево)");
            }
            commands.add(backCmd);
            ConsoleUI.cmd(backCmd, "Назад");

            String action = InputReader.readLine("Введите команду:", commands, MAX_CYCLES);
            if (action == null || action.equals(backCmd)) break;
            if (action.equals(nextCmd)) feed = FeedService.next(feed, targetUserId);
            else if (action.equals(prevCmd)) feed = FeedService.prev(feed, targetUserId);
            else if (action.equals(searchCmd)) {
                var res = Searching(sort, cond, tableName.getTableName());
                cond = res.cond;
                sort = res.sort;
                feed = FeedService.createFeed(tableName, isAdmin, targetUserId, sort, cond);
            } else {
                Feedable selectedItem = feed.getAnnouncement(Integer.parseInt(action));
                if (selectedItem instanceof Announcement announcement) {
                    boolean modified = openAnnouncement(announcement, tableName);
                    if (modified) {
                        feed = FeedService.createFeed(tableName, isAdmin, targetUserId, sort, cond);
                    }
                } else if (selectedItem instanceof Notification notification) {
                    openNotification(notification);
                } else if (selectedItem instanceof Review review) {
                    openReview(review);
                } else if (selectedItem == null) {
                    ConsoleUI.error("Элемент не найден.");
                }
            }
        }
    }

    private void openReview(Review review) {
        if (review == null) {
            ConsoleUI.error("Отзыв не найден.");
            return;
        }

        final String backCmd = "back";
        String authorName = PostgreSQL.getName(review.getFromUserId());

        while (true) {
            clearConsole();
            ConsoleUI.header("ОТЗЫВ");
            if (!authorName.isEmpty()) {
                System.out.println("Автор: " + authorName + " (ID: " + review.getFromUserId() + ")");
            }
            System.out.println(review.toDetailedString());
            ConsoleUI.section("Команды");
            ConsoleUI.cmd(backCmd, "Назад");

            String choice = InputReader.readLine("Введите команду:", List.of(backCmd), MAX_CYCLES);
            if (choice == null || choice.equals(backCmd)) {
                return;
            }
        }
    }
    
    private SearchItems Searching(Sorting sort, SearchCondition cond, String name) {
        final String sortCMD = "sort";
        final String searchCMD = "search";
        final String categoryCMD = "category";
        final String backCMD = "back";
        List<String> list = List.of(sortCMD, searchCMD, categoryCMD, backCMD);
        while (true) {
            ConsoleUI.header("Поиск");
            ConsoleUI.cmd(sortCMD, "сортировать вывод");
            ConsoleUI.cmd(searchCMD, "искать по названию");
            ConsoleUI.cmd(categoryCMD, "выбрать категории ");
            ConsoleUI.cmd(backCMD, "вернуться назад ");
            String command = InputReader.readLine("", list, MAX_CYCLES);
            if (sortCMD.equals(command)) {
                final String timeCMD = "time";
                final String ratingCMD = "rating";
                final String offCMD = "off";
                List<String> s = new ArrayList<>();
                s.add(timeCMD);
                s.add(offCMD);
                
                System.out.println(sort.getSortInfo());
                ConsoleUI.cmd(timeCMD, "сортировать по времени");
                if (!name.equals("news")) {
                    ConsoleUI.cmd(ratingCMD, "сортировать по рейтингу");
                    s.add(ratingCMD);
                }
                ConsoleUI.cmd(offCMD, "отменить сортировку");
                
                String com = InputReader.readLine("Выберите сортировку: ", s, MAX_CYCLES);
                if (offCMD.equals(com)) {
                    sort.deleteSort("created_at");
                    sort.deleteSort("rating");
                    continue;
                }
                String type = InputReader.readLine("В алфавитном порядке? (yes/no) ", "(yes)|(no)", MAX_CYCLES);
                if (com == null || type == null) {
                    ConsoleUI.error("Некорректные данные");
                    continue;
                }
                
                if ("yes".equals(type)) {
                    type = "ASC";
                } else {
                    type = "DESC";
                }
                if (timeCMD.equals(com)) {
                    com = "created_at";
                }
                sort.addSort(com, type);
            } else if (searchCMD.equals(command)) {
                System.out.println("Текущая запись: " + cond.getName());
                ConsoleUI.cmd("delete", "сбросить");
                String search = InputReader.readLine("Введите название: ", ".*", MAX_CYCLES);
                if ("delete".equals(search))
                    cond.deleteCondition("title");
                else
                    cond.addSearch(search);
            } else if (categoryCMD.equals(command)) {
                if (name.equals("news")) {
                    cond = category(cond, name);
                } else {
                    System.out.println("Выберите тип: ");
                    if (name.equals("tasks")) ConsoleUI.cmd("pay", "тип оплаты");
                    if (name.equals("items")) ConsoleUI.cmd("pay", "условия аренды");
                    ConsoleUI.cmd("category", "категория");
                    String com = InputReader.readLine("", "(pay)|(category)", MAX_CYCLES);
                    if (com == null) continue;
                    if ("category".equals(com)) {
                        cond = category(cond, name);
                    } else {
                        cond = condition(cond, name);
                    }
                }
            } else if (command == null || backCMD.equals(command)) {
                return new SearchItems(sort, cond);
            }
        }
    }
    
    private SearchCondition condition(SearchCondition cond, String name) {
        System.out.println("Текущая категория: " + cond.getTypePay());
        ConsoleUI.cmd("delete", "удалить категорию");
        System.out.println("Выберите категорию: ");
        List<String> type = new ArrayList<>();
        switch (name) {
            case "items":
                type = RentCondition.getAll();
                break;
            case "tasks":
                type = PaymentType.getAll();
                break;
        }
        type.add("delete");
        String t = InputReader.readLine("", type, MAX_CYCLES);
        if ("delete".equals(t)) {
            if (name.equals("items"))
                cond.deleteCondition("rent_condition");
            else {
                cond.deleteCondition("payment_type");
            }
        } else if (name.equals("items"))
            cond.addCondition("rent_condition", t);
        else {
            cond.addCondition("payment_type", t);
        }
        return cond;
    }
    
    
    private SearchCondition category(SearchCondition cond, String name) {
        System.out.println("Текущая категория: " + cond.getCateg());
        ConsoleUI.cmd("delete", "удалить категорию");
        System.out.println("Выберите категорию: ");
        List<String> cat = new ArrayList<>();
        switch (name) {
            case "items":
                cat = ItemsCategory.getAll();
                break;
            case "news":
                cat = NewsCategory.getAll();
                break;
            case "tasks":
                cat = TasksCategory.getAll();
                break;
        }
        cat.add("delete");
        String categ = InputReader.readLine("", cat, MAX_CYCLES);
        if ("delete".equals(categ)) {
            cond.deleteCondition("category");
        } else
            cond.addCondition("category", categ);
        return cond;
    }
    
    private void openNotification(Notification notification) {
        if (notification == null) {
            ConsoleUI.error("Уведомление не найдено.");
            return;
        }
        
        final String backCmd = "back";
        
        while (true) {
            clearConsole();
            ConsoleUI.header("УВЕДОМЛЕНИЕ");
            System.out.println(notification.toDetailedString());
            notification.markAsRead();
            PostgreSQL.updateNotificationStatus(notification.getId(), "Просмотрено");
            ConsoleUI.section("Команды");
            ConsoleUI.cmd(backCmd, "Назад");
            
            String choice = InputReader.readLine("Введите команду:", List.of(backCmd), MAX_CYCLES);
            if (choice == null || choice.equals(backCmd)) {
                return;
            }
        }
    }
    
    private void clearConsole() {
        ConsoleUI.clear();
    }
    
    private boolean openAnnouncement(Announcement announcement, FeedableTables tableName) {
        if (announcement == null) {
            ConsoleUI.error("Объявление не найдено.");
            return false;
        }
        final boolean isAdmin = PostgreSQL.isAdmin(currentUser.getID());
        final boolean isAuthor = Integer.valueOf(currentUser.getID()).equals(announcement.getAuthorId());
        final String backCmd = "back";
        final String approveCmd = "approve";
        final String rejectCmd = "reject";
        final String deleteCmd = "delete";
        
        boolean modified = false;
        
        while (true) {
            clearConsole();
            ConsoleUI.header("ПРОСМОТР");
            System.out.println(announcement.toDetailedString());
            printAssignee(announcement);
            
            List<String> commands = new ArrayList<>();
            ConsoleUI.section("Команды");
            
            if (isAdmin) {
                commands.add(approveCmd);
                commands.add(rejectCmd);
                ConsoleUI.cmd(approveCmd, "Одобрить");
                ConsoleUI.cmd(rejectCmd, "Отклонить и удалить");
            } else if (tableName == FeedableTables.TASKS) {
                addTaskCommands((Task) announcement, isAuthor, commands);
            } else if (tableName == FeedableTables.ITEMS) {
                addItemCommands((Item) announcement, isAuthor, commands);
            }
            if (isAuthor && !isAdmin) {
                commands.add(deleteCmd);
                ConsoleUI.cmd(deleteCmd, "Удалить объявление");
            }
            
            commands.add(backCmd);
            ConsoleUI.cmd(backCmd, "Назад в ленту");
            
            String choice = InputReader.readLine("Введите команду:", commands, MAX_CYCLES);
            if (choice == null || choice.equals(backCmd)) {
                return modified;
            }
            
            if (choice.equals(deleteCmd)) {
                String ok = InputReader.readLine("Удалить объявление? (yes/no)", "(yes)|(no)", MAX_CYCLES);
                if ("yes".equals(ok)) {
                    PostgreSQL.deleteAnnouncement(announcement.getId(), tableName);
                    return true;
                }
                continue;
            }
            
            if (isAdmin) {
                if (choice.equals(approveCmd)) {
                    PostgreSQL.approve(announcement.getId(), tableName);
                    ConsoleUI.success("Объявление одобрено.");
                    Notification notification = new Notification(
                        null,
                        announcement.getAuthorId(),
                        "Объявление прошло модерацию: " + announcement.getTitle(),
                        "Ваше объявление " + announcement.getTitle() + " прошло модерацию и теперь доступно к просмотру.",
                        "Новое"
                    );
                    PostgreSQL.addNotification(notification);
                    
                    return true;
                } else if (choice.equals(rejectCmd)) {
                    PostgreSQL.deleteAnnouncement(announcement.getId(), tableName);
                    ConsoleUI.success("Объявление удалено.");
                    Notification notification = new Notification(
                        null,
                        announcement.getAuthorId(),
                        "Объявление не прошло модерацию: " + announcement.getTitle(),
                        "Ваше объявление " + announcement.getTitle() + " не прошло модерацию и было удалено.",
                        "Новое"
                    );
                    PostgreSQL.addNotification(notification);
                    
                    return true;
                }
            } else if (tableName == FeedableTables.TASKS) {
                if (executeTaskCommand((Task) announcement, isAuthor, choice, backCmd)) {
                    modified = true;
                }
            } else if (tableName == FeedableTables.ITEMS) {
                if (executeItemCommand((Item) announcement, isAuthor, choice, backCmd)) {
                    modified = true;
                }
            }
        }
    }
    
    private void printAssignee(Announcement announcement) {
        Integer assigneeId = null;
        String label = null;
        if (announcement instanceof Task task) {
            assigneeId = task.getPerformerId();
            label = "Исполнитель";
        } else if (announcement instanceof Item item) {
            assigneeId = item.getTakerId();
            label = "Закреплено за";
        }
        if (assigneeId == null) return;
        User assignee = PostgreSQL.getUser(assigneeId);
        if (assignee == null) return;
        ConsoleUI.section(label);
        System.out.println(assignee);
    }
    
    private void addTaskCommands(Task task, boolean isAuthor, List<String> commands) {
        if (isAuthor) {
            if (task.getStatus() == TaskStatus.AVAILABLE) {
                commands.add("show");
                ConsoleUI.cmd("show", "Показать список откликнувшихся");
            } else if (task.getStatus() == TaskStatus.IN_PROGRESS) {
                commands.add("complete");
                ConsoleUI.cmd("complete", "Подтвердить выполнение задания");
            }
        } else {
            if (task.getStatus() == TaskStatus.AVAILABLE) {
                if (!dealService.hasResponded(task, currentUser)) {
                    commands.add("take");
                    ConsoleUI.cmd("take", "Откликнуться");
                } else {
                    commands.add("cancel");
                    ConsoleUI.cmd("cancel", "Отменить отклик");
                }
            } else if (task.getStatus() == TaskStatus.IN_PROGRESS
                && Integer.valueOf(currentUser.getID()).equals(task.getPerformerId())) {
                commands.add("cancel");
                ConsoleUI.cmd("cancel", "Отказаться от задания");
            }
        }
    }
    
    private boolean executeTaskCommand(Task task, boolean isAuthor, String choice, String backCmd) {
        boolean modified = false;
        
        if (isAuthor) {
            if (choice.equals("show") && task.getStatus() == TaskStatus.AVAILABLE) {
                List<User> candidates = dealService.getTaskCandidates(task);
                User chosenWorker = chooseCandidateFromList(candidates, backCmd);
                if (chosenWorker != null && dealService.selectPerformer(task, currentUser, chosenWorker)) {
                    modified = true;

                }
                InputReader.readLine("Введите команду:", List.of(backCmd), MAX_CYCLES);
            } else if (choice.equals("complete") && task.getStatus() == TaskStatus.IN_PROGRESS) {
                if (dealService.completeTask(task, currentUser)) {
                    modified = true;
                    askAndLeaveTaskReview(task);
                }
                InputReader.readLine("Введите команду:", List.of(backCmd), MAX_CYCLES);
            }
        } else {
            if (choice.equals("take") && task.getStatus() == TaskStatus.AVAILABLE) {
                dealService.takeTask(task, currentUser);
                InputReader.readLine("Введите команду:", List.of(backCmd), MAX_CYCLES);
            } else if (choice.equals("cancel")) {
                if (task.getStatus() == TaskStatus.AVAILABLE) {
                    dealService.cancelResponse(task, currentUser);
                } else if (task.getStatus() == TaskStatus.IN_PROGRESS) {
                    if (dealService.cancelTask(task, currentUser)) {
                        modified = true;
                    }
                }
                InputReader.readLine("Введите команду:", List.of(backCmd), MAX_CYCLES);
            }
        }
        
        return modified;
    }
    
    private void addItemCommands(Item item, boolean isAuthor, List<String> commands) {
        if (isAuthor) {
            if (item.getStatus() == ItemStatus.AVAILABLE) {
                commands.add("show");
                ConsoleUI.cmd("show", "Показать список желающих и выбрать получателя");
            } else if (item.getStatus() == ItemStatus.BOOKED || item.getStatus() == ItemStatus.RENTED) {
                commands.add("return");
                ConsoleUI.cmd("return", "Подтвердить возврат вещи");
            }
        } else {
            if (item.getStatus() == ItemStatus.AVAILABLE) {
                if (!dealService.hasItemResponded(item, currentUser)) {
                    commands.add("book");
                    ConsoleUI.cmd("book", "Забронировать вещь");
                } else {
                    commands.add("cancel");
                    ConsoleUI.cmd("cancel", "Отменить заявку на бронь");
                }
            } else if ((item.getStatus() == ItemStatus.BOOKED || item.getStatus() == ItemStatus.RENTED)
                && Integer.valueOf(currentUser.getID()).equals(item.getTakerId())) {
                commands.add("cancel");
                ConsoleUI.cmd("cancel", "Отказаться от бронирования");
                if (!PostgreSQL.hasReview(currentUser.getID(), ReviewCategory.ITEM, item.getId())) {
                    commands.add("review");
                    ConsoleUI.cmd("review", "Оставить отзыв владельцу");
                }
            }
        }
    }
    
    private boolean executeItemCommand(Item item, boolean isAuthor, String choice, String backCmd) {
        boolean modified = false;
        
        if (isAuthor) {
            if (choice.equals("show") && item.getStatus() == ItemStatus.AVAILABLE) {
                List<User> candidates = dealService.getItemCandidates(item);
                User chosenTaker = chooseCandidateFromList(candidates, backCmd);
                if (chosenTaker != null && dealService.selectTaker(item, currentUser, chosenTaker)) {
                    modified = true;
                }
                InputReader.readLine("Введите команду:", List.of(backCmd), MAX_CYCLES);
            } else if (choice.equals("return") && (item.getStatus() == ItemStatus.BOOKED || item.getStatus() == ItemStatus.RENTED)) {
                if (dealService.returnItem(item, currentUser)) {
                    modified = true;
                }
                InputReader.readLine("Введите команду:", List.of(backCmd), MAX_CYCLES);
            }
        } else {
            if (choice.equals("review")) {
                askAndLeaveItemReview(item);
                InputReader.readLine("Введите команду:", List.of(backCmd), MAX_CYCLES);
            }
            else if (choice.equals("book") && item.getStatus() == ItemStatus.AVAILABLE) {
                dealService.bookItem(item, currentUser);
                InputReader.readLine("Введите команду:", List.of(backCmd), MAX_CYCLES);
            } else if (choice.equals("cancel")) {
                if (item.getStatus() == ItemStatus.AVAILABLE) {
                    dealService.cancelItemResponse(item, currentUser);
                } else if (item.getStatus() == ItemStatus.BOOKED || item.getStatus() == ItemStatus.RENTED) {
                    if (dealService.cancelItemBooking(item, currentUser)) {
                        modified = true;
                    }
                }
                InputReader.readLine("Введите команду:", List.of(backCmd), MAX_CYCLES);
            }
        }
        
        return modified;
    }
    
    private User chooseCandidateFromList(List<User> candidates, String backCmd) {
        if (candidates.isEmpty()) {
            ConsoleUI.error("Откликов пока нет.");
            return null;
        }
        
        ConsoleUI.header("Откликнувшиеся");
        List<String> candidateCommands = new ArrayList<>();
        for (int i = 0; i < candidates.size(); i++) {
            User candidate = candidates.get(i);
            String num = Integer.toString(i + 1);
            candidateCommands.add(num);
            ConsoleUI.cmd(num, candidate.getName() +
                " (комната " + candidate.getRoomNum() +
                ", рейтинг " + candidate.getRating() +
                ", контакт: " + candidate.getContact() + ")");
        }
        candidateCommands.add(backCmd);
        ConsoleUI.cmd(backCmd, "Назад");
        
        String selectedNum = InputReader.readLine("Выберите номер кандидата:", candidateCommands, MAX_CYCLES);
        if (selectedNum == null || selectedNum.equals(backCmd)) {
            return null;
        }
        
        return candidates.get(Integer.parseInt(selectedNum) - 1);
    }

    private void askAndLeaveTaskReview(Task task) {
        String ok = InputReader.readLine("Оставить отзыв исполнителю? (yes/no)", "(yes)|(no)", MAX_CYCLES);
        if (!"yes".equals(ok)) return;

        String markStr = InputReader.readLine("Оценка от 1 до 5:", "[1-5]", MAX_CYCLES);
        if (markStr == null) return;
        String comment = InputReader.readLine("Комментарий (можно оставить пустым):", ".*", MAX_CYCLES);

        ratingService.leaveTaskReview(task, currentUser, Integer.parseInt(markStr), comment);
    }

    private void askAndLeaveItemReview(Item item) {
        String markStr = InputReader.readLine("Оценка владельцу от 1 до 5:", "[1-5]", MAX_CYCLES);
        if (markStr == null) return;
        String comment = InputReader.readLine("Комментарий (можно оставить пустым):", ".*", MAX_CYCLES);

        ratingService.leaveItemReview(item, currentUser, Integer.parseInt(markStr), comment);
    }
}
