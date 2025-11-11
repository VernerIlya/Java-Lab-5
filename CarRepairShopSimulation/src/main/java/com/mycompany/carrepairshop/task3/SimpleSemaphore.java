package com.mycompany.carrepairshop.task3;

// Простой семафор на wait/notify, без util.concurrent
public class SimpleSemaphore {
    private int permits;
    private final int maxPermits;

    public SimpleSemaphore(int initialPermits) {
        if (initialPermits < 0) initialPermits = 0;
        this.permits = initialPermits;
        this.maxPermits = initialPermits;
    }

    public void acquire() throws InterruptedException {
        synchronized (this) {
            while (permits == 0) {
                this.wait();
            }
            permits--;
        }
    }

    public void release() {
        synchronized (this) {
            permits++;
            this.notifyAll();
        }
    }

    public synchronized int getUsedCount() {
        return maxPermits - permits;
    }

    public int getMaxPermits() {
        return maxPermits;
    }
}


