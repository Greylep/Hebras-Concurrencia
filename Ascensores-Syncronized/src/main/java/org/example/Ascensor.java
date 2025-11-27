package org.example;

import java.util.LinkedList;
import java.util.Queue;

public class Ascensor extends Thread {

    private int pisoActual;
    private final int pisoMaximo;
    private boolean ocupado;
    private Usuario usuarioDentro;
    private final Queue<Usuario> colaEspera;
    private boolean finalizar;


    public Ascensor(int pisoMaximo) {
        this.pisoActual = 0;
        this.pisoMaximo = pisoMaximo;
        this.ocupado = false;
        this.usuarioDentro = null;
        this.colaEspera = new LinkedList<>();
        this.finalizar = false;
        setName("Ascensor");
    }


    // Usuario pide subir (espera aquí hasta que sea su turno)
    public synchronized void solicitarSubida(Usuario usuario) throws InterruptedException {

        colaEspera.add(usuario);
        System.out.println("Usuario " + usuario.getIdUsuario() +
                " espera en piso " + usuario.getPisoOrigen());

        notifyAll(); // Despertamos al ascensor

        // Espero hasta que: esté en mi piso, ascensor vacío, y sea mi turno
        while (pisoActual != usuario.getPisoOrigen() ||
                ocupado ||
                colaEspera.peek() != usuario) {
            wait();
        }

        // ¡Mi turno! Subo
        colaEspera.poll();
        ocupado = true;
        usuarioDentro = usuario;
        System.out.println("Usuario " + usuario.getIdUsuario() + " sube al ascensor.");

        notifyAll();
    }


    // Usuario pide bajar (espera a llegar a su piso)
    public synchronized void solicitarBajada(Usuario usuario) throws InterruptedException {

        // Espero a llegar
        while (pisoActual != usuario.getPisoDestino()) {
            wait();
        }

        // Bajo
        ocupado = false;
        usuarioDentro = null;
        System.out.println("Usuario " + usuario.getIdUsuario() +
                " baja en piso " + usuario.getPisoDestino());

        notifyAll();
    }


    @Override
    public void run() {
        try {
            while (!finalizar) {

                synchronized (this) {

                    // Si no hay nadie, duermo
                    while (colaEspera.isEmpty() && !ocupado && !finalizar) {
                        wait();
                    }

                    if (finalizar) break;

                    // Decido a dónde ir
                    int pisoObjetivo;
                    if (ocupado) {
                        pisoObjetivo = usuarioDentro.getPisoDestino();
                    } else if (!colaEspera.isEmpty()) {
                        pisoObjetivo = colaEspera.peek().getPisoOrigen();
                    } else {
                        continue;
                    }

                    // Me muevo un piso
                    if (pisoActual < pisoObjetivo) {
                        pisoActual++;
                    } else if (pisoActual > pisoObjetivo) {
                        pisoActual--;
                    }

                    System.out.println("Ascensor en piso " + pisoActual);
                    notifyAll();
                }

                Thread.sleep(500); // Medio segundo por piso
            }

            bajarAlPisoFinal();

        } catch (InterruptedException e) {
            System.err.println("Ascensor interrumpido");
            Thread.currentThread().interrupt();
        }
    }


    public synchronized void comprobarFinalizacion(int totalUsuarios, int terminados) {
        if (terminados >= totalUsuarios && colaEspera.isEmpty() && !ocupado) {
            finalizar = true;
            notifyAll();
        }
    }


    private void bajarAlPisoFinal() throws InterruptedException {
        synchronized (this) {
            while (pisoActual > -1) {
                pisoActual--;
                System.out.println("Ascensor en piso " + pisoActual);
                Thread.sleep(500);
            }
            System.out.println("Ascensor llegó a piso -1. Fin del programa.");
        }
    }
}