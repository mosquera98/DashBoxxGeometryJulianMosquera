package com.DashBoxGeometryJulianMosquera.objetos;

import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.World;

public class Caja extends Objeto {

    public Caja (float anchoForma, float altoForma, float posicionX, float posicionY, World world, BodyDef.BodyType tipoDeCuerpo) {
        super(anchoForma, altoForma, posicionX, posicionY, world,tipoDeCuerpo);
    }

    @Override
    public void setUserDataNombreFixture() {
        this.fixture.setUserData("CAJA");
    }

}
