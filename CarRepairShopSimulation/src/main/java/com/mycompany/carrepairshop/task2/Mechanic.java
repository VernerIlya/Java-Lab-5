// src/main/java/com/mycompany/carrepairshop/task2/Mechanic.java
package com.mycompany.carrepairshop.task2;

import java.io.*;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger; // Только для подсчета, не для синхронизации данных!

public class Mechanic extends Thread {
    private final String mechanicName;
    private final String incomingShipmentFilePath;
    private final Map<String, StockFile> categoryStocks; // Карта категорий на их файловые склады
    private final Object shipmentFileLock; // Блокировка для файла входящей поставки
    private volatile boolean running = true;

    // Используем AtomicInteger только для демонстрации подсчета обработанных запчастей
    private final AtomicInteger partsProcessed = new AtomicInteger(0);

    public Mechanic(String name, String incomingShipmentFilePath,
                    Map<String, StockFile> categoryStocks, Object shipmentFileLock) {
        this.mechanicName = name;
        this.incomingShipmentFilePath = incomingShipmentFilePath;
        this.categoryStocks = categoryStocks;
        this.shipmentFileLock = shipmentFileLock;
    }

    @Override
    public void run() {
        System.out.println(mechanicName + " начал разбирать поставку.");
        while (running && !isInterrupted()) {
            String partLine = null;

            // 1. Попытка прочитать одну строку из файла поставки (удаляя её)
            synchronized (shipmentFileLock) { // Синхронизируем доступ к файлу поставки
                try {
                    // Читаем все строки
                    List<String> lines = new ArrayList<>();
                    try (BufferedReader reader = new BufferedReader(new FileReader(incomingShipmentFilePath))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            lines.add(line);
                        }
                    }

                    if (!lines.isEmpty()) {
                        partLine = lines.remove(0); // Берем первую запчасть и удаляем ее из списка
                        // Перезаписываем файл без этой запчасти
                        try (BufferedWriter writer = new BufferedWriter(new FileWriter(incomingShipmentFilePath))) {
                            for (String line : lines) {
                                writer.write(line);
                                writer.newLine();
                            }
                        }
                    }
                } catch (IOException e) {
                    System.err.println(mechanicName + ": Ошибка при чтении/записи файла поставки: " + e.getMessage());
                    running = false; // Завершаем работу при ошибке файла
                    break;
                }
            } // конец synchronized (shipmentFileLock)

            if (partLine != null) {
                Part part = Part.fromString(partLine);
                if (part != null) {
                    StockFile targetStock = categoryStocks.get(part.getCategory());
                    if (targetStock != null) {
                        targetStock.addPart(part); // Добавляем запчасть в соответствующий склад
                        partsProcessed.incrementAndGet(); // Увеличиваем счетчик обработанных запчастей
                        // System.out.println(mechanicName + " отсортировал: " + part.getName() + " в " + part.getCategory());
                    } else {
                        System.err.println(mechanicName + ": Неизвестная категория для запчасти: " + part.getCategory() + " (" + part.getName() + ")");
                    }
                }
            } else {
                // Если partLine == null, значит, файл поставки пуст или произошла ошибка
                running = false; // Нет больше запчастей для обработки, поток завершает работу
            }

            try {
                Thread.sleep(50 + (long) (Math.random() * 100)); // Имитация работы
            } catch (InterruptedException e) {
                System.out.println(mechanicName + " был прерван во время ожидания.");
                Thread.currentThread().interrupt();
                running = false;
            }
        }
        System.out.println(mechanicName + " завершил работу. Обработано запчастей: " + partsProcessed.get());
    }

    public void stopRunning() {
        this.running = false;
        // this.interrupt(); // Если нужно прервать sleep
    }

    public int getPartsProcessed() {
        return partsProcessed.get();
    }
}