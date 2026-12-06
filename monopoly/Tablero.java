package monopoly;

import partida.*;
import java.util.ArrayList;
import monopoly.casillas.*;
import monopoly.edificios.Edificio;
import java.util.HashMap;


public class Tablero {
    //Atributos.
    private ArrayList<ArrayList<Casilla>> posiciones; //Posiciones del tablero: se define como un arraylist de arraylists de casillas (uno por cada lado del tablero).
    private HashMap<String, Grupo> grupos; //Grupos del tablero, almacenados como un HashMap con clave String (será el color del grupo).
    private Jugador banca; //Un jugador que será la banca.

    //Constructor: únicamente le pasamos el jugador banca (que se creará desde el menú).
    public Tablero(Jugador banca) {
        this.banca = banca;
        this.posiciones = new ArrayList<>();
        this.grupos = new HashMap<>();
        this.generarCasillas();
        this.generarGrupos();
        this.asignarValoresSolares();
    }


    //Método para crear todas las casillas del tablero. Formado a su vez por cuatro métodos (1/lado).
    private void generarCasillas() {
        this.insertarLadoSur();
        this.insertarLadoOeste();
        this.insertarLadoNorte();
        this.insertarLadoEste();
    }

    //Método para insertar las casillas del lado norte.
    private void insertarLadoNorte() {
        ArrayList<Casilla> lado = new ArrayList<>();

        lado.add(new Parking("Parking", 21));
        lado.add(new Solar("Solar12", 22, 2200000, banca));
        lado.add(new Suerte("Suerte", 23));
        lado.add(new Solar("Solar13", 24, 2200000, banca));
        lado.add(new Solar("Solar14", 25, 2400000, banca));
        lado.add(new Transporte("Trans3", 26, 500000, banca));
        lado.add(new Solar("Solar15", 27, 2600000, banca));
        lado.add(new Solar("Solar16", 28, 2600000, banca));
        lado.add(new Servicio("Serv2", 29, 500000, banca));
        lado.add(new Solar("Solar17", 30, 2800000, banca));

        posiciones.add(lado);
    }

    //Método para insertar las casillas del lado sur.
    private void insertarLadoSur() {
        ArrayList<Casilla> lado = new ArrayList<>();

        lado.add(new Especial("Salida", 1));
        lado.add(new Solar("Solar1", 2, 600000, banca));
        lado.add(new CajaComunidad("Caja", 3));
        lado.add(new Solar("Solar2", 4, 600000, banca));
        lado.add(new Impuesto("Imp1", 5, 2000000));
        lado.add(new Transporte("Trans1", 6, 500000, banca));
        lado.add(new Solar("Solar3", 7, 1000000, banca));
        lado.add(new Suerte("Suerte", 8));
        lado.add(new Solar("Solar4", 9, 1000000, banca));
        lado.add(new Solar("Solar5", 10, 1200000, banca));

        posiciones.add(lado);
    }

    //Método que inserta casillas del lado oeste.
    private void insertarLadoOeste() {
        ArrayList<Casilla> lado = new ArrayList<>();

        lado.add(new Especial("Carcel", 11));
        lado.add(new Solar("Solar6", 12, 1400000, banca));
        lado.add(new Servicio("Serv1", 13, 500000, banca));
        lado.add(new Solar("Solar7", 14, 1400000, banca));
        lado.add(new Solar("Solar8", 15, 1600000, banca));
        lado.add(new Transporte("Trans2", 16, 500000, banca));
        lado.add(new Solar("Solar9", 17, 1800000, banca));
        lado.add(new CajaComunidad("Caja", 18));
        lado.add(new Solar("Solar10", 19, 1800000, banca));
        lado.add(new Solar("Solar11", 20, 2200000, banca));

        posiciones.add(lado);
    }

    //Método que inserta las casillas del lado este.
    private void insertarLadoEste() {
        ArrayList<Casilla> lado = new ArrayList<>();

        lado.add(new Especial("IrCarcel", 31));
        lado.add(new Solar("Solar18", 32, 3000000, banca));
        lado.add(new Solar("Solar19", 33, 3000000, banca));
        lado.add(new CajaComunidad("Caja", 34));
        lado.add(new Solar("Solar20", 35, 3200000, banca));
        lado.add(new Transporte("Trans4", 36, 500000, banca));
        lado.add(new Suerte("Suerte", 37));
        lado.add(new Solar("Solar21", 38, 3500000, banca));
        lado.add(new Impuesto("Imp2", 39, 2000000));
        lado.add(new Solar("Solar22", 40, 4000000, banca));

        posiciones.add(lado);
    }

