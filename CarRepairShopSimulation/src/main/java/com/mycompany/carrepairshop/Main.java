// src/main/java/com/mycompany/carrepairshop/Main.java
package com.mycompany.carrepairshop;

import com.mycompany.carrepairshop.task1.MaxFinder;
import com.mycompany.carrepairshop.task2.BankTransferSimulator;
import com.mycompany.carrepairshop.task2.CarPartTransferSimulator; // Перенесено в пункт 4
import com.mycompany.carrepairshop.task3.AutoRepairShopSimulator;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\nВыберите задание для запуска:");
            System.out.println("1. Задание 1: Поиск максимального значения в массиве");
            System.out.println("2. Задание 2: Симуляция банковских переводов");
            System.out.println("3. Задание 3: Симуляция работы автомастерской");
            System.out.println("4. Дополнительно: Симуляция сортировки запчастей (старая версия задания 2)");
            System.out.println("0. Выход");
            System.out.print("Ваш выбор: ");

            while (!scanner.hasNextInt()) {
                System.out.println("Некорректный ввод. Пожалуйста, введите число.");
                scanner.next();
                System.out.print("Ваш выбор: ");
            }
            choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    System.out.println("Пресет? 1) Малый 2) Средний 3) Стресс 4) Ввести вручную");
                    int preset1 = scanner.nextInt();
                    int size = 1_000_000, threads = 4;
                    if (preset1 == 1) { size = 100_000; threads = 2; }
                    else if (preset1 == 2) { size = 1_000_000; threads = 4; }
                    else if (preset1 == 3) { size = 5_000_000; threads = 8; }
                    else if (preset1 == 4) {
                        System.out.print("Размер массива: ");
                        size = scanner.nextInt();
                        System.out.print("Число потоков: ");
                        threads = scanner.nextInt();
                    }
                    MaxFinder.runTask1(size, threads);
                    System.out.print("Запустить мини-бенчмарк? (1-да/0-нет): ");
                    if (scanner.nextInt() == 1) {
                        int[] sizes = {size/2, size, size*2};
                        int[] thr = {Math.max(1, threads/2), threads, Math.max(threads, threads*2)};
                        MaxFinder.benchmark(sizes, thr, 2);
                    }
                    break;
                case 2:
                    System.out.println("Пресет? 1) Малый 2) Средний 3) Стресс 4) Ввести вручную");
                    int preset2 = scanner.nextInt();
                    int accounts = 5, clients = 4, maxTx = 50; long windowMs = 1000L, runtimeMs = 3000L; boolean progress = true;
                    if (preset2 == 1) { accounts = 3; clients = 2; maxTx = 20; windowMs = 1000L; runtimeMs = 2000L; }
                    else if (preset2 == 2) { accounts = 5; clients = 4; maxTx = 50; windowMs = 1000L; runtimeMs = 3000L; }
                    else if (preset2 == 3) { accounts = 10; clients = 8; maxTx = 100; windowMs = 1000L; runtimeMs = 5000L; }
                    else if (preset2 == 4) {
                        System.out.print("Счетов: "); accounts = scanner.nextInt();
                        System.out.print("Клиентов: "); clients = scanner.nextInt();
                        System.out.print("Макс. транзакций в окне: "); maxTx = scanner.nextInt();
                        System.out.print("Длительность окна (мс): "); windowMs = scanner.nextLong();
                        System.out.print("Время работы (мс): "); runtimeMs = scanner.nextLong();
                        System.out.print("Показывать прогресс (1-да/0-нет): "); progress = scanner.nextInt()==1;
                    }
                    BankTransferSimulator.runTask2(accounts, clients, maxTx, windowMs, runtimeMs, progress);
                    break;
                case 3:
                    System.out.println("Пресет? 1) Малый 2) Средний 3) Стресс 4) Ввести вручную");
                    int preset3 = scanner.nextInt();
                    int qCap = 10, orders = 20, mechs = 3, parTasks = 2, maxOrders = 2, refresh = 500;
                    if (preset3 == 1) { qCap=5; orders=8; mechs=2; parTasks=1; maxOrders=1; refresh=700; }
                    else if (preset3 == 2) { qCap=10; orders=20; mechs=3; parTasks=2; maxOrders=2; refresh=500; }
                    else if (preset3 == 3) { qCap=20; orders=40; mechs=5; parTasks=3; maxOrders=3; refresh=400; }
                    else if (preset3 == 4) {
                        System.out.print("Емкость очереди: "); qCap = scanner.nextInt();
                        System.out.print("Заказов всего: "); orders = scanner.nextInt();
                        System.out.print("Механиков: "); mechs = scanner.nextInt();
                        System.out.print("Работ параллельно у механика: "); parTasks = scanner.nextInt();
                        System.out.print("Одновременных заказов (глобально): "); maxOrders = scanner.nextInt();
                        System.out.print("Период обновления табло (мс): "); refresh = scanner.nextInt();
                    }
                    AutoRepairShopSimulator.runTask3(qCap, orders, mechs, parTasks, maxOrders, refresh);
                    break;
                case 4:
                    CarPartTransferSimulator.runTask2();
                    break;
                case 0:
                    System.out.println("Выход из программы.");
                    break;
                default:
                    System.out.println("Некорректный выбор. Пожалуйста, попробуйте снова.");
            }
        } while (choice != 0);

        scanner.close();
    }
}