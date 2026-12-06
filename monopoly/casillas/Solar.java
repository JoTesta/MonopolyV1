package monopoly.casillas;

import monopoly.Grupo;
import monopoly.Menu;
import monopoly.edificios.*;
import monopoly.excepciones.*;
import partida.Jugador;

import java.util.ArrayList;
import java.util.Iterator;

//solar es final porque en el enunciado dice que es el último nivel, nadie hereda de ellas.
public final class Solar extends Propiedad {
    private Grupo grupo;
    private float alquilerBase;   // lo que en Casilla se llamaba "impuesto"
    private float valorCasa, valorHotel, valorPiscina, valorPistaDeporte;
    private float alquilerCasa, alquilerHotel, alquilerPiscina, alquilerPistaDeporte;
    private ArrayList<Edificio> edificios;

    //constructor
    public Solar(String nombre, int posicion, float precio, Jugador banca) {
        super(nombre, posicion, precio, banca);
        this.edificios = new ArrayList<>();
    }

    //getters y setters
    public Grupo getGrupo() { return grupo; }
    public void setGrupo(Grupo grupo) { this.grupo = grupo; }
    public ArrayList<Edificio> getEdificios() { return edificios; }
    public float getAlquilerBase() { return alquilerBase; }
    public void setAlquilerBase(float alquilerBase) { this.alquilerBase = alquilerBase; }

    public void setValoresEdificacion(float valorCasa, float valorHotel, float valorPiscina,
                                      float valorPistaDeporte, float alquilerCasa, float alquilerHotel,
                                      float alquilerPiscina, float alquilerPistaDeporte) {
        this.valorCasa = valorCasa;
        this.valorHotel = valorHotel;
        this.valorPiscina = valorPiscina;
        this.valorPistaDeporte = valorPistaDeporte;
        this.alquilerCasa = alquilerCasa;
        this.alquilerHotel = alquilerHotel;
        this.alquilerPiscina = alquilerPiscina;
        this.alquilerPistaDeporte = alquilerPistaDeporte;
    }

    //metodos
    public boolean tieneEdificios() {
        return !edificios.isEmpty();
    }

    public int contarEdificios(String tipo) {
        int contador = 0;
        for (Edificio e : edificios) {
            if (e.getTipo().equalsIgnoreCase(tipo)) {
                contador++;
            }
        }
        return contador;
    }

    public float getPrecioEdificio(String tipo) {
        switch (tipo.toLowerCase()) {
            case "casa":          return valorCasa;
            case "hotel":         return valorHotel;
            case "piscina":       return valorPiscina;
            case "pista_deporte": return valorPistaDeporte;
            default:              return -1;
        }
    }

    public float getAlquilerEdificio(String tipo) {
        switch (tipo.toLowerCase()) {
            case "casa":          return alquilerCasa;
            case "hotel":         return alquilerHotel;
            case "piscina":       return alquilerPiscina;
            case "pista_deporte": return alquilerPistaDeporte;
            default:              return 0;
        }
    }

    //metodos abstractos
    @Override
    public boolean alquiler() {
        return !estaHipotecada() && getDuenho() != getBanca();
    }

    @Override
    public float valor() {
        return getPrecio();
    }

    @Override
    public float calcularAlquiler(int tirada) {   // en los solares la tirada no influye
        if (edificios.isEmpty()) {
            if (grupo != null && grupo.esDuenhoGrupo(getDuenho())) {
                return alquilerBase * 2;          // grupo completo: alquiler doble
            }
            return alquilerBase;
        }
        float total = 0;
        for (Edificio e : edificios) {
            total += getAlquilerEdificio(e.getTipo());
        }
        return total;
    }

