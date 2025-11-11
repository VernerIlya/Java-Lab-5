package com.mycompany.carrepairshop.task1;

public class MaxFinderThread extends Thread {
    private final int[] array;
    private final int start;
    private final int end;
    private int maxLocalValue; // Локальное максимальное значение, найденное этим потоком

    public MaxFinderThread(int[] array, int start, int end) {
        this.array = array;
        this.start = start;
        this.end = end;
        this.maxLocalValue = Integer.MIN_VALUE; // Инициализируем минимально возможным значением
    }

    @Override
    public void run() {
        // Проходим по своей части массива и ищем максимальное значение
        for (int i = start; i < end; i++) {
            if (array[i] > maxLocalValue) {
                maxLocalValue = array[i];
            }
        }
        System.out.println(Thread.currentThread().getName() + " finished. Local max: " + maxLocalValue);
    }

    // Метод для получения локального максимального значения
    public int getMaxLocalValue() {
        return maxLocalValue;
    }
}