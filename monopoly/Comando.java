package monopoly;

import monopoly.excepciones.MonopolyException;

public interface Comando {

    void analizarComando(String comando) throws MonopolyException;

    void crearJugador(String nombre, String tipo) throws MonopolyException;
    void mostrarJugadorActual() throws MonopolyException;
    void acabarTurno() throws MonopolyException;

    void ver();
    void lanzarDados(int dado1, int dado2) throws MonopolyException;

    void descJugador(String[] partes) throws MonopolyException;
    void descAvatar(String id) throws MonopolyException;
    void descCasilla(String nombre) throws MonopolyException;

    void comprar(String nombre) throws MonopolyException;
    void hipotecar(String nombre) throws MonopolyException;
    void deshipotecar(String nombre) throws MonopolyException;

    void edificar(String tipo) throws MonopolyException;
    void vender(String tipo, String nombreCasilla, int cantidad) throws MonopolyException;
    void listarEdificios();
    void listarEdificiosGrupo(String color) throws MonopolyException;

    void listarVenta();
    void listarJugadores();
    void listarAvatares();

    void salirCarcel() throws MonopolyException;
    void declararBancarrota() throws MonopolyException;
    void ejecutarFichero(String fichero) throws MonopolyException;

    void estadisticasJugador(String nombre) throws MonopolyException;
    void estadisticasGlobales() throws MonopolyException;
}
