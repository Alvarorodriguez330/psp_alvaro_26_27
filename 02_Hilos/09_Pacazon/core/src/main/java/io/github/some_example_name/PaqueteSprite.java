package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.MathUtils;

// ESTA CLASE PERMITIRÍA AUMENTAR LA VELOCIDAD DE CAIDA SIMULANDO GRAVEDAD
public class PaqueteSprite {
        public Sprite sprite;
        public float velocidadY = 0f;

        private PaqueteSprite(Sprite paqueteImg) {
            sprite = new Sprite(paqueteImg);
            sprite.setSize(48, 48);
            float limiteX = Math.max(0f, Gdx.graphics.getWidth() - sprite.getWidth());
            sprite.setPosition(
                MathUtils.random(limiteX),
                Math.max(0f, Gdx.graphics.getHeight() - sprite.getHeight())
            );
        }
}
