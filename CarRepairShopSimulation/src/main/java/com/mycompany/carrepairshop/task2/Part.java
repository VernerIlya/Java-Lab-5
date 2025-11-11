// src/main/java/com/mycompany/carrepairshop/task2/Part.java
package com.mycompany.carrepairshop.task2;

public class Part {
    private final String name;
    private final String category;

    public Part(String name, String category) {
        this.name = name;
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    @Override
    public String toString() {
        return name + ":" + category;
    }

    // Статический метод для парсинга строки в объект Part
    public static Part fromString(String partString) {
        String[] parts = partString.split(":");
        if (parts.length == 2) {
            return new Part(parts[0].trim(), parts[1].trim());
        }
        return null; // Или выбросить исключение, если формат некорректен
    }
}