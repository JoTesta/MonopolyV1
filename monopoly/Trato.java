package monopoly;

import monopoly.casillas.Propiedad;
import monopoly.casillas.Solar;
import monopoly.edificios.Edificio;
import monopoly.excepciones.TratoInvalidoException;
import partida.Jugador;

/* Trato entre dos jugadores (requisitos 32-35).
 * Lo que no se ofrece o no se pide queda a null (propiedad) o a 0 (dinero).
 * Las propiedades hipotecadas se pueden cambiar: siguen hipotecadas con el nuevo dueño.
 * Los solares con edificios también: los edificios pasan al nuevo dueño.
 */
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
    }

    // Se llama solo cuando el trato es válido, para no gastar números con los que fallan.
    public void asignarId() {
        contador++;                     // sube el contador compartido
        this.id = "trato" + contador;   // trato1, trato2...
    }

    // Comprobaciones al PROPONER: cada propiedad es de quien debe y el que propone tiene el dinero.
    public void validarPropuesta() throws TratoInvalidoException {
        comprobarPropiedad(oferta, jugador_propone);
        comprobarPropiedad(demanda, jugador_recibe);
        comprobarDinero(dinero_oferta, jugador_propone);
    }

    // Comprobaciones al ACEPTAR: lo mismo (puede haber cambiado) y además el dinero del que acepta.
    public void validar() throws TratoInvalidoException {
        validarPropuesta();
        comprobarDinero(dinero_demanda, jugador_recibe);
    }

    private void comprobarPropiedad(Propiedad propiedad, Jugador jugador) throws TratoInvalidoException {
        if (propiedad != null && !propiedad.perteneceAJugador(jugador)) {
            throw new TratoInvalidoException(propiedad.getNombre() + " no pertenece a " + jugador.getNombre() + ".");
        }
    }

    private void comprobarDinero(float dinero, Jugador jugador) throws TratoInvalidoException {
        if (jugador.getFortuna() < dinero) {
            throw new TratoInvalidoException(jugador.getNombre() + " no dispone de " + (long) dinero + "€.");
        }
    }

    // Hace el intercambio. Antes hay que llamar a validar().
    public void ejecutar() {
        cambiarDuenho(oferta, jugador_propone, jugador_recibe);
        cambiarDuenho(demanda, jugador_recibe, jugador_propone);

        jugador_propone.sumarFortuna(dinero_demanda - dinero_oferta);
        jugador_recibe.sumarFortuna(dinero_oferta - dinero_demanda);
    }

    private void cambiarDuenho(Propiedad propiedad, Jugador antiguo, Jugador nuevo) {
        if (propiedad == null) return;     // en ese lado solo hay dinero

        antiguo.eliminarPropiedad(propiedad);
        nuevo.anhadirPropiedad(propiedad);
        propiedad.setDuenho(nuevo);
        if (propiedad instanceof Solar) {
            for (Edificio e : ((Solar) propiedad).getEdificios()) {
                e.setPropietario(nuevo);
            }
        }
    }

    // true si el jugador propone o recibe este trato
    public boolean participa(Jugador jugador) {
        return jugador_propone == jugador || jugador_recibe == jugador;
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

    // Convierte un lado del trato en texto: "Solar1", "300000" o "Solar1 y 300000" (moneda es "€" o "")
    private String textoLado(Propiedad propiedad, float dinero, String moneda) {
        if (propiedad != null && dinero > 0) {
            return propiedad.getNombre() + " y " + (long) dinero + moneda;
        } else if (propiedad != null) {
            return propiedad.getNombre();
        } else {
            return (long) dinero + moneda;
        }
    }

    // Lo que se le pregunta al otro jugador al proponer el trato.
    public String descripcionPregunta() {
        return jugador_recibe.getNombre() + ", ¿te doy " + textoLado(oferta, dinero_oferta, "€")
                + " y tú me das " + textoLado(demanda, dinero_demanda, "€") + "?";
    }

    // Lo que se muestra al aceptar, desde el punto de vista del que acepta.
    public String descripcionAceptado() {
        return "Se ha aceptado el siguiente trato con " + jugador_propone.getNombre()
                + ": le doy " + textoLado(demanda, dinero_demanda, "€")
                + " y " + jugador_propone.getNombre() + " me da " + textoLado(oferta, dinero_oferta, "€") + ".";
    }

    @Override
    public String toString() {
        return "{\n" +
                "id: " + id + "\n" +
                "  jugadorPropone: " + jugador_propone.getNombre() + ",\n" +
                "  trato: cambiar (" + textoLado(oferta, dinero_oferta, "") + ", "
                + textoLado(demanda, dinero_demanda, "") + ")\n" +
                "}";
    }
}
