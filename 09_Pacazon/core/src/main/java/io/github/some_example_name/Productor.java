package io.github.some_example_name;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Hilo encargado de producir paquetes y almacenarlos.
 * Puede generar paquetes normales o paquetes amarillos.
 */
public class Productor implements Runnable {

    // Almacen compartido donde se depositan los paquetes.
    private final Almacen almacen;

    // Indica el tipo de paquete que produce este hilo.
    private final boolean amarillo;

    /**
     * Constructor del productor.
     *
     * @param almacen almacen donde se guardan los paquetes.
     * @param amarillo true para paquetes amarillos y false para normales.
     */
    public Productor(Almacen almacen, boolean amarillo) {
        this.almacen = almacen;
        this.amarillo = amarillo;
    }

    @Override
    public void run() {

        try {

            // El productor trabaja hasta que recibe una interrupcion.
            while (!Thread.currentThread().isInterrupted()) {

                // Generamos un tiempo aleatorio entre 1 y 4 segundos.
                int tiempo = ThreadLocalRandom.current().nextInt(1000, 4001);

                // Esperamos el tiempo necesario para producir el paquete.
                Thread.sleep(tiempo);

                // Introducimos el paquete en el almacen.
                almacen.almacenar(amarillo);
            }

        } catch (InterruptedException e) {

            // Restauramos el estado de interrupcion del hilo.
            // Esto permite finalizarlo correctamente.
            Thread.currentThread().interrupt();
        }
    }
}
