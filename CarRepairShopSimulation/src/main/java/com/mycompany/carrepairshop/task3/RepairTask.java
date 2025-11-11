package com.mycompany.carrepairshop.task3;

// Dish аналог: конкретная ремонтная работа с длительностью
public class RepairTask {
    private final String name;
    private final int durationMs;

    public RepairTask(String name, int durationMs) {
        this.name = name;
        this.durationMs = durationMs;
    }

    public String getName() {
        return name;
    }

    public int getDurationMs() {
        return durationMs;
    }

    @Override
    public String toString() {
        return name + " (" + durationMs + " мс)";
    }
}


