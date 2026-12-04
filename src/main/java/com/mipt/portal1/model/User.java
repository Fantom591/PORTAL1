package com.mipt.portal1.model;

import com.mipt.portal1.util.ConsoleUI;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class User {
    private int ID;
    private String email;
    private String name;
    private String description;
    private int roomNum;
    private String contact;
    private float rating = 3;

    @Override
    public String toString() {
        return String.join("\n",
            ConsoleUI.row("ID", ID),
            ConsoleUI.row("Имя", ConsoleUI.BOLD + name + ConsoleUI.RESET),
            ConsoleUI.row("Email", email),
            ConsoleUI.row("Комната", roomNum),
            ConsoleUI.row("Контакт", contact),
            ConsoleUI.row("Рейтинг", ConsoleUI.YELLOW + "* " + rating + ConsoleUI.RESET),
            ConsoleUI.row("О себе", description == null || description.isBlank() ? null : description.strip())) + "\n";
    }
}

