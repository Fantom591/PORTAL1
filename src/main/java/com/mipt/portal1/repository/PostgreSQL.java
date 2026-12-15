package com.mipt.portal1.repository;

import com.mipt.portal1.model.*;
import com.mipt.portal1.model.announcement.*;
import com.mipt.portal1.model.categories.*;
import com.mipt.portal1.model.searchTools.SearchCondition;
import com.mipt.portal1.model.searchTools.Sorting;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PostgreSQL {
    private static final String URL = "jdbc:postgresql://localhost:5432/portal";
    private static final String USER = "postgres";
    private static final String PASSWORD = "0";
    
    private PostgreSQL() {
    }
    
    private static String executeQuery(String sql) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                return rs.getString(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "";
    }
    
    public static Boolean isContainsEmail(String email) {
        return !"".equals(executeQuery("SELECT id FROM users WHERE email='" + email + "'"));
    }
    
    public static Boolean isAdmin(int id) {
        return "t".equals(executeQuery("SELECT is_admin FROM users WHERE id=" + id));
    }
    
    public static String getEmail(int id) {
        return executeQuery("SELECT email FROM users WHERE id=" + id);
    }
    
    public static Password getPassword(String email) {
        return new Password(
            executeQuery("SELECT password_hash FROM users WHERE email='" + email + "'"),
            executeQuery("SELECT salt FROM users WHERE email='" + email + "'")
        );
    }
    
    public static int getID(String email) {
        return Integer.valueOf(executeQuery("SELECT id FROM users WHERE email='" + email + "'"));
    }
    
    public static String getName(int id) {
        return executeQuery("SELECT name FROM users WHERE id=" + id);
    }
    
    public static String getDescription(int id) {
        return executeQuery("SELECT description FROM users WHERE id=" + id);
    }
    
    public static int getRoomNum(int id) {
        return Integer.valueOf(executeQuery("SELECT room_num FROM users WHERE id=" + id));
    }
    
    public static String getContact(int id) {
        return executeQuery("SELECT contact FROM users WHERE id=" + id);
    }
    
    public static int getRating(int id) {
        return Integer.valueOf(executeQuery("SELECT rating FROM users WHERE id=" + id));
    }
    
    public static User getUser(int id) {
        String email = getEmail(id);
        if (email.equals("")) return null;
        String name = getName(id);
        String description = getDescription(id);
        int roomNum = getRoomNum(id);
        String contact = getContact(id);
        int rating = getRating(id);
        return new User(id, email, name, description, roomNum, contact, rating);
    }
    
    public static int getNewID() {
        String id = executeQuery("SELECT MAX(id) FROM users");
        if (id == null || id.isEmpty()) {
            return 1;
        }
        return Integer.valueOf(id) + 1;
    }
    
    private static int executeUpdate(String sql) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql, Statement.RETURN_GENERATED_KEYS);
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
    
    public static void approve(int id, FeedableTables tableName) {
        String sql = "UPDATE " + tableName.getTableName() + " SET status='AVAILABLE' WHERE id=" + id + ";";
        executeUpdate(sql);
    }
    
    public static void deleteAnnouncement(int id, FeedableTables tableName) {
        String sql = "DELETE FROM " + tableName.getTableName() + " WHERE id=" + id + ";";
        executeUpdate(sql);
    }
    
    public static void addUser(User user, Password password) {
        executeUpdate("INSERT INTO users (name, email, description, room_num, contact, password_hash, salt, rating) " +
            "VALUES (" +
            "'" + user.getName() + "', " +
            "'" + user.getEmail() + "', " +
            "'" + user.getDescription() + "', " +
            user.getRoomNum() + ", " +
            "'" + user.getContact() + "', " +
            "'" + password.hash() + "', " +
            "'" + password.salt() + "', " +
            user.getRating() + ")");
    }
    
    public static void deleteUser(int id) {
        executeUpdate("DELETE FROM users WHERE id = " + id);
    }
    
    public static User changeUserName(int id, String name) {
        executeUpdate("UPDATE users SET name = '" + name + "' WHERE id = " + id);
        return getUser(id);
    }
    
    public static User changeUserDescription(int id, String description) {
        executeUpdate("UPDATE users SET description = '" + description + "' WHERE id = " + id);
        return getUser(id);
    }
    
    public static User changeUserRoomNum(int id, int roomNum) {
        executeUpdate("UPDATE users SET room_num = " + roomNum + " WHERE id = " + id);
        return getUser(id);
    }
    
    public static User changeUserContact(int id, String contact) {
        executeUpdate("UPDATE users SET contact = '" + contact + "' WHERE id = " + id);
        return getUser(id);
    }
    
    public static int addAnnouncement(Announcement announcement) {
        if (announcement instanceof Item) return addItem((Item) announcement);
        if (announcement instanceof News) return addNews((News) announcement);
        if (announcement instanceof Task) return addTask((Task) announcement);
        throw new IllegalArgumentException("Unknown announcement type");
    }
    
    public static int addItem(Item item) {
        return executeUpdate("INSERT INTO items (author_id, title, description, status, created_at, rent_condition, location, rating, category) " +
            "VALUES (" +
            item.getAuthorId() + ", " +
            "'" + item.getTitle() + "', " +
            "'" + item.getDescription() + "', " +
            "'" + item.getStatus() + "', " +
            "'" + item.getCreatedAt() + "', " +
            "'" + item.getRentCondition().getName() + "', " +
            "'" + item.getLocation() + "', " +
            "'" + item.getRating() + "', " +
            "'" + item.getCategory().getName() + "')");
    }
    
    public static void setItemTaker(int itemId, int takerId) {
        String sql = "UPDATE items SET taker_id = " + takerId + " WHERE id = " + itemId + ";";
        executeUpdate(sql);
    }
    
    public static void clearItemTaker(int itemId) {
        String sql = "UPDATE items SET taker_id = NULL WHERE id = " + itemId + ";";
        executeUpdate(sql);
    }
    
    public static int addNews(News news) {
        return executeUpdate("INSERT INTO news (author_id, title, description, category, created_at) " +
            "VALUES (" +
            news.getAuthorId() + ", " +
            "'" + news.getTitle() + "', " +
            "'" + news.getDescription() + "', " +
            "'" + news.getCategory().getName() + "', " +
            "'" + news.getCreatedAt() + "')");
    }
    
    public static int addTask(Task task) {
        return executeUpdate("INSERT INTO tasks (author_id, title, description, status, created_at, category, payment_type, rating) " +
            "VALUES (" +
            task.getAuthorId() + ", " +
            "'" + task.getTitle() + "', " +
            "'" + task.getDescription() + "', " +
            "'" + task.getStatus().name() + "', " +
            "'" + task.getCreatedAt() + "', " +
            "'" + task.getCategory().getName() + "', " +
            "'" + task.getPaymentType().getName() + "', " +
            task.getRating() + ")");
    }
    
    public static void setTaskPerformer(int taskId, int performerId) {
        String sql = "UPDATE tasks SET performer_id = " + performerId + " WHERE id = " + taskId + ";";
        executeUpdate(sql);
    }
    
    public static void clearTaskPerformer(int taskId) {
        String sql = "UPDATE tasks SET performer_id = NULL WHERE id = " + taskId + ";";
        executeUpdate(sql);
    }
    
    public static int addNotification(Notification notification) {
        String statusSql = (notification.getStatus() == null || notification.getStatus().isBlank())
            ? "DEFAULT"
            : "'" + notification.getStatus() + "'";
        return executeUpdate("INSERT INTO notifications (user_id, title, message, status) " +
            "VALUES (" +
            notification.getUserId() + ", " +
            "'" + notification.getTitle() + "', " +
            "'" + notification.getMessage() + "', " +
            statusSql + ")");
    }
    
    public static void updateNotificationStatus(int notificationId, String status) {
        String sql = "UPDATE notifications SET status = '" + status + "' WHERE id = " + notificationId + ";";
        executeUpdate(sql);
    }
    
    private static String buildFilterCondition(FeedableTables tableName, boolean isAdmin, int userId) {
        if (tableName == FeedableTables.NOTIFICATIONS) {
            return " WHERE user_id = " + userId + " ";
        }
        if (tableName == FeedableTables.REVIEWS) {
            return " WHERE to_user_id = " + userId + " ";
        }
        return isAdmin ? " WHERE status = 'WAIT' " : " WHERE status <> 'WAIT' ";
    }
    
    private static String appendCondition(String whereClause, String extraCondition) {
        if (whereClause.isBlank()) {
            return " WHERE " + extraCondition + " ";
        }
        return whereClause + " AND " + extraCondition + " ";
    }
    
    
    public static List<Feedable> getFirstPage(int limit, FeedableTables tableName, boolean isAdmin, int userId, Sorting sort, SearchCondition cond) {
        String where = buildFilterCondition(tableName, isAdmin, userId);
        String sql = "SELECT * FROM " + tableName.getTableName() + where + cond.getSqlCommand() + " ORDER BY " + sort.getSqlCommand() + getIdOrder(tableName) + " LIMIT " + limit;
        return fetchPage(sql, tableName);
    }
    
    public static boolean hasNextPage(int lastNum, FeedableTables tableName, boolean isAdmin, int userId, Sorting sort, SearchCondition cond) {
        if (lastNum < 0) return false;
        String where = buildFilterCondition(tableName, isAdmin, userId);
        String sql = "SELECT id FROM " + tableName.getTableName() + where + cond.getSqlCommand() + " ORDER BY " + sort.getSqlCommand() + getIdOrder(tableName) + " LIMIT 1 OFFSET " + lastNum;
        String res = executeQuery(sql);
        if (res == null || res.isEmpty()) return false;
        return true;
    }
    
    public static boolean hasPrevPage(int firstNum, FeedableTables tableName, boolean isAdmin, int userId, Sorting sort, SearchCondition cond) {
        if (firstNum < 0) return false;
        String where = buildFilterCondition(tableName, isAdmin, userId);
        String sql = "SELECT id FROM " + tableName.getTableName() + where + cond.getSqlCommand() + " ORDER BY " + sort.getSqlCommand() + getIdOrder(tableName) + " LIMIT 1";
        String res = executeQuery(sql);
        if (res == null || res.isEmpty()) return false;
        try {
            return firstNum != Integer.parseInt(res);
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    public static List<Feedable> getNextPage(int lastNum, int limit, FeedableTables tableName, boolean isAdmin, int userId, Sorting sort, SearchCondition cond) {
        String where = buildFilterCondition(tableName, isAdmin, userId);
        String sql = "SELECT * FROM " + tableName.getTableName() + where + cond.getSqlCommand() + " ORDER BY " + sort.getSqlCommand() + getIdOrder(tableName) + " LIMIT " + limit + " OFFSET " + lastNum;
        return fetchPage(sql, tableName);
    }
    
    public static List<Feedable> getPrevPage(int firstNum, int limit, FeedableTables tableName, boolean isAdmin, int userId, Sorting sort, SearchCondition cond) {
        String where = buildFilterCondition(tableName, isAdmin, userId);
        firstNum--;
        String sql = "SELECT * FROM " + tableName.getTableName() + where + cond.getSqlCommand() + " ORDER BY " + sort.getSqlCommand() + getIdOrder(tableName) + " LIMIT " + limit + " OFFSET " + firstNum;
        return fetchPage(sql, tableName);
    }
    
    private static List<Feedable> fetchPage(String sql, FeedableTables tableName) {
        List<Feedable> result = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                result.add(resSetToFeedable(rs, tableName));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }
    
    private static Feedable resSetToFeedable(ResultSet rs, FeedableTables tableName) throws SQLException, IllegalArgumentException {
        int id = rs.getInt("id");

        if (tableName == FeedableTables.NOTIFICATIONS) {
            int userId = rs.getInt("user_id");
            String title = rs.getString("title");
            String message = rs.getString("message");
            String status = rs.getString("status");
            return new Notification(id, userId, title, message, status);
        }

        if (tableName == FeedableTables.REVIEWS) {
            return resSetToReview(rs);
        }
        
        int authorId = rs.getInt("author_id");
        String title = rs.getString("title");
        String description = rs.getString("description");
        LocalDateTime createdAt = rs.getTimestamp("created_at") != null
            ? rs.getTimestamp("created_at").toLocalDateTime()
            : null;
        
        switch (tableName) {
            case ITEMS:
                ItemStatus itemStatus = ItemStatus.valueOf(rs.getString("status"));
                RentCondition rentCondition = RentCondition.getFromDB(rs.getString("rent_condition"));
                String location = rs.getString("location");
                Integer takerId = rs.getObject("taker_id", Integer.class);
                ItemsCategory categoryIt = ItemsCategory.getFromDB(rs.getString("category"));
                int rating=Integer.parseInt(rs.getString("rating"));
                return new Item(id, authorId, title, description, itemStatus, createdAt, rentCondition, location, takerId, categoryIt,rating);
            case NEWS:
                NewsCategory categoryN = NewsCategory.getFromDB(rs.getString("category"));
                return new News(id, authorId, title, description, createdAt, categoryN);
            case TASKS:
                TaskStatus taskStatus = TaskStatus.valueOf(rs.getString("status"));
                TasksCategory categoryT = TasksCategory.getFromDB(rs.getString("category"));
                PaymentType paymentType = PaymentType.getFromDB(rs.getString("payment_type"));
                int rating1 = rs.getInt("rating");
                Integer performerId = rs.getObject("performer_id", Integer.class);
                return new Task(id, authorId, title, description, taskStatus, createdAt, categoryT, paymentType, rating1, performerId);
            default:
                throw new IllegalArgumentException("Unknown table name: " + tableName);
        }
    }
    
    private static void printSeparator(int[] widths) {
        StringBuilder sb = new StringBuilder("+");
        for (int w : widths) {
            sb.append("-".repeat(w + 2)).append("+");
        }
        System.out.println(sb);
    }
    
    private static void printRow(List<String> cells, int[] widths) {
        StringBuilder sb = new StringBuilder("|");
        for (int i = 0; i < cells.size(); i++) {
            sb.append(" ").append(padRight(cells.get(i), widths[i])).append(" |");
        }
        System.out.println(sb);
    }
    
    private static String padRight(String s, int width) {
        return s + " ".repeat(Math.max(0, width - s.length()));
    }
    
    static void printTable(String sql) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();
            
            List<String> headers = new ArrayList<>();
            for (int i = 1; i <= columnCount; i++) {
                headers.add(meta.getColumnName(i));
            }
            
            List<List<String>> rows = new ArrayList<>();
            while (rs.next()) {
                List<String> row = new ArrayList<>();
                for (int i = 1; i <= columnCount; i++) {
                    String value = rs.getString(i);
                    row.add(value == null ? "NULL" : value);
                }
                rows.add(row);
            }
            
            int[] widths = new int[columnCount];
            for (int i = 0; i < columnCount; i++) {
                widths[i] = headers.get(i).length();
            }
            for (List<String> row : rows) {
                for (int i = 0; i < columnCount; i++) {
                    widths[i] = Math.max(widths[i], row.get(i).length());
                }
            }
            
            printSeparator(widths);
            printRow(headers, widths);
            printSeparator(widths);
            
            for (List<String> row : rows) {
                printRow(row, widths);
            }
            printSeparator(widths);
            
            System.out.println("Строк: " + rows.size());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public static void addItemResponse(int itemId, int userId) {
        String sql = "INSERT INTO items_responses (item_id, user_id) VALUES (" + itemId + ", " + userId + ") ON CONFLICT DO NOTHING;";
        executeUpdate(sql);
    }
    
    public static void removeItemResponse(int itemId, int userId) {
        String sql = "DELETE FROM items_responses WHERE item_id = " + itemId + " AND user_id = " + userId + ";";
        executeUpdate(sql);
    }
    
    public static void clearItemResponses(int itemId) {
        String sql = "DELETE FROM items_responses WHERE item_id = " + itemId + ";";
        executeUpdate(sql);
    }
    
    public static List<Integer> getItemResponderIds(int itemId) {
        List<Integer> userIds = new ArrayList<>();
        String sql = "SELECT user_id FROM items_responses WHERE item_id = " + itemId + ";";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                userIds.add(rs.getInt("user_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return userIds;
    }
    
    public static void updateItemStatus(int itemId, ItemStatus status) {
        String sql = "UPDATE items SET status = '" + status.name() + "' WHERE id = " + itemId + ";";
        executeUpdate(sql);
    }
    
    public static boolean hasItemResponse(int itemId, int userId) {
        String sql = "SELECT 1 FROM items_responses WHERE item_id = " + itemId + " AND user_id = " + userId + " LIMIT 1;";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public static void addTaskResponse(int taskId, int userId) {
        String sql = "INSERT INTO tasks_responses (task_id, user_id) VALUES (" + taskId + ", " + userId + ") ON CONFLICT DO NOTHING;";
        executeUpdate(sql);
    }
    
    public static void removeTaskResponse(int taskId, int userId) {
        String sql = "DELETE FROM tasks_responses WHERE task_id = " + taskId + " AND user_id = " + userId + ";";
        executeUpdate(sql);
    }
    
    public static void clearTaskResponses(int taskId) {
        String sql = "DELETE FROM tasks_responses WHERE task_id = " + taskId + ";";
        executeUpdate(sql);
    }
    
    public static List<Integer> getTaskResponderIds(int taskId) {
        List<Integer> userIds = new ArrayList<>();
        String sql = "SELECT user_id FROM tasks_responses WHERE task_id = " + taskId + ";";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                userIds.add(rs.getInt("user_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return userIds;
    }
    
    public static void updateTaskStatus(int taskId, TaskStatus status) {
        String sql = "UPDATE tasks SET status = '" + status.name() + "' WHERE id = " + taskId + ";";
        executeUpdate(sql);
    }
    
    public static boolean hasTaskResponse(int taskId, int userId) {
        String sql = "SELECT 1 FROM tasks_responses WHERE task_id = " + taskId + " AND user_id = " + userId + " LIMIT 1;";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private static String getIdOrder(FeedableTables tableName) {
        if (tableName == FeedableTables.NOTIFICATIONS || tableName == FeedableTables.REVIEWS) {
            return " id DESC";
        }
        return " id ASC";
    }

    public static List<Feedable> getUserAnnouncements(FeedableTables tableName, int userId) {
        return fetchPage("SELECT * FROM " + tableName.getTableName() + " WHERE author_id = " + userId + " ORDER BY id DESC;", tableName);
    }
    
    public static List<Feedable> getRespondedAnnouncements(FeedableTables tableName, int userId) {
        String fk = tableName == FeedableTables.ITEMS ? "item_id" : "task_id";
        String sql = "SELECT * FROM " + tableName.getTableName() + " WHERE id IN (SELECT " + fk + " FROM "
            + tableName.getTableName() + "_responses WHERE user_id = " + userId + ") ORDER BY id DESC;";
        return fetchPage(sql, tableName);
    }

    public static int addReview(Review review) {
        String commentSql = (review.getComment() == null || review.getComment().isBlank())
                ? "NULL"
                : "'" + review.getComment() + "'";
        String createdAtSql = (review.getCreatedAt() == null)
                ? "DEFAULT"
                : "'" + review.getCreatedAt() + "'";

        return executeUpdate("INSERT INTO reviews (from_user_id, to_user_id, category, announcement_id, mark, rating_delta, comment, created_at) " +
                "VALUES (" +
                review.getFromUserId() + ", " +
                review.getToUserId() + ", " +
                "'" + review.getCategory().name() + "', " +
                review.getAnnouncementId() + ", " +
                review.getMark() + ", " +
                review.getRatingDelta() + ", " +
                commentSql + ", " +
                createdAtSql + ")");
    }

    public static boolean hasReview(int fromUserId, ReviewCategory category, int announcementId) {
        String sql = "SELECT 1 FROM reviews WHERE from_user_id = " + fromUserId +
                " AND category = '" + category.name() + "'" +
                " AND announcement_id = " + announcementId + " LIMIT 1;";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private static List<Review> fetchReviews(String sql) {
        List<Review> result = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                result.add(resSetToReview(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    private static Review resSetToReview(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int fromUserId = rs.getInt("from_user_id");
        int toUserId = rs.getInt("to_user_id");
        ReviewCategory category = ReviewCategory.valueOf(rs.getString("category"));
        int announcementId = rs.getInt("announcement_id");
        int mark = rs.getInt("mark");
        int ratingDelta = rs.getInt("rating_delta");
        String comment = rs.getString("comment");
        LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();

        return new Review(id, fromUserId, toUserId, category, announcementId, mark, ratingDelta, comment, createdAt);
    }

    public static List<Review> getReviewsForUser(int toUserId) {
        return fetchReviews("SELECT * FROM reviews WHERE to_user_id = " + toUserId + " ORDER BY created_at DESC;");
    }

    public static List<Review> getReviewsFromUser(int fromUserId) {
        return fetchReviews("SELECT * FROM reviews WHERE from_user_id = " + fromUserId + " ORDER BY created_at DESC;");
    }

    public static void addUserRating(int userId, int delta) {
        String sql = "UPDATE users SET rating = rating + " + delta + " WHERE id = " + userId + ";";
        executeUpdate(sql);
    }

    public static int getTotalCount(FeedableTables tableName, boolean isAdmin, int userId, SearchCondition cond) {
        String where = buildFilterCondition(tableName, isAdmin, userId);
        String sql = "SELECT COUNT(*) FROM " + tableName.getTableName() + where + cond.getSqlCommand();
        String res = executeQuery(sql);
        if (res == null || res.isEmpty()) return 0;
        try {
            return Integer.parseInt(res);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

}
