package com.DashBoxGeometryJulianMosquera.Pantallas;

import com.DashBoxGeometryJulianMosquera.GameDashBoxGeometry;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Align;


public class PantallaNiveles extends ScreenAdapter {

    GameDashBoxGeometry miGame;

    float ANCHO_PANTALLA, ALTO_PANTALLA, anchoBotoneNivel, altoBotonNivel;

    Texture textureBotonNivel1, textureBotonNivel1d, textureBotonNivel2, textureBotonNivel2d, textureBotonNivel3, textureBotonNivel3d;

    Stage stage;
    Button botonNivel1, botonNivel2, botonNivel3;

    private Sound efectoSonidoClic;

    public PantallaNiveles (GameDashBoxGeometry unGame){
        this.miGame = unGame;
    }

    public void crearBotonesDePantallasConEstilo(){

        //////
        NinePatch patchUp1 = new NinePatch(textureBotonNivel1);
        NinePatchDrawable drawableBotonNivel1 = new NinePatchDrawable(patchUp1);

        NinePatch patchUp1d = new NinePatch(textureBotonNivel1d);
        NinePatchDrawable drawableBotonNivel1d = new NinePatchDrawable(patchUp1d);

        NinePatch patchUp2 = new NinePatch(textureBotonNivel2);
        NinePatchDrawable drawableBotonNivel2 = new NinePatchDrawable(patchUp2);

        NinePatch patchUp2d = new NinePatch(textureBotonNivel2d);
        NinePatchDrawable drawableBotonNivel2d = new NinePatchDrawable(patchUp2d);

        NinePatch patchUp3 = new NinePatch(textureBotonNivel1);
        NinePatchDrawable drawableBotonNivel3 = new NinePatchDrawable(patchUp3);

        //////
        Button.ButtonStyle estiloBotonNivel1 = new Button.ButtonStyle();
        Button.ButtonStyle estiloBotonNivel2 = new Button.ButtonStyle();
        Button.ButtonStyle estiloBotonNivel3 = new Button.ButtonStyle();

        //////
        estiloBotonNivel1.up = drawableBotonNivel1;
        estiloBotonNivel1.down = drawableBotonNivel1d;

        estiloBotonNivel2.up = drawableBotonNivel2;
        estiloBotonNivel2.down = drawableBotonNivel2d;

        estiloBotonNivel3.up = drawableBotonNivel1;
        estiloBotonNivel3.down = drawableBotonNivel1;

        //////
        botonNivel1 = new Button(estiloBotonNivel1);
        botonNivel1.setHeight(altoBotonNivel);
        botonNivel1.setWidth(anchoBotoneNivel);

        botonNivel2 = new Button(estiloBotonNivel2);
        botonNivel2.setHeight(altoBotonNivel);
        botonNivel2.setWidth(anchoBotoneNivel);

        botonNivel3 = new Button(estiloBotonNivel3);
        botonNivel3.setHeight(altoBotonNivel);
        botonNivel3.setWidth(anchoBotoneNivel);

        //////
        float espaciadoEntreBotones = (ANCHO_PANTALLA - (anchoBotoneNivel * 3)) / 4;

        botonNivel1.setPosition(espaciadoEntreBotones,  (ALTO_PANTALLA - altoBotonNivel) / 2);
        botonNivel1.setTransform(true);
        botonNivel1.setOrigin(Align.center);

        botonNivel2.setPosition(espaciadoEntreBotones * 2 + anchoBotoneNivel,  (ALTO_PANTALLA - altoBotonNivel) / 2);
        botonNivel2.setTransform(true);
        botonNivel2.setOrigin(Align.center);

        botonNivel3.setPosition(espaciadoEntreBotones * 3  + anchoBotoneNivel * 2,  (ALTO_PANTALLA - altoBotonNivel) / 2 );
        botonNivel3.setTransform(true);
        botonNivel3.setOrigin(Align.center);
    }

    public void cargarImagenes(){

        textureBotonNivel1 = new Texture(Gdx.files.internal("PANTALLA_MUNDOS/imagenDeReferencia.png"), true);
        textureBotonNivel1.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);

        textureBotonNivel1d = new Texture(Gdx.files.internal("PANTALLA_MUNDOS/imagenDeReferenciaDown.png"), true);
        textureBotonNivel1d.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);

        textureBotonNivel2 = new Texture(Gdx.files.internal("PANTALLA_MUNDOS/botonNivel2.png"), true);
        textureBotonNivel2.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);

        textureBotonNivel2d = new Texture(Gdx.files.internal("PANTALLA_MUNDOS/botonNivel2Down.png"), true);
        textureBotonNivel2d.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);

        textureBotonNivel3 = new Texture(Gdx.files.internal("PANTALLA_MUNDOS/imagenDeReferencia.png"), true);
        textureBotonNivel3.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);
    }

    public void crearAgregarListenerABotonesNiveles(){

        botonNivel1.addListener(new ClickListener() {

            @Override
            public void clicked(InputEvent event, float x, float y) {
                efectoSonidoClic.play();
                miGame.iniciarPantallaJuegoNivel1();
            }

        });

        botonNivel2.addListener(new ClickListener() {

            @Override
            public void clicked(InputEvent event, float x, float y) {
                efectoSonidoClic.play();
                miGame.iniciarPantallaJuegoNivel2();
            }

        });

        botonNivel3.addListener(new ClickListener() {

            @Override
            public void clicked(InputEvent event, float x, float y) {
                efectoSonidoClic.play();
                miGame.iniciarPantallaJuegoNivel2();
            }

        });
    }


    @Override
    public void show() {

        stage = new Stage();
        Gdx.input.setInputProcessor(stage);

        efectoSonidoClic = Gdx.audio.newSound(
            Gdx.files.internal("AUDIO/EFECTOS_DE_SONIDO/efectoChasquido.mp3")
        );


        ANCHO_PANTALLA = Gdx.graphics.getWidth();
        ALTO_PANTALLA = Gdx.graphics.getHeight();

        anchoBotoneNivel = ( ANCHO_PANTALLA / 3) * 0.9f;
        altoBotonNivel = ALTO_PANTALLA * 0.9f;

        cargarImagenes();
        crearBotonesDePantallasConEstilo();
        crearAgregarListenerABotonesNiveles();

        stage.addActor(botonNivel1);
        stage.addActor(botonNivel2);
        stage.addActor(botonNivel3);


    }



    @Override
    public void render(float delta) {

        Gdx.gl.glClearColor(0.2f, 0.3f, 1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();

    }

    @Override
    public void resize(int width, int height) {


    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {
        Gdx.input.setInputProcessor(stage);

    }

    @Override
    public void hide() {
        // Desconecta el InputProcessor para evitar fugas de eventos a otras pantallas
        Gdx.input.setInputProcessor(null);

    }

    @Override
    public void dispose() {

        textureBotonNivel1.dispose();
        textureBotonNivel2.dispose();
        textureBotonNivel3.dispose();

        stage.dispose();


    }




}
