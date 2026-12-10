package com.DashBoxGeometryJulianMosquera.Pantallas.Mundos.Mundo_2;


import com.DashBoxGeometryJulianMosquera.GameDashBoxGeometry;
import com.DashBoxGeometryJulianMosquera.GameInputProcessor;
import com.DashBoxGeometryJulianMosquera.objetos.*;
import com.badlogic.gdx.*;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.graphics.g2d.ParticleEffect;

public class Nivel_2 implements Screen {


    private final GameDashBoxGeometry miGame;
    private OrthographicCamera camara;
    private Viewport fitViewport;
    private GameInputProcessor inputProcessor;

    private Body bodyJugador;
    private World world; // El simulador físico principal.

    private Stage stage;
    private Button botonReiniciar, botonAtras;
    private Music cancionDeFondo;
    private Sound efectoSonidoChoque, efectoSonidoSalto;



    private float  cantidadDeSaltosEnElMomento = 0, tiempoBufferSalto = 0f, ANCHO_PANTALLA, ALTO_PANTALLA;
    private static final float JUMP_VELOCITY = 27.5f,  VELOCIDADhJUGADOR = 9.05f, VENTANA_BUFFER_SALTO = 0.15f,
        TIME_STEP = 1 / 60f, cantidadMaxcimaDeSaltosJugador = 2, ALTO_MUNDO = 9f, ANCHO_MUNDO =17f,
        GRAVEDAD_MUNDO = - 150;


    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private Sprite spriteJugador;
    private Texture texturaJugador, texturaPiso, texturaTriangulo, texturaPlataformaX3, texturaPlataformaX5, texturaCuadrado,
        texturePlataformaK3, texturePlataformaK5, textureBarraAsesina, textureCirculoRotador, textureFondoBotonReiniciarUp, textureFondoBotonReiniciarDonw,
        textureBotonAtrasUp, textureBotonAtrasDown;



    // Estado lógico. En un juego complejo, esto debería vivir en un PlayerComponent o StateMachine.
    private boolean puedeSaltar = false, saltoPendiente = false, esperandoPrimerAterrizaje = true, estaVivo = true, hamuerto = false, circulosRotados = false;



    float[][] posicionesDePisos, posicionesDeTriangulos, posicionesDePlataformasX3, posicionesDePlataformasX5, posicionesDeCuadrados, posicionesPlataformasKinematicasX3,
        posicionesPlataformasKinematicasX5, posicionesBarrasRotadorasAsesinas, posicionesCirculosRotadores;

    private Triangulo[] triangulos;
    private Piso[] pisos;
    PlataformaX3[] plataformasX3;
    PlataformaX5[] plataformasX5;
    Cuadrado[] cuadrados;
    PlataformaX3Kinematica [] plataformasX3Kinematicas;
    PlataformaX5Kinematica [] plataformasX5Kinematicas;
    BarraRotadoraAsesina [] barrasRotadorasAsesinas;

    CirculoKinematico [] circulosRotadores;
    Sprite[] spritesPisos, spritesTriangulos, spritesPlataformasX3, spritesCuadrados, spritesPlataformasX5, spritesPlataformasK3, spritesPlataformasK5,
        spritesBarrasAsesisa, spritesCirculosRotadores;


    // Variable para almacenar el residuo del acumulador (Alpha para interpolación)
    private float accumulator = 0f, alpha = 0f;


    // Vectores para almacenar las posiciones anterior y actual del cuerpo físico
    private Vector2 previousPosition = new Vector2(), renderPosition = new Vector2();


    // Iteraciones del solver de Box2D. 6 de velocidad y 2 de posición es el estándar dorado recomendado por Erin Catto
    // para equilibrar precisión de colisiones y rendimiento en CPU móviles.
    private static final int VELOCITY_ITERATIONS = 6;
    private static final int POSITION_ITERATIONS = 2;


    private ParticleEffect estela;
    private boolean estelaIniciada = false;














    /// ////////////////////////////////////////////////////////////////
    public Nivel_2(GameDashBoxGeometry unGame){
        this.miGame =  unGame;
    }



    /// ////////////////////////////////////////////////////////////////


    /// /////////////////////////////////////////////////////////////////
    void crearJugador(float anchoYAlto){

        spriteJugador = new Sprite(texturaJugador);
        spriteJugador.setSize(1, 1);
        spriteJugador.setOriginCenter();

        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(0, ALTO_MUNDO / 2f);//El objeto aparece desde la mitad del mundo

        bodyDef.bullet = false; // BULLET = TRUE: Esto habilita la Detección de Colisiones Continua (CCD). CRÍTICO en juegos rápidos. Evita el "Tunneling" (que el cubo atraviese el suelo o una pared si va muy rápido entre frames).
        bodyDef.fixedRotation = false; // FIXED ROTATION = TRUE: Evita que el motor físico gire el cubo si choca con la esquina de un bloque.

        bodyJugador = world.createBody(bodyDef);

        PolygonShape shape = new PolygonShape();// Se crea el shapa con una forma poligonal
        shape.setAsBox(anchoYAlto / 2f, anchoYAlto / 2f);// 1 metro de alto y ancho

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.density = 1f; // La densidad afecta la masa. Con una forma de 1x1, masa = densidad * area = 1kg.
        fixtureDef.restitution = 0.0f; // Restitución 0: Un bloque de Geometry Dash aterriza y se queda pegado, no rebota como una pelota de goma.
        fixtureDef.friction = 0f; // Misma razón que el suelo.

        Fixture playerFixture = bodyJugador.createFixture(fixtureDef);
        playerFixture.setUserData("JUGADOR");

        shape.dispose();


    }
    /**
     * Registra el toque sin descartarlo si ocurre durante la caída inicial.
     * Así el primer salto se ejecuta al tocar el piso, aunque el jugador haya
     * pulsado la pantalla antes de que Box2D notificara el aterrizaje.
     */
    public void solicitarSalto() {
        saltoPendiente = true;
        tiempoBufferSalto = esperandoPrimerAterrizaje
            ? Float.POSITIVE_INFINITY
            : VENTANA_BUFFER_SALTO;
    }
    private void procesarSaltoPendiente() {
        if (!saltoPendiente) {
            return;
        }

        if (puedeSaltar) {
            saltarJugador();
            saltoPendiente = false;
            tiempoBufferSalto = 0f;
        } else if (!esperandoPrimerAterrizaje) {
            // Fuera de la caída inicial solo conservamos el toque durante una
            // ventana corta para no provocar un salto tardío e inesperado.
            tiempoBufferSalto -= TIME_STEP;
            if (tiempoBufferSalto <= 0f) {
                saltoPendiente = false;
            }
        }
    }
    private void saltarJugador() {
        if (cantidadDeSaltosEnElMomento < cantidadMaxcimaDeSaltosJugador && puedeSaltar && estaVivo) {

            efectoSonidoSalto.play(0.5f);
            bodyJugador.setLinearVelocity(bodyJugador.getLinearVelocity().x, JUMP_VELOCITY);
            bodyJugador.setAngularVelocity(-4.5f);
            cantidadDeSaltosEnElMomento += 1;
            actualizarEstadoDeSalto();

            // NUEVO: ACTIVAR LAS PARTÍCULAS
            estela.allowCompletion();
            estela.start();
            estelaIniciada = true;
        }
    }
    private void correrJugador(){
        bodyJugador.setLinearVelocity( VELOCIDADhJUGADOR , 0);
    }

