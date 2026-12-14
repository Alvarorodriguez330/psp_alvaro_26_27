package io.github.some_example_name;

import java.util.Queue;
import java.util.concurrent.ThreadLocalRandom;

public class Logistica implements Runnable {
    private final Almacen almacen;
    private final Queue<Boolean> avisosPaquetes;

    public Logistica(Almacen almacen, Queue<Boolean> avisosPaquetes) {
        this.almacen = almacen;
        this.avisosPaquetes = avisosPaquetes;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                // Tiempo aleatorio entre 1 y 3 segundos
                int tiempo = ThreadLocalRandom.current().nextInt(1000, 3001);
                Thread.sleep(tiempo);

                // Servimos un paquete y avisamos al juego de su tipo
                boolean amarillo = almacen.servir();
                avisosPaquetes.offer(amarillo);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
