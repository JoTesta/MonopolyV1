package monopoly;

import monopoly.casillas.Propiedad;
import monopoly.casillas.Solar;
import partida.*;
import java.util.ArrayList;

/* Grupo de solares del mismo color (requisito 26).
 * Hereda de Casilla y tiene una relación de COMPOSICIÓN con Propiedad:
 * un grupo tiene una lista de propiedades.
 */
public class Grupo extends Casilla {

    //Atributos
    private ArrayList<Propiedad> miembros; //Propiedades miembro del grupo.
    private String colorGrupo;             //Color del grupo (código ANSI)
    private float rentabilidad;

    /*Constructor para cuando el grupo está formado por DOS SOLARES:
     * Requiere como parámetros los dos solares miembro y el color del grupo.
     */
    public Grupo(Solar sol1, Solar sol2, String colorGrupo) {
        super(nombreDeColor(colorGrupo), 0);   // un grupo no ocupa posición en el tablero
        this.miembros = new ArrayList<>();
        this.colorGrupo = colorGrupo;
        this.rentabilidad = 0;
        anhadirSolar(sol1);
        anhadirSolar(sol2);
    }

    /*Constructor para cuando el grupo está formado por TRES SOLARES:
     * Requiere como parámetros los tres solares miembro y el color del grupo.
     */
    public Grupo(Solar sol1, Solar sol2, Solar sol3, String colorGrupo) {
        this(sol1, sol2, colorGrupo);
        anhadirSolar(sol3);
    }

    /* Método que añade un solar al grupo y vincula el grupo al solar.
     * Parámetro: solar que se quiere añadir.
     */
    public void anhadirSolar(Solar solar) {
        if (solar != null) {
            this.miembros.add(solar);
            solar.setGrupo(this);
        }
    }

    /*Método que comprueba si el jugador pasado tiene en su haber todas las propiedades del grupo:
     * Parámetro: jugador que se quiere evaluar.
     * Valor devuelto: true si es dueño de todas las propiedades del grupo, false en otro caso.
     */
    public boolean esDuenhoGrupo(Jugador jugador) {
        if (jugador == null || this.miembros.isEmpty()) {
            return false;
        }
        for (Propiedad p : miembros) {
            if (!p.perteneceAJugador(jugador)) {
                return false;
            }
        }
        return true;
    }

    public boolean tieneHipotecadas() {
        for (Propiedad p : miembros) {
            if (p.estaHipotecada()) {
                return true;
            }
        }
        return false;
    }

    // Un grupo no está en el tablero: nunca se cae en él.
    @Override
    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada) {
        return true;
    }

    @Override
    public String toString() {
        String nombres = "";
        for (Propiedad p : miembros) {
            if (!nombres.isEmpty()) nombres += ", ";
            nombres += p.getNombre();
        }
        return "{\n" +
                "grupo: " + getNombreGrupo() + ",\n" +
                "propiedades: [" + nombres + "]\n" +
                "}";
    }

    // Traduce el código de color al nombre del grupo.
    private static String nombreDeColor(String color) {
        if (color.equals(Valor.WHITE)) return "Blanco";
        if (color.equals(Valor.CYAN)) return "Cian";
        if (color.equals(Valor.PURPLE)) return "Rosa";
        if (color.equals(Valor.YELLOW)) return "Amarillo";
        if (color.equals(Valor.RED)) return "Rojo";
        if (color.equals(Valor.BLUE)) return "Azul";
        if (color.equals(Valor.GREEN)) return "Verde";
        if (color.equals(Valor.BLACK)) return "Negro";
        return "";
    }

    //Getters y setters
    public String getColorGrupo() {
        return this.colorGrupo;
    }

    public String getNombreGrupo() {
        return getNombre();
    }

    public ArrayList<Propiedad> getMiembros() {
        return this.miembros;
    }

    public int getNumCasillas() {
        return this.miembros.size();
    }

    public float getRentabilidad() {
        return this.rentabilidad;
    }

    public void sumarRentabilidad(float cantidad) {
        this.rentabilidad += cantidad;
    }
}
