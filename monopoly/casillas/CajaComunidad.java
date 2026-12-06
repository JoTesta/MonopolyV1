package monopoly.casillas;

import partida.Jugador;

public final class CajaComunidad extends Accion {

    public CajaComunidad(String nombre, int posicion) {
        super(nombre, posicion);
    }

    @Override
    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada) {
        // La carta la saca Menu/Juego, que es quien tiene los mazos.
        return true;
    }

    @Override
    public String toString() {
        return "{\n" +
                "tipo: caja de comunidad\n" +
                "}";
    }
}