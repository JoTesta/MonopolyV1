package monopoly.casillas;

import monopoly.Valor;
import partida.Jugador;

public final class Servicio extends Propiedad {

    public Servicio(String nombre, int posicion, float precio, Jugador banca) {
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
    public float calcularAlquiler(int tirada) {
        return 4 * tirada * Valor.FACTOR_SERVICIOS;
    }

    @Override
    public String toString() {
        return "{\n" +
                "tipo: servicio,\n" +
                "propietario: " + getDuenho().getNombre() + ",\n" +
                "valor: " + (long) valor() + ",\n" +
                "factor servicio: " + (long) Valor.FACTOR_SERVICIOS + "\n" +
                "}";
    }

    @Override
    public String casEnVenta() {
        return "{\n" +
                "tipo: servicio,\n" +
                "valor: " + (long) valor() + "\n" +
                "}";
    }
}