    //Para imprimir el tablero, modificamos el método toString().
    @Override
    public String toString() {
        //1. Calculamos el ancho de casilla: el texto más largo (nombre + avatares) de todo el tablero
        int ancho = 0;
        for (ArrayList<Casilla> lado : posiciones) {
            for (Casilla c : lado) {
                ancho = Math.max(ancho, textoCasilla(c).length());
            }
        }

        StringBuilder sb = new StringBuilder();
        int anchoFila = 11 * (ancho + 1) + 1;          //11 casillas de (ancho + '|') + el '|' final
        String hueco = " ".repeat(9 * (ancho + 1) - 1); //espacio vacío del centro del tablero

        //2. Línea superior
        sb.append("_".repeat(anchoFila)).append("\n");

        //3. Fila de arriba (lado norte + IrCarcel): posiciones 21 a 31
        for (int pos = 21; pos <= 31; pos++) {
            sb.append(pintarCasilla(obtenerCasilla(pos), ancho));
        }
        sb.append("|\n");

        //4. Filas centrales: izquierda lado oeste (20 -> 12), derecha lado este (32 -> 40)
        for (int i = 0; i < 9; i++) {
            sb.append(pintarCasilla(obtenerCasilla(20 - i), ancho)).append("|");
            if (i == 8) {
                sb.append("_".repeat(hueco.length())); //cerramos el cuadrado interior
            } else {
                sb.append(hueco);
            }
            sb.append(pintarCasilla(obtenerCasilla(32 + i), ancho)).append("|\n");
        }

        //5. Fila de abajo (Cárcel + lado sur): posiciones 11 a 1
        for (int pos = 11; pos >= 1; pos--) {
            sb.append(pintarCasilla(obtenerCasilla(pos), ancho));
        }
        sb.append("|\n");

        return sb.toString();
    }

    //Texto "plano" de una casilla (sin colores): nombre + avatares, p.ej. "Solar9 &H&J".
    private String textoCasilla(Casilla c) {
        StringBuilder texto = new StringBuilder(c.getNombre());
        if (!c.getAvatares().isEmpty()) {
            texto.append(" ");
            for (Avatar av : c.getAvatares()) {
                texto.append("&").append(av.getId());
            }
        }
        return texto.toString();
    }

    //Devuelve "|" + la casilla rellenada con espacios hasta 'ancho', con el nombre coloreado si es solar.
    private String pintarCasilla(Casilla c, int ancho) {
        String texto = textoCasilla(c);
        String espacios = " ".repeat(ancho - texto.length()); //el relleno se calcula SIN los códigos de color
        String nombre = c.getNombre();
        String resto = texto.substring(nombre.length());       //la parte de los avatares

        if (c instanceof Solar) {
            Solar solar = (Solar) c;
            nombre = solar.getGrupo().getColorGrupo() + nombre + Valor.RESET;
        }
        return "|" + nombre + resto + espacios;
    }

    //Método usado para buscar la casilla con el nombre pasado como argumento:
    public Casilla encontrar_casilla(String nombre){
        for (ArrayList<Casilla> lado : posiciones) {//Recorremos las posiciones de cada lado

            for (Casilla casilla : lado) { // Recorremos casilla a casilla del ado actual

                if (casilla.getNombre().equalsIgnoreCase(nombre)) { //Comparamos el nombre de la casilla que estamos mirando con el nombre de la casilla que estamos buscando
                    return casilla; //devolvemos la casilla si coinciden
                }
            }
        }

        return null; //Si hemos recorrido todas las casilla y ninguna coincide retornamos null
    }

    public Casilla obtenerCasilla(int posicion) {
        if (posicion < 1 || posicion > 40) { // Posición fuera del tablero, proteccion
            return null;
        }
        int lado = (posicion - 1) / 10;   // 0=Sur, 1=Oeste, 2=Norte, 3=Este
        int indice = (posicion - 1) % 10; // posición dentro de ese lado (0-9)
        return posiciones.get(lado).get(indice);
    }

