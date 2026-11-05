package org.example;

import java.sql.*;
import java.util.*;

public class PostgreSQL {
    //  здесь нужно ввести данные своей бд
    private static final String URL = "jdbc:postgresql://localhost:5432/portal";
    private static final String USER = "postgres";
    private static final String PASSWORD = "Ghost676752";

    // SELECT
    static private String executeQuery(String sql) {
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
        return !"".equals(executeQuery("SELECT ID FROM users WHERE email='" + email + "'"));
    }

    public static String getPassword(String email) {
        return executeQuery("SELECT passwordhash FROM users WHERE email='" + email + "'");
    }

    public static int getID(String email) {
        return Integer.valueOf(executeQuery("SELECT id FROM users WHERE email='" + email + "'"));
    }

    public static String getName(String email) {
        return executeQuery("SELECT name FROM users WHERE email='" + email + "'");
    }

    public static String getDescription(String email) {
        return executeQuery("SELECT description FROM users WHERE email='" + email + "'");
    }

    public static int getRoomNum(String email) {
        return Integer.valueOf(executeQuery("SELECT roomnum FROM users WHERE email='" + email + "'"));
    }

    public static String getContact(String email) {
        return executeQuery("SELECT contact FROM users WHERE email='" + email + "'");
    }

    public static int getRating(String email) {
        return Integer.valueOf(executeQuery("SELECT rating FROM users WHERE email='" + email + "'"));
    }

    public static User getUser(String email) {
        int id = getID(email);
        String name = getName(email);
        String description = getDescription(email);
        int roomNum = getRoomNum(email);
        String contact = getContact(email);
        int rating = getRating(email);
        return new User(id, name, email, description, roomNum, contact, rating);
    }

    public static int getNewID() {
        String id = executeQuery("SELECT MAX(id) FROM users");
        if (id == null) {
            return 1;
        }
        return Integer.valueOf(id) + 1;
    }

    // Метод для INSERT/UPDATE/DELETE
    private static int executeUpdate(String sql) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {
            return stmt.executeUpdate(sql);
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public static void addUser(User user, String password) {
        executeUpdate("INSERT INTO users (name, email, description, roomNum, contact, passwordhash, rating)" +
            "VALUES (" +
            "'" + user.getName() + "', " +
            "'" + user.getEmail() + "', " +
            "'" + user.getDescription() + "', " +
            "'" + user.getRoomNum() + "', " +
            "'" + user.getContact() + "', " +
            "'" + password + "', " +
            "'" + user.getRating() + "')");

    }

    //Просмотр таблицы для дебага
    //---------------------------------------
    static private void printSeparator(int[] widths) {
        StringBuilder sb = new StringBuilder("+");
        for (int w : widths) {
            sb.append("-".repeat(w + 2)).append("+");
        }
        System.out.println(sb);
    }

    static private void printRow(List<String> cells, int[] widths) {
        StringBuilder sb = new StringBuilder("|");
        for (int i = 0; i < cells.size(); i++) {
            sb.append(" ").append(padRight(cells.get(i), widths[i])).append(" |");
        }
        System.out.println(sb);
    }

    static private String padRight(String s, int width) {
        return s + " ".repeat(Math.max(0, width - s.length()));
    }

    static void printTable(String sql) {

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();
            /*while (rs.next()) {
                System.out.println(rs.getString(1));
            }*/
            /*while (rs.next()) {
                StringBuilder row = new StringBuilder();
                for (int i = 1; i <= columnCount; i++) {
                    row.append(meta.getColumnName(i))
                        .append(" = ")
                        .append(rs.getString(i))
                        .append(" | ");
                }
                System.out.println(row);
            }*/
            // 1. Имена колонок
            List<String> headers = new ArrayList<>();
            for (int i = 1; i <= columnCount; i++) {
                headers.add(meta.getColumnName(i));
            }

            // 2. Все строки в виде списка списков
            List<List<String>> rows = new ArrayList<>();
            while (rs.next()) {
                List<String> row = new ArrayList<>();
                for (int i = 1; i <= columnCount; i++) {
                    String value = rs.getString(i);
                    row.add(value == null ? "NULL" : value);
                }
                rows.add(row);
            }

            // 3. Считаем ширину каждой колонки (максимум из заголовка и значений)
            int[] widths = new int[columnCount];
            for (int i = 0; i < columnCount; i++) {
                widths[i] = headers.get(i).length();
            }
            for (List<String> row : rows) {
                for (int i = 0; i < columnCount; i++) {
                    widths[i] = Math.max(widths[i], row.get(i).length());
                }
            }

            // 4. Печатаем разделитель, заголовки, разделитель
            printSeparator(widths);
            printRow(headers, widths);
            printSeparator(widths);

            // 5. Печатаем данные
            for (List<String> row : rows) {
                printRow(row, widths);
            }
            printSeparator(widths);

            System.out.println("Строк: " + rows.size());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    //----------------------------------------
}