    private void perderJugador(){
        cancionDeFondo.stop();
        tinturarJugador();
        //estaVivo = false;
        efectoSonidoChoque.play(0.3f);
        mostrarBotonReiniciar();
        mostrarBotonAtras();
    }
    private void agregarListenerDeContactosJugador() {
        // El ContactListener es la única forma confiable de saber cuándo dos Fixtures se tocan en Box2D.
        world.setContactListener(new ContactListener() {

            @Override
            public void beginContact(Contact contact) {
                // Recuperamos el UserData.
                // [OJO]: Usar Strings aquí está bien para un prototipo, pero es ineficiente en producción. (Ver sección de recomendaciones).
                Object userDataA = contact.getFixtureA().getUserData();
                Object userDataB = contact.getFixtureB().getUserData();

                // Verificamos colisión sin importar el orden (A vs B o B vs A).
                if ((("JUGADOR".equals(userDataA) && "PISO".equals(userDataB)) ||  ("PISO".equals(userDataA) && "JUGADOR".equals(userDataB))) ||
                    (("JUGADOR".equals(userDataA) && "PLATAFORMA".equals(userDataB)) || ("PLATAFORMA".equals(userDataA) && "JUGADOR".equals(userDataB)))) {

                    contactosDePiso++;
                    cantidadDeSaltosEnElMomento = 0;
                    esperandoPrimerAterrizaje = false;
                    actualizarEstadoDeSalto();
                    System.out.println(bodyJugador.getPosition().x);


                }

                else if ((("TRIANGULO".equals(userDataA) && "JUGADOR".equals(userDataB)) || ("JUGADOR".equals(userDataA) && "TRIANGULO".equals(userDataB))) ||
                    (("CUADRADO".equals(userDataA) && "JUGADOR".equals(userDataB)) || ("JUGADOR".equals(userDataA) && "CUADRADO".equals(userDataB))) ||
                    (("BARRA_ASESINA".equals(userDataA) && "JUGADOR".equals(userDataB)) || ("JUGADOR".equals(userDataA) && "BARRA_ASESINA".equals(userDataB))) ||
                    (("CURCULO_MOVIL".equals(userDataA) && "JUGADOR".equals(userDataB)) || ("JUGADOR".equals(userDataA) && "CURCULO_MOVIL".equals(userDataB)))){



                    estaVivo = false;
                    hamuerto = true;

                }


                //Else para plataformas kinematicas
                else {
                    Object userDataA1 = contact.getFixtureA().getBody().getUserData();
                    Object userDataB1 = contact.getFixtureB().getBody().getUserData();

                    if (userDataA1 instanceof PlataformaX3Kinematica && "JUGADOR".equals(userDataB)) {
                        contactosDePiso++;
                        cantidadDeSaltosEnElMomento = 0;
                        esperandoPrimerAterrizaje = false;
                        actualizarEstadoDeSalto();
                        System.out.println(bodyJugador.getPosition().x);
                        PlataformaX3Kinematica plataforma = (PlataformaX3Kinematica) userDataA1;
                        plataforma.caerPlataforma(8);
                    }
                    else if (userDataB1 instanceof PlataformaX3Kinematica && "JUGADOR".equals(userDataA)) {
                        contactosDePiso++;
                        cantidadDeSaltosEnElMomento = 0;
                        esperandoPrimerAterrizaje = false;
                        actualizarEstadoDeSalto();
                        System.out.println(bodyJugador.getPosition().x);
                        PlataformaX3Kinematica plataforma = (PlataformaX3Kinematica) userDataB1;
                        plataforma.caerPlataforma(8);
                    }


                    if (userDataA1 instanceof PlataformaX5Kinematica && "JUGADOR".equals(userDataB)) {
                        contactosDePiso++;
                        cantidadDeSaltosEnElMomento = 0;
                        esperandoPrimerAterrizaje = false;
                        actualizarEstadoDeSalto();
                        System.out.println(bodyJugador.getPosition().x);
                        PlataformaX5Kinematica plataforma = (PlataformaX5Kinematica) userDataA1;
                        plataforma.caerPlataforma(8);
                    }
                    else if (userDataB1 instanceof PlataformaX5Kinematica && "JUGADOR".equals(userDataA)) {
                        contactosDePiso++;
                        cantidadDeSaltosEnElMomento = 0;
                        esperandoPrimerAterrizaje = false;
                        actualizarEstadoDeSalto();
                        System.out.println(bodyJugador.getPosition().x);
                        PlataformaX5Kinematica plataforma = (PlataformaX5Kinematica) userDataB1;
                        plataforma.caerPlataforma(8);
                    }



                }



            }

            @Override
            public void endContact(Contact contact) {

                Object userDataA = contact.getFixtureA().getUserData();
                Object userDataB = contact.getFixtureB().getUserData();


                if ((("JUGADOR".equals(userDataA) && "PISO".equals(userDataB)) || ("PISO".equals(userDataA) && "JUGADOR".equals(userDataB))) ||
                    (("JUGADOR".equals(userDataA) && "PLATAFORMA".equals(userDataB)) || ("PLATAFORMA".equals(userDataA) && "JUGADOR".equals(userDataB)))){
                    //Si el contacto termina (salto exitoso o caída por borde).

                    // Un jugador puede tocar dos segmentos contiguos a la vez.
                    // Contar contactos evita desactivar el salto al salir de solo
                    // uno de ellos mientras todavía sigue apoyado en el otro.
                    contactosDePiso = Math.max(0, contactosDePiso - 1);
                    actualizarEstadoDeSalto();

                }

                else if (("JUGADOR".equals(userDataA) && "TRIANGULO".equals(userDataB)) ||
                    ("TRIANGULO".equals(userDataA) && "JUGADOR".equals(userDataB))) {
                    // reiniciar nivel, etc.
                }

            }

            // preSolve y postSolve se usan para modificar la física justo antes/después de que el solver la resuelva
            // (ej: plataformas one-way). Aquí no los necesitamos.
            @Override public void preSolve(Contact contact, Manifold oldManifold) {}
            @Override public void postSolve(Contact contact, ContactImpulse impulse) {}
        });
    }

