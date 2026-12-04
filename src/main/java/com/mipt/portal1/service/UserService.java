package com.mipt.portal1.service;

import com.mipt.portal1.util.ConsoleUI;

import com.mipt.portal1.model.User;
import com.mipt.portal1.repository.PostgreSQL;
import com.mipt.portal1.util.InputReader;
import java.util.List;

public class UserService {
    private static final int MAX_ATTEMPTS = 3;
    private static final int MAX_DESCRIPTION_LINES = 10;
    private static final String MENU_MESSAGE = "Выберите поле для изменения:";

    public static User modify(User user) {
        if (user == null) {
            return null;
        }

        while (true) {
            ConsoleUI.clear();
            ConsoleUI.header("РЕДАКТИРОВАНИЕ ПРОФИЛЯ");
            System.out.println(user);
            ConsoleUI.section("Команды");
            ConsoleUI.cmd("name", "Имя");
            ConsoleUI.cmd("description", "Описание");
            ConsoleUI.cmd("room", "Номер комнаты");
            ConsoleUI.cmd("contact", "Контакт");
            ConsoleUI.cmd("delete", "Удалить аккаунт");
            ConsoleUI.cmd("esc", "Выход");

            String choice = InputReader.readLine(
                    MENU_MESSAGE,
                    List.of("name", "description", "room", "contact", "delete"),
                    MAX_ATTEMPTS
            );

            if (choice == null) {
                return user;
            }

            switch (choice) {
                case "name":
                    user = modifyName(user);
                    break;
                case "description":
                    user = modifyDescription(user);
                    break;
                case "room":
                    user = modifyRoomNum(user);
                    break;
                case "contact":
                    user = modifyContact(user);
                    break;
                case "delete":
                    return delete(user);
                default:
                    break;
            }
        }
    }

    public static User delete(User user) {
        if (user == null) {
            return null;
        }
        if (PostgreSQL.isAdmin(user.getID())){
            return user;
        }
        PostgreSQL.deleteUser(user.getID());
        return null;
    }

    private static User modifyName(User user) {
        String name = InputReader.readLine(
                "Введите ваше имя: ",
                ".+",
                MAX_ATTEMPTS,
                "Ошибка: имя не должно быть пустым"
        );
        if (name == null) {
            return user;
        }
        user = PostgreSQL.changeUserName(user.getID(), name);
        return user;
    }

    private static User modifyDescription(User user) {
        String description = InputReader.readText("Напишите о себе:", MAX_DESCRIPTION_LINES);
        if (description == null || description.isBlank()) {
            return user;
        }
        user = PostgreSQL.changeUserDescription(user.getID(), description);
        return user;
    }

    private static User modifyRoomNum(User user) {
        String room = InputReader.readLine(
                "Введите номер комнаты: ",
                "[0-4][0-5][0-9]",
                MAX_ATTEMPTS,
                "Номер комнаты 100-450"
        );
        if (room == null) {
            return user;
        }
        int roomNum = Integer.parseInt(room);
        user = PostgreSQL.changeUserRoomNum(user.getID(), roomNum);
        return user;
    }

    private static User modifyContact(User user) {
        String contact = InputReader.readLine(
                "Введите Телеграм профиль: ",
                "@.+",
                MAX_ATTEMPTS,
                "Ошибка: Тэг юз начинается с @"
        );
        if (contact == null) {
            return user;
        }
        user = PostgreSQL.changeUserContact(user.getID(), contact);
        return user;
    }
}