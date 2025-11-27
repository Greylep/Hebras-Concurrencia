package org.example;

public class HebraFibonacci extends Thread {

    private int n;
    public long resultado;

    public HebraFibonacci(int n) {
        this.n = n;
    }

    @Override
    public void run() {
        if (n == 0) {
            resultado = 0;
        } else if (n == 1) {
            resultado = 1;
        } else {
            HebraFibonacci h1 = new HebraFibonacci(n - 1);
            HebraFibonacci h2 = new HebraFibonacci(n - 2);

            h1.start();
            h2.start();

            // Usamos join con las hebras trabajadoras para menos consumo de cpu
            try {
                h1.join();
                h2.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            resultado = h1.resultado + h2.resultado;
        }
    }
}