    // Número de fixtures de piso que sostienen al jugador actualmente.
    private int contactosDePiso = 0;
    private void actualizarEstadoDeSalto() {
        // Antes del primer aterrizaje no hay salto aéreo. Después se mantiene el
        // segundo salto previsto por el diseño, aun cuando ya dejó el piso.
        puedeSaltar = !esperandoPrimerAterrizaje
            && (contactosDePiso > 0 || cantidadDeSaltosEnElMomento > 0);
    }
    public void tinturarJugador(){
        spriteJugador.setColor(new Color(0.7f, 0.0f, 0.9f, 1));
    }
    /// //////////////////////////////////////////////////////////



    /// //////////////////////////////////////////////////////////

    /**
     * Método helper optimizado para evitar re-cálculos repetitivos y zero-allocation.
     */
    private void updateSpriteFromBody(Sprite sprite, Body body, Vector2 overridePos) {
        float posX = (overridePos != null) ? overridePos.x : body.getPosition().x;
        float posY = (overridePos != null) ? overridePos.y : body.getPosition().y;

        float originX = sprite.getWidth() / 2f;
        float originY = sprite.getHeight() / 2f;

        sprite.setOrigin(originX, originY);
        sprite.setPosition(posX - originX, posY - originY);
        sprite.setRotation(body.getAngle() * MathUtils.radiansToDegrees);
    }
    private Sprite obtenerSprite(Texture unaTextura, float anchoSprite, float altoSprite){


        Sprite unaSprite = new Sprite(unaTextura);
        unaSprite.setSize(anchoSprite, altoSprite);
        unaSprite.setOriginCenter();

        return unaSprite;



    }
    /// /////////////////////////////////////////////////////////////



    /// /////////////////////////////////////////////////////////////////////
    private void crearPosicionesDePisos(){

        posicionesDePisos = new float[][]{
            {0, 0},
            {9, 0},
            {34.6f, 0},
            {72.4f, 0},
            {81.4f, 0},
            {90.4f, 0},
            {138.6f, 0},
            {147.6f, 0},
            {156.6f, 0},
            {165.6f, 0},
            {174.6f, 0},
            {198.6f, 0},
            {207.6f, 0},
            {216.6f, 0}
        };

    }
    private void crearArregloBodyesPisosYAgregarPisosAMundo(){

        int cantidadDePisos = posicionesDePisos.length;

        pisos = new Piso[cantidadDePisos];

        for (int i = 0; i < cantidadDePisos; i++){
            pisos[i] = new Piso(9,1, posicionesDePisos[i][0], posicionesDePisos[i][1], world, BodyDef.BodyType.StaticBody);
        }
    }
    private void crearArraySpritePisos(){

        int cantidadDePisos = posicionesDePisos.length;

        spritesPisos = new Sprite[cantidadDePisos];

        for (int i = 0; i < cantidadDePisos; i++){

            spritesPisos[i] = obtenerSprite(texturaPiso, 9f, 1f);

        }

    }
    private void centrarSpritesConBodysPisos(){
        int cantidadDePisos = posicionesDePisos.length;


        for (int i = 0; i < cantidadDePisos; i++){

            updateSpriteFromBody(spritesPisos[i], pisos[i].getBody(), null);

        }

    }
    private void dibujarSpritesPisos(){

        int cantidadDePisos = posicionesDePisos.length;

        for (int i = 0; i < cantidadDePisos; i++){

            spritesPisos[i].draw(batch);
        }
    }
    /// //////////////////////////////////////////////////////



    /// /////////////////////////////////////////////////////////
    private void crearPosicionesTriangulos(){

        posicionesDeTriangulos = new float[][]{
            {64, 1},
            {65, 1},
            {66, 1},
            {67, 1},
            {68, 1},
            {74, 5},
            {75, 5},
            {76, 5},
            {77, 5},
            {78, 5}
        };

    }
    public void crearArregloBodyesTriangulosYAgregarTriangulosAMundo(){

        int cantidadDeTriangulos = posicionesDeTriangulos.length;

        triangulos = new Triangulo[cantidadDeTriangulos];

        for (int i = 0; i < cantidadDeTriangulos; i++){

            triangulos[i] = new Triangulo(1,1, posicionesDeTriangulos[i][0], posicionesDeTriangulos[i][1], world, BodyDef.BodyType.StaticBody);
        }

    }
    public void crearArraySpriteTriangulo(){

        int cantidadDeTriangulos = posicionesDeTriangulos.length;

        spritesTriangulos = new Sprite[cantidadDeTriangulos];

        for (int i = 0; i < cantidadDeTriangulos; i++){

            spritesTriangulos[i] = obtenerSprite(texturaTriangulo, 1f, 1f);

        }


    }
    private void centrarSpritesConBodysTriangulo(){
        int cantidadDeTriangulos = posicionesDeTriangulos.length;


        for (int i = 0; i < cantidadDeTriangulos; i++){

            updateSpriteFromBody(spritesTriangulos[i], triangulos[i].getBody(), null);

        }

    }
    private void dibujarSpritesTriangulos(){

        int cantidadDeTriangulos = posicionesDeTriangulos.length;

        for (int i = 0; i < cantidadDeTriangulos; i++){

            spritesTriangulos[i].draw(batch);
        }
    }
    /// ///////////////////////////////////////////////////////



