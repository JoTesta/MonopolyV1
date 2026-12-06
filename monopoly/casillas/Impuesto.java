package monopoly.casillas;

import monopoly.Casilla;
import monopoly.Menu;
import partida.Jugador;

public class Impuesto extends Casilla {
    private float impuesto;   // cantidad a pagar al caer

    public Impuesto(String nombre, int posicion, float impuesto) {
        super(nombre, posicion);
        this.impuesto = impuesto;
    }

    public float getImpuesto() {
        return impuesto;
    }

    @Override
    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada) {
        if (actual.getFortuna() < impuesto) {
            return false;                     // no puede pagar: deuda
        }
        actual.sumarFortuna(-impuesto);
        actual.sumarGastos(impuesto);
        actual.registrarPagoTasasImpuesto(impuesto);
        Menu.consola.imprimir("El jugador " + actual.getNombre() + " paga " + (long) impuesto
                + " € que se depositan en el Parking.");
        return true;
    }

    @Override
    public String toString() {
        return "{\n" +
                "tipo: impuesto,\n" +
                "apagar: " + (long) impuesto + "\n" +
                "}";
    }
}