package com.mycompany.carrepairshop.task2;

import java.util.Random;

// Клиент, выполняющий переводы между счетами. Без util.concurrent.
public class Client extends Thread {
    private final BankAccount[] accounts;
    private final Random random = new Random();

    // Ограничение по частоте транзакций
    private final int maxTransactionsPerWindow;
    private final long windowMillis;
    private int transactionsInWindow = 0;
    private long windowStart = System.currentTimeMillis();

    private volatile boolean running = true;

    public Client(String name, BankAccount[] accounts, int maxTransactionsPerWindow, long windowMillis) {
        super(name);
        this.accounts = accounts;
        this.maxTransactionsPerWindow = maxTransactionsPerWindow;
        this.windowMillis = windowMillis;
    }

    public void shutdown() {
        running = false;
        interrupt();
    }

    @Override
    public void run() {
        while (running && !isInterrupted()) {
            try {
                // Контроль окна по времени
                long now = System.currentTimeMillis();
                if (now - windowStart >= windowMillis) {
                    windowStart = now;
                    transactionsInWindow = 0;
                }
                if (transactionsInWindow >= maxTransactionsPerWindow) {
                    System.out.println(getName() + " превысил лимит транзакций, останавливается.");
                    break; // Прерываем выполнение клиента
                }

                // Выбираем разные счета
                int fromIdx = random.nextInt(accounts.length);
                int toIdx = random.nextInt(accounts.length);
                if (fromIdx == toIdx) continue;

                BankAccount from = accounts[fromIdx];
                BankAccount to = accounts[toIdx];
                long amount = 1 + random.nextInt(100);

                // Перевод с исключением гонок и без отрицательных балансов
                transfer(from, to, amount);
                transactionsInWindow++;

                Thread.sleep(10 + random.nextInt(40));
            } catch (InterruptedException e) {
                interrupt();
            }
        }
    }

    // Синхронизация перевода, чтобы не было гонок и взаимоблокировки:
    // берём мониторы счетов в порядке их id
    private void transfer(BankAccount from, BankAccount to, long amount) {
        BankAccount first = from.getId() < to.getId() ? from : to;
        BankAccount second = from.getId() < to.getId() ? to : from;

        synchronized (first) {
            synchronized (second) {
                if (from.withdraw(amount)) {
                    to.deposit(amount);
                    // лог
                    // System.out.println(getName() + " перевёл " + amount + " со счёта " + from.getId() + " на счёт " + to.getId());
                } else {
                    // System.out.println(getName() + " нет средств для перевода " + amount + " со счёта " + from.getId());
                }
            }
        }
    }
}


