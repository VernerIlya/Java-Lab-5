package com.mycompany.carrepairshop.task2;

// Банковский счёт с синхронизированными операциями
public class BankAccount {
    private final int id;
    private long balance;

    public BankAccount(int id, long initialBalance) {
        this.id = id;
        this.balance = initialBalance;
    }

    public int getId() {
        return id;
    }

    public synchronized long getBalance() {
        return balance;
    }

    // Пополнение
    public synchronized void deposit(long amount) {
        if (amount < 0) throw new IllegalArgumentException("amount < 0");
        balance += amount;
    }

    // Снятие, если достаточно средств
    public synchronized boolean withdraw(long amount) {
        if (amount < 0) throw new IllegalArgumentException("amount < 0");
        if (balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }
}


