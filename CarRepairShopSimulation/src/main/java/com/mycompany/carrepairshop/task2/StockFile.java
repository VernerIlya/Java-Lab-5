// src/main/java/com/mycompany/carrepairshop/task2/StockFile.java
package com.mycompany.carrepairshop.task2;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class StockFile {
    private final String filePath;
    private final String category; // Для удобства, чтобы знать, к какой категории относится файл
    private final Object fileLock = new Object(); // Объект для синхронизации доступа к файлу

    public StockFile(String category, String baseDir) {
        this.category = category;
        // Создаем директорию, если она не существует
        File dir = new File(baseDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        this.filePath = baseDir + File.separator + category.toLowerCase() + "_parts.txt";
        // Убедимся, что файл существует
        File file = new File(filePath);
        try {
            if (!file.exists()) {
                file.createNewFile();
            }
        } catch (IOException e) {
            System.err.println("Ошибка при создании файла склада " + filePath + ": " + e.getMessage());
        }
    }

    public String getCategory() {
        return category;
    }

    // Синхронизированный метод для добавления запчасти в файл
    public void addPart(Part part) {
        synchronized (fileLock) { // Блокируем доступ к файлу
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) { // true для добавления
                writer.write(part.toString());
                writer.newLine();
                // System.out.println("Добавлено в " + category + ": " + part.getName());
            } catch (IOException e) {
                System.err.println("Ошибка записи в файл склада " + filePath + ": " + e.getMessage());
            }
        }
    }

    // Синхронизированный метод для чтения всех запчастей из файла
    public List<Part> getAllParts() {
        List<Part> parts = new ArrayList<>();
        synchronized (fileLock) { // Блокируем доступ к файлу
            try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    Part part = Part.fromString(line);
                    if (part != null) {
                        parts.add(part);
                    }
                }
            } catch (IOException e) {
                System.err.println("Ошибка чтения из файла склада " + filePath + ": " + e.getMessage());
            }
        }
        return parts;
    }

    // Метод для очистки файла (для подготовки к новой симуляции)
    public void clear() {
        synchronized (fileLock) {
            try (FileWriter writer = new FileWriter(filePath, false)) { // false для перезаписи
                // Файл будет пуст
                writer.flush(); // Явно используем ресурс, чтобы избежать предупреждения IDE
            } catch (IOException e) {
                System.err.println("Ошибка очистки файла склада " + filePath + ": " + e.getMessage());
            }
        }
    }

    // Метод для подсчета количества запчастей в файле
    public int getPartCount() {
        synchronized (fileLock) {
            int count = 0;
            try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
                while (reader.readLine() != null) {
                    count++;
                }
            } catch (IOException e) {
                System.err.println("Ошибка при подсчете запчастей в файле " + filePath + ": " + e.getMessage());
            }
            return count;
        }
    }
}