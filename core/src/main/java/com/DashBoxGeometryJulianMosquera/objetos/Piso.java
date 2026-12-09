package com.DashBoxGeometryJulianMosquera.objetos;

import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.World;

public class Piso extends Objeto {

    public Piso(float anchoForma, float altoForma, float posicionX, float posicionY, World world, BodyDef.BodyType tipoDeCuerpo) {
        super(anchoForma, altoForma, posicionX, posicionY, world, tipoDeCuerpo);
        getFixture().setFriction(1);

    }

    @Override
    public void setUserDataNombreFixture() {
        this.fixture.setUserData("PISO");
    }


}