    public void edificar(String tipoEdificio) throws MonopolyException {
        String tipo = tipoEdificio.toLowerCase();
        Jugador jugador = getDuenho();
        float precio = getPrecioEdificio(tipo);

        if (precio == -1) {
            throw new ComandoInvalidoException("Tipo de edificio no válido: " + tipoEdificio
                    + ". Usa casa, hotel, piscina o pista_deporte.");
        }
        if (jugador == getBanca()) {
            throw new OperacionNoPermitidaException("No se puede edificar en " + getNombre()
                    + ": no tiene dueño.");
        }
        if (grupo == null || !grupo.esDuenhoGrupo(jugador)) {
            throw new OperacionNoPermitidaException(jugador.getNombre() + " no es dueño de todo el grupo.");
        }
        if (grupo.tieneHipotecadas()) {
            throw new OperacionNoPermitidaException("No se puede edificar porque hay una propiedad hipotecada en el grupo.");
        }

        switch (tipo) {
            case "casa":
                if (contarEdificios("hotel") >= 1)
                    throw new OperacionNoPermitidaException("Ya hay un hotel en " + getNombre() + ".");
                if (contarEdificios("casa") >= 4)
                    throw new OperacionNoPermitidaException("Ya hay 4 casas en " + getNombre() + ".");
                break;
            case "hotel":
                if (contarEdificios("hotel") >= 1)
                    throw new OperacionNoPermitidaException("Ya hay un hotel en " + getNombre() + ".");
                if (contarEdificios("casa") < 4)
                    throw new OperacionNoPermitidaException("Hacen falta 4 casas para construir un hotel.");
                break;
            case "piscina":
                if (contarEdificios("hotel") < 1)
                    throw new OperacionNoPermitidaException("Aún no hay un hotel en " + getNombre() + ".");
                if (contarEdificios("piscina") >= 1)
                    throw new OperacionNoPermitidaException("Ya hay una piscina en " + getNombre() + ".");
                break;
            case "pista_deporte":
                if (contarEdificios("hotel") < 1 || contarEdificios("piscina") < 1)
                    throw new OperacionNoPermitidaException("Se necesita un hotel y una piscina para construir una pista de deporte.");
                if (contarEdificios("pista_deporte") >= 1)
                    throw new OperacionNoPermitidaException("Ya hay una pista de deporte en " + getNombre() + ".");
                break;
        }

        if (jugador.getFortuna() < precio) {
            throw new FortunaInsuficienteException("La fortuna de " + jugador.getNombre()
                    + " no es suficiente para edificar un/a " + tipo + " en " + getNombre() + ".");
        }

        // Al construir el hotel se quitan las 4 casas
        if (tipo.equals("hotel")) {
            Iterator<Edificio> it = edificios.iterator();
            while (it.hasNext()) {
                if (it.next().getTipo().equals("casa")) {
                    it.remove();
                }
            }
        }

        jugador.sumarFortuna(-precio);
        jugador.sumarGastos(precio);
        jugador.registrarDineroInvertido(precio);
        getBanca().sumarFortuna(precio);

        Edificio nuevo;
        switch (tipo) {
            case "casa":    nuevo = new Casa(this, jugador, precio); break;
            case "hotel":   nuevo = new Hotel(this, jugador, precio); break;
            case "piscina": nuevo = new Piscina(this, jugador, precio); break;
            default:        nuevo = new PistaDeporte(this, jugador, precio); break;
        }
        edificios.add(nuevo);

        Menu.consola.imprimir("Se ha edificado un/a " + tipo + " en " + getNombre() + ". La fortuna de "
                + jugador.getNombre() + " se reduce en " + (long) precio + "€.");
    }

