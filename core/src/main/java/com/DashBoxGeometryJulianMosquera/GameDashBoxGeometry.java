package com.DashBoxGeometryJulianMosquera;

import com.DashBoxGeometryJulianMosquera.Pantallas.Mundos.Mundo_1.Nivel_1;
import com.DashBoxGeometryJulianMosquera.Pantallas.Mundos.Mundo_2.Nivel_2;
import com.DashBoxGeometryJulianMosquera.Pantallas.PantallaMenuPrincipal;
import com.DashBoxGeometryJulianMosquera.Pantallas.PantallaNiveles;
import com.badlogic.gdx.Game;

public class GameDashBoxGeometry extends Game {

    @Override
    public void create() {

        setScreen(new PantallaMenuPrincipal(this));

    }

    public void iniciarPantallaNiveles(){
        setScreen(new PantallaNiveles(this));
    }

    public void iniciarPantallaJuegoNivel1(){
        setScreen(new Nivel_1(this));
    }

    public void iniciarPantallaJuegoNivel2(){
        setScreen(new Nivel_2(this));
    }

    public void disposearPantallaActual(){

        getScreen().dispose();
    }



}
