package monopoly;


import java.util.ArrayList;
import java.util.Scanner;
import java.io.File;
import java.io.FileNotFoundException;

import monopoly.carta.*;
import monopoly.casillas.*;
import monopoly.edificios.Edificio;
import monopoly.excepciones.MonopolyException;
import monopoly.excepciones.TratoInvalidoException;
import monopoly.excepciones.TratoNoExisteException;

import partida.*;


public class Menu {
    //consola compartida por el programa
    public static ConsolaNormal consola = new ConsolaNormal();

    //Atributos
    private ArrayList<Jugador> jugadores; //Jugadores de la partida.
    private ArrayList<Avatar> avatares; //Avatares en la partida.
    private int turno = 0; //Índice correspondiente a la posición en el arrayList del jugador (y el avatar) que tienen el turno
    private int lanzamientos; //Variable para contar el número de lanzamientos de un jugador en un turno.
    private Tablero tablero; //Tablero en el que se juega.
    private Dado dado1; //Dos dados para lanzar y avanzar casillas.
    private Dado dado2;
    private Jugador banca; //El jugador banca.
    private boolean tirado; //Booleano para comprobar si el jugador que tiene el turno ha tirado o no.
    private boolean solvente; //Booleano para comprobar si el jugador que tiene el turno es solvente, es decir, si ha pagado sus deudas.
    private ArrayList<Carta> mazoSuerte; //ArrayList con las cartas de suerte
    private ArrayList<Carta> mazoComunidad; //ArrayList con cartas de comunidad
    private ArrayList<Trato> tratos;
    private int contSuerte = 0;
    private int contComunidad = 0;
    private float deudaPendiente = 0;
    private Jugador acreedorPendiente = null;
    private String conceptoPendiente = null;
    private Casilla casillaDeuda = null;//
    private boolean partidaIniciada;        //controlar inicio de la partida para crear jugadores


