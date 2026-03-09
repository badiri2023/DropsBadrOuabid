package com.badrouabid.drops1;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.Input;

public class Main implements ApplicationListener {
    // Texturas y Sonido
    Texture backgroundTexture;
    Texture bucketTexture;
    Texture dropTexture;
    Sound dropSound;
    Music music;

    // Herramientas de dibujo y cámara
    SpriteBatch spriteBatch;
    FitViewport viewport;

    // Entidades del juego
    Sprite bucketSprite;
    Vector2 touchPos;
    Array<Sprite> dropSprites;
    float dropTimer;

    @Override
    public void create() {
        // 1. Cargar Assets
        backgroundTexture = new Texture("background.png");
        bucketTexture = new Texture("bucket.png");
        dropTexture = new Texture("drop.png");
        dropSound = Gdx.audio.newSound(Gdx.files.internal("drop.mp3"));
        music = Gdx.audio.newMusic(Gdx.files.internal("music.mp3"));

        // Configurar música
        music.setLooping(true);
        music.play();

        // 2. Inicializar herramientas
        spriteBatch = new SpriteBatch();
        viewport = new FitViewport(8, 5); // El mundo mide 8x5 metros
        touchPos = new Vector2();

        // 3. Crear el cubo (Jugador)
        bucketSprite = new Sprite(bucketTexture);
        bucketSprite.setSize(1, 1); // El cubo mide 1 metro cuadrado

        // 4. Inicializar gotas
        dropSprites = new Array<>();
    }

    @Override
    public void render() {
        // Ciclo del juego: Entrada -> Lógica -> Dibujo
        input();
        logic();
        draw();
    }

    private void input() {
        float speed = 4f;
        float delta = Gdx.graphics.getDeltaTime();

        // Control por teclado
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            bucketSprite.translateX(speed * delta);
        } else if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            bucketSprite.translateX(-speed * delta);
        }

        // Control por mouse o toque
        if (Gdx.input.isTouched()) {
            touchPos.set(Gdx.input.getX(), Gdx.input.getY());
            viewport.unproject(touchPos); // Convierte píxeles de pantalla a metros del juego
            bucketSprite.setCenterX(touchPos.x);
        }
    }

    private void logic() {
        float worldWidth = viewport.getWorldWidth();
        float bucketWidth = bucketSprite.getWidth();
        float delta = Gdx.graphics.getDeltaTime();

        // Evitar que el cubo salga de la pantalla
        bucketSprite.setX(MathUtils.clamp(bucketSprite.getX(), 0, worldWidth - bucketWidth));

        // Lógica de las gotas (mover y colisión)
        for (int i = dropSprites.size - 1; i >= 0; i--) {
            Sprite dropSprite = dropSprites.get(i);
            dropSprite.translateY(-2f * delta); // Caen a 2 metros por segundo

            // Si la gota cae fuera de la pantalla, se elimina
            if (dropSprite.getY() < -dropSprite.getHeight()) {
                dropSprites.removeIndex(i);
            }
            // COLISIÓN: Si el cubo toca la gota
            else if (bucketSprite.getBoundingRectangle().overlaps(dropSprite.getBoundingRectangle())) {
                dropSound.play();
                dropSprites.removeIndex(i);
            }
        }

        // Temporizador para crear nuevas gotas
        dropTimer += delta;
        if (dropTimer > 1f) {
            dropTimer = 0;
            createDroplet();
        }
    }

    private void createDroplet() {
        Sprite dropSprite = new Sprite(dropTexture);
        dropSprite.setSize(1, 1);
        dropSprite.setX(MathUtils.random(0f, viewport.getWorldWidth() - 1));
        dropSprite.setY(viewport.getWorldHeight());
        dropSprites.add(dropSprite);
    }

    private void draw() {
        ScreenUtils.clear(Color.BLACK);
        viewport.apply();
        spriteBatch.setProjectionMatrix(viewport.getCamera().combined);

        spriteBatch.begin();
        // Dibujar fondo
        spriteBatch.draw(backgroundTexture, 0, 0, viewport.getWorldWidth(), viewport.getWorldHeight());
        // Dibujar jugador
        bucketSprite.draw(spriteBatch);
        // Dibujar gotas
        for (Sprite drop : dropSprites) {
            drop.draw(spriteBatch);
        }
        spriteBatch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void dispose() {
        // Es vital liberar la memoria al cerrar el juego
        backgroundTexture.dispose();
        bucketTexture.dispose();
        dropTexture.dispose();
        dropSound.dispose();
        music.dispose();
        spriteBatch.dispose();
    }
}
