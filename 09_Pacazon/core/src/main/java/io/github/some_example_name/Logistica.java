package io.github.some_example_name;

import java.util.Queue;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Hilo encargado de recoger los paquetes del almacen
 * y comunicar al juego que debe mostrarlos.
 */
public class Logistica implements Runnable {

    // Almacen del que se recogen los paquetes.
    private final Almacen almacen;

    // Cola utilizada para comunicar los paquetes al juego.
    private final Queue<Boolean> avisosPaquetes;

    /**
     * Constructor del hilo de logistica.
     *
     * @param almacen almacen del que se recogen los paquetes.
     * @param avisosPaquetes cola donde se notifican los paquetes.
     */
    public Logistica(Almacen almacen, Queue<Boolean> avisosPaquetes) {
        this.almacen = almacen;
        this.avisosPaquetes = avisosPaquetes;
    }

    @Override
    public void run() {

        try {

            // Logistica trabaja hasta recibir una interrupcion.
            while (!Thread.currentThread().isInterrupted()) {

                // Generamos un tiempo aleatorio entre 1 y 3 segundos.
                int tiempo = ThreadLocalRandom.current().nextInt(1000, 3001);

                // Esperamos el tiempo de servicio del paquete.
                Thread.sleep(tiempo);

                // Recogemos un paquete del almacen.
                boolean amarillo = almacen.servir();

                // Comunicamos al juego el tipo de paquete recogido.
                // El hilo principal se encargara de dibujarlo.
                avisosPaquetes.offer(amarillo);
            }

        } catch (InterruptedException e) {

            // Restauramos la interrupcion para finalizar correctamente.
            Thread.currentThread().interrupt();
        }
    }
}
