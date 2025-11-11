package com.mycompany.carrepairshop.task3;

public class AutoRepairShopSimulator {
    public static void runTask3() {
        runTask3(10, 20, 3, 2, 2, 500);
    }

    public static void runTask3(int queueCapacity, int ordersToCreate, int mechanicsCount, int mechanicParallelTasks, int maxConcurrentOrders, int refreshMs) {
        System.out.println(com.mycompany.carrepairshop.util.ConsoleColors.color(
                com.mycompany.carrepairshop.util.ConsoleColors.BLUE,
                com.mycompany.carrepairshop.util.ConsoleColors.bold("=== Задание 3: Симуляция работы автомастерской ===")));

        ServiceQueue queue = new ServiceQueue(queueCapacity);
        ServiceManager manager = new ServiceManager(queue, ordersToCreate);
        SimpleSemaphore orderSemaphore = new SimpleSemaphore(maxConcurrentOrders);

        AutoMechanic[] mechanics = new AutoMechanic[mechanicsCount];
        for (int i = 0; i < mechanicsCount; i++) {
            mechanics[i] = new AutoMechanic("Механик-" + (i + 1), queue, manager, mechanicParallelTasks, orderSemaphore);
        }

        // Старт
        manager.start();
        for (AutoMechanic m : mechanics) m.start();

        // Печать таблицы настроек
        java.util.List<String> headers = new java.util.ArrayList<>();
        headers.add(com.mycompany.carrepairshop.util.ConsoleColors.bold("Параметр"));
        headers.add(com.mycompany.carrepairshop.util.ConsoleColors.bold("Значение"));
        java.util.List<String[]> rows = new java.util.ArrayList<>();
        rows.add(new String[]{"Емкость очереди", String.valueOf(queueCapacity)});
        rows.add(new String[]{"Заказов всего", String.valueOf(ordersToCreate)});
        rows.add(new String[]{"Механиков", String.valueOf(mechanicsCount)});
        rows.add(new String[]{"Параллельных работ на механика", String.valueOf(mechanicParallelTasks)});
        rows.add(new String[]{"Одновременных заказов (глобально)", String.valueOf(maxConcurrentOrders)});
        System.out.println(com.mycompany.carrepairshop.util.AsciiTable.render(headers, rows));

        // Прогресс-табло
        Thread dashboard = new Thread(() -> {
            while (manager.isAlive() || queue.size() > 0 || anyAlive(mechanics)) {
                try {
                    java.util.List<String> h = new java.util.ArrayList<>();
                    h.add(com.mycompany.carrepairshop.util.ConsoleColors.bold("Метрика"));
                    h.add(com.mycompany.carrepairshop.util.ConsoleColors.bold("Значение"));
                    java.util.List<String[]> r = new java.util.ArrayList<>();
                    r.add(new String[]{"В очереди", String.valueOf(queue.size())});
                    r.add(new String[]{"Активных заказов", String.valueOf(orderSemaphore.getUsedCount()) + "/" + orderSemaphore.getMaxPermits()});
                    r.add(new String[]{"Выполнено заказов", String.valueOf(manager.getCompletedOrders())});
                    // бары по нагрузке механиков
                    int maxTasks = 1;
                    for (AutoMechanic m : mechanics) if (m.getTasksCompleted() > maxTasks) maxTasks = m.getTasksCompleted();
                    for (AutoMechanic m : mechanics) {
                        String bar = com.mycompany.carrepairshop.util.AsciiBar.bar(m.getTasksCompleted(), maxTasks, 20);
                        r.add(new String[]{"Задач у " + m.getMechanicName(), bar + " " + m.getTasksCompleted()});
                    }
                    System.out.println(com.mycompany.carrepairshop.util.AsciiTable.render(h, r));
                    Thread.sleep(refreshMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }, "Dashboard");
        dashboard.setDaemon(true);
        dashboard.start();

        // Простейшая стратегия остановки: ждём пока приемщик закончит, затем даём механикам время добрать заказы и завершаем
        // Ожидаем естественного завершения: приемщик закончил, очередь закрыта и пуста
        try {
            manager.join();
            // После завершения приемщика очередь уже закрыта в ServiceManager
            while (queue.size() > 0 || orderSemaphore.getUsedCount() > 0) {
                Thread.sleep(200);
            }
            // Корректно завершаем механиков
            for (AutoMechanic m : mechanics) m.shutdown();
            for (AutoMechanic m : mechanics) m.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println(com.mycompany.carrepairshop.util.ConsoleColors.color(
                com.mycompany.carrepairshop.util.ConsoleColors.GREEN,
                "--- Задание 3 завершено. Выполнено заказов: " + manager.getCompletedOrders() + " ---"));
    }

    private static boolean anyAlive(AutoMechanic[] mechanics) {
        for (AutoMechanic m : mechanics) if (m.isAlive()) return true;
        return false;
    }
}
