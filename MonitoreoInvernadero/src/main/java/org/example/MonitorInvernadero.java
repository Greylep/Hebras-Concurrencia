package org.example;

public class MonitorInvernadero {

    private int temperatura;
    private boolean disponible = false; // Controlar datos nuevos

    // Metodo productor sincronizado para el sensor
    public synchronized void poner(int temp) {

        // El productor espera si el buffer está lleno
        while (disponible) {
            try {
                // Libera el monitor y espera
                wait(); //
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        // Crear datos
        this.temperatura = temp;
        System.out.println("Sensor mide temperatura: " + this.temperatura + "°C");
        this.disponible = true;

        // Avisar al consumidor de la espera
        notify(); //
    }

    // Metodo consumidor sincronizado
    public synchronized int leer() {

        // El consumidor espera si el buffer está vacío
        while (!disponible) {
            try {
                // Libera el monitor y espera
                wait(); //
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        // Obtener los datos
        System.out.println("Control lee temperatura: " + this.temperatura + "°C");
        this.disponible = false;

        // Notifica al productor de que está esperando
        notify(); //

        return this.temperatura;
    }
}