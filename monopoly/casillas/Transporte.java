package monopoly.casillas;

import monopoly.Valor;
import partida.Jugador;

public final class Transporte extends Propiedad {

    public Transporte(String nombre, int posicion, float precio, Jugador banca) {
        super(nombre, posicion, precio, banca);
    }

    @Override
    public boolean alquiler() {
        return !estaHipotecada() && getDuenho() != getBanca();
    }

    @Override
    public float valor() {
        return getPrecio();
    }

    @Override
    public float calcularAlquiler(int tirada) {   // fijo, no depende de la tirada
        return Valor.ALQUILER_TRANSPORTE;
    }

    @Override
    public String toString() {
        return "{\n" +
                "tipo: transporte,\n" +
                "propietario: " + getDuenho().getNombre() + ",\n" +
                "valor: " + (long) valor() + ",\n" +
                "alquiler: " + (long) Valor.ALQUILER_TRANSPORTE + "\n" +
                "}";
    }

    @Override
    public String casEnVenta() {
        return "{\n" +
                "tipo: transporte,\n" +
                "valor: " + (long) valor() + "\n" +
                "}";
    }
}