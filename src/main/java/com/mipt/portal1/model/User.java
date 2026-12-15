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
            ConsoleUI.row("Имя", name),
            ConsoleUI.row("Email", email),
            ConsoleUI.row("Комната", roomNum),
            ConsoleUI.row("Контакт", contact),
            ConsoleUI.row("Рейтинг", rating),
            ConsoleUI.row("Титул", getTitle()),
            ConsoleUI.row("О себе", description == null || description.isBlank() ? null : description.strip())) + "\n";
    }
    
    public String getTitle() {
        if (0 <= rating && rating <= 10) return "Новичок";
        else if (rating < 0) return "Сомнительно, но окей";
        else if (rating <= 40) return "Бывалый";
        else if (rating <= 100) return "Профи";
        else if (rating <= 500) return "Легенда";
        else return "Бог";
    }
}

