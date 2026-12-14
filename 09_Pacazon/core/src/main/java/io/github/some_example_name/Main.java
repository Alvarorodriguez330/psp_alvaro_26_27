package io.github.some_example_name;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class Main extends ApplicationAdapter {

    // Objeto encargado de dibujar todos los elementos gráficos del juego.
    private SpriteBatch batch;

    //  CAMIONETA

    // Velocidad a la que se desplaza la camioneta.
    private float velocidadCamioneta = 400f;

    // Texturas de la camioneta mirando a derecha e izquierda.
    private Texture camionetaImgD;
    private Texture camionetaImgI;

    // Sprite que representa la camioneta en pantalla.
    private Sprite camionetaSprite;

    //  PAQUETES

    // Texturas de los dos tipos de paquetes.
    private Texture paqueteImg;
    private Texture paqueteAmarilloImg;

    // Lista que contiene los paquetes que aparecen en pantalla.
    private final List<Sprite> paquetes = new ArrayList<>();

    // Fuerza que provoca la caída de los paquetes.
    private static final float GRAVEDAD = -250f;

    //  ALMACEN

    // Imágenes que representan los diferentes estados del almacén.
    private final Texture[] almacenImagenes = new Texture[6];

    // Sprite utilizado para mostrar el estado actual del almacén.
    private Sprite almacenSprite;

    //  VIDAS

    // Imágenes correspondientes a los diferentes estados de vida.
    private final Texture[] vidasImagenes = new Texture[4];

    // Sprite que muestra las vidas disponibles.
    private Sprite vidasSprite;

    // Número inicial de vidas del jugador.
    private int vidas = 3;

    //  HILOS

    // Almacén compartido por los productores y el hilo de logística.
    private Almacen almacen;

    // Hilos encargados de producir paquetes normales y amarillos.
    private Thread hiloProductor;
    private Thread hiloProductorAmarillo;

    // Hilo encargado de recoger los paquetes del almacén.
    private Thread hiloLogistica;

    // Cola concurrente que permite comunicar los paquetes al hilo principal.
    // true representa un paquete amarillo y false uno normal.
    private final Queue<Boolean> avisosPaquetes =
        new ConcurrentLinkedQueue<>();

    // Variables de control para evitar finalizar o liberar recursos varias veces.
    private boolean juegoTerminado = false;
    private boolean recursosLiberados = false;

    @Override
    public void create() {

        // Inicializamos el sistema de dibujo de LibGDX.
        batch = new SpriteBatch();

        //  CARGA DE TEXTURAS

        // Cargamos las imágenes de la camioneta.
        camionetaImgD = new Texture("camionetaD.png");
        camionetaImgI = new Texture("camionetaI.png");

        // Creamos el sprite de la camioneta y establecemos su tamaño y posición.
        camionetaSprite = new Sprite(camionetaImgD);
        camionetaSprite.setSize(128, 128);
        camionetaSprite.setPosition(10, 10);

        // Cargamos las imágenes de los paquetes normales y amarillos.
        paqueteImg = new Texture("paquete.png");
        paqueteAmarilloImg = new Texture("paqueteAm.png");

        // Cargamos las seis imágenes que representan los estados del almacén.
        for (int i = 0; i < almacenImagenes.length; i++) {
            almacenImagenes[i] = new Texture(
                "animaciones/estadoalmacen/almacen-" + i + ".png"
            );
        }

        // Creamos el sprite del almacén utilizando su primera imagen.
        almacenSprite = new Sprite(almacenImagenes[0]);

        // Ajustamos el tamaño del almacén manteniendo sus proporciones.
        almacenSprite.setSize(
            160f,
            160f * almacenImagenes[0].getHeight()
                / almacenImagenes[0].getWidth()
        );

        // Cargamos las cuatro imágenes correspondientes a las vidas.
        for (int i = 0; i < vidasImagenes.length; i++) {
            vidasImagenes[i] = new Texture("vida-" + i + ".png");
        }

        // Inicializamos la barra de vida mostrando las tres vidas.
        vidasSprite = new Sprite(vidasImagenes[3]);

        // Calculamos la altura manteniendo las proporciones de la imagen.
        float altoVidas = 150f * vidasImagenes[3].getHeight()
            / vidasImagenes[3].getWidth();

        vidasSprite.setSize(150f, altoVidas);

        //  INICIALIZACIÓN DE HILOS

        // Creamos el almacén compartido por los tres hilos.
        almacen = new Almacen();

        // Creamos el primer productor, encargado de generar paquetes normales.
        hiloProductor = new Thread(
            new Productor(almacen, false), "Productor normal"
        );

        // Creamos el segundo productor, encargado de generar paquetes amarillos.
        hiloProductorAmarillo = new Thread(
            new Productor(almacen, true), "Productor amarillo"
        );

        // Creamos el hilo de logística, encargado de recoger los paquetes.
        hiloLogistica = new Thread(
            new Logistica(almacen, avisosPaquetes), "Logistica"
        );

        // Iniciamos los tres hilos para que trabajen de forma concurrente.
        hiloProductor.start();
        hiloProductorAmarillo.start();
        hiloLogistica.start();
    }

    @Override
    public void render() {

        // Si el juego ha terminado, no seguimos actualizando ni dibujando.
        if (juegoTerminado) {
            return;
        }

        // Limpiamos la pantalla antes de dibujar el nuevo fotograma.
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        //  RECEPCIÓN DE PAQUETES

        // Recibimos los avisos enviados por el hilo de logística.
        // La cola permite que los hilos se comuniquen de forma segura.
        Boolean paqueteAmarillo;

        while ((paqueteAmarillo = avisosPaquetes.poll()) != null) {
            crearPaquete(paqueteAmarillo);
        }

        //  ACTUALIZACIÓN DEL ALMACÉN

        // Consultamos cuántos paquetes hay actualmente almacenados.
        int paquetesAlmacenados = almacen.getPaquetesAlmacenados();

        // Actualizamos la imagen para representar el estado del almacén.
        almacenSprite.setRegion(almacenImagenes[paquetesAlmacenados]);

        // Colocamos el almacén en la parte superior izquierda de la pantalla.
        almacenSprite.setPosition(
            10f,
            Math.max(0f, Gdx.graphics.getHeight()
                - almacenSprite.getHeight() - 10f)
        );

        //  MOVIMIENTO DE LA CAMIONETA

        // Delta representa el tiempo transcurrido desde el último fotograma.
        float delta = Gdx.graphics.getDeltaTime();

        // Calculamos cuánto debe desplazarse la camioneta.
        float desplazamiento = velocidadCamioneta * delta;

        // Movemos la camioneta hacia la derecha si se pulsa la flecha derecha.
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {

            // Comprobamos que no salga de los límites de la pantalla.
            if (camionetaSprite.getX() + camionetaSprite.getWidth()
                + desplazamiento < Gdx.graphics.getWidth()) {

                camionetaSprite.setRegion(camionetaImgD);
                camionetaSprite.translateX(desplazamiento);
            }
        }

        // Movemos la camioneta hacia la izquierda si se pulsa la flecha izquierda.
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {

            // Comprobamos que no salga del límite izquierdo.
            if (camionetaSprite.getX() - desplazamiento > 0) {

                camionetaSprite.setRegion(camionetaImgI);
                camionetaSprite.translateX(-desplazamiento);
            }
        }

        //  MOVIMIENTO Y COLISIONES

        // Utilizamos un iterador para recorrer y eliminar paquetes de forma segura.
        Iterator<Sprite> iterador = paquetes.iterator();

        while (iterador.hasNext()) {

            Sprite paquete = iterador.next();

            // Aplicamos la gravedad para simular la caída del paquete.
            paquete.translateY(GRAVEDAD * delta);

            // Comprobamos si el paquete ha llegado al suelo.
            if (paquete.getY() < 0f) {

                // Eliminamos el paquete y descontamos una vida.
                iterador.remove();
                vidas--;

                // Si no quedan vidas, finalizamos el juego.
                if (vidas <= 0) {
                    finalizarJuego();
                    return;
                }
            }

            // Comprobamos si el paquete ha colisionado con la camioneta.
            else if (camionetaSprite.getBoundingRectangle()
                .overlaps(paquete.getBoundingRectangle())) {

                // Si hay colisión, recogemos el paquete y lo eliminamos.
                iterador.remove();
            }
        }

        // Actualizamos la imagen de la barra de vida según las vidas restantes.
        vidasSprite.setRegion(vidasImagenes[vidas]);

        //  DIBUJADO DEL JUEGO

        // Comenzamos el proceso de dibujo de todos los elementos.
        batch.begin();

        // Dibujamos el almacén y la camioneta.
        almacenSprite.draw(batch);
        camionetaSprite.draw(batch);

        // Dibujamos todos los paquetes que siguen en pantalla.
        for (Sprite paquete : paquetes) {
            paquete.draw(batch);
        }

        // Situamos la barra de vida en la esquina superior derecha.
        vidasSprite.setPosition(
            Gdx.graphics.getWidth() - 200f,
            Gdx.graphics.getHeight() - 80f
        );

        // Dibujamos la barra de vida.
        vidasSprite.draw(batch);

        // Finalizamos el proceso de dibujo.
        batch.end();
    }

    /**
     * Crea un paquete y lo añade a la lista de objetos del juego.
     *
     * @param amarillo indica si el paquete debe utilizar el sprite amarillo.
     */
    public void crearPaquete(boolean amarillo) {

        Sprite paquete;

        // Seleccionamos la imagen dependiendo del productor que lo haya generado.
        if (amarillo) {
            paquete = new Sprite(paqueteAmarilloImg);
        } else {
            paquete = new Sprite(paqueteImg);
        }

        // Establecemos el tamaño del paquete.
        paquete.setSize(48, 48);

        // Calculamos el límite horizontal para que aparezca dentro de la pantalla.
        float limiteX = Math.max(
            0f,
            Gdx.graphics.getWidth() - paquete.getWidth()
        );

        // Colocamos el paquete en una posición horizontal aleatoria,
        // cerca de la parte superior de la pantalla.
        paquete.setPosition(
            MathUtils.random(limiteX),
            Math.max(0f, Gdx.graphics.getHeight() - paquete.getHeight())
        );

        // Añadimos el nuevo paquete a la lista de paquetes activos.
        paquetes.add(paquete);
    }

    /**
     * Finaliza el juego cuando el jugador pierde todas sus vidas.
     */
    private void finalizarJuego() {

        // Evitamos ejecutar varias veces el proceso de finalización.
        if (juegoTerminado) {
            return;
        }

        juegoTerminado = true;

        // Detenemos todos los hilos antes de liberar los recursos.
        detenerHilos();

        // Liberamos los recursos gráficos utilizados por el juego.
        dispose();

        // Cerramos la aplicación.
        Gdx.app.exit();
    }

    /**
     * Interrumpe los hilos de trabajo y espera a que finalicen.
     */
    private void detenerHilos() {

        // Guardamos los tres hilos en un array para poder recorrerlos.
        Thread[] hilos = {
            hiloProductor,
            hiloProductorAmarillo,
            hiloLogistica
        };

        // Solicitamos la interrupción de todos los hilos.
        for (Thread hilo : hilos) {
            if (hilo != null) {
                hilo.interrupt();
            }
        }

        // Esperamos a que todos los hilos hayan terminado su ejecución.
        boolean interrumpido = false;

        for (Thread hilo : hilos) {

            if (hilo == null || hilo == Thread.currentThread()) {
                continue;
            }

            while (hilo.isAlive()) {
                try {
                    hilo.join();
                } catch (InterruptedException e) {

                    // Si se interrumpe la espera, continuamos esperando
                    // y restauramos el estado de interrupción al terminar.
                    interrumpido = true;
                }
            }
        }

        // Restauramos el estado de interrupción del hilo principal si procede.
        if (interrumpido) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void dispose() {

        // Evitamos liberar los mismos recursos más de una vez.
        if (recursosLiberados) {
            return;
        }

        recursosLiberados = true;

        // Por seguridad, detenemos los hilos antes de liberar los recursos.
        detenerHilos();

        // Liberamos el SpriteBatch utilizado para dibujar los elementos.
        if (batch != null) batch.dispose();

        // Liberamos las texturas de la camioneta.
        if (camionetaImgD != null) camionetaImgD.dispose();
        if (camionetaImgI != null) camionetaImgI.dispose();

        // Liberamos las texturas de los dos tipos de paquetes.
        if (paqueteImg != null) paqueteImg.dispose();
        if (paqueteAmarilloImg != null) paqueteAmarilloImg.dispose();

        // Liberamos todas las imágenes del almacén.
        for (Texture imagen : almacenImagenes) {
            if (imagen != null) {
                imagen.dispose();
            }
        }

        // Liberamos todas las imágenes de la barra de vida.
        for (Texture imagen : vidasImagenes) {
            if (imagen != null) {
                imagen.dispose();
            }
        }
    }
}
