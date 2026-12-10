package com.DashBoxGeometryJulianMosquera.objetos;

import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;

public class CirculoKinematico extends Objeto{

    public CirculoKinematico(float anchoForma, float altoForma, float posicionX, float posicionY, World world, BodyDef.BodyType tipoDeCuerpo) {
        super(anchoForma, altoForma, posicionX, posicionY, world, tipoDeCuerpo);
        getFixture().setFriction(1);
    }

    @Override
    public void setUserDataNombreFixture() {
        this.fixture.setUserData("CURCULO_MOVIL");
    }



    public void rotar(float velocidadDeRotacion){

        body.setAngularVelocity(- velocidadDeRotacion);
        body.setLinearVelocity(velocidadDeRotacion, 0);
    }
}
