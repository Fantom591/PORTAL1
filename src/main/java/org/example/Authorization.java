package org.example;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Authorization {
    private static Map<String, User> PostgreSQL = new HashMap<>(); //вместо неё данные получаем с бд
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
            if (PostgreSQL.containsKey(email)) {
                break;
            } else {
                println("Ошибка: Такого пользователя нет");
                Amountoftry--;
                println("Осталось " + Amountoftry + " попыток");
            }
        }
        User user = PostgreSQL.get(email);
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
        int Amountoftry = 3;
        String email;
        while (true) {
            if (Amountoftry == 0) {
                println("Ваши попытки истекли\n" +
                        "ВЫ ЗАБЛОКИРОВАНЫ!!!");
                return null;
            }
            print("Введите почту: ");
            email = scan();
            if (email.matches(".+@phystech.edu")) {
                if (PostgreSQL.containsKey(email)) {
                    println("Ошибка: Аккаунт уже существует");
                    Amountoftry--;
                    println("Осталось " + Amountoftry + " попыток");
                } else
                    break;
            } else {
                println("Ошибка: логин должен соответствовать почте Физтеха");
                Amountoftry--;
                println("Осталось " + Amountoftry + " попыток");
            }
        }
        print("Введите пароль: ");
        String password = scan();
        print("Введите ваше имя: ");
        String Name = scan();
        String contact;
        while (true) {
            if (Amountoftry == 0) {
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
                Amountoftry--;
                println("Осталось " + Amountoftry + " попыток");
            }
        }
        int roomnum = 0;
        while (true) {
            if (Amountoftry == 0) {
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
            Amountoftry--;
            println("Осталось " + Amountoftry + " попыток");
        }
        print("Напишите о себе: ");
        scan.nextLine();
        String description = scan.nextLine();
        //отправляем пользователя в БД
        User user = new User(Name, description, roomnum, contact, email, password);
        PostgreSQL.put(email, user);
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
