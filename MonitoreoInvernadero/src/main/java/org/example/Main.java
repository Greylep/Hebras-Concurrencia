package org.example;

public class Main {

    public static void main(String[] args) {

        // Crear el objeto compartido: monitor
        MonitorInvernadero monitor = new MonitorInvernadero();

        // Crear los hilos productor/consumidor
        // Ambos reciben el mismo objeto monitor.
        Sensor sensor = new Sensor(monitor);
        Controlador controlador = new Controlador(monitor);

        // Iniciar los hilos llamando al metodo run de cada uno

        sensor.start();
        controlador.start();
    }
}