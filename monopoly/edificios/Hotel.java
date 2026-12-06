package monopoly.edificios;

import monopoly.casillas.Solar;
import partida.Jugador;

public class Hotel extends Edificio {
    private static int numHotel = 0;   // contador compartido por todas los hoteles

    public Hotel(Solar casilla, Jugador propietario, float coste) {
        super("hotel-" + (++numHotel), casilla, propietario, coste);
    }

    @Override
    public String getTipo() {
        return "hotel";
    }
}