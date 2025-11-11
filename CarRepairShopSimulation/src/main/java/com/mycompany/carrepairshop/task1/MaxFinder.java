// src/main/java/com/mycompany/carrepairshop/task1/MaxFinder.java
package com.mycompany.carrepairshop.task1;

import java.util.Random;
import java.util.ArrayList;
import java.util.List;
import com.mycompany.carrepairshop.util.ConsoleColors;
import com.mycompany.carrepairshop.util.AsciiTable;

public class MaxFinder {
    private static final int ARRAY_SIZE = 10_000_000; // Размер массива
    private static final int NUM_THREADS = 4; // Количество потоков

    public static void runTask1() {
        runTask1(ARRAY_SIZE, NUM_THREADS);
    }

    public static void runTask1(int arraySize, int threads) {
        System.out.println(ConsoleColors.color(ConsoleColors.CYAN, ConsoleColors.bold("=== Задание 1: Поиск максимального значения в массиве ===")));

        // 1. Создаем большой массив целых чисел и заполняем случайными значениями
        int[] array = generateRandomArray(arraySize);
        // int[] array = {1, 5, 2, 8, 3, 9, 4, 7, 6, 10, 11, 1, 1, 1, 1, 1}; // Для небольшого теста

        System.out.println(ConsoleColors.color(ConsoleColors.YELLOW, "Массив создан.")
                + " Размер: " + arraySize + ", Потоков: " + threads);

        // 2. Создаем массив для хранения потоков
        MaxFinderThread[] threadsArr = new MaxFinderThread[threads];
        int segmentSize = arraySize / threads;
        int maxGlobalValue = Integer.MIN_VALUE;

        long startTime = System.currentTimeMillis(); // Засекаем время начала

        // 3. Распределяем массив между потоками и запускаем их
        for (int i = 0; i < threads; i++) {
            int start = i * segmentSize;
            int end = (i == threads - 1) ? arraySize : (i + 1) * segmentSize;
            threadsArr[i] = new MaxFinderThread(array, start, end);
            threadsArr[i].setName("MaxFinderThread-" + (i + 1)); // Устанавливаем имя потока для удобства отладки
            threadsArr[i].start(); // Запускаем поток
        }

        // 4. Дожидаемся завершения всех потоков и собираем их результаты
        for (int i = 0; i < threads; i++) {
            try {
                threadsArr[i].join(); // Ждем завершения каждого потока
                // После завершения потока, получаем его локальное максимальное значение
                if (threadsArr[i].getMaxLocalValue() > maxGlobalValue) {
                    maxGlobalValue = threadsArr[i].getMaxLocalValue();
                }
            } catch (InterruptedException e) {
                System.err.println("Поток был прерван: " + e.getMessage());
                Thread.currentThread().interrupt(); // Восстанавливаем статус прерывания
            }
        }

        long endTime = System.currentTimeMillis(); // Засекаем время окончания
        long duration = endTime - startTime;

        System.out.println("\n" + ConsoleColors.color(ConsoleColors.GREEN, "Все потоки завершили работу."));
        List<String> headers = new ArrayList<>();
        headers.add(ConsoleColors.bold("Параметр"));
        headers.add(ConsoleColors.bold("Значение"));
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Размер массива", String.valueOf(arraySize)});
        rows.add(new String[]{"Потоков", String.valueOf(threads)});
        rows.add(new String[]{ConsoleColors.color(ConsoleColors.GREEN, "Глобальный максимум"), String.valueOf(maxGlobalValue)});
        rows.add(new String[]{ConsoleColors.color(ConsoleColors.BLUE, "Время выполнения (мс)"), String.valueOf(duration)});
        System.out.println(AsciiTable.render(headers, rows));

        // Для проверки (можно закомментировать для больших массивов, т.к. может быть медленно)
        // System.out.println("Проверка однопоточным методом...");
        // long singleThreadStartTime = System.currentTimeMillis();
        // int singleThreadMax = findMaxSingleThread(array);
        // long singleThreadEndTime = System.currentTimeMillis();
        // System.out.println("Максимум однопоточным методом: " + singleThreadMax);
        // System.out.println("Время выполнения однопоточного метода (мc): " + (singleThreadEndTime - singleThreadStartTime));
    }

    // Мини-бенчмарк: прогон разных размеров/потоков с таблицей сравнения
    public static void benchmark(int[] sizes, int[] threadsList, int repeats) {
        System.out.println(ConsoleColors.color(ConsoleColors.PURPLE, ConsoleColors.bold("=== Бенчмарк: поиск максимума (сравнение конфигураций) ===")));
        List<String> headers = new ArrayList<>();
        headers.add(ConsoleColors.bold("Размер"));
        headers.add(ConsoleColors.bold("Потоки"));
        headers.add(ConsoleColors.bold("Среднее время (мс)"));
        headers.add(ConsoleColors.bold("Лучшая (мс)"));
        headers.add(ConsoleColors.bold("Худшая (мс)"));
        List<String[]> rows = new ArrayList<>();
        for (int size : sizes) {
            for (int t : threadsList) {
                long best = Long.MAX_VALUE, worst = Long.MIN_VALUE, sum = 0;
                for (int r = 0; r < repeats; r++) {
                    long start = System.currentTimeMillis();
                    int[] array = generateRandomArray(size);
                    MaxFinderThread[] arr = new MaxFinderThread[t];
                    int seg = size / t;
                    for (int i = 0; i < t; i++) {
                        int s = i * seg;
                        int e = (i == t - 1) ? size : (i + 1) * seg;
                        arr[i] = new MaxFinderThread(array, s, e);
                        arr[i].start();
                    }
                    for (int i = 0; i < t; i++) {
                        try { arr[i].join(); } catch (InterruptedException ignored) {}
                    }
                    long dur = System.currentTimeMillis() - start;
                    sum += dur;
                    if (dur < best) best = dur;
                    if (dur > worst) worst = dur;
                }
                long avg = sum / Math.max(1, repeats);
                rows.add(new String[]{String.valueOf(size), String.valueOf(t), String.valueOf(avg), String.valueOf(best), String.valueOf(worst)});
            }
        }
        System.out.println(AsciiTable.render(headers, rows));
    }

    // Метод для генерации случайного массива
    private static int[] generateRandomArray(int size) {
        Random random = new Random();
        int[] array = new int[size];
        for (int i = 0; i < size; i++) {
            array[i] = random.nextInt(1_000_000); // Генерируем числа от 0 до 999_999
        }
        return array;
    }

    // Однопоточный метод для проверки (не обязателен для работы задания, но полезен для отладки)
    @SuppressWarnings("unused")
    private static int findMaxSingleThread(int[] array) {
        int max = Integer.MIN_VALUE;
        for (int value : array) {
            if (value > max) {
                max = value;
            }
        }
        return max;
    }
}