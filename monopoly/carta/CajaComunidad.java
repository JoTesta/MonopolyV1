package monopoly.carta;

import monopoly.Juego;
import partida.Jugador;

public class CajaComunidad extends Carta {
    public CajaComunidad(int numero, String descripcion, Juego juego){
        super(numero, descripcion, juego);
    }

    @Override
    public void accion(){
        Juego juego = getJuego();
        Jugador jugador = juego.getJugadorActual();

        switch (getNumero()){
            case 1: //paga 500.000€
                juego.pagar(jugador, 500000, juego.getBanca(), "tasa");
                break;

            case 2: //carcel
                juego.encarcelar(jugador);
                break;

            case 3: //ir a salida
                juego.moverAcasilla(jugador, juego.getTablero().encontrar_casilla("Salida"), true);
                break;

            case 4: //cobra 500.000€
                jugador.sumarFortuna(500000);
                jugador.registrarPremioInversionOBote(500000);
                Juego.consola.imprimir(jugador.getNombre() + " recibe 500000€.");
                break;

            case 5: //retrocede hasta solar1
                juego.moverAcasilla(jugador, juego.getTablero().encontrar_casilla("Solar1"), false);
                break;

            case 6: //ve a solar20
                juego.moverAcasilla(jugador, juego.getTablero().encontrar_casilla("Solar20"), true);
                break;

            default:
                Juego.consola.imprimir("Carta de comunidad no válida.");
        }
    }
}
