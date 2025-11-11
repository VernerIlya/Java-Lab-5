package com.mycompany.carrepairshop.task3;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Waiter аналог: приемщик заказов — принимает и ставит в очередь, уведомляет о готовности
public class ServiceManager extends Thread {
    private final ServiceQueue serviceQueue;
    private final int totalOrdersToCreate;
    private final Random random = new Random();
    private volatile int completedOrders = 0;

    public ServiceManager(ServiceQueue serviceQueue, int totalOrdersToCreate) {
        this.serviceQueue = serviceQueue;
        this.totalOrdersToCreate = totalOrdersToCreate;
        setName("ServiceManager");
    }

    @Override
    public void run() {
        for (int i = 0; i < totalOrdersToCreate; i++) {
            try {
                RepairOrder order = randomOrder();
                serviceQueue.put(order);
                System.out.println("Приемщик добавил в очередь: " + order);
                Thread.sleep(50 + random.nextInt(100)); // имитация времени оформления
            } catch (InterruptedException e) {
                interrupt();
                break;
            }
        }
        System.out.println("Приемщик оформил все заказы и завершил прием.");
        // Закрываем очередь, чтобы механики могли корректно завершиться
        serviceQueue.close();
    }

    public synchronized void onOrderCompleted(RepairOrder order, String mechanicName) {
        completedOrders++;
        System.out.println("Приемщик: заказ готов -> " + order + " (механик: " + mechanicName + "). Готово всего: " + completedOrders);
    }

    public synchronized int getCompletedOrders() {
        return completedOrders;
    }

    private RepairOrder randomOrder() {
        String[] customerNames = {"Иван", "Мария", "Сергей", "Анна", "Дмитрий", "Ольга"};
        String[] vehicles = {"VW Golf", "Toyota Camry", "BMW 3", "Lada Vesta", "Kia Rio"};

        int tasksCount = 1 + random.nextInt(4); // 1..4 работ
        List<RepairTask> tasks = new ArrayList<>();
        for (int i = 0; i < tasksCount; i++) {
            tasks.add(randomTask());
        }
        return new RepairOrder(
                customerNames[random.nextInt(customerNames.length)],
                vehicles[random.nextInt(vehicles.length)],
                tasks
        );
    }

    private RepairTask randomTask() {
        String[] names = {
                "Замена масла", "Диагностика двигателя", "Замена тормозных колодок",
                "Промывка форсунок", "Замена ремня ГРМ", "Балансировка колес"
        };
        int duration = 200 + random.nextInt(600); // 200..800 мс
        return new RepairTask(names[random.nextInt(names.length)], duration);
    }
}
