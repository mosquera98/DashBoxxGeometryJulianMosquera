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

    public void iniciarPantallaJuego(){
        setScreen(new Nivel_2(this));
    }

    public void disposearPantallaActual(){

        getScreen().dispose();
    }



}
