package com.mipt.portal1.util;

import java.util.List;
import java.util.Scanner;
import java.util.regex.Pattern;

public class InputReader {
    private static final Scanner scanner = new Scanner(System.in);
    private static final String ESCAPE_MESSAGE = "Для отмены введите ";
    private static final String INVALID_INPUT_MESSAGE = "Введенные данные некорректны.";
    private static final String ESCAPE_COMMAND = "esc";
    private static final String END_OF_TEXT_MESSAGE = "Ваш ввод должен заканчиваться строкой, содержащей только ";
    private static final String END_OF_TRIES_MESSAGE="Ваши попытки истекли";

    public static String readLine(String message, String validInputRegex, int maxCycles){
        StringBuilder stringBuilder = null;
        Pattern validInputPattern = null;
        if (validInputRegex!=null && !validInputRegex.isEmpty())
            validInputPattern = Pattern.compile(validInputRegex);
        if(message != null && !message.isEmpty()) {
            stringBuilder = new StringBuilder("\n" + ConsoleUI.BOLD + message + ConsoleUI.RESET);
            stringBuilder.append(" ").append(ConsoleUI.GRAY).append("(").append(ESCAPE_COMMAND).append(" — отмена)").append(ConsoleUI.RESET);
        }
        else {
            stringBuilder = new StringBuilder("\n" + ConsoleUI.GRAY + ESCAPE_MESSAGE + ESCAPE_COMMAND + '.' + ConsoleUI.RESET);
        }
        stringBuilder.append("\n").append(ConsoleUI.CYAN).append("> ").append(ConsoleUI.RESET);
        for(; maxCycles>0; --maxCycles){
            System.out.print(stringBuilder.toString());
            String input = scanner.nextLine();
            if(input.equals(ESCAPE_COMMAND))
                return null;
            if (validInputPattern.matcher(input).matches())
                return input;
            ConsoleUI.error(INVALID_INPUT_MESSAGE);
        }
        return null;
    }

    public static String readLine(String message, List<String> allowedCommands, int maxCycles){
        return readLine(message, regexCommandList(allowedCommands), maxCycles);
    }

    private static String regexCommandList(List<String> allowedCommands){
        StringBuilder stringBuilder = new StringBuilder("^(");
        for(int i = 0; i<allowedCommands.size(); ++i){
            stringBuilder.append(allowedCommands.get(i));
            stringBuilder.append((i!= allowedCommands.size()-1)? "|" : ")$");
        }
        return stringBuilder.toString();
    }

    public static String readText(String message, int maxLines){
        StringBuilder stringBuilder = new StringBuilder(message);
        stringBuilder.append("\n").append(END_OF_TEXT_MESSAGE).append(ESCAPE_COMMAND).append('.');
        System.out.println(stringBuilder.toString());
        stringBuilder = new StringBuilder();
        for(int i = 0; i<maxLines; ++i){
            String line = scanner.nextLine();
            if(line.trim().equals(ESCAPE_COMMAND)) break;
            stringBuilder.append(line).append("\n");
        }
        return stringBuilder.toString();
    }
    //Не выводит сообщение о возможности прервать ввод, данное сообщение уже есть
    public static String readLine(String message, String validInputRegex, int maxCycles,
                                  String incorrectDataMessage){
        StringBuilder stringBuilder = null;
        Pattern validInputPattern = null;
        if (validInputRegex!=null && !validInputRegex.isEmpty())
            validInputPattern = Pattern.compile(validInputRegex);
        if(message != null && !message.isEmpty()) {
            stringBuilder = new StringBuilder(message);
        }

        for(; maxCycles>0; --maxCycles){
            System.out.print(stringBuilder.toString());
            String input = scanner.nextLine();
            if(input.equals(ESCAPE_COMMAND))
                return null;
            if (validInputPattern.matcher(input).matches())
                return input;
            ConsoleUI.error(incorrectDataMessage);
            System.out.println("Осталось попыток: "+(maxCycles-1));
        }
        System.out.println(END_OF_TRIES_MESSAGE);
        return null;
    }
}