    /// //////////////////////////////////////////////////////
    private void crearPosicionesPlataformasX3(){

        posicionesDePlataformasX3 = new float[][]{
            {18, 1},
            {21, 1},
            {25.6f, 1},
            {28.6f, 2}
        };
    }
    public void crearArregloBodyesPlataformasX3YAgregarPlataformasX3AMundo(){

        int cantidadDePlataformas = posicionesDePlataformasX3.length;

        plataformasX3 = new PlataformaX3[cantidadDePlataformas];

        for (int i = 0; i < cantidadDePlataformas; i++){

            plataformasX3[i] = new PlataformaX3(3,1f, posicionesDePlataformasX3[i][0], posicionesDePlataformasX3[i][1], world, BodyDef.BodyType.StaticBody);
        }
    }
    public void crearArraySpritePlataformasX3(){

        int cantidadDePlataformas = posicionesDePlataformasX3.length;

        spritesPlataformasX3 = new Sprite[cantidadDePlataformas];

        for (int i = 0; i < cantidadDePlataformas; i++){

            spritesPlataformasX3[i] = obtenerSprite(texturaPlataformaX3, 3f, 1f);

        }
    }
    private void centrarSpritesConBodysPlataformasX3(){
        int cantidadDePlataformas = posicionesDePlataformasX3.length;

        for (int i = 0; i < cantidadDePlataformas; i++){

            updateSpriteFromBody(spritesPlataformasX3[i], plataformasX3[i].getBody(), null);

        }
    }
    private void dibujarSpritesPlataformasX3(){

        int cantidadDePlataformas = posicionesDePlataformasX3.length;

        for (int i = 0; i < cantidadDePlataformas; i++){

            spritesPlataformasX3[i].draw(batch);
        }
    }
    /// //////////////////////////////////////////////////////



    /// //////////////////////////////////////////////////////
    private void crearPosicionesPlataformasX5(){

        posicionesDePlataformasX5 = new float[][]{
            {43.6f, 1},
            {48.6f, 2},
            {53.6f, 3},
            {58.6f, 4},
            {64, 0},
            {74, 4},
            {133.6f, 0},
            {138.4f, 6}
        };
    }
    public void crearArregloBodyesPlataformasX5YAgregarPlataformasX5AMundo(){

        int cantidadDePlataformas = posicionesDePlataformasX5.length;

        plataformasX5 = new PlataformaX5[cantidadDePlataformas];

        for (int i = 0; i < cantidadDePlataformas; i++){

            plataformasX5[i] = new PlataformaX5(5,1f, posicionesDePlataformasX5[i][0], posicionesDePlataformasX5[i][1], world, BodyDef.BodyType.StaticBody);
        }

    }
    public void crearArraySpritePlataformasX5(){

        int cantidadDePlataformas = posicionesDePlataformasX5.length;

        spritesPlataformasX5 = new Sprite[cantidadDePlataformas];

        for (int i = 0; i < cantidadDePlataformas; i++){

            spritesPlataformasX5[i] = obtenerSprite(texturaPlataformaX5, 5f, 1f);

        }
    }
    private void centrarSpritesConBodysPlataformasX5(){
        int cantidadDePlataformas = posicionesDePlataformasX5.length;

        for (int i = 0; i < cantidadDePlataformas; i++){

            updateSpriteFromBody(spritesPlataformasX5[i], plataformasX5[i].getBody(), null);

        }
    }
    private void dibujarSpritesPlataformasX5(){

        int cantidadDePlataformas = posicionesDePlataformasX5.length;

        for (int i = 0; i < cantidadDePlataformas; i++){

            spritesPlataformasX5[i].draw(batch);
        }
    }
    /// //////////////////////////////////////////////////////



    /// //////////////////////////////////////////////////////
    private void crearPosicionesCuadrados(){

        posicionesDeCuadrados = new float[][]{
            {140.4f, 5},
            {141.4f, 5},
            {186.6f, 0.4f},
            {190.6f, 0.4f},
            {194.6f, 0.4f}
        };
    }
    public void crearArregloBodyesCuadradosYAgregarCuadradosAMundo(){

        int cantidadDecuadrados = posicionesDeCuadrados.length;

        cuadrados = new Cuadrado[cantidadDecuadrados];

        for (int i = 0; i < cantidadDecuadrados; i++){

            cuadrados[i] = new Cuadrado(1,1f, posicionesDeCuadrados[i][0], posicionesDeCuadrados[i][1], world, BodyDef.BodyType.StaticBody);
        }

    }
    public void crearArraySpriteCuadrados(){

        int cantidadDeCuadrados = posicionesDeCuadrados.length;

        spritesCuadrados = new Sprite[cantidadDeCuadrados];

        for (int i = 0; i < cantidadDeCuadrados; i++){

            spritesCuadrados[i] = obtenerSprite(texturaCuadrado, 1f, 1f);

        }
    }
    private void centrarSpritesConBodysCuadrados(){
        int cantidadDeCuadrados = posicionesDeCuadrados.length;

        for (int i = 0; i < cantidadDeCuadrados; i++){

            updateSpriteFromBody(spritesCuadrados[i], cuadrados[i].getBody(), null);

        }
    }
    private void dibujarSpritesCuadrados(){

        int cantidadDeCuadrados = posicionesDeCuadrados.length;

        for (int i = 0; i < cantidadDeCuadrados; i++){

            spritesCuadrados[i].draw(batch);
        }
    }
    /// //////////////////////////////////////////////////////



