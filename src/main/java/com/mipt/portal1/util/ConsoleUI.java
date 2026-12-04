package com.mipt.portal1.util;

import java.lang.management.ManagementFactory;

// Оформление вывода в терминал: цвета, рамки, очистка экрана
public final class ConsoleUI {
    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String CYAN = "\u001B[36m";
    public static final String GRAY = "\u001B[90m";

    private static final int WIDTH = 50;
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
        // Консоль IDEA не понимает команды очистки: сдвигаем старый текст за пределы экрана,
        // а при включённом "Emulate terminal in output console" сработает и ANSI-очистка
        if (IN_IDEA) System.out.print("\n".repeat(80));
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }

    public static void header(String title) {
        String line = "═".repeat(WIDTH);
        int pad = Math.max(0, WIDTH - title.length());
        String centered = " ".repeat(pad / 2) + title + " ".repeat(pad - pad / 2);
        System.out.println(CYAN + "╔" + line + "╗");
        System.out.println("║" + BOLD + centered + RESET + CYAN + "║");
        System.out.println("╚" + line + "╝" + RESET);
    }

    public static void section(String title) {
        System.out.println("\n" + CYAN + "── " + title + " " + "─".repeat(Math.max(0, WIDTH - title.length() - 3)) + RESET);
    }

    public static void cmd(String name, String description) {
        System.out.printf("  %s%-10s%s %s│%s %s%n", YELLOW, name, RESET, GRAY, RESET, description);
    }

    public static void field(String label, Object value) {
        System.out.println(row(label, value));
    }

    public static String row(String label, Object value) {
        return String.format("  %s%-12s%s %s", GRAY, label, RESET, value == null ? "—" : value);
    }

    public static void success(String text) {
        System.out.println(GREEN + "√ " + text + RESET);
    }

    public static void error(String text) {
        System.out.println(RED + "! " + text + RESET);
    }

    public static void hint(String text) {
        System.out.println(GRAY + text + RESET);
    }
}
