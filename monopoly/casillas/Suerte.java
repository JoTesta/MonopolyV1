package monopoly.casillas;

import partida.Jugador;

public final class Suerte extends Accion {

    public Suerte(String nombre, int posicion) {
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
                "tipo: suerte\n" +
                "}";
    }
}