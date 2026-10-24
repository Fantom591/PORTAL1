package com.mipt.portal1.service;

import com.mipt.portal1.model.User;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class AuthenticationService {
    private static Map<String, User> postgreSQL = new HashMap<>(); //вместо неё данные получаем с бд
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
        int Amountoftry = 4;
        String email;
        while (true) {
            if (Amountoftry == 0) {
                println("Ваши попытки истекли\n" +
                        "ВЫ ЗАБЛОКИРОВАНЫ!!!");
                return null;
            }
            print("Введите вашу почту: ");
            email = scan();
            if (postgreSQL.containsKey(email)) {
                break;
            } else {
                println("Ошибка: Такого пользователя нет");
                Amountoftry--;
                println("Осталось " + Amountoftry + " попыток");
            }
        }
        User user = postgreSQL.get(email);
        while (true) {
            if (Amountoftry == 0) {
                println("Ваши попытки истекли\n" +
                        "ВЫ ЗАБЛОКИРОВАНЫ!!!");
                return null;

            }
            print("Введите пароль: ");
            String password = scan();
            if (user.getPassword().equals(password)) {
                break;
            } else {
                println("Ошибка: Неверный пароль");
                Amountoftry--;
                println("Осталось " + Amountoftry + " попыток");
            }
        }
        return user;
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
                if (postgreSQL.containsKey(email)) {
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
        String Name = scan();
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
        int roomnum = 0;
        while (true) {
            if (amountOfTry == 0) {
                println("Ваши попытки истекли\n" +
                        "ВЫ ЗАБЛОКИРОВАНЫ!!!");
                return null;
            }
            print("Введите номер комнаты: ");
            if (scan.hasNextInt()) {
                roomnum = scan.nextInt();
            } else {
                scan();
            }
            if (roomnum != 0 && roomnum >= 100 && roomnum < 500) {
                break;
            }
            println("Ошибка: Некорректные данные");
            amountOfTry--;
            println("Осталось " + amountOfTry + " попыток");
        }
        print("Напишите о себе: ");
        scan.nextLine();
        String description = scan.nextLine();
        //отправляем пользователя в БД
        User user = new User(Name, description, roomnum, contact, email, password);
        postgreSQL.put(email, user);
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
