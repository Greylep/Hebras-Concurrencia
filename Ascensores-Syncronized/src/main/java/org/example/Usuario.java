package org.example;

public class Usuario extends Thread {

    // Datos del usuario (no cambian)
    private final int id;
    private final int pisoOrigen;
    private final int pisoDestino;
    private final Ascensor ascensor;


    public Usuario(int id, int pisoOrigen, int pisoDestino, Ascensor ascensor) {
        this.id = id;
        this.pisoOrigen = pisoOrigen;
        this.pisoDestino = pisoDestino;
        this.ascensor = ascensor;
        setName("Usuario-" + id);
    }


    // Thread ya tiene getId(), así que usamos otro nombre
    public int getIdUsuario() {
        return id;
    }

    public int getPisoOrigen() {
        return pisoOrigen;
    }

    public int getPisoDestino() {
        return pisoDestino;
    }


    @Override
    public void run() {
        try {
            // Espero en mi piso y subo
            ascensor.solicitarSubida(this);

            // Viajo hasta mi destino
            ascensor.solicitarBajada(this);

            System.out.println("Usuario " + id + " ha completado su viaje.");

        } catch (InterruptedException e) {
            System.err.println("Usuario " + id + " interrumpido");
            Thread.currentThread().interrupt();
        }
    }
}