    public Menu() {
        iniciarPartida();
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.print("$> ");
            if (!sc.hasNextLine()) break;
            String linea = sc.nextLine().trim();
            if (linea.isEmpty()) continue;
            if (linea.equalsIgnoreCase("salir")) break;
            analizarComando(linea);
        }
    }

    // Método para inciar una partida: crea los jugadores y avatares.
    private void iniciarPartida() {
        this.dado1 = new Dado();
        this.dado2 = new Dado();//Inicializamos los dados
        this.jugadores = new ArrayList<>();
        this.avatares = new ArrayList<>();
        this.banca = new Jugador();
        this.tablero = new Tablero(banca);
        this.turno = 0;
        this.lanzamientos = 0;
        this.tirado = false;
        this.solvente = true;
        this.mazoComunidad = new ArrayList<>();
        this.mazoSuerte = new ArrayList<>();
        this.contSuerte = 0;
        this.contComunidad = 0;
        this.partidaIniciada = false;
        this.tratos = new ArrayList<>();
        crearMazos();
    }

    private void crearJugador(String nombre, String tipo) {
        if (jugadores.size() >= 4) {
            System.out.println("Ya hay 4 jugadores registrados, no se pueden añadir más");
            return;
        }
        if (partidaIniciada) {
            System.out.println("Solo se pueden crear jugadores antes de iniciar la partida");
            return;
        }
        if (nombre.equalsIgnoreCase("banca")){
            System.out.println("El jugador no se puede llamar banca");
            return;
        }
        for (Jugador j : jugadores) {
            if (j.getNombre().equalsIgnoreCase(nombre)) {     //compara dos strings ignorando mayusculas y minusculas
                System.out.println("Ya existe un jugador con este nombre");
                return;
            }
        }
        String t = tipo.toLowerCase();                      //convierte tipo a minuscula
        if (!t.equals("coche") && !t.equals("sombrero") && !t.equals("esfinge") && !t.equals("pelota")) {
            System.out.println("Tipo de avatar inválido (coche, esfinge, sombrero o pelota). ");
            return;
        }
        Casilla salida = tablero.encontrar_casilla("Salida");
        Jugador nuevo = new Jugador(nombre, tipo, salida, avatares);
        jugadores.add(nuevo);
        System.out.println("{\n  nombre: " + nuevo.getNombre() +
                ",\n  avatar: " + nuevo.getAvatar().getId() + "\n}");
        System.out.println(tablero);

    }

    private void crearMazos(){
        //primero creamos las de Suerte
        mazoSuerte.add(new CartaSuerte(1, "Decides hacer un viaje de placer. Avanza hasta Solar19. Si pasas por la casilla de Salida, cobra 2.000.000€."));
        mazoSuerte.add(new CartaSuerte(2, "Los acreedores te persiguen por impago. Ve a la Cárcel. Ve directamente sin pasar por la casilla de Salida y sin cobrar los 2.000.000€."));
        mazoSuerte.add(new CartaSuerte(3, "¡Has ganado el bote de la lotería! Recibe 1.000.000€."));
        mazoSuerte.add(new CartaSuerte(4, "Has sido elegido presidente de la junta directiva. Paga a cada jugador 250.000€."));
        mazoSuerte.add(new CartaSuerte(5, "¡Hora punta de tráfico! Retrocede tres casillas."));
        mazoSuerte.add(new CartaSuerte(6, "Te multan por usar el móvil mientras conduces. Paga 150.000€."));
        mazoSuerte.add(new CartaSuerte(7, "Avanza hasta la casilla de transporte más cercana. Si no tiene dueño, puedes comprarla. Si tiene dueño, paga al dueño el doble de la operación indicada."));

        //después creamos las de Comunidad
        mazoComunidad.add(new CartaComunidad(1, "Paga 500.000€ por un fin de semana en un balneario de 5 estrellas."));
        mazoComunidad.add(new CartaComunidad(2, "Te investigan por fraude de identidad. Ve a la Cárcel. Ve directamente sin pasar por la casilla de Salida y sin cobrar los 2.000.000€."));
        mazoComunidad.add(new CartaComunidad(3, "Colócate en la casilla de Salida. Cobra 2.000.000€."));
        mazoComunidad.add(new CartaComunidad(4, "Devolución de Hacienda. Cobra 500.000€."));
        mazoComunidad.add(new CartaComunidad(5, "Retrocede hasta Solar1 para comprar antigüedades exóticas."));
        mazoComunidad.add(new CartaComunidad(6, "Ve a Solar20 para disfrutar del San Fermín. Si pasas por la casilla de Salida, cobra 2.000.000€."));
    }

    /*Método que interpreta el comando introducido y toma la accion correspondiente.
     * Parámetro: cadena de caracteres (el comando).
     */
    private void analizarComando(String comando) {
        String[] p = comando.trim().split("\\s+");      //quita los espacios innecesarios y hae un vector con cada palabra
        switch (p[0].toLowerCase()) {
            case "crear":
                if (p.length == 4 && p[1].equalsIgnoreCase("jugador")) crearJugador(p[2], p[3]);
                else System.out.println("Sintaxis: crear jugador <nombre> <tipo>");
                break;

            case "jugador":
                if (p.length == 1) mostrarJugadorActual();
                else System.out.println("Comando no válido.");
                break;

            case "acabar":
                if (p.length == 2 && p[1].equalsIgnoreCase("turno")) {
                    acabarTurno();
                } else System.out.println("Sintaxis: Acabar turno");

                break;

            case "ver":
                System.out.println(tablero);
                break;

            case "trato":
                try {
                    proponerTrato(comando);
                } catch (TratoInvalidoException e) {
                    System.out.println(e.getMessage());
                }
                break;

            case "lanzar":
                if (p.length == 2 && p[1].equalsIgnoreCase("dados")) {
                    lanzarDados(0, 0);
                    // tirada aleatoria
                } else if (p.length == 3 && p[1].equalsIgnoreCase("dados")) {
                    try {
                        String[] d = p[2].split("\\+");// separamos el texto por el +, y el try por si semete a+b || 5 || 9+12
                        int dado1Valor = Integer.parseInt(d[0]);
                        int dado2Valor = Integer.parseInt(d[1]);
                        if (dado1Valor < 1 || dado1Valor > 6 || dado2Valor < 1 || dado2Valor > 6) {
                            System.out.println("Los dados son de 1 a 6, por ejemplo 2+6");
                        } else lanzarDados(dado1Valor, dado2Valor);
                        // tirada forzada
                    } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                        // qué hacer SI falla (en vez de cerrar el programa)
                        System.out.println("Los dados son de 1 a 6, por ejemplo 2+6");
                    }
                } else {
                    System.out.println("Sintaxis: lanzar dados || lanzar dados X+Y");
                }
                break;

            case "describir":
                if ((p.length == 3) && p[1].equalsIgnoreCase("jugador")) {
                    descJugador(p);
                } else if ((p.length == 3) && p[1].equalsIgnoreCase("avatar")) {
                    descAvatar(p[2]);
                } else if ((p.length == 3) && p[1].equalsIgnoreCase("casilla")) {
                    descCasilla(p[2]);
                } else if ((p.length == 2)) {
                    if (tablero.encontrar_casilla(p[1]) != null) {
                        descCasilla(p[1]);
                    } else {
                        descJugador(new String[]{"describir", "jugador", p[1]});
                    }
                } else
                    System.out.println("Sintaxis: describir <casilla> | describir jugador <nombre> | describir avatar <id>");

                break;

            case "tratos":
                listarTratos();
                break;

            case "eliminar":
                if (p.length != 2) {
                    System.out.println("Sintaxis: eliminar <idTrato>");
                    break;
                }
                try {
                    eliminarTrato(p[1]);
                } catch (TratoNoExisteException | TratoInvalidoException e) {
                    System.out.println(e.getMessage());
                }
                break;

            case "comprar":
                if ((p.length == 2)) {
                    comprar(p[1]);
                } else {
                    System.out.println("Sintaxis: comprar nombre_casilla");
                }
                break;

            case "hipotecar":
                if (p.length == 2) {
                    hipotecar(p[1]);
                } else {
                    System.out.println("Sintaxis: hipotecar <nombre_casilla>");
                }
                break;

            case "deshipotecar":
                if (p.length == 2) {
                    deshipotecar(p[1]);
                } else {
                    System.out.println("Sintaxis: deshipotecar <nombre_casilla>");
                }
                break;

            case "edificar":
                if (p.length == 2) {
                    edificar(p[1]);
                } else {
                    System.out.println("Sintaxis: edificar casa | hotel | piscina | pista_deporte");
                }
                break;

            case "vender":
                if (p.length == 4) {
                    try {
                        int cantidad = Integer.parseInt(p[3]);
                        vender(p[1], p[2], cantidad);
                    } catch (NumberFormatException e) {
                        System.out.println("La cantidad tiene que ser un número, por ejemplo: vender casas Solar5 2");
                    }
                } else {
                    System.out.println("Sintaxis: vender <tipo> <casilla> <cantidad>");
                }
                break;

            case "listar":
                if (p.length < 2) {
                    System.out.println("Uso: listar jugadores|avatares|enventa|edificios");
                    break;
                }
                if (p[1].equalsIgnoreCase("jugadores")) listarJugadores();
                else if (p[1].equalsIgnoreCase("avatares")) listarAvatares();
                else if (p[1].equalsIgnoreCase("enventa")) listarVenta();
                else if (p[1].equalsIgnoreCase("edificios") && p.length == 2) listarEdificios();
                else if (p[1].equalsIgnoreCase("edificios") && p.length == 3) listarEdificiosGrupo(p[2]);
                else System.out.println("Comando no válido.");
                break;

            case "salir":
                if (p.length == 1) {
                    System.exit(0); // Cierra el programa por completo
                } else if (p.length == 2 && (p[1].equalsIgnoreCase("cárcel") || p[1].equalsIgnoreCase("carcel"))) {
                    salirCarcel();
                } else {
                    System.out.println("Sintaxis: salir | salir carcel");
                }
                break;


            case "comandos":
                if (p.length == 2) {
                    ejecutarFichero(p[1]);

                } else {
                    System.out.println("Sintaxis: comandos <fichero>");
                }
                break;

            case "declarar":
                if (p.length == 2 && p[1].equalsIgnoreCase("bancarrota")){declararBancarrota();}
                else{System.out.println("Sintaxis: declarar bancarrota");}
                break;

            case "aceptar":
                if (p.length != 2) {
                    System.out.println("Sintaxis: aceptar <idTrato>");
                    break;
                }
                try {
                    aceptarTrato(p[1]);
                } catch (TratoNoExisteException | TratoInvalidoException e) {
                    System.out.println(e.getMessage()); //muestra el error del trato
                }
                break;

            case "estadisticas":
                if (p.length == 1) {
                    estadisticasGlobales();
                } else if (p.length == 2) {
                    estadisticasJugador(p[1]);
                } else {
                    System.out.println("Sintaxis: estadisticas | estadisticas <jugador>");
                }
                break;

            default:
                System.out.println("Comando no válido");


        }
    }

    /*Método que realiza las acciones asociadas al comando 'describir jugador'.
     * Parámetro: comando introducido
     */
    private void descJugador(String[] partes) {
        for (Jugador j : jugadores) {
            if(j.getNombre().equalsIgnoreCase(partes[2])) {
                System.out.println(j.describir());
                return;
            }

        }
        System.out.println("No existe el jugador " + partes[2]);
    }

    /*Método que realiza las acciones asociadas al comando 'describir avatar'.
     * Parámetro: id del avatar a describir.
     */
    private void descAvatar(String ID) {
        for (Avatar a : avatares) {
            if(a.getId().equalsIgnoreCase(ID)) {
                System.out.println(a.describir());
                return;
            }

        }
        System.out.println("No existe el avatar " + ID);

    }

    /* Método que realiza las acciones asociadas al comando 'describir nombre_casilla'.
     * Parámetros: nombre de la casilla a describir.
     */
    private void descCasilla(String nombre) {
        Casilla c=tablero.encontrar_casilla(nombre);
        if(c == null){
            System.out.println("No existe la casilla " + nombre);
        }else {
            String info = c.toString();
            if (info.equalsIgnoreCase("")) {
                System.out.println("La casilla " + nombre + " no se puede describir");
            } else {
                System.out.println(info);
            }
        }
    }

    //Método que ejecuta todas las acciones relacionadas con el comando 'lanzar dados'.
    private void lanzarDados(int d1, int d2) {
        if (jugadores.size() < 2) {
            System.out.println("Hacen falta al menos 2 jugadores para jugar.");
            return;
        }

        Jugador actual = jugadores.get(turno); //Coge de la lista jugadores al jugador que tiene actualmente el turno.
        if (!solvente) {
            System.out.println("Tienes una deuda pendiente. Hipoteca una propiedad o declara bancarrota.");
            return;
        }
        //comprobación de que no haya tirado ya los dados.
        if (tirado){
            System.out.println("El jugador "+actual.getNombre()+ " ya ha tirado los dados.");
            return;
        }
        partidaIniciada = true;     //primera tirada de dados, ya no se pueden crear jugadores.

        //obtener valor de los dados.
        int valorDado1;
        int valorDado2;

        if (d1 == 0 && d2 == 0) {
            valorDado1 = dado1.hacerTirada(); //llama a la función public int hacerTirada() que devuelve un numero aleatorio del 1 al 6
            valorDado2 = dado2.hacerTirada(); //hace lo mismo
        } else {
            valorDado1 = d1;
            valorDado2 = d2;
        }

        int tirada = valorDado1 + valorDado2; // suma los dos valores y los guarda en tirada
        boolean dobles = valorDado1==valorDado2;
        if (actual.isEnCarcel()){
            if (dobles){
                System.out.println("¡Has sacado dobles! (" +valorDado1+"+"+valorDado2+"). Sales de la carcel gratis.");
                actual.setEnCarcel(false);
            }
            else{
                actual.incrementarTiradasCarcel();
                System.out.println("No has sacado dobles. Turnos en la carcel: "+ actual.getTiradasCarcel());
                if(actual.getTiradasCarcel()==3){
                    if (actual.getFortuna()>=Valor.SALIR_CARCEL){
                        System.out.println("Llevas ya tres turnos en la carcel. Pagas 500.000€ obligatoriamente y sales de la carcel");
                        actual.sumarFortuna(-Valor.SALIR_CARCEL);
                        actual.sumarGastos(Valor.SALIR_CARCEL);
                        actual.registrarPagoTasasImpuesto(Valor.SALIR_CARCEL);
                        actual.setEnCarcel(false);
                    }
                    else{
                        System.out.println("Llevas 3 turnos y no tienes 500.000€ para salir de la cárcel. " + actual.getNombre() + " se declara en bancarrota.");
                        eliminarJugador(actual,banca);
                        return;
                    }

                } else {
                    tirado = true; // Pierde el turno y no se mueve
                    return;
                }
            }
        }

        //logica para los 3 lanzamientos dobles seguidos
        if (dobles){
            lanzamientos++;
            if (lanzamientos==3){
                System.out.println("Has sacado 3 dobles seguidos! Vas directamente a la carcel.");
                actual.encarcelar(tablero.getPosiciones());
                tirado = true;
                System.out.println(tablero);
                return;
            }
        }
        else{
            tirado = true;
        }

        actual.getAvatar().moverAvatar(tablero.getPosiciones(), tirada); //mueve el avatar de Pedro tantas posiciones como haya salido en los dados.

        Casilla casillaActual = actual.getAvatar().getLugar(); // preguntamos después de moverlo en que casilla esta

        if (actual.isEnCarcel()) {          // ha caído en IrCarcel
            System.out.println("El avatar se coloca en la casilla de Cárcel.");
            tirado = true;

        } else {
            evaluarDestino(actual, casillaActual, tirada);

        }
        //repetir tirada en caso de lanzar dobles.
        if (dobles && !actual.isEnCarcel()){
            System.out.println("¡Has sacado dobles! ("+ valorDado1 + "+" + valorDado2 + "). Vuelve a lanzar los dados.");
            tirado = false;//se le permite tirar otra vez
        }
        System.out.println(tablero);

    }

    /*Método que ejecuta todas las acciones realizadas con el comando 'comprar nombre_casilla'.
     * Parámetro: cadena de caracteres con el nombre de la casilla.
     */
    private void comprar(String nombre) {
        if (jugadores.size() < 2) {
            System.out.println("Hacen falta al menos 2 jugadores para jugar.");
            return;
        }
        Jugador actual = jugadores.get(turno);
        Casilla objetivo = tablero.encontrar_casilla(nombre);

        //comprobacion !null
        if (objetivo == null){
            System.out.println("No existe la casilla "+nombre);
            return;
        }
        if (!(objetivo instanceof Propiedad)) {      //solo se compran solares, servicios y transportes
            System.out.println("La casilla " + nombre + " no se puede comprar.");
            return;
        }
        Propiedad propiedad = (Propiedad) objetivo;
        //comprobar que el jugador está en esta casilla
        if (!actual.getAvatar().getLugar().getNombre().equalsIgnoreCase(nombre)){
            System.out.println("No puedes comprar "+nombre+ " porque no estás en ella.");
            return;
        }
        //comprobar que la casilla pertenece a la banca
        if (propiedad.getDuenho()!=banca){
            System.out.println("La casilla "+ nombre+ " no pertenece a la banca");
            return;
        }
        //comprobar si es comprable
        if (actual.getFortuna()<propiedad.valor()){
            System.out.println("No tienes dinero suficiente para comprar "+ nombre);
            return;
        }
        //ejecutar la compra con el método de Propiedad
        try {
            propiedad.comprar(actual);
        } catch (MonopolyException e) {
            System.out.println(e.getMessage());
            return;
        }
        System.out.println("El jugador "+actual.getNombre() + " compra la casilla "+ nombre + " por " + (long) propiedad.valor() + " €. Su fortuna actual es de "+ (long)actual.getFortuna()+ " €.");
    }

    private void hipotecar(String nombre) {
        if (jugadores.size() < 2) {
            System.out.println("Hacen falta al menos 2 jugadores para jugar.");
            return;
        }
        Jugador actual = jugadores.get(turno);
        Casilla objetivo = tablero.encontrar_casilla(nombre);

        if (objetivo == null) {
            System.out.println("No existe la casilla " + nombre + ".");
            return;
        }

        if (!(objetivo instanceof Propiedad)) {
            System.out.println("La casilla " + nombre + " no se puede hipotecar.");
            return;
        }
        Propiedad propiedad = (Propiedad) objetivo;

        if (!propiedad.perteneceAJugador(actual)) {
            System.out.println(actual.getNombre() + " no puede hipotecar " +
                    nombre + ". No es una propiedad que le pertenece.");
            return;
        }

        float cantidad = propiedad.getHipoteca();

        try {
            propiedad.hipotecar();       //Solar comprueba además que no tenga edificios
        } catch (MonopolyException e) {
            System.out.println(e.getMessage());
            return;
        }

        System.out.print(actual.getNombre() + " recibe " +
                (long) cantidad + "€ por la hipoteca de " + nombre + ".");

        if (propiedad instanceof Solar) {
            System.out.println(" No puede recibir alquileres ni edificar en el grupo " +
                    ((Solar) propiedad).getGrupo().getNombreGrupo().toLowerCase() + ".");
        } else {
            System.out.println(" No puede recibir alquileres.");
        }
        reintentarDeuda(actual);
    }

    private void deshipotecar(String nombre) {
        if (jugadores.size() < 2) {
            System.out.println("Hacen falta al menos 2 jugadores para jugar.");
            return;
        }
        Jugador actual = jugadores.get(turno);
        Casilla objetivo = tablero.encontrar_casilla(nombre);

        if (objetivo == null) {
            System.out.println("No existe la casilla " + nombre + ".");
            return;
        }

        if (!(objetivo instanceof Propiedad)) {
            System.out.println("La casilla " + nombre + " no se puede deshipotecar.");
            return;
        }
        Propiedad propiedad = (Propiedad) objetivo;

        if (!propiedad.perteneceAJugador(actual)) {
            System.out.println(actual.getNombre() + " no puede deshipotecar " +
                    nombre + ". No es una propiedad que le pertenece.");
            return;
        }

        float cantidad = propiedad.getHipoteca();

        try {
            propiedad.deshipotecar();    //comprueba que esté hipotecada y que haya dinero
        } catch (MonopolyException e) {
            System.out.println(e.getMessage());
            return;
        }

        System.out.print(actual.getNombre() + " paga " +
                (long) cantidad + "€ por deshipotecar " + nombre + ".");

        if (propiedad instanceof Solar) {
            System.out.println(" Ahora puede recibir alquileres y edificar en el grupo " +
                    ((Solar) propiedad).getGrupo().getNombreGrupo().toLowerCase() + ".");
        } else {
            System.out.println(" Ahora puede recibir alquileres.");
        }
    }

    private void estadisticasJugador(String nombre) {

        for (Jugador j : jugadores) {

            if (j.getNombre().equalsIgnoreCase(nombre)) {
                System.out.println(j.mostrarEstadisticas());
                return;
            }
        }

        System.out.println("No existe el jugador " + nombre + ".");
    }

    private void estadisticasGlobales() {

        if (jugadores.isEmpty()) {
            System.out.println("No hay jugadores.");
            return;
        }

        Casilla rentable = tablero.casillaMasRentable();
        Grupo grupoRentable = tablero.grupoMasRentable();
        Casilla frecuentada = tablero.casillaMasFrecuentada();
        Jugador masVueltas = tablero.jugadorMasVueltas(jugadores);
        Jugador enCabeza = tablero.jugadorEnCabeza(jugadores);

        System.out.println("{");
        System.out.println("casillaMasRentable: " + (rentable == null ? "-" : rentable.getNombre()) + ",");
        System.out.println("grupoMasRentable: " + (grupoRentable == null ? "-" : grupoRentable.getNombreGrupo()) + ",");
        System.out.println("casillaMasFrecuentada: " + (frecuentada == null ? "-" : frecuentada.getNombre()) + ",");
        System.out.println("jugadorMasVueltas: " + (masVueltas == null ? "-" : masVueltas.getNombre()) + ",");
        System.out.println("jugadorEnCabeza: " + (enCabeza == null ? "-" : enCabeza.getNombre()));
        System.out.println("}");
    }

    // Método que ejecuta el comando 'edificar <tipo>'.
    private void edificar(String tipo) {
        if (jugadores.size() < 2) {
            System.out.println("Hacen falta al menos 2 jugadores para jugar.");
            return;
        }
        Jugador actual = jugadores.get(turno);
        Casilla casillaActual = actual.getAvatar().getLugar();
        if (!(casillaActual instanceof Solar)) {
            System.out.println("No se puede edificar en esta casilla.");
            return;
        }
        Solar solar = (Solar) casillaActual;
        if (!solar.perteneceAJugador(actual)) {
            System.out.println("La casilla " + solar.getNombre() + " no pertenece a " + actual.getNombre());
            return;
        }
        try {
            solar.edificar(tipo);
        } catch (MonopolyException e) {
            System.out.println(e.getMessage());
        }
    }

    //Método que ejecuta todas las acciones relacionadas con el comando 'salir carcel'.
    private void salirCarcel() {
        if (jugadores.size() < 2) {
            System.out.println("Hacen falta al menos 2 jugadores para jugar.");
            return;
        }
        Jugador actual = jugadores.get(turno);
        //comprobacion de que esté en la carcel actualmente
        if (!actual.isEnCarcel()){
            System.out.println("El jugador "+ actual.getNombre()+ " no se encuentra en la carcel.");
            return;
        }
        if(tirado){
            System.out.println("El jugador "+ actual.getNombre()+ " ya ha tirado los dados.");
            return;
        }
        if(actual.getFortuna()<Valor.SALIR_CARCEL){
            System.out.println("El jugador " + actual.getNombre()+" no tiene el dinero necesario para salir de la carcel.");
            return;
        }
        actual.sumarFortuna(-Valor.SALIR_CARCEL);
        actual.sumarGastos(Valor.SALIR_CARCEL);
        actual.registrarPagoTasasImpuesto(Valor.SALIR_CARCEL);
        actual.setEnCarcel(false);
        System.out.println("El jugador "+ actual.getNombre()+" sale de la carcel. Puede lanzar los dados.");

    }

    // Método que realiza las acciones asociadas al comando 'listar enventa'.
    private void listarVenta() {
        for (ArrayList<Casilla> lado : tablero.getPosiciones()) {
            for (Casilla c : lado) {
                if (c instanceof Propiedad && ((Propiedad) c).getDuenho() == banca) {
                    System.out.println(((Propiedad) c).casEnVenta());
                }
            }
        }
    }

    //metodo privado para mostrar el jugador actual

    private void mostrarJugadorActual() {
        if (jugadores.isEmpty()) {
            System.out.println("No hay jugadores");
            return;
        }
        Jugador j = jugadores.get(turno);
        System.out.println("{\n  nombre: " + j.getNombre() +
                ",\n  avatar: " + j.getAvatar().getId() + "\n}");
    }

    // Método que realiza las acciones asociadas al comando 'listar jugadores'.
    private void listarJugadores() {
        if (jugadores.isEmpty()){
            System.out.println("No hay jugadores");
        }else {
            for (Jugador j : jugadores) {
                System.out.println(j.describir());
            }
        }
    }

    // Método que realiza las acciones asociadas al comando 'listar avatares'.
    private void listarAvatares() {
        if (avatares.isEmpty()){
            System.out.println("No hay avatares");
        }else {
            for (Avatar a : avatares) {
                System.out.println(a.describir());
            }
        }
    }

    // Método que realiza las acciones asociadas al comando 'acabar turno'.
    private void acabarTurno() {
        if (jugadores.size() < 2) {
            System.out.println("Hacen falta al menos 2 jugadores para jugar.");
            return;
        }
        if (!solvente) {
            System.out.println("No puedes acabar el turno con una deuda pendiente. Hipoteca una propiedad o declara bancarrota.");
            return;
        }
        if (!tirado) {
            System.out.println("No puedes acabar el turno sin lanzar los dados.");
            return;
        }
        //pasarle el turno al siguiente jugador
        turno = (turno + 1) % jugadores.size();
        //preparar el siguiente turno
        tirado = false;
        lanzamientos = 0;

        Jugador actual = jugadores.get(turno);
        System.out.println("El jugador actual es "+ actual.getNombre());
    }


    //Metodo para leer y ejecutar comandos desde un .txt
    private void ejecutarFichero(String fichero) {
        try {
            File archivo = new File(fichero);
            Scanner lector = new Scanner(archivo);

            while (lector.hasNextLine()) {
                String linea = lector.nextLine().trim();
                if (!linea.isEmpty()) {
                    System.out.println("$> " + linea);      //se imprime para que se vea qué está  haciendo el script
                    analizarComando(linea);
                }
            }
            lector.close();
        } catch (FileNotFoundException e) {
            System.out.println("Error: No se ha encontrado el archivo '" + fichero + "'.");
        }
    }


    //metodo para sacar una carta del mazo.
    private void elegirCarta(Jugador jugadorActual, String tipo){
        Carta carta;
        if(tipo.equalsIgnoreCase("suerte")){
            carta = mazoSuerte.get(contSuerte);
            contSuerte = (contSuerte+1)%mazoSuerte.size();
        }
        else if (tipo.equalsIgnoreCase("comunidad")) {
            carta = mazoComunidad.get(contComunidad);
            contComunidad = (contComunidad+1) % mazoComunidad.size();
        }
        else {
            System.out.println("Tipo de carta no válido ("+tipo+").");
            return;
        }

        //mostrar por pantalla.
        System.out.println(jugadorActual.getNombre() + ", elige una carta: "+ carta.getNumero()+".");
        System.out.println("Acción: "+carta.getDescripcion());
        ejecutarCarta(carta,jugadorActual);
    }

    private void ejecutarCarta(Carta carta, Jugador jugador){
        String tipo = carta.getTipo();
        if (tipo.equalsIgnoreCase("suerte")){
            switch (carta.getNumero()){
                case 1: //avanza a solar19
                    moverAcasilla(jugador,tablero.encontrar_casilla("Solar19"),true);
                    break;

                case 2: //carcel
                    jugador.encarcelar(tablero.getPosiciones());
                    tirado = true;
                    System.out.println("El jugador "+ jugador.getNombre()+ " va directamente a la cárcel sin pasar por la salida");
                    break;

                case 3: //recibe 1.000.000€
                    jugador.registrarPremioInversionOBote(1000000);
                    jugador.sumarFortuna(1000000);
                    System.out.println(jugador.getNombre() + " recibe 1000000€.");
                    break;

                case 4: //paga 250.000€ a cada jugador
                    float total = 250000*(jugadores.size()-1);      //calcula el total a pagar;
                    if (jugador.getFortuna()<total){
                        registrarDeuda(total, null,"tasa",null);

                    }
                    else{
                        for (Jugador acreedor : jugadores){
                            if (acreedor!=jugador){
                                pagar(jugador, 250000, acreedor,"tasa");
                            }
                        }
                    }
                    break;

                case 5: //retrocede 3 casillas
                    int posactual = jugador.getAvatar().getLugar().getPosicion();
                    int nueva = (posactual - 1 - 3 + 40) % 40 + 1;      //+40 para que no haya numeros negativos
                    moverAcasilla(jugador, tablero.obtenerCasilla(nueva),false);    //al retroceder, no cobra salida.
                    break;

                case 6: //paga 150.000€
                    pagar(jugador, 150000,banca, "tasa");
                    break;

                case 7: //transporte más cercano
                    transporteMasCercano(jugador);
                    break;

                default:
                    System.out.println("Carta de suerte no válida.");
            }
        }
        else if (tipo.equalsIgnoreCase("comunidad")){
            switch(carta.getNumero()){
                case 1: //paga 500.000
                    pagar(jugador,500000,banca,"tasa");
                    break;

                case 2: //carcel
                    jugador.encarcelar(tablero.getPosiciones());
                    tirado = true;
                    System.out.println("El jugador "+ jugador.getNombre()+ " va directamente a la cárcel sin pasar por la salida");
                    break;

                case 3: //ir a salida
                    moverAcasilla(jugador, tablero.encontrar_casilla("Salida"),true);
                    break;

                case 4: //cobra 500.000€
                    jugador.sumarFortuna(500000);
                    jugador.registrarPremioInversionOBote(500000);
                    System.out.println(jugador.getNombre() + " recibe 500000€.");
                    break;

                case 5: //retrocede hasta solar1
                    moverAcasilla(jugador,tablero.encontrar_casilla("Solar1"),false);
                    break;

                case 6: //ve a solar20
                    moverAcasilla(jugador,tablero.encontrar_casilla("Solar20"),true);
                    break;

                default:
                    System.out.println("Carta de comunidad no válida.");
            }
        }
        else {
            System.out.println("Tipo de carta no válido ("+tipo+").");
            return;
        }
    }

    private boolean pagar(Jugador deudor,float cantidad, Jugador acreedor, String concepto){
        if (deudor.getFortuna()<cantidad){
            registrarDeuda(cantidad,acreedor,concepto,null);
            return false;
        }
        else {
            deudor.sumarGastos(cantidad);
            deudor.sumarFortuna(-cantidad);
            if (acreedor != banca) {
                acreedor.sumarFortuna(cantidad);
            }
            else {
                sumarAlBote(cantidad);
            }
            if (concepto.equalsIgnoreCase("tasa")) {
                deudor.registrarPagoTasasImpuesto(cantidad);
            } else if (concepto.equalsIgnoreCase("alquiler")) {
                deudor.registrarPagoAlquiler(cantidad);
                acreedor.registrarCobroAlquiler(cantidad);
            }
            System.out.println(deudor.getNombre() + " paga " + (long) cantidad + "€ a " + acreedor.getNombre() + ".");
            return true;
        }
    }

    //mueve al jugador a la casilla deseada, y le paga en funcion de si pasa por la salida y si cobrarSalida es true.
    private void moverAcasilla(Jugador jugador, Casilla destino, boolean cobraSalida){
        Avatar av = jugador.getAvatar();
        Casilla origen = av.getLugar();

        if (cobraSalida && destino.getPosicion()<origen.getPosicion()){
            jugador.sumarFortuna(Valor.SUMA_VUELTA);
            jugador.sumarVueltas();
            jugador.registrarPasoSalida(Valor.SUMA_VUELTA);
            System.out.println("El jugador " + jugador.getNombre() + " pasa por la Salida y recibe 2000000€.");
        }
        origen.eliminarAvatar(av);
        av.setLugar(destino);
        destino.anhadirAvatar(av);
        System.out.println(jugador.getNombre()+" se mueve hasta la casilla "+destino.getNombre()+ ".");

        evaluarDestino(jugador,destino, 0);
    }

    private void evaluarDestino(Jugador jugador, Casilla destino, int tirada){
        destino.incrementarVisitas();
        String concepto = "alquiler";
        if (destino instanceof Suerte) {
            elegirCarta(jugador, "suerte");
            return;
        }
        if (destino instanceof CajaComunidad) {
            elegirCarta(jugador, "comunidad");
            return;
        }
        //polimorfismo: cada tipo de casilla hace lo suyo en evaluarCasilla
        solvente = destino.evaluarCasilla(jugador, banca, tirada);
        if (!solvente) {
            float cantidad = 0;
            Jugador acreedor = banca;
            if (destino instanceof Propiedad) {
                Propiedad propiedad = (Propiedad) destino;
                cantidad = propiedad.calcularAlquiler(tirada);
                acreedor = propiedad.getDuenho();
            } else if (destino instanceof Impuesto) {
                cantidad = ((Impuesto) destino).getImpuesto();
                concepto = "tasa";
            }
            registrarDeuda(cantidad, acreedor,concepto,destino);
        } else if (destino instanceof Impuesto) {
            sumarAlBote(((Impuesto) destino).getImpuesto());
        }
    }

    //Suma una cantidad al bote del Parking.
    private void sumarAlBote(float cantidad) {
        Casilla parking = tablero.encontrar_casilla("Parking");
        if (parking instanceof Parking) {
            ((Parking) parking).sumarValor(cantidad);
        }
    }

    private void transporteMasCercano(Jugador jugador){

        int pos = jugador.getAvatar().getLugar().getPosicion();
        Transporte destino = null;
        //bucle para encontrar la casilla de transporte más cercana
        for (int i=0;i<40 && destino == null; i++){
            Casilla c = tablero.obtenerCasilla((pos + i -1)%40 +1);
            if (c instanceof Transporte){destino = (Transporte) c;}
        }
        //movimiento manual, sin evaluarDestino porque el alquiler es el doble
        Avatar av = jugador.getAvatar();
        Casilla inicial = av.getLugar();
        if (destino.getPosicion() < inicial.getPosicion()) {
            jugador.sumarFortuna(Valor.SUMA_VUELTA);
            jugador.sumarVueltas();
            jugador.registrarPasoSalida(Valor.SUMA_VUELTA);
            System.out.println("El jugador " + jugador.getNombre() + " pasa por la Salida y recibe 2000000€.");
        }

        inicial.eliminarAvatar(av);
        av.setLugar(destino);
        destino.anhadirAvatar(av);
        destino.incrementarVisitas();
        System.out.println("El avatar " + av.getId() + " avanza hasta " + destino.getNombre() + ".");

        //si se cae en transporte y tiene dueño, se paga el doble de lo indicado.
        Float alquiler = 2.f* 250000;
        Jugador duenho = destino.getDuenho();
        if (duenho==banca){
            System.out.println("La casilla "+ destino.getNombre()+ " no tiene dueño, puedes comprarla con: comprar "+destino.getNombre());
        }
        else if (duenho != jugador && !destino.estaHipotecada()) {
            if (pagar(jugador, alquiler, duenho, "alquiler")) {
                destino.sumarRentabilidad(alquiler);
            }else {
                casillaDeuda = destino;
            }
        }
    }


    private void declararBancarrota() {

        if (jugadores.size() < 2) {
            System.out.println("Hacen falta al menos 2 jugadores para jugar.");
            return;
        }

        if (solvente) {
            System.out.println("No puedes declararte en bancarrota: no tienes ninguna deuda pendiente.");
            return;
        }

        Jugador actual = jugadores.get(turno);

        Jugador acreedor = acreedorPendiente;

        // Caso especial de deuda a varios jugadores
        if (acreedor == null) {
            acreedor = banca;
        }

        eliminarJugador(actual, acreedor);

        deudaPendiente = 0;
        acreedorPendiente = null;
        conceptoPendiente = null;
        casillaDeuda = null;
        solvente = true;
    }

    private void eliminarJugador(Jugador quebrado, Jugador acreedor){
        System.out.println("El jugador " + quebrado.getNombre() + " se declara en bancarrota. " + "Sus propiedades pasan a " + acreedor.getNombre() + ".");

        quebrado.declararBancarrota(acreedor, banca);
        avatares.remove(quebrado.getAvatar());

        int indice = jugadores.indexOf(quebrado);
        jugadores.remove(quebrado);
        if (indice < turno) turno--;             // por si no fuera el jugador actual
        if (turno >= jugadores.size()) turno = 0;

        //preparar el turno del siguiente.
        tirado = false;
        lanzamientos = 0;

        if (jugadores.size() == 1) {
            System.out.println("¡" + jugadores.get(0).getNombre() + " gana la partida!");
        } else {
            System.out.println("El jugador actual es " + jugadores.get(turno).getNombre());
        }
    }

    private void reintentarDeuda(Jugador j) {

        if (solvente || deudaPendiente <= 0) {
            return;
        }

        if (j.getFortuna() < deudaPendiente) {
            System.out.println("Aún no tienes dinero suficiente para pagar " +
                    (long) deudaPendiente + "€.");
            return;
        }

        float cantidad = deudaPendiente;
        Jugador acreedor = acreedorPendiente;
        String concepto = conceptoPendiente;
        Casilla casilla = casillaDeuda;

        deudaPendiente = 0;
        acreedorPendiente = null;
        conceptoPendiente = null;
        casillaDeuda = null;
        solvente = true;

        // Carta 4: pagar a todos
        if (acreedor == null) {

            float parte = cantidad / (jugadores.size() - 1);

            for (Jugador otro : jugadores) {
                if (otro != j) {
                    pagar(j, parte, otro, concepto);
                }
            }

        } else {

            pagar(j, cantidad, acreedor, concepto);

            // Si era alquiler pendiente, registramos la rentabilidad
            if (concepto.equalsIgnoreCase("alquiler") && casilla instanceof Propiedad) {
                //en un Solar, sumarRentabilidad también suma al grupo
                ((Propiedad) casilla).sumarRentabilidad(cantidad);
            }
        }
    }



    // Convierte el tipo que escribe el usuario
    private String tipoSingular(String tipo) {
        if (tipo.equalsIgnoreCase("casa") || tipo.equalsIgnoreCase("casas")) {
            return "casa";
        } else if (tipo.equalsIgnoreCase("hotel") || tipo.equalsIgnoreCase("hoteles")) {
            return "hotel";
        } else if (tipo.equalsIgnoreCase("piscina") || tipo.equalsIgnoreCase("piscinas")) {
            return "piscina";
        } else if (tipo.equalsIgnoreCase("pista_deporte") || tipo.equalsIgnoreCase("pistas_deporte")) {
            return "pista_deporte";
        }
        return tipo;
    }

    // Método que ejecuta el comando 'vender <tipo> <casilla> <cantidad>'.
    private void vender(String tipo, String nombreCasilla, int cantidad) {
        if (jugadores.size() < 2) {
            System.out.println("Hacen falta al menos 2 jugadores para jugar.");
            return;
        }
        Jugador actual = jugadores.get(turno);
        Casilla casilla = tablero.encontrar_casilla(nombreCasilla);

        if (casilla == null) {
            System.out.println("No existe la casilla " + nombreCasilla);
            return;
        }
        if (!(casilla instanceof Solar)) {
            System.out.println("En " + nombreCasilla + " no hay edificios que vender.");
            return;
        }
        Solar solar = (Solar) casilla;
        if (!solar.perteneceAJugador(actual)) {
            System.out.println("No se pueden vender " + tipo + " en " + solar.getNombre() +
                    ". Esta propiedad no pertenece a " + actual.getNombre() + ".");
            return;
        }
        try {
            solar.venderEdificio(tipoSingular(tipo), cantidad);
        } catch (MonopolyException e) {
            System.out.println(e.getMessage());
            return;
        }
        reintentarDeuda(actual);
    }

    // Método que realiza las acciones asociadas al comando 'listar edificios'.
    private void listarEdificios() {
        boolean hayEdificios = false;

        for (ArrayList<Casilla> lado : tablero.getPosiciones()) {
            for (Casilla c : lado) {
                if (!(c instanceof Solar)) continue;     //solo los solares tienen edificios
                for (Edificio e : ((Solar) c).getEdificios()) {
                    System.out.println(e.infoEdificio());
                    hayEdificios = true;
                }
            }
        }

        if (!hayEdificios) {
            System.out.println("No hay edificios construidos.");
        }
    }

    // Método que realiza las acciones asociadas al comando 'listar edificios <color>'.
    private void listarEdificiosGrupo(String color) {
        boolean existeGrupo = false;
        boolean puedeCasa = false, puedeHotel = false, puedePiscina = false, puedePista = false;
        boolean hayHipoteca = false;

        for (ArrayList<Casilla> lado : tablero.getPosiciones()) {
            for (Casilla casilla : lado) {
                if (!(casilla instanceof Solar)) continue;
                Solar c = (Solar) casilla;
                if (c.getGrupo().getNombreGrupo().equalsIgnoreCase(color)) {
                    existeGrupo = true;
                    if (c.estaHipotecada()) hayHipoteca = true;
                    System.out.println(c.infoEdificiosCasilla());

                    // ¿Qué se podría construir todavía en esta casilla?
                    if (c.contarEdificios("hotel") == 0 && c.contarEdificios("casa") < 4) puedeCasa = true;
                    if (c.contarEdificios("hotel") == 0) puedeHotel = true;
                    if (c.contarEdificios("piscina") == 0) puedePiscina = true;
                    if (c.contarEdificios("pista_deporte") == 0) puedePista = true;
                }
            }
        }

        if (!existeGrupo) {
            System.out.println("No existe el grupo " + color + ".");
            return;
        }

        if (hayHipoteca) {
            System.out.println("No se puede edificar en el grupo " + color + " porque hay una propiedad hipotecada.");
            return;
        }

        String sePuede = "";
        if (puedeCasa) sePuede += "casas, ";
        if (puedeHotel) sePuede += "hoteles, ";
        if (puedePiscina) sePuede += "piscinas, ";
        if (puedePista) sePuede += "pistas de deporte, ";

        if (sePuede.isEmpty()) {
            System.out.println("Ya no se puede edificar nada más en este grupo.");
        } else {
            // quitamos la última ", "
            System.out.println("Aún se puede edificar: " + sePuede.substring(0, sePuede.length() - 2) + ".");
        }
    }

    private void registrarDeuda(float cantidad, Jugador acreedor,String concepto, Casilla casilla) {

        solvente = false;
        deudaPendiente = cantidad;
        acreedorPendiente = acreedor;
        conceptoPendiente = concepto;
        casillaDeuda = casilla;

        System.out.println("No tienes dinero suficiente. Debes hipotecar alguna propiedad o declararte en bancarrota.");
    }

    //proponer un trato a otro jugador
    private void proponerTrato(String comando) throws TratoInvalidoException {
        //si solo hay un jugador no hay con quien tratar
        if (jugadores.size() < 2) {
            throw new TratoInvalidoException("Hacen falta al menos 2 jugadores para jugar.");
        }
        Jugador actual = jugadores.get(turno); //el que propone es el del turno

        //busco los dos puntos para separar el nombre
        int dosPuntos = comando.indexOf(':');
        if (dosPuntos == -1) {
            throw new TratoInvalidoException("Sintaxis: trato <jugador>: cambiar (<a>, <b>)");
        }

        //nombre del otro jugador
        String nombre = comando.substring(5, dosPuntos).trim();

        //busco al receptor
        Jugador receptor = null;
        for (Jugador j : jugadores) {
            if (j.getNombre().equalsIgnoreCase(nombre)) {
                receptor = j;
                break;
            }
        }
        if (receptor == null) { //no existe
            throw new TratoInvalidoException("No existe el jugador " + nombre + ".");
        }
        if (receptor == actual) { //no puede ser uno mismo
            throw new TratoInvalidoException("No puedes proponerte un trato a ti mismo.");
        }


        //saco lo que va entre parentesis
        int abre = comando.indexOf('(');
        int cierra = comando.lastIndexOf(')');
        if (abre == -1 || cierra == -1 || cierra < abre) { //formato mal
            throw new TratoInvalidoException("Formato incorrecto. Uso: trato <jugador>: cambiar (<algo>, <algo>)");
        }
        String dentro = comando.substring(abre + 1, cierra);

        //separo lo que doy y lo que pido
        String[] partes = dentro.split(",");
        if (partes.length != 2) {
            throw new TratoInvalidoException("Hay que indicar dos cosas separadas por coma.");
        }
        String loQueDoy = partes[0].trim();
        String loQuePido = partes[1].trim();

        //cada lado puede ser propiedad o dinero
        Propiedad propiedadDa = null;
        float dineroDa = 0;
        Propiedad propiedadPide = null;
        float dineroPide = 0;

        //lo que doy
        if (esNumero(loQueDoy)) {
            dineroDa = Float.parseFloat(loQueDoy);
        } else {
            Casilla c = tablero.encontrar_casilla(loQueDoy);
            if (!(c instanceof Propiedad)) { //no existe o no se puede comprar
                throw new TratoInvalidoException("No existe la propiedad " + loQueDoy + ".");
            }
            propiedadDa = (Propiedad) c;
            if (propiedadDa.getDuenho() != actual) { //tiene que ser mia
                throw new TratoInvalidoException("No puedes ofrecer " + loQueDoy + " porque no te pertenece.");
            }
        }

        //lo que pido
        if (esNumero(loQuePido)) {
            dineroPide = Float.parseFloat(loQuePido);
        } else {
            Casilla c2 = tablero.encontrar_casilla(loQuePido);
            if (!(c2 instanceof Propiedad)) {
                throw new TratoInvalidoException("No existe la propiedad " + loQuePido + ".");
            }
            propiedadPide = (Propiedad) c2;
            if (propiedadPide.getDuenho() != receptor) { //tiene que ser del otro
                throw new TratoInvalidoException(receptor.getNombre() + " no es dueño de " + loQuePido + ".");
            }
        }

        //dinero por dinero no vale
        if (propiedadDa == null && propiedadPide == null) {
            throw new TratoInvalidoException("Un trato no puede ser solo dinero por dinero.");
        }
        //nada de dinero negativo
        if (dineroDa < 0 || dineroPide < 0) {
            throw new TratoInvalidoException("El dinero no puede ser negativo.");
        }

        //creo el trato y lo guardo
        Trato trato = new Trato(actual, receptor, propiedadDa, dineroDa, propiedadPide, dineroPide);
        tratos.add(trato);
        System.out.println(receptor.getNombre() + ", ¿te doy " + loQueDoy + " y tú me das " + loQuePido + "?");
    }

    //mira si el texto es un numero
    private boolean esNumero(String texto) {
        try {
            Float.parseFloat(texto);
            return true;
        } catch (NumberFormatException e) { //no es numero
            return false;
        }
    }

    //aceptar un trato que me propusieron
    private void aceptarTrato(String id) throws TratoNoExisteException, TratoInvalidoException {
        Jugador actual = jugadores.get(turno);

        //busco el trato por su id
        Trato trato = null;
        for (Trato t : tratos) {
            if (t.getId().equalsIgnoreCase(id)) {
                trato = t;
                break;
            }
        }
        if (trato == null) {
            throw new TratoNoExisteException("No existe el trato " + id + ".");
        }
        //solo lo puede aceptar a quien se lo propusieron
        if (trato.getJugadorRecibe() != actual) {
            throw new TratoInvalidoException("Ese trato no es para ti.");
        }

        Jugador propone = trato.getJugadorPropone();

        //el que propone tiene que seguir teniendo lo que ofrece
        if (trato.getOferta() != null && trato.getOferta().getDuenho() != propone) {
            throw new TratoInvalidoException(propone.getNombre() + " ya no tiene " + trato.getOferta().getNombre() + ".");
        }
        if (propone.getFortuna() < trato.getDineroOferta()) {
            throw new TratoInvalidoException(propone.getNombre() + " no tiene dinero suficiente.");
        }

        //yo tengo que seguir teniendo lo que me piden
        if (trato.getDemanda() != null && trato.getDemanda().getDuenho() != actual) {
            throw new TratoInvalidoException("Ya no tienes " + trato.getDemanda().getNombre() + ".");
        }
        if (actual.getFortuna() < trato.getDineroDemanda()) {
            throw new TratoInvalidoException("No tienes dinero suficiente.");
        }

        //la propiedad que ofrece pasa a mi
        if (trato.getOferta() != null) {
            Propiedad p = trato.getOferta();
            propone.eliminarPropiedad(p);
            actual.anhadirPropiedad(p);
            p.setDuenho(actual);
        }
        //la propiedad que pide pasa a el
        if (trato.getDemanda() != null) {
            Propiedad p2 = trato.getDemanda();
            actual.eliminarPropiedad(p2);
            propone.anhadirPropiedad(p2);
            p2.setDuenho(propone);
        }

        //el dinero
        propone.sumarFortuna(-trato.getDineroOferta());
        actual.sumarFortuna(trato.getDineroOferta());
        actual.sumarFortuna(-trato.getDineroDemanda());
        propone.sumarFortuna(trato.getDineroDemanda());

        //el trato ya esta hecho, lo quito
        tratos.remove(trato);
        System.out.println("Se ha aceptado el trato " + trato.getId() + ".");
    }

    //listar los tratos que me han propuesto
    private void listarTratos() {
        Jugador actual = jugadores.get(turno);
        boolean hay = false;
        for (Trato t : tratos) {
            if (t.getJugadorRecibe() == actual) {
                System.out.println(t); //usa el toString de Trato
                hay = true;
            }
        }
        if (!hay) {
            System.out.println("No tienes tratos pendientes.");
        }
    }

    //eliminar un trato que propuse yo
    private void eliminarTrato(String id) throws TratoNoExisteException, TratoInvalidoException {
        Jugador actual = jugadores.get(turno);

        Trato trato = null;
        for (Trato t : tratos) {
            if (t.getId().equalsIgnoreCase(id)) {
                trato = t;
                break;
            }
        }
        if (trato == null) {
            throw new TratoNoExisteException("No existe el trato " + id + ".");
        }
        //solo puede borrarlo quien lo propuso
        if (trato.getJugadorPropone() != actual) {
            throw new TratoInvalidoException("Solo puedes eliminar tratos que hayas propuesto tú.");
        }
        tratos.remove(trato);
        System.out.println("Se ha eliminado el " + trato.getId() + ".");
    }


}

