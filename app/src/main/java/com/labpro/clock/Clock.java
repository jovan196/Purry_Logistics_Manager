package com.labpro.clock;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Clock extends Thread {
    private static Clock instance;
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();
    private volatile boolean running = true;
    private String currentTime = ""; // inisialisasinya awalnya kosong dalam string 
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH::mm::ss"); // format jam:menit:detik

    public static synchronized Clock getInstance() {
        if (instance == null) {
            instance = new Clock();
            instance.start();
        }
        return instance;
    }

    private Clock() {
        setDaemon(true); // daemon thread agar tidak mengganggu shutdown aplikasi
        LocalDateTime now = LocalDateTime.now();
        currentTime = now.format(formatter);
    }

    public void addListener(Runnable listener) {
        listeners.add(listener);
    }

    public void removeListener(Runnable listener) {
        listeners.remove(listener);
    }

    public String getCurrentTime() {
        return currentTime;
    }

    public void stopClock() {
        running = false;
    }

    @Override
    public void run() {
        while (running) {
            LocalDateTime now = LocalDateTime.now();
            currentTime = now.format(formatter);
            for (Runnable listener : listeners) {
                listener.run(); 
            }
            try {
                Thread.sleep(1000); // jeda 1 detik
            } catch (InterruptedException e) { // jika thread diinterupsi, set running ke false
                Thread.currentThread().interrupt();
            }
        }
    }
}
