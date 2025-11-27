package org.example;

public class Main {
    public static void main(String[] args) {

        // Creo el ascensor (edificio de 5 pisos)
        Ascensor ascensor = new Ascensor(5);

        // Creo los usuarios: (id, origen, destino, ascensor)
        Usuario u1 = new Usuario(1, 0, 3, ascensor);
        Usuario u2 = new Usuario(2, 2, -1, ascensor);
        Usuario u3 = new Usuario(3, 1, 5, ascensor);

        // Arranco todos los hilos
        ascensor.start();
        u1.start();
        u2.start();
        u3.start();

        try {
            // Espero a que terminen los usuarios
            u1.join();
            u2.join();
            u3.join();

            // Le digo al ascensor que puede finalizar
            ascensor.comprobarFinalizacion(3, 3);

            // Espero a que termine el ascensor
            ascensor.join();

        } catch (InterruptedException e) {
            System.err.println("Main interrumpido");
            Thread.currentThread().interrupt();
        }

        System.out.println(" - PROGRAMA TERMINADO - ");
    }
}