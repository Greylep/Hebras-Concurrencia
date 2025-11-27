package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TestNodo {
    public static void main(String[] args) {
        // Crear lista de números aleatorios
        List<Integer> lista = new ArrayList<>();
        Random random = new Random();
        int total = random.nextInt(91) + 10;

        for (int i = 0; i < total; i++) {
            lista.add(random.nextInt(1000));
        }

        System.out.println("Lista inicial (" + lista.size() + " elementos):");


        // Crear hebra principal
        Nodo n1 = new Nodo(lista);
        n1.start();

        try {
            // Esperar a que el nodo principal termine y ordene
            n1.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("\nLista final ordenada:");
        System.out.println(n1.getLista());
        System.out.println("\nEl método main() ha finalizado");
    }
}