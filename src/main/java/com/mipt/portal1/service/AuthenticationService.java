package com.mipt.portal1.service;

import com.mipt.portal1.util.ConsoleUI;

import java.util.Scanner;

import com.mipt.portal1.repository.PostgreSQL;
import com.mipt.portal1.model.User;
import com.mipt.portal1.util.InputReader;

public class AuthenticationService {
    private static Scanner scan = new Scanner(System.in);

    private static String scan() {
        return scan.next();
    }

    private static void print(String mes) {
        System.out.print(mes);
    }

    private static void println(String mes) {
        System.out.println(mes);
    }

    private static User enterAccount() {
        System.out.println("Для прекращения нажмите: esc");
        int amountOfTry = 4;
        String email;
        while (true) {
            if (amountOfTry == 0) {
                println("Ваши попытки истекли\n" +
                    "ВЫ ЗАБЛОКИРОВАНЫ!!!");
                return null;
            }
            print("Введите вашу почту: ");
            email = scan();
            if ("esc".equals(email)) return null;
            if (PostgreSQL.isContainsEmail(email)) {
                break;
            } else {
                println("Ошибка: Такого пользователя нет");
                amountOfTry--;
                println("Осталось " + amountOfTry + " попыток");
            }
        }

        while (true) {
            if (amountOfTry == 0) {
                println("Ваши попытки истекли\n" +
                    "ВЫ ЗАБЛОКИРОВАНЫ!!!");
                return null;

            }
            print("Введите пароль: ");
            String password = scan();
            if("esc".equals(password)) return null;
            if (Crypto.checkPassword(password, email)) {
                break;
            } else {
                println("Ошибка: Неверный пароль");
                amountOfTry--;
                println("Осталось " + amountOfTry + " попыток");
            }
        }
        return PostgreSQL.getUser(PostgreSQL.getID(email));
    }

    private static User createAccount() {
        System.out.println("Для прекращения нажмите: esc");
        int amountOfTry = 3;
        String email;
        while (true) {
            if (amountOfTry == 0) {
                println("Ваши попытки истекли");
                return null;
            }
            print("Введите почту: ");
            email = scan();
            if("esc".equals(email)) return null;
            if (email.matches(".+@phystech.edu")) {
                if (PostgreSQL.isContainsEmail(email)) {
                    println("Ошибка: Аккаунт уже существует");
                    amountOfTry--;
                    println("Осталось " + amountOfTry + " попыток");
                } else
                    break;
            } else {
                println("Ошибка: логин должен соответствовать почте Физтеха");
                amountOfTry--;
                println("Осталось попыток: "+amountOfTry);
            }
        }
        print("Введите пароль: ");
        String password = scan();
        if ("esc".equals(password)) return null;
        print("Введите ваше имя: ");
        String name = scan();
        if ("esc".equals(name))return null;
        String contact= InputReader.readLine(
          "Введите Телеграм профиль: ",
          "@.+",3,
          "Ошибка: Тэг юз начинается с @");
        if(contact==null) return null;
        String room = InputReader.readLine(
          "Введите номер комнаты: ",
          "[0-4][0-5][0-9]",
          3,
          "Номер комнаты 100-450"
        );
        if (room==null) return null;
        int roomNum=Integer.parseInt(room);

        print("Напишите о себе: ");
        scan.nextLine();
        String description = scan.nextLine();
        if ("esc".equals(description)) return null;
        User user = new User(PostgreSQL.getNewID(), email, name, description, roomNum, contact, 3);
        PostgreSQL.addUser(user, Crypto.hashPassword(password));
        return PostgreSQL.getUser(PostgreSQL.getID(email));
    }

    public static User start() {
        ConsoleUI.clear();
        ConsoleUI.header("СТУДЕНЧЕСКИЙ ПОРТАЛ");
        ConsoleUI.cmd("1", "Войти в аккаунт");
        ConsoleUI.cmd("2", "Создать аккаунт");
        ConsoleUI.cmd("иное", "Завершить сессию");
        print("\n> ");
        User user;
        String com = scan();
        if ("1".equals(com)) {
            user = enterAccount();
        } else if ("2".equals(com)) {
            user = createAccount();
        } else
            user = null;
        if (user != null) {
            for(int i=0;i<50;i++) System.out.println();
            ConsoleUI.success("Успешный вход. Здравствуйте, " + user.getName() + "!");
            println(user.toString());
        } else {
            println("До свидания");
        }
        return user;
    }


}
