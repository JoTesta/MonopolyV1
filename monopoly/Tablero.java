package monopoly;

import partida.*;
import java.util.ArrayList;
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

        lado.add(new Casilla("Parking", "Especial", 21, banca));
        lado.add(new Casilla("Solar12", "Solar", 22, 2200000, banca));
        lado.add(new Casilla("Suerte", "Suerte", 23, banca));
        lado.add(new Casilla("Solar13", "Solar", 24, 2200000, banca));
        lado.add(new Casilla("Solar14", "Solar", 25, 2400000, banca));
        lado.add(new Casilla("Trans3", "Transporte", 26, 500000, banca));
        lado.add(new Casilla("Solar15", "Solar", 27, 2600000, banca));
        lado.add(new Casilla("Solar16", "Solar", 28, 2600000, banca));
        lado.add(new Casilla("Serv2", "Servicio", 29, 500000, banca));
        lado.add(new Casilla("Solar17", "Solar", 30, 2800000, banca));

        posiciones.add(lado);
    }

    //Método para insertar las casillas del lado sur.
    private void insertarLadoSur() {
        ArrayList<Casilla> lado = new ArrayList<>();

        lado.add(new Casilla("Salida", "Especial", 1, banca));
        lado.add(new Casilla("Solar1", "Solar", 2, 600000, banca));
        lado.add(new Casilla("Caja", "Comunidad", 3, banca));
        lado.add(new Casilla("Solar2", "Solar", 4, 600000, banca));
        lado.add(new Casilla("Imp1", 5, 2000000, banca));
        lado.add(new Casilla("Trans1", "Transporte", 6, 500000, banca));
        lado.add(new Casilla("Solar3", "Solar", 7, 1000000, banca));
        lado.add(new Casilla("Suerte", "Suerte", 8, banca));
        lado.add(new Casilla("Solar4", "Solar", 9, 1000000, banca));
        lado.add(new Casilla("Solar5", "Solar", 10, 1200000, banca));

        posiciones.add(lado);
    }

    //Método que inserta casillas del lado oeste.
    private void insertarLadoOeste() {
        ArrayList<Casilla> lado = new ArrayList<>();

        lado.add(new Casilla("Carcel", "Especial", 11, banca));
        lado.add(new Casilla("Solar6", "Solar", 12, 1400000, banca));
        lado.add(new Casilla("Serv1", "Servicio", 13, 500000, banca));
        lado.add(new Casilla("Solar7", "Solar", 14, 1400000, banca));
        lado.add(new Casilla("Solar8", "Solar", 15, 1600000, banca));
        lado.add(new Casilla("Trans2", "Transporte", 16, 500000, banca));
        lado.add(new Casilla("Solar9", "Solar", 17, 1800000, banca));
        lado.add(new Casilla("Caja", "Comunidad", 18, banca));
        lado.add(new Casilla("Solar10", "Solar", 19, 1800000, banca));
        lado.add(new Casilla("Solar11", "Solar", 20, 2200000, banca));

        posiciones.add(lado);
    }

    //Método que inserta las casillas del lado este.
    private void insertarLadoEste() {
        ArrayList<Casilla> lado = new ArrayList<>();

        lado.add(new Casilla("IrCarcel", "Especial", 31, banca));
        lado.add(new Casilla("Solar18", "Solar", 32, 3000000, banca));
        lado.add(new Casilla("Solar19", "Solar", 33, 3000000, banca));
        lado.add(new Casilla("Caja", "Comunidad", 34, banca));
        lado.add(new Casilla("Solar20", "Solar", 35, 3200000, banca));
        lado.add(new Casilla("Trans4", "Transporte", 36, 500000, banca));
        lado.add(new Casilla("Suerte", "Suerte", 37, banca));
        lado.add(new Casilla("Solar21", "Solar", 38, 3500000, banca));
        lado.add(new Casilla("Imp2", 39, 2000000, banca));
        lado.add(new Casilla("Solar22", "Solar", 40, 4000000, banca));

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

        if (c.getGrupo() != null) {
            nombre = c.getGrupo().getColorGrupo() + nombre + Valor.RESET;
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

    //crea los grupos de solares y los guarda en el HashMap (clave = nombre del color).
    private void generarGrupos() {
        grupos.put("Blanco",   new Grupo(obtenerCasilla(2),  obtenerCasilla(4),                     Valor.WHITE));  // Solar1-2
        grupos.put("Cian",     new Grupo(obtenerCasilla(7),  obtenerCasilla(9),  obtenerCasilla(10), Valor.CYAN));   // Solar3-5
        grupos.put("Rosa",     new Grupo(obtenerCasilla(12), obtenerCasilla(14), obtenerCasilla(15), Valor.PURPLE)); // Solar6-8
        grupos.put("Amarillo", new Grupo(obtenerCasilla(17), obtenerCasilla(19), obtenerCasilla(20), Valor.YELLOW)); // Solar9-11
        grupos.put("Rojo",     new Grupo(obtenerCasilla(22), obtenerCasilla(24), obtenerCasilla(25), Valor.RED));    // Solar12-14
        grupos.put("Azul",     new Grupo(obtenerCasilla(27), obtenerCasilla(28), obtenerCasilla(30), Valor.BLUE));   // Solar15-17
        grupos.put("Verde",    new Grupo(obtenerCasilla(32), obtenerCasilla(33), obtenerCasilla(35), Valor.GREEN));  // Solar18-20
        grupos.put("Negro",    new Grupo(obtenerCasilla(38), obtenerCasilla(40),                     Valor.BLACK));  // Solar21-22
    }

    //Método auxiliar para asignar todos los valores económicos de un solar.
    private void configurarSolar(int posicion, float alquiler, float hipoteca, float valorCasa, float valorHotel, float valorPiscina, float valorPista, float alquilerCasa, float alquilerHotel, float alquilerPiscina, float alquilerPista) {

        Casilla solar = obtenerCasilla(posicion); //Buscamos en el tablero la casilla que está en esa posición y la guardamos en solar

        solar.setImpuesto(alquiler); //A la casilla guardada en solar, le asignamos como impuesto el valor que hay dentro de la variable alquiler.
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

    public Casilla casillaMasRentable() {

        Casilla mejor = null; //inicializamos la variable de cual es mejor a null

        for (ArrayList<Casilla> lado : posiciones) { //recorremos las casillas
            for (Casilla c : lado) {
                if (!c.esHipotecable()) continue;
                if (c.getRentabilidad()>0 && (mejor == null ||c.getRentabilidad() > mejor.getRentabilidad())) {
                    mejor = c;
                }
            }
        }

        return mejor;
    }

    public Casilla casillaMasFrecuentada() {

        Casilla mejor = null;

        for (ArrayList<Casilla> lado : posiciones) {
            for (Casilla c : lado) {

                if (c.getVecesVisitada()>0 &&(mejor == null || c.getVecesVisitada() > mejor.getVecesVisitada())) {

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

            for (Casilla c : j.getPropiedades()) {

                fortunaTotal += c.getValor();

                for (Edificio e : c.getEdificios()) {
                    fortunaTotal += e.getCoste();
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

