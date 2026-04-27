package com.factory;

import java.util.concurrent.Semaphore;

public class Buffer {
    private Vehicle[] buffer;
    private int size;
    private int in = 0;
    private int out = 0;

    private Semaphore empty;
    private Semaphore full;
    private Semaphore mutex;

    public Buffer(int size) {
        this.size = size;
        this.buffer = new Vehicle[size];
        this.empty = new Semaphore(size);
        this.full = new Semaphore(0);
        this.mutex = new Semaphore(1);
    }

    public int put(Vehicle v) throws InterruptedException {
        empty.acquire();
        mutex.acquire();

        int position = in;
        buffer[in] = v;
        v.setBeltPosition(position);

        in = (in + 1) % size;

        mutex.release();
        full.release();

        return position;
    }

    public Vehicle take() throws InterruptedException {
        full.acquire();
        mutex.acquire();

        Vehicle v = buffer[out];
        buffer[out] = null;
        out = (out + 1) % size;

        mutex.release();
        empty.release();

        return v;
    }

    public int getSize() {
        return size;
    }
}