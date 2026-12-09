package com.DashBoxGeometryJulianMosquera.objetos;

import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.World;

public class PlataformaX3Kinematica extends Objeto{

    public PlataformaX3Kinematica(float anchoForma, float altoForma, float posicionX, float posicionY, World world, BodyDef.BodyType tipoDeCuerpo) {
        super(anchoForma, altoForma, posicionX, posicionY, world, tipoDeCuerpo);

    }

    @Override
    public void setUserDataNombreFixture() {
        this.fixture.setUserData("PLATAFORMA_KINEMATICA");
    }

    public void rotarPlataforma(float velocidadDeRotacion){
        getFixture().getBody().setAngularVelocity(velocidadDeRotacion);
    }

    public void caerPlataforma(float velocidad){
        getFixture().getBody().setLinearVelocity(0, - velocidad);
    }


}
