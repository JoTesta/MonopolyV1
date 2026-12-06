package monopoly.casillas;

import monopoly.Menu;
import partida.Avatar;
import partida.Jugador;

public final class Parking extends Accion {
    private float bote;   // dinero acumulado de impuestos y tasas

    public Parking(String nombre, int posicion) {
        super(nombre, posicion);
        this.bote = 0;
    }

    public float getBote() {
        return bote;
    }

    // Mismo nombre que en Casilla para que Menu siga funcionando (parking.sumarValor(...)).
    public void sumarValor(float suma) {
        this.bote += suma;
    }

    @Override
    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada) {
        actual.sumarFortuna(bote);
        actual.registrarPremioInversionOBote(bote);
        Menu.consola.imprimir("El jugador " + actual.getNombre() + " recibe " + (long) bote + " € del Parking.");
        bote = 0;
        return true;
    }

    @Override
    public String toString() {
        String jugadores = "";
        for (Avatar av : getAvatares()) {
            if (!jugadores.isEmpty()) jugadores += ", ";
            jugadores += av.getJugador().getNombre();
        }
        return "{\n" +
                "bote: " + (long) bote + ",\n" +
                "jugadores: [" + jugadores + "]\n" +
                "}";
    }
}