    /// /////////////////////////////////////////////////////////
    private void crearPosicionesPlataformasK3(){

        posicionesPlataformasKinematicasX3 = new float[][]{
            {31.6f, 3},
            {65, 4},
            {69.4f, 4},
            {99.4f, 1},
            {103.8f, 1},
            {108, 1},
            {112.2f, 1},
            {116.4f, 1},
            {119.4f, 2},
            {122.4f, 3},
            {125.4f, 4},
            {183.6f, 1},
            {187.6f, 1},
            {191.6f, 1},
            {195.6f, 1}
        };

    }
    public void crearArregloBodyesPlataformasKinematicasX3YAgregarCajasAMundo(){

        int cantidadDePlataformasK3 = posicionesPlataformasKinematicasX3.length;

        plataformasX3Kinematicas = new PlataformaX3Kinematica[cantidadDePlataformasK3];

        for (int i = 0; i < cantidadDePlataformasK3; i++){

            plataformasX3Kinematicas[i] = new PlataformaX3Kinematica(3,1, posicionesPlataformasKinematicasX3[i][0], posicionesPlataformasKinematicasX3[i][1], world, BodyDef.BodyType.KinematicBody);
        }

    }
    public void crearArraySpritesPlataformasK3(){

        int cantidadDePlataformasK3 = posicionesPlataformasKinematicasX3.length;

        spritesPlataformasK3 = new Sprite[cantidadDePlataformasK3];

        for (int i = 0; i < cantidadDePlataformasK3; i++){

            spritesPlataformasK3[i] = obtenerSprite(texturePlataformaK3, 3f, 1f);

        }


    }
    private void centrarSpritesConBodysPlataformasK3(){

        int cantidadDePlataformasK3 = posicionesPlataformasKinematicasX3.length;


        for (int i = 0; i < cantidadDePlataformasK3; i++){

            updateSpriteFromBody(spritesPlataformasK3[i], plataformasX3Kinematicas[i].getBody(), null);

        }

    }
    private void dibujarSpritesPlataformasK3(){

        int cantidadDePlataformasK3  = posicionesPlataformasKinematicasX3.length;

        for (int i = 0; i < cantidadDePlataformasK3 ; i++){

            spritesPlataformasK3[i].draw(batch);
        }
    }
    private void actualizarSpritesPlataformasKinematicas3(){

        for (int i = 0; i < posicionesPlataformasKinematicasX3.length; i++){

            updateSpriteFromBody(spritesPlataformasK3[i], plataformasX3Kinematicas[i].getBody(), null);

        }



    }
    /// ///////////////////////////////////////////////////////


    /// /////////////////////////////////////////////////////////
    private void crearPosicionesPlataformasK5(){

        posicionesPlataformasKinematicasX5 = new float[][]{
            {128.4f, 5},
            {133.4f, 6},
            {138.6f, 2}
        };

    }
    public void crearArregloBodyesPlataformasKinematicasX5YAgregarCajasAMundo(){

        int cantidadDePlataformasK5 = posicionesPlataformasKinematicasX5.length;

        plataformasX5Kinematicas = new PlataformaX5Kinematica[cantidadDePlataformasK5];

        for (int i = 0; i < cantidadDePlataformasK5; i++){

            plataformasX5Kinematicas[i] = new PlataformaX5Kinematica(5,1, posicionesPlataformasKinematicasX5[i][0], posicionesPlataformasKinematicasX5[i][1], world, BodyDef.BodyType.KinematicBody);
        }

    }
    public void crearArraySpritesPlataformasK5(){

        int cantidadDePlataformasK5 = posicionesPlataformasKinematicasX5.length;

        spritesPlataformasK5 = new Sprite[cantidadDePlataformasK5];

        for (int i = 0; i < cantidadDePlataformasK5; i++){

            spritesPlataformasK5[i] = obtenerSprite(texturePlataformaK5, 5f, 1f);

        }


    }
    private void centrarSpritesConBodysPlataformasK5(){

        int cantidadDePlataformasK5 = posicionesPlataformasKinematicasX5.length;


        for (int i = 0; i < cantidadDePlataformasK5; i++){

            updateSpriteFromBody(spritesPlataformasK5[i], plataformasX5Kinematicas[i].getBody(), null);

        }

    }
    private void dibujarSpritesPlataformasK5(){

        int cantidadDePlataformasK5  = posicionesPlataformasKinematicasX5.length;

        for (int i = 0; i < cantidadDePlataformasK5; i++){

            spritesPlataformasK5[i].draw(batch);
        }
    }
    private void actualizarSpritesPlataformasKinematicas5(){

        for (int i = 0; i < posicionesPlataformasKinematicasX5.length; i++){

            updateSpriteFromBody(spritesPlataformasK5[i], plataformasX5Kinematicas[i].getBody(), null);

        }



    }
    /// ///////////////////////////////////////////////////////


