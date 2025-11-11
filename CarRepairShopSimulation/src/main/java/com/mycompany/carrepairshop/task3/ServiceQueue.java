package com.mycompany.carrepairshop.task3;

import java.util.ArrayDeque;
import java.util.Queue;

// Ограниченная блокирующая очередь заказов
public class ServiceQueue {
    private final Queue<RepairOrder> queue = new ArrayDeque<>();
    private final int capacity;
    private boolean closed = false;

    public ServiceQueue(int capacity) {
        this.capacity = capacity;
    }

    public void put(RepairOrder order) throws InterruptedException {
        synchronized (queue) {
            while (!closed && queue.size() >= capacity) {
                queue.wait();
            }
            if (closed) return;
            queue.add(order);
            queue.notifyAll();
        }
    }

    public RepairOrder take() throws InterruptedException {
        synchronized (queue) {
            while (!closed && queue.isEmpty()) {
                queue.wait();
            }
            if (queue.isEmpty() && closed) {
                return null;
            }
            RepairOrder order = queue.poll();
            queue.notifyAll();
            return order;
        }
    }

    public int size() {
        synchronized (queue) {
            return queue.size();
        }
    }

    public void close() {
        synchronized (queue) {
            closed = true;
            queue.notifyAll();
        }
    }
}
