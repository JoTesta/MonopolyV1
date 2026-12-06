package monopoly.edificios;

import monopoly.casillas.Solar;
import partida.Jugador;

public abstract class Edificio {

    //atributos


    private String id;
    private Jugador propietario;
    private float coste;
    private Solar casilla;






// no hace falta constructor vacio

    protected Edificio(String id, Solar casilla, Jugador propietario, float coste){

        this.id = id;
        this.casilla = casilla;
        this.propietario = propietario;
        this.coste = coste;


    }

    public abstract String getTipo();

    //setters y getters

    public void setPropietario(Jugador nuevoPropietario){
        if (nuevoPropietario != null) {
            this.propietario = nuevoPropietario;
        }
    }

    public String getId(){
        return this.id;
    }

    public String getTipoEdificio(){
        return getTipo();
    }

    public Jugador getPropietario(){
        return this.propietario;
    }


    public Solar getCasilla(){
        return this.casilla;
    }

    public float getCoste(){
        return this.coste;
    }

    public String infoEdificio(){
        return "{\n" +
                "id: " + this.getId() + ",\n" +
                "propietario: " + this.getPropietario().getNombre() + ",\n" +
                "casilla: " + this.getCasilla().getNombre() + ",\n" +
                "grupo: " + this.getCasilla().getGrupo().getNombreGrupo() + ",\n" +
                "coste: " + (long) this.getCoste() + "\n" +
                "}";
    }





}