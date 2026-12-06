package monopoly.casillas;

import monopoly.Casilla;
import monopoly.Valor;
import partida.Avatar;
import partida.Jugador;

public class Especial extends Casilla {

    public Especial(String nombre, int posicion) {
        super(nombre, posicion);
    }

    @Override
    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada) {
        // Salida y Cárcel no hacen nada al caer en ellas.
        // IrCarcel ya lo gestiona Avatar.moverAvatar al mover el avatar.
        return true;
    }

    @Override
    public String toString() {
        if (getNombre().equalsIgnoreCase("Salida")) {
            return "{\n" +
                    "tipo: especial,\n" +
                    "cantidad por vuelta: " + (long) Valor.SUMA_VUELTA + "\n" +
                    "}";
        }
        if (getNombre().equalsIgnoreCase("Carcel")) {
            String jugadores = "";
            for (Avatar av : getAvatares()) {
                Jugador j = av.getJugador();
                if (j.isEnCarcel()) {
                    if (!jugadores.isEmpty()) jugadores += " ";
                    jugadores += "[" + j.getNombre() + "," + j.getTiradasCarcel() + "]";
                }
            }
            return "{\n" +
                    "salir: " + (long) Valor.SALIR_CARCEL + ",\n" +
                    "jugadores: " + jugadores + "\n" +
                    "}";
        }
        return "{\n" +                       // IrCarcel
                "tipo: especial,\n" +
                "nombre: " + getNombre() + "\n" +
                "}";
    }
}