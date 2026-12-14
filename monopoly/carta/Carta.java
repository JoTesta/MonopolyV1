package monopoly.carta;

import monopoly.Juego;

/* Clase raíz de la jerarquía de cartas (requisito 28).
 * Tiene lo común a todas: número, descripción y el juego sobre el que actúan.
 */
public abstract class Carta {

    private int numero;                 //numero asignado a esa carta, 1 a 7 en suerte, y 1 a 6 en comunidad
    private String descripcion;         //descripción que se le muestra al jugador
    private Juego juego;                 //partida en la que está la carta, para poder mover jugadores, cobrar...


    //no hace falta constructor vacio ya que no hay arraylist.
    public Carta(int numero, String descripcion, Juego juego){
        this.numero = numero;
        this.descripcion = descripcion;
        this.juego = juego;
    }

    // Requisito 28: lo que hace la carta. El jugador afectado es juego.getJugadorActual().
    public abstract void accion();

    //getters y setters
    public int getNumero(){
        return this.numero;
    }

    public void setNumero(int numero){
        this.numero = numero;
    }

    public String getDescripcion(){
        return this.descripcion;
    }

    public void setDescripcion(String descripcion){
        this.descripcion = descripcion;
    }

    protected Juego getJuego(){
        return this.juego;
    }
}
