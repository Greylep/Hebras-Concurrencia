package org.example;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        System.out.print("Introduce el término N de Fibonacci (0-20): ");
        int terminoN = scanner.nextInt();
        scanner.close();

        if (terminoN < 0 || terminoN > 20) {
            System.out.println("Número no válido, debe estar entre 0 y 20 ");
            return;
        }

        HebraFibonacci hebraMain = new HebraFibonacci(terminoN);
        hebraMain.start();

        // ESPERA ACTIVA: El main usa isAlive() para esperar a la hebra raíz
        while (hebraMain.isAlive()) {
        }

        // Cuando el bucle termina, el resultado está listo.
        System.out.println("Resultado: Fib(" + terminoN + ") = " + hebraMain.resultado);
    }
}