    //Devuelve el solar de esa posición (solo se usa con posiciones que son solares).
    private Solar obtenerSolar(int posicion) {
        return (Solar) obtenerCasilla(posicion);
    }

    //crea los grupos de solares y los guarda en el HashMap (clave = nombre del color).
    private void generarGrupos() {
        grupos.put("Blanco",   new Grupo(obtenerSolar(2),  obtenerSolar(4),                     Valor.WHITE));  // Solar1-2
        grupos.put("Cian",     new Grupo(obtenerSolar(7),  obtenerSolar(9),  obtenerSolar(10), Valor.CYAN));   // Solar3-5
        grupos.put("Rosa",     new Grupo(obtenerSolar(12), obtenerSolar(14), obtenerSolar(15), Valor.PURPLE)); // Solar6-8
        grupos.put("Amarillo", new Grupo(obtenerSolar(17), obtenerSolar(19), obtenerSolar(20), Valor.YELLOW)); // Solar9-11
        grupos.put("Rojo",     new Grupo(obtenerSolar(22), obtenerSolar(24), obtenerSolar(25), Valor.RED));    // Solar12-14
        grupos.put("Azul",     new Grupo(obtenerSolar(27), obtenerSolar(28), obtenerSolar(30), Valor.BLUE));   // Solar15-17
        grupos.put("Verde",    new Grupo(obtenerSolar(32), obtenerSolar(33), obtenerSolar(35), Valor.GREEN));  // Solar18-20
        grupos.put("Negro",    new Grupo(obtenerSolar(38), obtenerSolar(40),                     Valor.BLACK));  // Solar21-22
    }

    //Método auxiliar para asignar todos los valores económicos de un solar.
    private void configurarSolar(int posicion, float alquiler, float hipoteca, float valorCasa, float valorHotel, float valorPiscina, float valorPista, float alquilerCasa, float alquilerHotel, float alquilerPiscina, float alquilerPista) {

        Solar solar = obtenerSolar(posicion); //Buscamos en el tablero el solar que está en esa posición

        solar.setAlquilerBase(alquiler); //Le asignamos el alquiler base.
        solar.setHipoteca(hipoteca); //A la casilla guardada en solar, le asignamos como hipoteca el valor que hay dentro de la variable alquiler.

        solar.setValoresEdificacion(valorCasa, valorHotel, valorPiscina, valorPista, alquilerCasa, alquilerHotel, alquilerPiscina, alquilerPista); //Llamamos al metodo de casilla para darle los valores
    }

