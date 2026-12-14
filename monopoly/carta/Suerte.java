package monopoly.carta;

import monopoly.Juego;
import partida.Jugador;

public class Suerte extends Carta {
    public Suerte(int numero, String descripcion, Juego juego){
        super(numero, descripcion, juego);
    }

    @Override
    public void accion(){
        Juego juego = getJuego();
        Jugador jugador = juego.getJugadorActual();

        switch (getNumero()){
            case 1: //avanza a solar19
                juego.moverAcasilla(jugador, juego.getTablero().encontrar_casilla("Solar19"), true);
                break;

            case 2: //carcel
                juego.encarcelar(jugador);
                break;

            case 3: //recibe 1.000.000€
                jugador.sumarFortuna(1000000);
                jugador.registrarPremioInversionOBote(1000000);
                Juego.consola.imprimir(jugador.getNombre() + " recibe 1000000€.");
                break;

            case 4: //paga 250.000€ a cada jugador
                float total = 250000 * (juego.getJugadores().size() - 1);      //calcula el total a pagar
                if (jugador.getFortuna() < total){
                    juego.registrarDeuda(total, null, "tasa", null);           //acreedor null: la deuda es con todos
                }
                else{
                    for (Jugador acreedor : juego.getJugadores()){
                        if (acreedor != jugador){
                            juego.pagar(jugador, 250000, acreedor, "tasa");
                        }
                    }
                }
                break;

            case 5: //retrocede 3 casillas
                int posActual = jugador.getAvatar().getLugar().getPosicion();
                int nueva = (posActual - 1 - 3 + 40) % 40 + 1;      //+40 para que no haya numeros negativos
                juego.moverAcasilla(jugador, juego.getTablero().obtenerCasilla(nueva), false);    //al retroceder, no cobra salida.
                break;

            case 6: //paga 150.000€
                juego.pagar(jugador, 150000, juego.getBanca(), "tasa");
                break;

            case 7: //transporte más cercano
                juego.transporteMasCercano(jugador);
                break;

            default:
                Juego.consola.imprimir("Carta de suerte no válida.");
        }
    }
}
