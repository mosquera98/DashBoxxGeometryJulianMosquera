package com.DashBoxGeometryJulianMosquera;

import com.DashBoxGeometryJulianMosquera.Pantallas.Mundos.Mundo_1.Nivel_1;
import com.DashBoxGeometryJulianMosquera.Pantallas.Mundos.Mundo_2.Nivel_2;
import com.badlogic.gdx.InputAdapter;

public class GameInputProcessor extends InputAdapter {

    private  Nivel_1 unNivel_1;
    private  Nivel_2 unNivel_2;


    public GameInputProcessor(Nivel_1 unNivel) {
        this.unNivel_1 = unNivel;
    }
    public GameInputProcessor(Nivel_2 unNivel) {
        this.unNivel_2 = unNivel;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {

        // El nivel decide cuándo aplicar el salto; el toque se conserva si el
        // jugador sigue cayendo durante el inicio de la partida.
        if(unNivel_1 != null){
            unNivel_1.solicitarSalto();
        }else{
            unNivel_2.solicitarSalto();
        }


        return true; // Indicamos que el evento fue procesado

    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {

        //unNivel_1.solicitarSalto();
        return true;
    }




}
