package com.mipt.portal1.util;

import java.util.Scanner;
import java.util.regex.Pattern;

public class InputReader {
    private static final Scanner scanner = new Scanner(System.in);
    private static final String END_MARKS = ".?!";
    private static final String ESCAPE_MESSAGE = "Для отмены введите ";
    private static final String INVALID_INPUT_MESSAGE = "Введенные данные некорректны.";
    private static final String ESCAPE_COMMAND = "esc";

    public static String read(String message, String validInputRegex, int maxCycles){
        StringBuilder stringBuilder = null;
        Pattern validInputPattern = null;
        if (validInputRegex!=null && !validInputRegex.isEmpty())
            validInputPattern = Pattern.compile(validInputRegex);
        if(message != null && !message.isEmpty()) {
            stringBuilder = new StringBuilder(message);
            if (END_MARKS.indexOf(message.charAt(message.length() - 1)) == -1)
                stringBuilder.append('.');
            stringBuilder.append(" ").append(ESCAPE_MESSAGE).append(ESCAPE_COMMAND).append('.');
        }
        else {
            stringBuilder = new StringBuilder(ESCAPE_MESSAGE).append(ESCAPE_COMMAND).append('.');
        }
        for(; maxCycles>0; --maxCycles){
            System.out.println(stringBuilder.toString());
            String input = scanner.nextLine();
            if(input.equals(ESCAPE_COMMAND))
                return null;
            if (validInputPattern.matcher(input).matches())
                return input;
            System.out.println(INVALID_INPUT_MESSAGE);
        }
        return null;
    }
}
