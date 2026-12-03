package monopoly.edificios;

import monopoly.Casilla;
import partida.Jugador;

public class Piscina extends Edificio {
    private static int numPiscinas = 0;   // contador compartido por todas las piscinas

    public Piscina(Casilla casilla, Jugador propietario, float coste) {
        super("piscina-" + (++numPiscinas), casilla, propietario, coste);
    }

    @Override
    public String getTipo() {
        return "piscina";
    }
}