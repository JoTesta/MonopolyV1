package monopoly;

import monopoly.casillas.Propiedad;
import partida.Jugador;


public class Trato {

    private static int contador = 0;
    private String id;
    private Jugador jugador_propone;
    private Jugador jugador_recibe;
    private Propiedad oferta;
    private float dinero_oferta;
    private Propiedad demanda;
    private float dinero_demanda;

    public Trato(Jugador jugador_propone, Jugador jugador_recibe,
                 Propiedad oferta, float dinero_oferta,
                 Propiedad demanda, float dinero_demanda) {

        this.jugador_propone = jugador_propone;
        this.jugador_recibe = jugador_recibe;
        this.oferta = oferta;
        this.dinero_oferta = dinero_oferta;
        this.demanda = demanda;
        this.dinero_demanda = dinero_demanda;

        contador++;                     // sube el contador compartido
        this.id = "trato" + contador;   // trato1, trato2...
    }

    //getters y setters

    public String getId() {
        return this.id;
    }

    public Jugador getJugadorPropone() {
        return this.jugador_propone;
    }

    public Jugador getJugadorRecibe() {
        return this.jugador_recibe;
    }

    public Propiedad getOferta() {
        return this.oferta;
    }

    public float getDineroOferta() {
        return this.dinero_oferta;
    }

    public Propiedad getDemanda() {
        return this.demanda;
    }

    public float getDineroDemanda() {
        return this.dinero_demanda;
    }

    // Convierte un lado del trato en texto: "Solar1", "300000" o "Solar1 y 300000"
    private String textoLado(Propiedad propiedad, float dinero) {
        if (propiedad != null && dinero > 0) {
            return propiedad.getNombre() + " y " + (long) dinero;
        } else if (propiedad != null) {
            return propiedad.getNombre();
        } else {
            return String.valueOf((long) dinero);
        }
    }

    @Override
    public String toString() {
        return "{\n" +
                "id: " + id + "\n" +
                "   jugadorPropone: " + jugador_propone.getNombre() + ",\n" +
                "   trato: cambiar (" + textoLado(oferta, dinero_oferta) + ", "
                + textoLado(demanda, dinero_demanda) + ")\n" +
                "}";
    }
}