package monopoly.carta;

public class CartaSuerte extends Carta {
    public CartaSuerte(int numero, String descripcion){
        super(numero, descripcion);
    }

    @Override
    public String getTipo(){
        return "suerte";
    }

    @Override
    public void accion(){
    }
}