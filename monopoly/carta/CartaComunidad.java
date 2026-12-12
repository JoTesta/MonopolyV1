package monopoly.carta;

public class CartaComunidad extends Carta {
    public CartaComunidad(int numero, String descripcion){
        super(numero, descripcion);
    }

    @Override
    public String getTipo(){
        return "comunidad";
    }

    @Override
    public void accion(){
    }
}