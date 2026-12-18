package cl.duoc.alquimia.model;

import java.util.Locale;

public class Productor {

    private final int id;
    private final String nombre;

    public Productor(int id, String nombre) {
        if (id < 0) {
            throw new IllegalArgumentException("ID de productor inválido.");
        }
        nombre = normalizarNombre(nombre);
        if (nombre.isEmpty() || nombre.length() > 80) {
            throw new IllegalArgumentException("Nombre del productor: entre 1 y 80 caracteres.");
        }
        this.id = id;
        this.nombre = nombre;
    }

    public static String normalizarNombre(String nombre) {
        if (nombre == null) {
            return "";
        }
        return nombre.replaceAll("(?U)\\s+", " ").trim().toUpperCase(Locale.ROOT);
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public String toString() {
        return id + " - " + nombre;
    }
}
