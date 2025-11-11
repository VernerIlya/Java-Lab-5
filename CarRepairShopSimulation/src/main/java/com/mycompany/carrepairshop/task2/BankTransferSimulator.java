package com.mycompany.carrepairshop.task2;

// Симуляция банковских переводов для Задания 2. Без util.concurrent.
public class BankTransferSimulator {

    public static void runTask2() {
        runTask2(5, 4, 50, 1000L, 3000L, true);
    }

    public static void runTask2(int accountsCount, int clientsCount, int maxTransactionsPerWindow, long windowMillis, long runtimeMillis, boolean progress) {
        System.out.println(com.mycompany.carrepairshop.util.ConsoleColors.color(com.mycompany.carrepairshop.util.ConsoleColors.PURPLE,
                com.mycompany.carrepairshop.util.ConsoleColors.bold("=== Задание 2: Симуляция банковских переводов ===")));

        long initialBalance = 1_000;
        BankAccount[] accounts = new BankAccount[accountsCount];
        for (int i = 0; i < accountsCount; i++) {
            accounts[i] = new BankAccount(i + 1, initialBalance);
        }

        Client[] clients = new Client[clientsCount];
        for (int i = 0; i < clientsCount; i++) {
            clients[i] = new Client("Client-" + (i + 1), accounts, maxTransactionsPerWindow, windowMillis);
        }

        // Запускаем клиентов
        for (Client c : clients) c.start();

        // Прогресс-табло
        Thread dashboard = null;
        if (progress) {
            dashboard = new Thread(() -> {
                while (anyAlive(clients)) {
                    try {
                        java.util.List<String> headers = new java.util.ArrayList<>();
                        headers.add(com.mycompany.carrepairshop.util.ConsoleColors.bold("Счёт"));
                        headers.add(com.mycompany.carrepairshop.util.ConsoleColors.bold("Баланс"));
                        headers.add(com.mycompany.carrepairshop.util.ConsoleColors.bold("Бар"));
                        java.util.List<String[]> rows = new java.util.ArrayList<>();
                        long maxBalance = 1;
                        for (BankAccount a : accounts) if (a.getBalance() > maxBalance) maxBalance = a.getBalance();
                        for (BankAccount a : accounts) {
                            String bar = com.mycompany.carrepairshop.util.AsciiBar.bar((int)a.getBalance(), (int)maxBalance, 20);
                            rows.add(new String[]{String.valueOf(a.getId()), String.valueOf(a.getBalance()), bar});
                        }
                        System.out.println(com.mycompany.carrepairshop.util.AsciiTable.render(headers, rows));
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }, "BankDashboard");
            dashboard.setDaemon(true);
            dashboard.start();
        }

        // Работаем фиксированное время
        try {
            Thread.sleep(runtimeMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Останавливаем клиентов
        for (Client c : clients) c.shutdown();
        for (Client c : clients) {
            try {
                c.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        if (dashboard != null) {
            dashboard.interrupt();
        }

        // Проверяем целостность: общая сумма должна совпасть
        long total = 0;
        java.util.List<String> headers = new java.util.ArrayList<>();
        headers.add(com.mycompany.carrepairshop.util.ConsoleColors.bold("Счёт"));
        headers.add(com.mycompany.carrepairshop.util.ConsoleColors.bold("Баланс"));
        java.util.List<String[]> rows = new java.util.ArrayList<>();
        for (BankAccount a : accounts) {
            long b = a.getBalance();
            total += b;
            rows.add(new String[]{String.valueOf(a.getId()), String.valueOf(b)});
        }
        System.out.println(com.mycompany.carrepairshop.util.AsciiTable.render(headers, rows));
        System.out.println(com.mycompany.carrepairshop.util.ConsoleColors.color(com.mycompany.carrepairshop.util.ConsoleColors.CYAN,
                "Суммарный баланс по всем счетам: " + total + " (ожидалось " + (accountsCount * initialBalance) + ")"));
        System.out.println(com.mycompany.carrepairshop.util.ConsoleColors.color(com.mycompany.carrepairshop.util.ConsoleColors.GREEN,
                "--- Задание 2 завершено ---"));
    }

    private static boolean anyAlive(Thread[] threads) {
        for (Thread t : threads) if (t.isAlive()) return true;
        return false;
    }
}


