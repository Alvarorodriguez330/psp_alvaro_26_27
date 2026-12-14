package io.github.some_example_name;

import java.util.LinkedList;
import java.util.Queue;

public class Almacen {
    private static final int MAX_PAQUETES = 5;
    private int paquetesAlmacenados;

    // Guardamos el tipo de cada paquete:
    // false = normal, true = amarillo
    private final Queue<Boolean> tiposPaquetes = new LinkedList<>();

    public synchronized void almacenar(boolean amarillo)
        throws InterruptedException {

        // Esperamos si el almacen esta lleno
        while (paquetesAlmacenados >= MAX_PAQUETES) {
            wait();
        }

        paquetesAlmacenados++;
        tiposPaquetes.offer(amarillo);

        System.out.println("Paquete almacenado.");
        notifyAll();
    }

    public synchronized boolean servir() throws InterruptedException {
        // Esperamos si el almacen esta vacio
        while (paquetesAlmacenados == 0) {
            wait();
        }

        paquetesAlmacenados--;
        boolean amarillo = tiposPaquetes.poll();

        System.out.println("Paquete servido.");
        notifyAll();

        return amarillo;
    }

    public synchronized int getPaquetesAlmacenados() {
        return paquetesAlmacenados;
    }
}
