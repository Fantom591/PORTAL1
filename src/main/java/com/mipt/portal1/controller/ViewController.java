package com.mipt.portal1.controller;

import com.mipt.portal1.model.*;
import com.mipt.portal1.model.announcement.*;
import com.mipt.portal1.model.categories.*;
import com.mipt.portal1.model.searchTools.SearchCondition;
import com.mipt.portal1.model.searchTools.Sorting;
import com.mipt.portal1.repository.PostgreSQL;
import com.mipt.portal1.service.AnnouncementService;
import com.mipt.portal1.service.DealService;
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
    
    private final DealService dealService = new DealService();
    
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
                clearConsole();
                System.out.println("=== ГЛАВНОЕ МЕНЮ ===");
                System.out.println(itemCmd + "  - Лента вещей");
                System.out.println(newsCmd + "  - Лента новостей");
                System.out.println(taskCmd + "  - Лента задач");
                System.out.println(addCmd + "   - Создать объявление");
                System.out.println(profCmd + "  - Профиль");
                System.out.println(idCmd + "    - Поиск по ID");
                System.out.println(notifCmd + " - Уведомления");
                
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
            }
        } else {
            while (currentUser != null) {
                clearConsole();
                System.out.println("=== МЕНЮ МОДЕРАТОРА ===");
                System.out.println(itemCmd + " - Список заявок на аренду вещей");
                System.out.println(newsCmd + " - Список заявок на одобрение новостей");
                System.out.println(taskCmd + " - Список заявок на одобрение задач");
                System.out.println(profCmd + " - Профиль");
                System.out.println(idCmd + "   - Поиск по ID");
                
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
            }
        }
    }
    
    private void openProfile() {
        final String editCmd = "edit";
        final String myCmd = "my";
        final String respCmd = "resp";
        final String backCmd = "back";
        while (currentUser != null) {
            clearConsole();
            System.out.println("=== ПРОФИЛЬ ===");
            System.out.println(currentUser);
            System.out.println(editCmd + " - Редактировать профиль");
            System.out.println(myCmd + "   - Мои объявления");
            System.out.println(respCmd + " - Мои отклики");
            System.out.println(backCmd + " - Назад");
            String choice = InputReader.readLine("Введите команду:", List.of(editCmd, myCmd, respCmd, backCmd), MAX_CYCLES);
            if (choice == null || choice.equals(backCmd)) return;
            if (choice.equals(editCmd)) {
                clearConsole();
                currentUser = UserService.modify(currentUser);
                continue;
            }
            List<FeedableTables> tables = choice.equals(myCmd)
                ? List.of(FeedableTables.ITEMS, FeedableTables.TASKS, FeedableTables.NEWS)
                : List.of(FeedableTables.ITEMS, FeedableTables.TASKS);
            System.out.println("Раздел: " + tables);
            String t = InputReader.readLine("Выберите раздел:", tables.stream().map(FeedableTables::getTableName).toList(), MAX_CYCLES);
            if (t == null) continue;
            browseList(FeedableTables.valueOf(t.toUpperCase()), choice.equals(myCmd));
        }
    }
    
    // список своих объявлений (own=true) или объявлений с моим откликом (own=false)
    private void browseList(FeedableTables tableName, boolean own) {
        final String backCmd = "back";
        while (true) {
            List<Feedable> list = own
                ? PostgreSQL.getUserAnnouncements(tableName, currentUser.getID())
                : PostgreSQL.getRespondedAnnouncements(tableName, currentUser.getID());
            Feed feed = new Feed(list, tableName, false, new Sorting(), new SearchCondition(), 1, list.size());
            clearConsole();
            System.out.println("=== " + (own ? "МОИ ОБЪЯВЛЕНИЯ" : "МОИ ОТКЛИКИ") + ": " + tableName + " ===");
            System.out.println(feed);
            List<String> commands = new ArrayList<>();
            for (int i = 1; i <= list.size(); i++) commands.add(Integer.toString(i));
            if (!list.isEmpty()) System.out.println("1.." + list.size() + " - Открыть");
            commands.add(backCmd);
            System.out.println(backCmd + " - Назад");
            String action = InputReader.readLine("Введите команду:", commands, MAX_CYCLES);
            if (action == null || action.equals(backCmd)) return;
            openAnnouncement((Announcement) feed.getAnnouncement(Integer.parseInt(action)), tableName);
        }
    }
    
    private void openNotificationsFeed() {
        browseFeed(FeedableTables.NOTIFICATIONS, "УВЕДОМЛЕНИЯ");
    }
    
    private void lookupProfileById() {
        final boolean isAdmin = PostgreSQL.isAdmin(currentUser.getID());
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
                System.out.println("Такого пользователя не существует");
                InputReader.readLine("Введите команду:", List.of(backCmd), MAX_CYCLES);
            } else {
                System.out.println(user.toString());
                
                if (isAdmin) {
                    List<String> commands = new ArrayList<>();
                    commands.add(deleteCmd);
                    commands.add(backCmd);
                    System.out.println("\nКоманды:");
                    System.out.println(deleteCmd + " - Удалить пользователя");
                    System.out.println(backCmd + " - Продолжить поиск");
                    
                    String choice = InputReader.readLine("Введите команду:", commands, MAX_CYCLES);
                    if (choice != null && choice.equals(deleteCmd)) {
                        UserService.delete(user);
                        System.out.println("Пользователь удалён.");
                        InputReader.readLine("Введите команду:", List.of(backCmd), MAX_CYCLES);
                    }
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
        final boolean isAdmin = PostgreSQL.isAdmin(currentUser.getID());
        final int userId = currentUser.getID();
        final String searchCmd = "search";
        final String nextCmd = "next";
        final String prevCmd = "prev";
        final String backCmd = "back";
        
        var sort = new Sorting();
        var cond = new SearchCondition();
        
        Feed feed = FeedService.createFeed(tableName, isAdmin, userId, sort, cond);
        while (true) {
            clearConsole();
            System.out.println("=== " + feedTitle + " ===");
            System.out.println(feed.toString());
            
            List<String> commands = new ArrayList<>();
            int announcementsLength = feed.getAnnouncementsLength();
            if (announcementsLength != 0) {
                String tmp = (announcementsLength > 1) ? "1.." + Integer.toString(announcementsLength) : "1";
                System.out.println(tmp + " - Открыть");
            }
            for (int i = 1; i <= announcementsLength; i++) {
                commands.add(Integer.toString(i));
            }
            System.out.println("\nКоманды:");
            if (!tableName.equals(FeedableTables.NOTIFICATIONS)) {
                System.out.println(searchCmd + " - Открыть поиск");
                commands.add(searchCmd);
            }
            if (FeedService.hasNext(feed, userId)) {
                commands.add(nextCmd);
                System.out.println(nextCmd + " - Следующая страница (Вправо)");
            }
            if (FeedService.hasPrev(feed, userId)) {
                commands.add(prevCmd);
                System.out.println(prevCmd + " - Предыдущая страница (Влево)");
            }
            commands.add(backCmd);
            
            System.out.println(backCmd + " - Назад в главное меню");
            
            String action = InputReader.readLine("Введите команду:", commands, MAX_CYCLES);
            if (action == null || action.equals(backCmd)) break;
            if (action.equals(nextCmd)) feed = FeedService.next(feed, userId);
            else if (action.equals(prevCmd)) feed = FeedService.prev(feed, userId);
            else if (action.equals(searchCmd)) {
                var res = Searching(sort, cond, tableName.getTableName());
                cond = res.cond;
                sort = res.sort;
                feed = FeedService.createFeed(tableName, isAdmin, userId, sort, cond);
            } else {
                Feedable selectedItem = feed.getAnnouncement(Integer.parseInt(action));
                if (selectedItem instanceof Announcement announcement) {
                    boolean modified = openAnnouncement(announcement, tableName);
                    if (modified) {
                        feed = FeedService.createFeed(tableName, isAdmin, userId, sort, cond);
                    }
                } else if (selectedItem instanceof Notification notification) {
                    openNotification(notification);
                } else if (selectedItem == null) {
                    System.out.println("Элемент не найден.");
                }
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
            System.out.println("=== Поиск ===");
            System.out.println(sortCMD + "     - сортировать вывод");
            System.out.println(searchCMD + "   - искать по названию");
            System.out.println(categoryCMD + " - выбрать категории ");
            System.out.println(backCMD + "     - вернуться назад ");
            String command = InputReader.readLine("", list, MAX_CYCLES);
            if (sortCMD.equals(command)) {
                final String timeCMD = "time";
                final String ratingCMD = "rating";
                final String offCMD = "off";
                List<String> s = new ArrayList<>();
                s.add(timeCMD);
                s.add(offCMD);
                
                System.out.println(sort.getSortInfo());
                System.out.println(timeCMD + "   - сортировать по времени");
                if (!name.equals("news")) {
                    System.out.println(ratingCMD + " - сортировать по рейтингу");
                    s.add(ratingCMD);
                }
                System.out.println(offCMD + "    - отменить сортировку");
                
                String com = InputReader.readLine("Выберите сортировку: ", s, MAX_CYCLES);
                if (offCMD.equals(com)) {
                    sort.deleteSort("created_at");
                    sort.deleteSort("rating");
                    continue;
                }
                String type = InputReader.readLine("В алфавитном порядке? (yes/no) ", "(yes)|(no)", MAX_CYCLES);
                if (com == null || type == null) {
                    System.out.println("Неккоректные данные");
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
                System.out.println("delete - сбросить");
                String search = InputReader.readLine("Введите название: ", ".*", MAX_CYCLES);
                if ("delete".equals(search))
                    cond.deleteCondition("title");
                else
                    cond.addSearch(search);
            } else if (categoryCMD.equals(command)) {
                if (name.equals("news")) {
                    cond = category(cond, name);
                } else {
                    System.out.println("Выберити тип: ");
                    if (name.equals("tasks")) System.out.println("pay - тип оплаты");
                    if (name.equals("items")) System.out.println("pay - условия аренды");
                    System.out.println("category - категория");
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
        System.out.println("delete - удалить категорию");
        System.out.println("Ваберите категорию: ");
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
        System.out.println("delete - удалить категорию");
        System.out.println("Ваберите категорию: ");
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
            System.out.println("Уведомление не найдено.");
            return;
        }
        
        final String backCmd = "back";
        
        while (true) {
            clearConsole();
            System.out.println("=== УВЕДОМЛЕНИЕ ===");
            System.out.println(notification.toDetailedString());
            notification.markAsRead();
            PostgreSQL.updateNotificationStatus(notification.getId(), "Просмотрено");
            System.out.println("Команды:");
            System.out.println(backCmd + " - Назад");
            
            String choice = InputReader.readLine("Введите команду:", List.of(backCmd), MAX_CYCLES);
            if (choice == null || choice.equals(backCmd)) {
                return;
            }
        }
    }
    
    private void clearConsole() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
    
    private boolean openAnnouncement(Announcement announcement, FeedableTables tableName) {
        if (announcement == null) {
            System.out.println("Объявление не найдено.");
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
            System.out.println("=== ПРОСМОТР ===");
            System.out.println(announcement.toDetailedString());
            
            List<String> commands = new ArrayList<>();
            System.out.println("Команды:");
            
            if (isAdmin) {
                commands.add(approveCmd);
                commands.add(rejectCmd);
                System.out.println(approveCmd + " - Одобрить");
                System.out.println(rejectCmd + " - Отклонить и удалить");
            } else if (tableName == FeedableTables.TASKS) {
                addTaskCommands((Task) announcement, isAuthor, commands);
            } else if (tableName == FeedableTables.ITEMS) {
                addItemCommands((Item) announcement, isAuthor, commands);
            }
            if (isAuthor && !isAdmin) {
                commands.add(deleteCmd);
                System.out.println(deleteCmd + " - Удалить объявление");
            }
            
            commands.add(backCmd);
            System.out.println(backCmd + " - Назад в ленту");
            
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
                    System.out.println("Объявление одобрено.");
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
                    System.out.println("Объявление удалено.");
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
    
    private void addTaskCommands(Task task, boolean isAuthor, List<String> commands) {
        if (isAuthor) {
            if (task.getStatus() == TaskStatus.AVAILABLE) {
                commands.add("show");
                System.out.println("show - Показать список откликнувшихся");
            } else if (task.getStatus() == TaskStatus.IN_PROGRESS) {
                commands.add("complete");
                System.out.println("complete - Подтвердить выполнение задания");
            }
        } else {
            if (task.getStatus() == TaskStatus.AVAILABLE) {
                if (!dealService.hasResponded(task, currentUser)) {
                    commands.add("take");
                    System.out.println("take - Откликнуться");
                } else {
                    commands.add("cancel");
                    System.out.println("cancel - Отменить отклик");
                }
            } else if (task.getStatus() == TaskStatus.IN_PROGRESS
                && Integer.valueOf(currentUser.getID()).equals(task.getPerformerId())) {
                commands.add("cancel");
                System.out.println("cancel - Отказаться от задания");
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
                System.out.println("show - Показать список желающих и выбрать получателя");
            } else if (item.getStatus() == ItemStatus.BOOKED || item.getStatus() == ItemStatus.RENTED) {
                commands.add("return");
                System.out.println("return - Подтвердить возврат вещи");
            }
        } else {
            if (item.getStatus() == ItemStatus.AVAILABLE) {
                if (!dealService.hasItemResponded(item, currentUser)) {
                    commands.add("book");
                    System.out.println("book - Забронировать вещь");
                } else {
                    commands.add("cancel");
                    System.out.println("cancel - Отменить заявку на бронь");
                }
            } else if ((item.getStatus() == ItemStatus.BOOKED || item.getStatus() == ItemStatus.RENTED)
                && Integer.valueOf(currentUser.getID()).equals(item.getTakerId())) {
                commands.add("cancel");
                System.out.println("cancel - Отказаться от бронирования");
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
            if (choice.equals("book") && item.getStatus() == ItemStatus.AVAILABLE) {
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
            System.out.println("Откликов пока нет.");
            return null;
        }
        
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
        if (selectedNum == null || selectedNum.equals(backCmd)) {
            return null;
        }
        
        return candidates.get(Integer.parseInt(selectedNum) - 1);
    }
}