    private void asignarValoresSolares() { //método para configurar los 22 solares del tablero.

        int[][] datos = {
                {2,  20000,  300000,  500000,  500000, 100000, 200000,  400000,  2500000,  500000,  500000},
                {4,  40000,  300000,  500000,  500000, 100000, 200000,  800000,  4500000,  900000,  900000},
                {7,  60000,  500000,  500000,  500000, 100000, 200000, 1000000,  5500000, 1100000, 1100000},
                {9,  60000,  500000,  500000,  500000, 100000, 200000, 1000000,  5500000, 1100000, 1100000},
                {10, 80000,  600000,  500000,  500000, 100000, 200000, 1250000,  6000000, 1200000, 1200000},

                {12, 100000, 700000, 1000000, 1000000, 200000, 400000, 1500000,  7500000, 1500000, 1500000},
                {14, 100000, 700000, 1000000, 1000000, 200000, 400000, 1500000,  7500000, 1500000, 1500000},
                {15, 120000, 800000, 1000000, 1000000, 200000, 400000, 1750000,  9000000, 1800000, 1800000},
                {17, 140000, 900000, 1000000, 1000000, 200000, 400000, 1850000,  9500000, 1900000, 1900000},
                {19, 140000, 900000, 1000000, 1000000, 200000, 400000, 1850000,  9500000, 1900000, 1900000},
                {20, 160000,1000000, 1000000, 1000000, 200000, 400000, 2000000, 10000000, 2000000, 2000000},

                {22, 180000,1100000, 1500000, 1500000, 300000, 600000, 2200000, 10500000, 2100000, 2100000},
                {24, 180000,1100000, 1500000, 1500000, 300000, 600000, 2200000, 10500000, 2100000, 2100000},
                {25, 200000,1200000, 1500000, 1500000, 300000, 600000, 2325000, 11000000, 2200000, 2200000},
                {27, 220000,1300000, 1500000, 1500000, 300000, 600000, 2450000, 11500000, 2300000, 2300000},
                {28, 220000,1300000, 1500000, 1500000, 300000, 600000, 2450000, 11500000, 2300000, 2300000},
                {30, 240000,1400000, 1500000, 1500000, 300000, 600000, 2600000, 12000000, 2400000, 2400000},

                {32, 260000,1500000, 2000000, 2000000, 400000, 800000, 2750000, 12750000, 2550000, 2550000},
                {33, 260000,1500000, 2000000, 2000000, 400000, 800000, 2750000, 12750000, 2550000, 2550000},
                {35, 280000,1600000, 2000000, 2000000, 400000, 800000, 3000000, 14000000, 2800000, 2800000},
                {38, 350000,1750000, 2000000, 2000000, 400000, 800000, 3250000, 17000000, 3400000, 3400000},
                {40, 500000,2000000, 2000000, 2000000, 400000, 800000, 4250000, 20000000, 4000000, 4000000}
        };

        for (int[] d : datos) {
            configurarSolar(
                    d[0], d[1], d[2], d[3], d[4],
                    d[5], d[6], d[7], d[8], d[9], d[10]
            );
        }
    }

    public ArrayList<ArrayList<Casilla>> getPosiciones() { //esto permite hacer desde menu tablero.getPosiciones()
        return this.posiciones;
    }

    public HashMap<String, Grupo> getGrupos() {
        return this.grupos;
    }

    public Jugador getBanca() {
        return this.banca;
    }

    public Propiedad casillaMasRentable() {

        Propiedad mejor = null; //inicializamos la variable de cual es mejor a null

        for (ArrayList<Casilla> lado : posiciones) { //recorremos las casillas
            for (Casilla c : lado) {
                if (!(c instanceof Propiedad)) continue;   //solo las propiedades generan dinero
                Propiedad p = (Propiedad) c;
                if (p.getRentabilidad()>0 && (mejor == null ||p.getRentabilidad() > mejor.getRentabilidad())) {
                    mejor = p;
                }
            }
        }

        return mejor;
    }

    public Casilla casillaMasFrecuentada() {

        Casilla mejor = null;

        for (ArrayList<Casilla> lado : posiciones) {
            for (Casilla c : lado) {

                if (c.frecuenciaVisita()>0 &&(mejor == null || c.frecuenciaVisita() > mejor.frecuenciaVisita())) {

                    mejor = c;
                }
            }
        }

        return mejor;
    }

    public Grupo grupoMasRentable() {

        Grupo mejor = null;

        for (Grupo g : grupos.values()) {

            if (g.getRentabilidad()>0 && (mejor == null || g.getRentabilidad() > mejor.getRentabilidad())) {

                mejor = g;
            }
        }

        return mejor;
    }

    public Jugador jugadorMasVueltas(ArrayList<Jugador> jugadores) {

        Jugador mejor = null;

        for (Jugador j : jugadores) {

            if (j.getVueltas()>0 && (mejor == null || j.getVueltas() > mejor.getVueltas())) {

                mejor = j;
            }
        }

        return mejor;
    }

    public Jugador jugadorEnCabeza(ArrayList<Jugador> jugadores) {

        Jugador mejor = null;
        float mayorFortunaTotal = -1;

        for (Jugador j : jugadores) {

            float fortunaTotal = j.getFortuna();

            for (Propiedad p : j.getPropiedades()) {

                fortunaTotal += p.valor();

                if (p instanceof Solar) {
                    for (Edificio e : ((Solar) p).getEdificios()) {
                        fortunaTotal += e.getCoste();
                    }
                }
            }

            if (mejor == null || fortunaTotal > mayorFortunaTotal) {
                mejor = j;
                mayorFortunaTotal = fortunaTotal;
            }
        }

        return mejor;
    }


}

