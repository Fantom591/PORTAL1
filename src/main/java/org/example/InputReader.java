package org.example;

import java.util.Scanner;
import java.util.regex.Pattern;

public class InputReader {
    private static final Scanner scanner = new Scanner(System.in);
    private static final String endMarks = ".?!";
    private static final String escapeMessage = "Для отмены введите esc.";
    private static final String invalidInputMessage = "Введенные данные некорректны.";
    private static final String escapeCommand = "esc.";

    public static String read(String message, String validInputRegex, int maxCycles){
        StringBuilder stringBuilder = null;
        Pattern validInputPattern = null;
        if (validInputRegex!=null && !validInputRegex.isEmpty())
            validInputPattern = Pattern.compile(validInputRegex);
        if(message != null && !message.isEmpty()) {
            stringBuilder = new StringBuilder(message);
            if (endMarks.indexOf(message.charAt(message.length() - 1)) == -1)
                stringBuilder.append('.');
            stringBuilder.append(" ").append(escapeMessage);
        }
        else {
            stringBuilder = new StringBuilder(escapeMessage);
        }
        for(; maxCycles>0; --maxCycles){
            System.out.println(stringBuilder.toString());
            String input = scanner.nextLine();
            if(input.equals(escapeCommand))
                return null;
            if (validInputPattern.matcher(input).matches())
                return input;
            System.out.println(invalidInputMessage);
        }
        return null;
    }
}