    public void venderEdificio(String tipo, int cantidad) throws MonopolyException {
        tipo = tipo.toLowerCase();
        Jugador jugador = getDuenho();
        float precio = getPrecioEdificio(tipo);

        if (precio == -1) {
            throw new ComandoInvalidoException("Tipo de edificio no válido: " + tipo + ".");
        }
        if (cantidad <= 0) {
            throw new ComandoInvalidoException("La cantidad a vender tiene que ser mayor que 0.");
        }
        if (tipo.equals("hotel") && (contarEdificios("piscina") > 0 || contarEdificios("pista_deporte") > 0)) {
            throw new OperacionNoPermitidaException("No se puede vender el hotel de " + getNombre()
                    + " mientras tenga piscina o pista de deporte. Véndelas primero.");
        }
        if (tipo.equals("piscina") && contarEdificios("pista_deporte") > 0) {
            throw new OperacionNoPermitidaException("No se puede vender la piscina de " + getNombre()
                    + " mientras tenga pista de deporte. Véndela primero.");
        }
        int hay = contarEdificios(tipo);
        if (hay == 0) {
            throw new OperacionNoPermitidaException("No hay ningún/a " + tipo + " en " + getNombre() + ".");
        }

        int aVender = Math.min(hay, cantidad);
        int vendidos = 0;
        Iterator<Edificio> it = edificios.iterator();
        while (it.hasNext() && vendidos < aVender) {
            if (it.next().getTipo().equals(tipo)) {
                it.remove();
                vendidos++;
            }
        }

        float dinero = precio * aVender;
        jugador.sumarFortuna(dinero);
        getBanca().sumarFortuna(-dinero);

        if (aVender < cantidad) {
            Menu.consola.imprimir("Solamente se puede vender " + aVender + " " + tipo
                    + "/s, recibiendo " + (long) dinero + "€.");
        } else {
            Menu.consola.imprimir(jugador.getNombre() + " ha vendido " + aVender + " " + tipo + "/s en "
                    + getNombre() + ", recibiendo " + (long) dinero + "€. En la propiedad quedan "
                    + contarEdificios(tipo) + " " + tipo + "/s.");
        }
    }

    @Override
    public void hipotecar() throws MonopolyException {
        if (tieneEdificios()) {
            throw new OperacionNoPermitidaException(getDuenho().getNombre() + " no puede hipotecar "
                    + getNombre() + ". Debe vender primero todos los edificios.");
        }
        super.hipotecar();
    }

    @Override
    public void sumarRentabilidad(float cantidad) {
        super.sumarRentabilidad(cantidad);
        if (grupo != null) {
            grupo.sumarRentabilidad(cantidad);
        }
    }

    @Override
    public String toString() {
        return "{\n" +
                "tipo: solar,\n" +
                "grupo: " + grupo.getNombreGrupo() + ",\n" +
                "propietario: " + getDuenho().getNombre() + ",\n" +
                "valor: " + (long) valor() + ",\n" +
                "alquiler: " + (long) alquilerBase + ",\n" +
                "hipoteca: " + (long) getHipoteca() + ",\n" +
                "hipotecada: " + estaHipotecada() + ",\n" +
                "valor hotel: " + (long) valorHotel + ",\n" +
                "valor casa: " + (long) valorCasa + ",\n" +
                "valor piscina: " + (long) valorPiscina + ",\n" +
                "valor pista de deporte: " + (long) valorPistaDeporte + ",\n" +
                "alquiler casa: " + (long) alquilerCasa + ",\n" +
                "alquiler hotel: " + (long) alquilerHotel + ",\n" +
                "alquiler piscina: " + (long) alquilerPiscina + ",\n" +
                "alquiler pista de deporte: " + (long) alquilerPistaDeporte + "\n" +
                "}";
    }

    @Override
    public String casEnVenta() {
        return "{\n" +
                "tipo: solar,\n" +
                "grupo: " + grupo.getNombreGrupo() + ",\n" +
                "valor: " + (long) valor() + "\n" +
                "}";
    }

    // Devuelve los ids de un tipo, por ejemplo [casa-1, casa-2], o "-" si no hay.
    private String idsEdificios(String tipo) {
        String ids = "";
        for (Edificio e : edificios) {
            if (e.getTipo().equals(tipo)) {
                if (!ids.isEmpty()) ids += ", ";
                ids += e.getId();
            }
        }
        return ids.isEmpty() ? "-" : "[" + ids + "]";
    }

    public String infoEdificiosCasilla() {
        return "{\n" +
                "propiedad: " + getNombre() + ",\n" +
                "hoteles: " + idsEdificios("hotel") + ",\n" +
                "casas: " + idsEdificios("casa") + ",\n" +
                "piscinas: " + idsEdificios("piscina") + ",\n" +
                "pistasDeDeporte: " + idsEdificios("pista_deporte") + ",\n" +
                "alquiler: " + (long) calcularAlquiler(0) + "\n" +
                "}";
    }
}