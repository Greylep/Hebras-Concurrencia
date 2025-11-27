package org.example;

import java.util.Random;

// Heredar de thread
public class Controlador extends Thread {

    private final MonitorInvernadero monitor;
    private final Random random = new Random();

    // Umbral de temperatura propuesta
    private static final int UMBRAL_TEMPERATURA = 28;

    // Constructor que recibe el monitor
    public Controlador(MonitorInvernadero monitor) {
        this.monitor = monitor;
    }

    // Cuerpo del hilo
    @Override
    public void run() {
        try {
            // 10 mediciones
            for (int i = 0; i < 10; i++) {

                // Leer dato del monitor
                int temperaturaLeida = monitor.leer();

                // Decidimos según valor
                if (temperaturaLeida > UMBRAL_TEMPERATURA) {
                    System.out.println("Temperatura alta, activando ventiladores");
                } else {
                    System.out.println("Temperatura normal");
                }

                // Dormir un tiempo aleatorio para simular el tiempo de actuacion
                Thread.sleep(100 + random.nextInt(400));
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}