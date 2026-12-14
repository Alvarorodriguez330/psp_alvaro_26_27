package io.github.some_example_name;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Almacen compartido por los productores y el hilo de logistica.
 * Los metodos sincronizados permiten que varios hilos trabajen
 * sin modificar los datos al mismo tiempo.
 */
public class Almacen {

    // Numero maximo de paquetes que puede almacenar el almacen.
    private static final int MAX_PAQUETES = 5;

    // Contador de paquetes almacenados actualmente.
    private int paquetesAlmacenados;

    // Cola que guarda el tipo de cada paquete.
    // false = paquete normal.
    // true = paquete amarillo.
    private final Queue<Boolean> tiposPaquetes = new LinkedList<>();

    /**
     * Introduce un nuevo paquete en el almacen.
     * Si el almacen esta lleno, el productor debe esperar.
     *
     * @param amarillo indica si el paquete es amarillo o normal.
     */
    public synchronized void almacenar(boolean amarillo)
        throws InterruptedException {

        // Comprobamos si el almacen ha alcanzado su capacidad maxima.
        while (paquetesAlmacenados >= MAX_PAQUETES) {
            wait();
        }

        // Guardamos el paquete y su tipo.
        paquetesAlmacenados++;
        tiposPaquetes.offer(amarillo);

        System.out.println("Paquete almacenado.");

        // Avisamos a los otros hilos de que el almacen ha cambiado.
        notifyAll();
    }

    /**
     * Retira un paquete del almacen.
     * Si no hay paquetes disponibles, el hilo de logistica espera.
     *
     * @return true si el paquete es amarillo y false si es normal.
     */
    public synchronized boolean servir() throws InterruptedException {

        // Esperamos mientras el almacen este vacio.
        while (paquetesAlmacenados == 0) {
            wait();
        }

        // Retiramos el paquete mas antiguo.
        paquetesAlmacenados--;

        // Recuperamos el tipo de paquete.
        boolean amarillo = tiposPaquetes.poll();

        System.out.println("Paquete servido.");

        // Avisamos a los productores de que hay espacio disponible.
        notifyAll();

        return amarillo;
    }

    /**
     * Devuelve el numero de paquetes que hay actualmente.
     */
    public synchronized int getPaquetesAlmacenados() {
        return paquetesAlmacenados;
    }
}