    /// /////////////////////////////////////////////////////////
    private void crearPosicionesBarrasRotadorasAsesinas(){

        posicionesBarrasRotadorasAsesinas = new float[][]{
            {83.4f, 1},
            {88, 1},
            {91.8f, 1},
            {96, 1},
            {134, 1},
            {135, 1},
            {136, 1},
            {137, 1},
            {138, 1},
            {154.6f, 4.6f},
            {160.4f, 4.6f},
            {166.4f, 4.6f},
            {172.2f, 4.6f},
            {178.6f, 4.8f},
            {199.2f, 1},
            {199.2f, 2},
            {206.2f, 1},
            {202.6f, 5.2f},
            {206.2f, 2}
        };

    }
    public void crearArregloBodyesBarrasRotadorasAsesinasAMundo(){

        int cantidadDeBarrasRotadorasAsesinas = posicionesBarrasRotadorasAsesinas.length;

        barrasRotadorasAsesinas = new BarraRotadoraAsesina[cantidadDeBarrasRotadorasAsesinas];

        for (int i = 0; i < cantidadDeBarrasRotadorasAsesinas; i++){

            barrasRotadorasAsesinas[i] = new BarraRotadoraAsesina(0.2f,1, posicionesBarrasRotadorasAsesinas[i][0], posicionesBarrasRotadorasAsesinas[i][1], world, BodyDef.BodyType.KinematicBody);
        }

    }
    public void crearArraySpritesBarrasRotaadorasAsesinas(){

        int cantidadDeBarrasRotadorasAsesinas = posicionesBarrasRotadorasAsesinas.length;

        spritesBarrasAsesisa = new Sprite[cantidadDeBarrasRotadorasAsesinas];

        for (int i = 0; i < cantidadDeBarrasRotadorasAsesinas; i++){

            spritesBarrasAsesisa[i] = obtenerSprite(textureBarraAsesina, 0.2f, 1f);

        }


    }
    private void centrarSpritesConBodysBarrasRotaadorasAsesinas(){

        int cantidadDeBarrasRotadorasAsesinas = posicionesBarrasRotadorasAsesinas.length;


        for (int i = 0; i < cantidadDeBarrasRotadorasAsesinas; i++){

            updateSpriteFromBody(spritesBarrasAsesisa[i], barrasRotadorasAsesinas[i].getBody(), null);

        }

    }
    private void rotarBarrasAsesinas(){
        for (int i = 0; i < posicionesBarrasRotadorasAsesinas.length; i++) {

            barrasRotadorasAsesinas[i].rotarBarraAsesina(5);

        }
    }
    private void dibujarSpritesBarrasRotaadorasAsesinas(){

        int cantidadDeBarrasRotadorasAsesinas  = posicionesBarrasRotadorasAsesinas.length;

        for (int i = 0; i < cantidadDeBarrasRotadorasAsesinas; i++){

            spritesBarrasAsesisa[i].draw(batch);
        }
    }
    private void actualizarSpritesBarrasRotaadorasAsesinas(){

        for (int i = 0; i < posicionesBarrasRotadorasAsesinas.length; i++){

            updateSpriteFromBody(spritesBarrasAsesisa[i], barrasRotadorasAsesinas[i].getBody(), null);

        }

    }
    /// ///////////////////////////////////////////////////////


    /// /////////////////////////////////////////////////////////
    private void crearPosicionesCirculosRotadores(){

        posicionesCirculosRotadores = new float[][]{
            {151.6f, 1},
            {157.2f, 1},
            {162.8f, 1},
            {168.8f, 1},
            {175, 1},
            {180.6f, 1}
        };

    }
    public void crearArregloBodyesCirculosRotadoresAMundo(){

        int cantidadDeCirculosRotadores = posicionesCirculosRotadores.length;

        circulosRotadores = new CirculoKinematico[cantidadDeCirculosRotadores];

        for (int i = 0; i < cantidadDeCirculosRotadores; i++){

            circulosRotadores[i] = new CirculoKinematico(1f,1, posicionesCirculosRotadores[i][0], posicionesCirculosRotadores[i][1], world, BodyDef.BodyType.KinematicBody);
        }

    }
    public void crearArraySpritesCirculosRotadoresAsesinas(){

        int cantidadDeCirculosRotadores = posicionesCirculosRotadores.length;

        spritesCirculosRotadores = new Sprite[cantidadDeCirculosRotadores];

        for (int i = 0; i < cantidadDeCirculosRotadores; i++){

            spritesCirculosRotadores[i] = obtenerSprite(textureCirculoRotador, 1f, 1f);

        }


    }
    private void centrarSpritesConBodysCirculosRotadores(){

        int cantidadDeCirculosRotadores = posicionesCirculosRotadores.length;


        for (int i = 0; i < cantidadDeCirculosRotadores; i++){

            updateSpriteFromBody(spritesCirculosRotadores[i], circulosRotadores[i].getBody(), null);

        }

    }
    private void rotarCirculosRotadores(){
        for (int i = 0; i < posicionesCirculosRotadores.length; i++) {

            circulosRotadores[i].rotar( - 4f);

        }
    }
    private void dibujarSpritesCirculosRotadores(){

        int cantidadDeCirculosRotadores  = posicionesCirculosRotadores.length;

        for (int i = 0; i < cantidadDeCirculosRotadores; i++){

            spritesCirculosRotadores[i].draw(batch);
        }
    }
    private void actualizarSpritesCirculosRotadores(){

        for (int i = 0; i < posicionesCirculosRotadores.length; i++){

            updateSpriteFromBody(spritesCirculosRotadores[i], circulosRotadores[i].getBody(), null);

        }

    }

    /// ///////////////////////////////////////////////////////



    /// //////////////////////////////////////////////////////
    public void crearBotonReiniciarConEstilo(){

        NinePatch patchUp = new NinePatch(textureFondoBotonReiniciarUp);
        NinePatch patchDown = new NinePatch(textureFondoBotonReiniciarDonw);

        NinePatchDrawable drawableUp = new NinePatchDrawable(patchUp);
        NinePatchDrawable drawableDown = new NinePatchDrawable(patchDown);

        Button.ButtonStyle estiloBotonMusica = new Button.ButtonStyle();

        estiloBotonMusica.up = drawableUp;
        estiloBotonMusica.down = drawableDown;

        botonReiniciar = new Button(estiloBotonMusica);
        botonReiniciar.setHeight(ALTO_PANTALLA / 13);
        botonReiniciar.setWidth(botonReiniciar.getHeight());

        botonReiniciar.setPosition(0,  (ALTO_PANTALLA) -  botonReiniciar.getHeight());
        botonReiniciar.setTransform(true);
        botonReiniciar.setOrigin(Align.center);
        botonReiniciar.getColor().a = 0;
    }
    public void crearBotonAtrasConEstilo(){

        NinePatch patchUp = new NinePatch(textureBotonAtrasUp);
        NinePatch patchDown = new NinePatch(textureBotonAtrasDown);

        NinePatchDrawable drawableUp = new NinePatchDrawable(patchUp);
        NinePatchDrawable drawableDown = new NinePatchDrawable(patchDown);

        Button.ButtonStyle estiloBotonMusica = new Button.ButtonStyle();

        estiloBotonMusica.up = drawableUp;
        estiloBotonMusica.down = drawableDown;

        botonAtras = new Button(estiloBotonMusica);
        botonAtras.setHeight(ALTO_PANTALLA / 13);
        botonAtras.setWidth(botonReiniciar.getHeight());

        botonAtras.setPosition(ANCHO_PANTALLA - botonAtras.getWidth(),  (ALTO_PANTALLA) -  botonReiniciar.getHeight());
        botonAtras.setTransform(true);
        botonAtras.setOrigin(Align.center);
        botonAtras.getColor().a = 0;
    }

