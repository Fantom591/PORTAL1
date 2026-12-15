package com.mipt.portal1.util;

import java.lang.management.ManagementFactory;

public final class ConsoleUI {
    private static final int WIDTH = 40;
    private static final boolean IS_WINDOWS = System.getProperty("os.name", "").toLowerCase().contains("win");
    private static final boolean IN_IDEA = ManagementFactory.getRuntimeMXBean().getInputArguments()
            .stream().anyMatch(a -> a.contains("idea_rt"));

    private ConsoleUI() {
    }

    public static void clear() {
        try {
            if (IS_WINDOWS && !IN_IDEA) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
                return;
            }
        } catch (Exception ignored) {
        }
        if (IN_IDEA) System.out.print("\n".repeat(80));
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }

    public static void header(String title) {
        System.out.println("=".repeat(WIDTH));
        System.out.println(title);
        System.out.println("=".repeat(WIDTH));
    }

    public static void section(String title) {
        System.out.println();
        System.out.println(title);
        System.out.println("-".repeat(WIDTH));
    }

    public static void cmd(String name, String description) {
        System.out.printf("%-10s - %s%n", name, description);
    }

    public static String row(String label, Object value) {
        return String.format("%-10s: %s", label, value == null ? "-" : value);
    }

    public static void success(String text) {
        System.out.println(text);
    }

    public static void error(String text) {
        System.out.println("Ошибка: " + text);
    }
}
