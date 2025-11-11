// src/main/java/com/mycompany/carrepairshop/task2/CarPartTransferSimulator.java
package com.mycompany.carrepairshop.task2;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.HashMap;
import java.util.Map;

public class CarPartTransferSimulator {
    private static final String BASE_DIR = "data_task2"; // Директория для файлов складов
    private static final String INCOMING_SHIPMENT_FILE = BASE_DIR + File.separator + "incoming_shipment.txt";
    private static final String[] CATEGORIES = {"Двигатель", "Подвеска", "Жидкости", "Тормоза", "Охлаждение"};
    private static final int NUM_MECHANICS = 3; // Количество механиков (потоков)

    public static void runTask2() {
        System.out.println("--- Задание 2: Симуляция сортировки запчастей по складам ---");

        // Убедимся, что директория существует
        File dir = new File(BASE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 1. Создаем файлы складов и очищаем их, а также создаем/очищаем файл поставки
        Map<String, StockFile> categoryStocks = new HashMap<>();
        for (String category : CATEGORIES) {
            StockFile stock = new StockFile(category, BASE_DIR);
            stock.clear(); // Очищаем старые данные
            categoryStocks.put(category, stock);
            System.out.println("Подготовлен склад для категории: " + category);
        }

        // Создаем или очищаем файл входящей поставки
        prepareIncomingShipmentFile();
        int initialShipmentCount = getIncomingShipmentPartCount();
        System.out.println("Подготовлен файл входящей поставки: " + INCOMING_SHIPMENT_FILE + ", Запчастей: " + initialShipmentCount);

        // Объект для синхронизации доступа к файлу входящей поставки
        Object shipmentFileLock = new Object();

        // 2. Создаем и запускаем потоки механиков
        Mechanic[] mechanics = new Mechanic[NUM_MECHANICS];
        for (int i = 0; i < NUM_MECHANICS; i++) {
            mechanics[i] = new Mechanic("Механик-" + (i + 1), INCOMING_SHIPMENT_FILE, categoryStocks, shipmentFileLock);
            mechanics[i].start();
        }

        // 3. Дожидаемся завершения всех потоков механиков
        System.out.println("\nМеханики приступили к работе. Ожидание завершения сортировки...");
        for (Mechanic mechanic : mechanics) {
            try {
                mechanic.join();
            } catch (InterruptedException e) {
                System.err.println("Ошибка при ожидании завершения механика " + mechanic.getName() + ": " + e.getMessage());
                Thread.currentThread().interrupt();
            }
        }

        // 4. Выводим итоговое состояние складов и проверяем целостность
        System.out.println("\n--- Симуляция завершена ---");
        System.out.println("Итоговое состояние складов:");
        int totalProcessedParts = 0;
        for (Mechanic mechanic : mechanics) {
            totalProcessedParts += mechanic.getPartsProcessed();
        }
        System.out.println("Всего запчастей обработано механиками: " + totalProcessedParts);

        int finalTotalPartsInStocks = 0;
        for (String category : CATEGORIES) {
            StockFile stock = categoryStocks.get(category);
            int count = stock.getPartCount();
            System.out.println("Склад '" + category + "': " + count + " запчастей.");
            finalTotalPartsInStocks += count;
        }

        System.out.println("Общее количество запчастей на всех складах: " + finalTotalPartsInStocks);

        // Проверка целостности данных
        if (initialShipmentCount == finalTotalPartsInStocks) {
            System.out.println("Проверка целостности данных: Успешно! Все запчасти распределены.");
        } else {
            System.err.println("Проверка целостности данных: ВНИМАНИЕ! Несовпадение количества запчастей. Ожидалось: " + initialShipmentCount + ", Найдено: " + finalTotalPartsInStocks);
        }
        System.out.println("--- Задание 2 завершено ---");
    }

    // Вспомогательный метод для подготовки файла входящей поставки
    private static void prepareIncomingShipmentFile() {
        try (FileWriter writer = new FileWriter(INCOMING_SHIPMENT_FILE, false)) {
            // Здесь будет ваш большой сгенерированный текст
            writer.write(generateLargeShipmentText());
        } catch (IOException e) {
            System.err.println("Ошибка при подготовке файла входящей поставки: " + e.getMessage());
        }
    }

    // Вспомогательный метод для подсчета запчастей в файле входящей поставки
    private static int getIncomingShipmentPartCount() {
        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(INCOMING_SHIPMENT_FILE))) {
            while (reader.readLine() != null) {
                count++;
            }
        } catch (IOException e) {
            System.err.println("Ошибка при подсчете запчастей в файле поставки: " + e.getMessage());
        }
        return count;
    }

    // Метод для генерации большого текста запчастей
    private static String generateLargeShipmentText() {
        StringBuilder sb = new StringBuilder();
        String[] engineParts = {"Поршень", "МасляныйФильтр", "СвечиЗажигания", "ВоздушныйФильтр", "Катализатор", "ДискиСцепления", "ТопливныйФильтр", "Клапан", "Генератор", "Стартер"};
        String[] suspensionParts = {"Амортизатор", "Пружина", "РулеваяТяга", "ШароваяОпора", "Сайлентблок", "РулеваяРейка", "Стабилизатор", "Ступица", "ПодшипникСтупицы", "ТягаСтабилизатора"};
        String[] fluidsParts = {"ТормознаяЖидкость", "МоторноеМасло", "МаслоКПП", "Гидроусилитель", "Антифриз", "ЖидкостьГУР"};
        String[] brakesParts = {"ТормозныеКолодки", "ТормознойДиск", "ГлавныйТормознойЦилиндр", "СуппортТормозной", "ТормознойШланг", "ВакуумныйУсилитель"};
        String[] coolingParts = {"Радиатор", "ВодянойНасос", "Антифриз", "ВентиляторОхлаждения", "Термостат", "РасширительныйБачок"};

        String[][] allParts = {engineParts, suspensionParts, fluidsParts, brakesParts, coolingParts};
        String[] allCategories = {"Двигатель", "Подвеска", "Жидкости", "Тормоза", "Охлаждение"};

        int totalPartsToGenerate = 200; // Увеличьте это число для большого файла

        java.util.Random rand = new java.util.Random();
        for (int i = 0; i < totalPartsToGenerate; i++) {
            int categoryIndex = rand.nextInt(allCategories.length);
            String category = allCategories[categoryIndex];
            String[] partsInCategory = allParts[categoryIndex];
            String partName = partsInCategory[rand.nextInt(partsInCategory.length)];
            sb.append(partName).append(":").append(category).append("\n");
        }
        return sb.toString();
    }
}