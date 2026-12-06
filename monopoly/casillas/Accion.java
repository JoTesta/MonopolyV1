package monopoly.casillas;

import monopoly.Casilla;

// Casillas en las que, al caer, ocurre una acción: sacar carta o cobrar el bote.
public abstract class Accion extends Casilla {

    public Accion(String nombre, int posicion) {
        super(nombre, posicion);
    }
}