    public void agregarEventosBotonReiniciar(){

        botonReiniciar.addListener(new ClickListener() {

            @Override
            public void clicked(InputEvent event, float x, float y) {

                miGame.disposearPantallaActual();
                miGame.iniciarPantallaJuegoNivel2();

            }

        });

    }
    public void agregarEventosBotonAtras(){

        botonAtras.addListener(new ClickListener() {

            @Override
            public void clicked(InputEvent event, float x, float y) {

                miGame.disposearPantallaActual();
                miGame.iniciarPantallaNiveles();

            }

        });

    }


    public void mostrarBotonAtras(){
        botonAtras.addAction(Actions.fadeIn(2f));
    }
    public void mostrarBotonReiniciar(){
        botonReiniciar.addAction(Actions.fadeIn(2f));
    }




    /// ///////////////////////////////////////////////////////

    private void dibujarEstela(float delta) {

        if (!estelaIniciada) return;

        boolean aterrizo = contactosDePiso > 0 && bodyJugador.getLinearVelocity().y <= 0f;

        if (aterrizo || !estaVivo) {
            estela.allowCompletion();
        }

        estela.setPosition(renderPosition.x, renderPosition.y);

        estela.draw(batch, delta);


        if (estela.isComplete()) {
            estelaIniciada = false;
        }
    }






