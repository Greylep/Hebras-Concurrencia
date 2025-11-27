package org.example;

import java.util.List;
import java.util.ArrayList;


public class Nodo  extends Thread {
    private List<Integer> lista;

    // Constructor
    public Nodo(List<Integer> lista) {
        this.lista = lista;
    }

    // Cuerpo del algoritmo metodo run
    @Override
    public void run() {
        // Lista ordenada si tiene 0 o 1 elemento
    if (lista.size() <= 1){
        return;
    }

    // Division de la lista y ccrear sublista a partir de la lista dividida
    int mitad = lista.size() / 2;
    List <Integer> mitad1= new ArrayList <>();
    List <Integer> mitad2 = new ArrayList<>();

    // Metodo auxiliar para las listas hijas
        añade(mitad1, 0, mitad);
        añade(mitad2, mitad, lista.size());

    // Crear y ejecuta nodos hijos
        Nodo hijo1 = new Nodo(mitad1);
        Nodo hijo2 = new Nodo(mitad2);
        hijo1.start();
        hijo2.start();

        try {
            hijo1.join();
            hijo2.join();
            mezcla(hijo1.lista, hijo2.lista);

        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }
    }

    // Metodo auxiliar para añadir sublista
    private void añade(List<Integer> l, int desde, int hasta){
        l.addAll(this.lista.subList(desde, hasta));
    }

    // Metodo auxiliar para combinar las 2 listas ordenadas e implementar merge sort
    private void mezcla(List<Integer> l1, List<Integer> l2) {
        List<Integer>  resultado = new ArrayList<>();
        int i = 0, j = 0;
        // Merge
        while (i < l1.size() && j < l2.size()){
            if (l1.get(i) < l2.get(j)) {
                resultado.add(l1.get(i++));
            } else {
                resultado.add(l2.get(j++));
            }
        }

        // Añadir elementos restantes a la primera mitad
        resultado.addAll(l1.subList(i, l1.size()));
        resultado.addAll(l2.subList(j, l2.size()));

        this.lista.clear();
        this.lista.addAll(resultado);
    }

    // Metodo para obtener el resultado desde TestNodo
    public List <Integer> getLista() {
        return lista;
    }


}
