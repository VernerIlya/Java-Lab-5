// src/main/java/com/mycompany/carrepairshop/task2/CarPartStock.java
package com.mycompany.carrepairshop.task2;

public class CarPartStock {
    private int stockId; // Идентификатор склада
    private volatile int quantity; // Количество запчастей на складе

    public CarPartStock(int stockId, int initialQuantity) {
        this.stockId = stockId;
        this.quantity = initialQuantity;
    }

    public int getStockId() {
        return stockId;
    }

    public int getQuantity() {
        return quantity;
    }

    // Метод для добавления запчастей на склад
    // Должен быть синхронизирован для безопасного доступа
    public synchronized void addParts(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Нельзя добавить отрицательное количество запчастей.");
        }
        this.quantity += amount;
        System.out.println("Склад " + stockId + ": добавлено " + amount + " шт. -> текущее количество: " + quantity);
    }

    // Метод для изъятия запчастей со склада
    // Должен быть синхронизирован и проверять достаточность количества
    public synchronized boolean removeParts(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Нельзя изъять отрицательное количество запчастей.");
        }
        if (this.quantity >= amount) {
            this.quantity -= amount;
            System.out.println("Склад " + stockId + ": изъято " + amount + " шт. -> текущее количество: " + quantity);
            return true; // Успешно изъято
        } else {
            System.out.println("Склад " + stockId + ": Недостаточно запчастей для изъятия " + amount + " шт. (доступно: " + quantity + ")");
            return false; // Недостаточно запчастей
        }
    }

    @Override
    public String toString() {
        return "CarPartStock{id=" + stockId + ", quantity=" + quantity + "}";
    }
}