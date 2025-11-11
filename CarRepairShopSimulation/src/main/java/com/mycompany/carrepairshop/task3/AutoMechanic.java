package com.mycompany.carrepairshop.task3;

// Chef аналог: механик, обрабатывающий заказ и выполняющий задачи (Dish) с ограничением параллельности
public class AutoMechanic extends Thread {
    private final String mechanicName;
    private final ServiceQueue serviceQueue;
    private final ServiceManager managerCallback;
    private final int maxParallelTasks;
    private final SimpleSemaphore orderSemaphore; // глобальный лимит одновременно обрабатываемых заказов
    private volatile boolean running = true;
    private int tasksCompleted = 0;

    public AutoMechanic(String mechanicName, ServiceQueue serviceQueue, ServiceManager managerCallback, int maxParallelTasks, SimpleSemaphore orderSemaphore) {
        this.mechanicName = mechanicName;
        this.serviceQueue = serviceQueue;
        this.managerCallback = managerCallback;
        this.maxParallelTasks = Math.max(1, maxParallelTasks);
        this.orderSemaphore = orderSemaphore;
        setName(mechanicName);
    }

    public void shutdown() {
        running = false;
        interrupt();
    }

    @Override
    public void run() {
        while (running && !isInterrupted()) {
            try {
                RepairOrder order = serviceQueue.take(); // берём заказ или null если очередь закрыта
                if (order == null) {
                    break; // очередь закрыта и пуста — завершаем поток
                }
                // ограничение на число одновременно обрабатываемых заказов: после успешного получения заказа
                if (orderSemaphore != null) {
                    orderSemaphore.acquire();
                }
                System.out.println(mechanicName + " принял " + order);

                // Выполняем задачи заказа с ограничением по параллельности без util.concurrent
                java.util.List<Thread> runningTasks = new java.util.ArrayList<>();
                for (RepairTask task : order.getTasks()) {
                    // ограничиваем количество одновременно запущенных потоков задач
                    while (runningTasks.size() >= maxParallelTasks) {
                        Thread t = runningTasks.remove(0);
                        try {
                            t.join();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }
                    Thread taskThread = new Thread(() -> {
                        System.out.println(mechanicName + " выполняет: " + task.getName() + " (" + task.getDurationMs() + " мс)");
                        try {
                            Thread.sleep(task.getDurationMs());
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                        System.out.println(mechanicName + " завершил: " + task.getName());
                        incrementTasksCompleted();
                    }, mechanicName + "-task-" + task.getName());
                    taskThread.start();
                    runningTasks.add(taskThread);
                }
                // Дождаться завершения оставшихся задач
                for (Thread t : runningTasks) {
                    try {
                        t.join();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }

                System.out.println(mechanicName + " завершил " + order);
                if (managerCallback != null) {
                    managerCallback.onOrderCompleted(order, mechanicName);
                }

                // освобождаем слот семафора для следующего заказа
                if (orderSemaphore != null) {
                    orderSemaphore.release();
                }
            } catch (InterruptedException ie) {
                interrupt();
            } catch (Exception ex) {
                System.err.println(mechanicName + " ошибка при обработке заказа: " + ex.getMessage());
            }
        }
        System.out.println(mechanicName + " завершает работу.");
    }

    public String getMechanicName() {
        return mechanicName;
    }

    public synchronized int getTasksCompleted() {
        return tasksCompleted;
    }

    private synchronized void incrementTasksCompleted() {
        tasksCompleted++;
    }
}
