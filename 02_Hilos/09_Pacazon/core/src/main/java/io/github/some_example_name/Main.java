package io.github.some_example_name;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class Main extends ApplicationAdapter {
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private BitmapFont fuente;

    // Camioneta
    private float velocidadCamioneta = 400f;
    private Texture camionetaImgD;
    private Texture camionetaImgI;
    private Sprite camionetaSprite;

    // Paquetes
    private Texture paqueteImg;
    private final List<Sprite> paquetes = new ArrayList<>();

    // Gravedad del paquete
    private static final float GRAVEDAD = -250f;

    // Barra del almacen
    private final Texture[] almacenImagenes = new Texture[6];
    private Sprite almacenSprite;

    // Productores, almacen y logistica
    private Almacen almacen;
    private Thread hiloProductor;
    private Thread hiloProductorAmarillo;
    private Thread hiloLogistica;

    // true = paquete amarillo; false = paquete normal
    private final Queue<Boolean> avisosPaquetes = new ConcurrentLinkedQueue<>();

    // Vidas
    private int vidas = 5;
    private static final int VIDAS_MAXIMAS = 5;

    private boolean juegoTerminado = false;
    private boolean recursosLiberados = false;

    @Override
    public void create() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        fuente = new BitmapFont();

        // Camioneta
        camionetaImgD = new Texture("camionetaD.png");
        camionetaImgI = new Texture("camionetaI.png");
        camionetaSprite = new Sprite(camionetaImgD);
        camionetaSprite.setSize(128, 128);
        camionetaSprite.setPosition(10, 10);

        // Imagen de los paquetes
        paqueteImg = new Texture("paquete.png");

        // Imagenes de los estados del almacen
        for (int i = 0; i < almacenImagenes.length; i++) {
            almacenImagenes[i] = new Texture(
                "animaciones/estadoalmacen/almacen-" + i + ".png"
            );
        }

        almacenSprite = new Sprite(almacenImagenes[0]);
        almacenSprite.setSize(
            160f,
            160f * almacenImagenes[0].getHeight() / almacenImagenes[0].getWidth()
        );

        // Creamos el almacen y los tres hilos
        almacen = new Almacen();

        hiloProductor = new Thread(
            new Productor(almacen, false), "Productor normal"
        );

        hiloProductorAmarillo = new Thread(
            new Productor(almacen, true), "Productor amarillo"
        );

        hiloLogistica = new Thread(
            new Logistica(almacen, avisosPaquetes), "Logistica"
        );

        // Iniciamos los hilos
        hiloProductor.start();
        hiloProductorAmarillo.start();
        hiloLogistica.start();
    }

    @Override
    public void render() {
        if (juegoTerminado) {
            return;
        }

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        // Creamos los paquetes que nos comunica el hilo de logistica
        Boolean paqueteAmarillo;
        while ((paqueteAmarillo = avisosPaquetes.poll()) != null) {
            crearPaquete(paqueteAmarillo);
        }

        // Actualizamos la imagen del almacen
        int paquetesAlmacenados = almacen.getPaquetesAlmacenados();
        almacenSprite.setRegion(almacenImagenes[paquetesAlmacenados]);
        almacenSprite.setPosition(
            10f,
            Math.max(0f, Gdx.graphics.getHeight()
                - almacenSprite.getHeight() - 10f)
        );

        // Movimiento de la camioneta
        float delta = Gdx.graphics.getDeltaTime();
        float desplazamiento = velocidadCamioneta * delta;

        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            if (camionetaSprite.getX() + camionetaSprite.getWidth()
                + desplazamiento < Gdx.graphics.getWidth()) {
                camionetaSprite.setRegion(camionetaImgD);
                camionetaSprite.translateX(desplazamiento);
            }
        }

        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            if (camionetaSprite.getX() - desplazamiento > 0) {
                camionetaSprite.setRegion(camionetaImgI);
                camionetaSprite.translateX(-desplazamiento);
            }
        }

        // Movemos los paquetes y comprobamos las colisiones
        Iterator<Sprite> iterador = paquetes.iterator();

        while (iterador.hasNext()) {
            Sprite paquete = iterador.next();
            paquete.translateY(GRAVEDAD * delta);

            // Si el paquete toca el suelo, perdemos una vida
            if (paquete.getY() < 0f) {
                iterador.remove();
                vidas--;

                if (vidas <= 0) {
                    finalizarJuego();
                    return;
                }
            }
            // Si toca la camioneta, recogemos el paquete
            else if (camionetaSprite.getBoundingRectangle()
                .overlaps(paquete.getBoundingRectangle())) {
                iterador.remove();
            }
        }

        // Dibujamos los elementos del juego
        batch.begin();
        almacenSprite.draw(batch);
        camionetaSprite.draw(batch);

        for (Sprite paquete : paquetes) {
            paquete.draw(batch);
        }

        fuente.draw(batch, "VIDAS: " + vidas,
            Gdx.graphics.getWidth() - 200f,
            Gdx.graphics.getHeight() - 15f);
        batch.end();

        dibujarBarraVida();
    }

    private void dibujarBarraVida() {
        float x = Gdx.graphics.getWidth() - 200f;
        float y = Gdx.graphics.getHeight() - 45f;
        float ancho = 180f;
        float alto = 16f;
        float anchoVida = ancho * vidas / VIDAS_MAXIMAS;

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Fondo de la barra
        shapeRenderer.setColor(Color.DARK_GRAY);
        shapeRenderer.rect(x, y, ancho, alto);

        // Parte que representa las vidas que quedan
        shapeRenderer.setColor(Color.GREEN);
        shapeRenderer.rect(x, y, anchoVida, alto);

        shapeRenderer.end();
    }

    public void crearPaquete(boolean amarillo) {
        Sprite paquete = new Sprite(paqueteImg);
        paquete.setSize(48, 48);

        if (amarillo) {
            paquete.setColor(Color.YELLOW);
        }

        float limiteX = Math.max(0f,
            Gdx.graphics.getWidth() - paquete.getWidth());

        paquete.setPosition(
            MathUtils.random(limiteX),
            Math.max(0f, Gdx.graphics.getHeight() - paquete.getHeight())
        );

        paquetes.add(paquete);
    }

    private void finalizarJuego() {
        if (juegoTerminado) {
            return;
        }

        juegoTerminado = true;

        // Interrumpimos todos los hilos
        hiloProductor.interrupt();
        hiloProductorAmarillo.interrupt();
        hiloLogistica.interrupt();

        // Liberamos los recursos y cerramos el juego
        dispose();
        Gdx.app.exit();
    }

    @Override
    public void dispose() {
        if (recursosLiberados) {
            return;
        }

        recursosLiberados = true;

        // Por seguridad, interrumpimos los hilos si siguen activos
        if (hiloProductor != null) {
            hiloProductor.interrupt();
        }
        if (hiloProductorAmarillo != null) {
            hiloProductorAmarillo.interrupt();
        }
        if (hiloLogistica != null) {
            hiloLogistica.interrupt();
        }

        if (batch != null) batch.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();
        if (fuente != null) fuente.dispose();

        if (camionetaImgD != null) camionetaImgD.dispose();
        if (camionetaImgI != null) camionetaImgI.dispose();
        if (paqueteImg != null) paqueteImg.dispose();

        for (Texture imagen : almacenImagenes) {
            if (imagen != null) {
                imagen.dispose();
            }
        }
    }
}
