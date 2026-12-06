package monopoly;

import partida.*;
import java.util.ArrayList;

/* Clase raíz de la jerarquía de casillas (requisito 26).
 * Solo tiene lo que comparten TODAS las casillas: nombre, posición,
 * avatares que hay encima y veces que se ha visitado.
 */
public abstract class Casilla {

    //Atributos:
    private String nombre;               //Nombre de la casilla
    private int posicion;                //Posición en el tablero (1 a 40)
    private ArrayList<Avatar> avatares;  //Avatares situados en la casilla
    private int vecesVisitada;           //Veces que algún avatar ha caído en ella

    //Constructor que usan las subclases.
    protected Casilla(String nombre, int posicion) {
        this.nombre = nombre;
        this.posicion = posicion;
        this.avatares = new ArrayList<>();
        this.vecesVisitada = 0;
    }

    //Método utilizado para añadir un avatar al array de avatares en casilla.
    public void anhadirAvatar(Avatar av) {
        avatares.add(av);
    }

    //Método utilizado para eliminar un avatar del array de avatares en casilla.
    public void eliminarAvatar(Avatar av) {
        avatares.remove(av);
    }

    // Requisito 26: true si el avatar está en esta casilla.
    public boolean estaAvatar(Avatar avatar) {
        return avatares.contains(avatar);
    }

    // Requisito 26: número de veces que se ha caído en la casilla.
    public int frecuenciaVisita() {
        return vecesVisitada;
    }

    public void incrementarVisitas() {
        this.vecesVisitada++;
    }

    /* Qué pasa al caer en la casilla. Cada subclase lo implementa.
     * Devuelve true si el jugador es solvente (ha podido pagar lo que debía).
     */
    public abstract boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada);

    // Requisito 26. Las subclases lo sobrescriben con su información.
    @Override
    public String toString() {
        return "{\n" +
                "nombre: " + nombre + ",\n" +
                "posicion: " + posicion + "\n" +
                "}";
    }

    //Getters
    public String getNombre() {
        return this.nombre;
    }

    public int getPosicion() {
        return this.posicion;
    }

    public ArrayList<Avatar> getAvatares() {
        return this.avatares;
    }
}