    /// ////////////////////////////////////////////////////////
    @Override
    public void show() {



        ANCHO_PANTALLA = Gdx.graphics.getWidth();
        ALTO_PANTALLA = Gdx.graphics.getHeight();

        texturaJugador = new Texture(Gdx.files.internal("PERSONAJES/Gemini_Generated_Image_g2i43ag2i43ag2i4.png"));
        texturaPiso = new Texture(Gdx.files.internal("PISOS/PISO.png"));
        texturaTriangulo = new Texture(Gdx.files.internal("OBSTACULOS/TRIANGULO2-Photoroom.png"));
        texturaPlataformaX3 = new Texture(Gdx.files.internal("OBSTACULOS/PLATAFORMAx3.png"));
        texturaPlataformaX5 = new Texture(Gdx.files.internal("OBSTACULOS/PLATAFORMAx5.png"));
        texturaCuadrado = new Texture(Gdx.files.internal("OBSTACULOS/CUADRADO-Photoroom.png"));
        texturePlataformaK3 = new Texture(Gdx.files.internal("OBSTACULOS/PLATAFORMAx3k.png"));
        texturePlataformaK5 = new Texture(Gdx.files.internal("OBSTACULOS/PLATAFORMAx5K.png"));
        textureBarraAsesina = new Texture(Gdx.files.internal("OBSTACULOS/barraAsesina.png"));
        textureCirculoRotador = new Texture(Gdx.files.internal("OBSTACULOS/CIRCULO.png"));

        textureFondoBotonReiniciarUp = new Texture(Gdx.files.internal("GAME/botonReiniciarUp.png"), true);
        textureFondoBotonReiniciarUp.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);
        textureFondoBotonReiniciarDonw= new Texture(Gdx.files.internal("GAME/botonReiniciarDown.png"), true);
        textureFondoBotonReiniciarDonw.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);

        textureBotonAtrasUp = new Texture(Gdx.files.internal("GAME/botonAtrasU.png"), true);
        textureBotonAtrasUp.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);
        textureBotonAtrasDown= new Texture(Gdx.files.internal("GAME/botonAtras.png"), true);
        textureBotonAtrasDown.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);

        cancionDeFondo = Gdx.audio.newMusic(Gdx.files.internal("AUDIO/CANCIONES/The_Last_Lap.mp3"));
        efectoSonidoChoque = Gdx.audio.newSound(Gdx.files.internal("AUDIO/EFECTOS_DE_SONIDO/u_fe12rqkbth-sword-clash-241729.mp3"));
        efectoSonidoSalto = Gdx.audio.newSound(Gdx.files.internal("AUDIO/EFECTOS_DE_SONIDO/salto.mp3"));
        cancionDeFondo.setVolume(1f);
        cancionDeFondo.play();


        estela = new ParticleEffect();
        estela.load(Gdx.files.internal("GAME/stelaEmision.p"),  Gdx.files.internal("GAME"));
        estela.scaleEffect(1f / 64f);


        inputProcessor = new GameInputProcessor(this);

        camara = new OrthographicCamera();
        fitViewport = new ExtendViewport(9, 9, 16, 21, camara);

        world = new World(new Vector2(0, GRAVEDAD_MUNDO), true); //Se le pone true para indicarle al sistema que cuando no halla nada por simular, entonces no haga nada
        shapeRenderer = new ShapeRenderer();
        batch = new SpriteBatch();

        stage = new Stage();

        InputMultiplexer multiplexer = new InputMultiplexer(); // 3. Configuración del InputMultiplexer
        multiplexer.addProcessor(stage);// IMPORTANTE: El Stage va primero. Si tocas un botón, el Stage consume el evento.
        multiplexer.addProcessor(inputProcessor); // El procesador del juego va después. Si el Stage no usó el toque, pasa al juego.
        Gdx.input.setInputProcessor(multiplexer);

        crearBotonReiniciarConEstilo();
        stage.addActor(botonReiniciar);
        agregarEventosBotonReiniciar();

        crearBotonAtrasConEstilo();
        stage.addActor(botonAtras);
        agregarEventosBotonAtras();


        crearPosicionesDePisos();
        crearArregloBodyesPisosYAgregarPisosAMundo();
        crearArraySpritePisos();
        centrarSpritesConBodysPisos();

        crearPosicionesTriangulos();
        crearArregloBodyesTriangulosYAgregarTriangulosAMundo();
        crearArraySpriteTriangulo();
        centrarSpritesConBodysTriangulo();

        crearPosicionesPlataformasX3();
        crearArregloBodyesPlataformasX3YAgregarPlataformasX3AMundo();
        crearArraySpritePlataformasX3();
        centrarSpritesConBodysPlataformasX3();

        crearPosicionesPlataformasX5();
        crearArregloBodyesPlataformasX5YAgregarPlataformasX5AMundo();
        crearArraySpritePlataformasX5();
        centrarSpritesConBodysPlataformasX5();

        crearPosicionesCuadrados();
        crearArregloBodyesCuadradosYAgregarCuadradosAMundo();
        crearArraySpriteCuadrados();
        centrarSpritesConBodysCuadrados();

        crearPosicionesPlataformasK3();
        crearArregloBodyesPlataformasKinematicasX3YAgregarCajasAMundo();
        crearArraySpritesPlataformasK3();
        centrarSpritesConBodysPlataformasK3();

        crearPosicionesPlataformasK5();
        crearArregloBodyesPlataformasKinematicasX5YAgregarCajasAMundo();
        crearArraySpritesPlataformasK5();
        centrarSpritesConBodysPlataformasK5();

        crearPosicionesBarrasRotadorasAsesinas();
        crearArregloBodyesBarrasRotadorasAsesinasAMundo();
        crearArraySpritesBarrasRotaadorasAsesinas();
        centrarSpritesConBodysBarrasRotaadorasAsesinas();
        rotarBarrasAsesinas();

        crearPosicionesCirculosRotadores();
        crearArregloBodyesCirculosRotadoresAMundo();
        crearArraySpritesCirculosRotadoresAsesinas();
        centrarSpritesConBodysCirculosRotadores();

        crearJugador(1);
        correrJugador();

        agregarListenerDeContactosJugador();
    }


    @Override
    public void render(float delta) {

        // 2. LIMPIEZA DE BUFFER
        Gdx.gl.glClearColor(1f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (estaVivo && bodyJugador.getLinearVelocity().x != 9.05f){
            bodyJugador.setLinearVelocity(9.05f, bodyJugador.getLinearVelocity().y);
        }

        if (estaVivo && bodyJugador.getPosition().y < 0){
            estaVivo = false;
            hamuerto = true;
        }

        if (bodyJugador.getPosition().x >= 140 && !circulosRotados){
            rotarCirculosRotadores();
            circulosRotados = false;
        }

        if (estaVivo == false && hamuerto == true){

            perderJugador();
            world.step(0,6,2);
            hamuerto = false;
        }


        // 3. APLICAR VIEWPORT
        //fitViewport.apply();


        // 4. FIXED TIMESTEP LOOP (Físicas continuas)
        accumulator += Math.min(delta, 0.25f);
        while (accumulator >= TIME_STEP) {
            previousPosition.set(bodyJugador.getPosition());
            procesarSaltoPendiente();
            world.step(TIME_STEP, VELOCITY_ITERATIONS, POSITION_ITERATIONS);
            accumulator -= TIME_STEP;
        }

        // 5. INTERPOLACIÓN FÍSICA
        alpha = accumulator / TIME_STEP;
        renderPosition.set(
            previousPosition.x + (bodyJugador.getPosition().x - previousPosition.x) * alpha,
            previousPosition.y + (bodyJugador.getPosition().y - previousPosition.y) * alpha
        );

        // 6. ACTUALIZACIÓN DE CÁMARA
        camara.position.set(renderPosition.x + 4f, ALTO_MUNDO / 2f, 0);
        camara.update();

        // 7. RENDERIZADO DEL FONDO (Sin interferir con SpriteBatch)
        // Deshabilitamos la mezcla de colores innecesaria para el fondo opaco
        Gdx.gl.glDisable(GL20.GL_BLEND);
        shapeRenderer.setProjectionMatrix(camara.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.0f, 0.0f, 0.0f, 1f); // Azul oscuro
        shapeRenderer.rect(camara.position.x - ANCHO_MUNDO / 2f, 0, ANCHO_MUNDO, ALTO_MUNDO);
        shapeRenderer.end();
        //Gdx.gl.glEnable(GL20.GL_BLEND); // Reactivamos blend para Sprites transparentes

        // 8. SINCRONIZACIÓN DE SPRITES (Visual / Physics Sync)
        updateSpriteFromBody(spriteJugador, bodyJugador, renderPosition);
        actualizarSpritesPlataformasKinematicas3();
        actualizarSpritesPlataformasKinematicas5();
        actualizarSpritesBarrasRotaadorasAsesinas();
        actualizarSpritesCirculosRotadores();



        // 9. DIBUJADO DE TEXTURAS (Batch optimizado)
        batch.setProjectionMatrix(camara.combined);
        batch.begin();

        dibujarSpritesPlataformasK3();
        dibujarSpritesPlataformasK5();
        dibujarSpritesBarrasRotaadorasAsesinas();
        dibujarSpritesPisos();
        dibujarSpritesTriangulos();
        dibujarSpritesPlataformasX3();
        dibujarSpritesPlataformasX5();
        dibujarSpritesCuadrados();
        dibujarSpritesCirculosRotadores();


        // NUEVO: DIBUJAR LA ESTELA
        dibujarEstela(delta);
        spriteJugador.draw(batch); // Dibujar jugador al final para estar sobre el piso




        batch.end();

        stage.act(delta);
        stage.draw();



    }




    @Override
    public void resize(int width, int height) {
        fitViewport.update(width, height);

    }



    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {

        texturaJugador.dispose();
        texturaPiso.dispose();
        texturaTriangulo.dispose();
        texturePlataformaK3.dispose();
        texturaCuadrado.dispose();
        texturaPlataformaX3.dispose();
        texturaPlataformaX5.dispose();
        textureFondoBotonReiniciarDonw.dispose();
        textureFondoBotonReiniciarUp.dispose();

        estela.dispose();

        efectoSonidoChoque.dispose();
        cancionDeFondo.dispose();

        world.dispose();
        batch.dispose();
        shapeRenderer.dispose();
        stage.dispose();


    }

}
