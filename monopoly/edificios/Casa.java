package monopoly.edificios;

import monopoly.casillas.Solar;
import partida.Jugador;

public class Casa extends Edificio {
    private static int numCasas = 0;   // contador compartido por todas las casas

    public Casa(Solar casilla, Jugador propietario, float coste) {
        super("casa-" + (++numCasas), casilla, propietario, coste);
    }

    @Override
    public String getTipo() {
        return "casa";
    }
}