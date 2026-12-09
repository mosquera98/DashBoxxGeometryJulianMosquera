package com.DashBoxGeometryJulianMosquera.objetos;


import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.World;

public class PlataformaX5Kinematica extends Objeto{

    public PlataformaX5Kinematica(float anchoForma, float altoForma, float posicionX, float posicionY, World world, BodyDef.BodyType tipoDeCuerpo) {
        super(anchoForma, altoForma, posicionX, posicionY, world, tipoDeCuerpo);
    }

    @Override
    public void setUserDataNombreFixture() {
        body.setUserData(this);;
    }


    public void caerPlataforma(float velocidad){
        getFixture().getBody().setLinearVelocity(0, - velocidad);
    }


}

