package monopoly.edificios;

import monopoly.Casilla;
import partida.Jugador;

public class PistaDeporte extends Edificio {
    private static int numPistaDeporte = 0;   // contador compartido por todas las pistas de deporte

    public PistaDeporte(Casilla casilla, Jugador propietario, float coste) {
        super("pista-" + (++numPistaDeporte), casilla, propietario, coste);
    }

    @Override
    public String getTipo() {
        return "pista_deporte";
    }
}