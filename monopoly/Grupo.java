package monopoly;

import partida.*;
import java.util.ArrayList;


public class Grupo {

    //Atributos
    private ArrayList<Casilla> miembros; //Casillas miembros del grupo.
    private String colorGrupo; //Color del grupo
    private int numCasillas; //Número de casillas del grupo.
    private float rentabilidad;

    //Constructor vacío.
    public Grupo() {
        this.miembros = new ArrayList<Casilla>();
        this.colorGrupo = "";
        this.numCasillas = 0;
        this.rentabilidad = 0;
    }

    /*Constructor para cuando el grupo está formado por DOS CASILLAS:
    * Requiere como parámetros las dos casillas miembro y el color del grupo.
     */
    public Grupo(Casilla cas1, Casilla cas2, String colorGrupo) {
        //inicializar
        this.miembros = new ArrayList<Casilla>();
        this.colorGrupo = colorGrupo;
        this.numCasillas = 2;

        //añado las casillas a la lista
        this.miembros.add(cas1);
        this.miembros.add(cas2);

        //vinculo el grupo a las casillas.
        if (cas1!=null){
            cas1.setGrupo(this);
        }
        if (cas2!=null){
            cas2.setGrupo((this));
        }
    }

    /*Constructor para cuando el grupo está formado por TRES CASILLAS:
    * Requiere como parámetros las tres casillas miembro y el color del grupo.
     */
    public Grupo(Casilla cas1, Casilla cas2, Casilla cas3, String colorGrupo) {
        this.miembros = new ArrayList<Casilla>();
        this.colorGrupo = colorGrupo;
        this.numCasillas = 3;

        //añado las casillas a la lista
        this.miembros.add(cas1);
        this.miembros.add(cas2);
        this.miembros.add(cas3);

        //vinculo el grupo a las casillas.
        if (cas1!=null){
            cas1.setGrupo(this);
        }
        if (cas2!=null){
            cas2.setGrupo((this));
        }
        if (cas3!=null){
            cas3.setGrupo(this);
        }
    }

    /* Método que añade una casilla al array de casillas miembro de un grupo.
    * Parámetro: casilla que se quiere añadir.
     */
    public void anhadirCasilla(Casilla miembro) {
        if (miembro!=null){
            this.miembros.add(miembro);
            this.numCasillas = this.miembros.size();
            miembro.setGrupo(this);
        }
    }

    /*Método que comprueba si el jugador pasado tiene en su haber todas las casillas del grupo:
    * Parámetro: jugador que se quiere evaluar.
    * Valor devuelto: true si es dueño de todas las casillas del grupo, false en otro caso.
     */
    public boolean esDuenhoGrupo(Jugador jugador) {

        //Comprobacion de que el jugador existe y el grupo no es vacio.
        if (jugador==null || this.miembros.isEmpty()){
            return false;
        }

        //Bucle que recorre los miembros del grupo y compara su dueño con el jugador.
        for (int i=0; i<this.miembros.size(); i++){
            Casilla c = this.miembros.get(i);
            if (c.getDuenho()==null || !c.getDuenho().equals(jugador)){
                return false;
            }
        }
        return true;
    }

    //Getters y setters
    public String getColorGrupo(){
        return this.colorGrupo;
    }

    public String getNombreGrupo() {

        if (colorGrupo.equals(Valor.WHITE)) return "Blanco";
        if (colorGrupo.equals(Valor.CYAN)) return "Cian";
        if (colorGrupo.equals(Valor.PURPLE)) return "Rosa";
        if (colorGrupo.equals(Valor.YELLOW)) return "Amarillo";
        if (colorGrupo.equals(Valor.RED)) return "Rojo";
        if (colorGrupo.equals(Valor.BLUE)) return "Azul";
        if (colorGrupo.equals(Valor.GREEN)) return "Verde";
        if (colorGrupo.equals(Valor.BLACK)) return "Negro";

        return "";
    }

    public ArrayList<Casilla> getMiembros() {
        return this.miembros;
    }

    public int getNumCasillas() {
        return this.numCasillas;
    }

    public void setColorGrupo(String colorGrupo) {
        this.colorGrupo = colorGrupo;
    }

    public float getRentabilidad(){
        return this.rentabilidad;
    }

    public void sumarRentabilidad(float cantidad){
        this.rentabilidad += cantidad;
    }

    public boolean tieneHipotecadas(){
        for (Casilla c : miembros){
            if (c.isHipotecada() == true){
                return true;
            }
        }
        return false;
    }

}
