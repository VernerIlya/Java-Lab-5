package com.mycompany.carrepairshop.task3;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

// Order аналог: заказ на ремонт с набором работ (Dish аналог)
public class RepairOrder {
    private static final AtomicInteger ID_SEQ = new AtomicInteger(1);

    private final int orderId;
    private final String customerName;
    private final String vehicle;
    private final List<RepairTask> tasks;

    public RepairOrder(String customerName, String vehicle, List<RepairTask> tasks) {
        this.orderId = ID_SEQ.getAndIncrement();
        this.customerName = customerName;
        this.vehicle = vehicle;
        this.tasks = new ArrayList<>(tasks);
    }

    public int getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getVehicle() {
        return vehicle;
    }

    public List<RepairTask> getTasks() {
        return new ArrayList<>(tasks);
    }

    @Override
    public String toString() {
        return "Заказ#" + orderId + " (" + customerName + ", " + vehicle + ", работ: " + tasks.size() + ")";
    }
}
