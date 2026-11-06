package com.mipt.portal1.service;

import java.util.Scanner;

import com.mipt.portal1.Controller.PostgreSQL;
import com.mipt.portal1.model.User;
import at.favre.lib.crypto.bcrypt.BCrypt;

public class AuthenticationService {
    public static String hashPassword(String plainPassword) {
        return BCrypt.withDefaults().hashToString(12, plainPassword.toCharArray());
    }
    public static boolean checkPassword(String plainPassword, String storedHash) {
        BCrypt.Result result = BCrypt.verifyer().verify(plainPassword.toCharArray(), storedHash);
        return result.verified;
    }
    private static Scanner scan = new Scanner(System.in);// должен передаваться в фукцию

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
            if (PostgreSQL.isContainsEmail(email)) {
                break;
            } else {
                println("Ошибка: Такого пользователя нет");
                amountOfTry--;
                println("Осталось " + amountOfTry + " попыток");
            }
        }
        String ps = PostgreSQL.getPassword(email);
        while (true) {
            if (amountOfTry == 0) {
                println("Ваши попытки истекли\n" +
                    "ВЫ ЗАБЛОКИРОВАНЫ!!!");
                return null;

            }
            print("Введите пароль: ");
            String password = scan();
            if (checkPassword(password, ps)) {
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
        int amountOfTry = 3;
        String email;
        while (true) {
            if (amountOfTry == 0) {
                println("Ваши попытки истекли\n" +
                    "ВЫ ЗАБЛОКИРОВАНЫ!!!");
                return null;
            }
            print("Введите почту: ");
            email = scan();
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
                println("Осталось " + amountOfTry + " попыток");
            }
        }
        print("Введите пароль: ");
        String password = scan();
        print("Введите ваше имя: ");
        String name = scan();
        String contact;
        while (true) {
            if (amountOfTry == 0) {
                println("Ваши попытки истекли\n" +
                    "ВЫ ЗАБЛОКИРОВАНЫ!!!");
                return null;
            }
            print("Введите Телеграм профиль: ");
            contact = scan();
            if (contact.matches("@.+")) {
                break;
            } else {
                println("Ошибка: Тэг юз начинается с @");
                amountOfTry--;
                println("Осталось " + amountOfTry + " попыток");
            }
        }
        int roomNum = 0;
        while (true) {
            if (amountOfTry == 0) {
                println("Ваши попытки истекли\n" +
                    "ВЫ ЗАБЛОКИРОВАНЫ!!!");
                return null;
            }
            print("Введите номер комнаты: ");
            if (scan.hasNextInt()) {
                roomNum = scan.nextInt();
            } else {
                scan();
            }
            if (roomNum != 0 && roomNum >= 100 && roomNum < 500) {
                break;
            }
            println("Ошибка: Некорректные данные");
            amountOfTry--;
            println("Осталось " + amountOfTry + " попыток");
        }
        print("Напишите о себе: ");
        scan.nextLine();
        String description = scan.nextLine();
        User user = new User(PostgreSQL.getNewID(), name, email, description, roomNum, contact, 3);
        PostgreSQL.addUser(user, hashPassword(password));
        return user;
    }

    public static User start() {
        println("Выбери функцию:\n" +
            "1 - Войти в аккаунт\n" +
            "2 - Создать Аккаунт\n" +
            "иное - завершить сессию");
        User user;
        String com = scan();
        if ("1".equals(com)) {
            user = enterAccount();
        } else if ("2".equals(com)) {
            user = createAccount();
        } else
            user = null;
        if (user != null) {
            println(("Успешный вход\n" +
                "Здравствуйте " + user.getName()));
            println(user.toString());
        } else {
            println("До свидания");
        }
        return user;
    }


}
