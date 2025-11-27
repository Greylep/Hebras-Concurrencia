package org.example;

import java.util.Random;

// Heredar de thread
public class Sensor extends Thread {

    private final MonitorInvernadero monitor;
    private final Random random = new Random();

    // Constructor que recibe el monitor
    public Sensor(MonitorInvernadero monitor) {
        this.monitor = monitor;
    }

    // Cuerpo del hilo
    @Override
    public void run() {
        try {
            // Simulamos 10 mediciones
            for (int i = 0; i < 10; i++) {

                /* Producimos un dato de temperatura aleatorio para
                    simular medicion */

                int temperatura = 15 + random.nextInt(20);

                // Poner el dato en el monitor
                monitor.poner(temperatura);

                // Dormimos el hilo tiempo aleatorio para simular una medicion periodica
                Thread.sleep(500 + random.nextInt(1000));
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}