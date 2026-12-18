package cl.duoc.alquimia.model;

import java.util.List;
import java.util.Locale;

public abstract class Pocion implements ConBotellaReutilizable {

    private final int id;
    private final String codigo;
    private final Productor productor;
    private final int cantidad;
    private final int tamanio;
    private final String calidad;
    private final String estado;
    private boolean botellaReutilizable;

    protected Pocion(int id, Productor productor, int cantidad, int tamanio, String calidad) {
        if (id < 0) {
            throw new IllegalArgumentException("ID de poción inválido.");
        }
        if (productor == null) {
            throw new IllegalArgumentException("Indique el productor.");
        }
        if (cantidad < 0 || cantidad > 100) {
            throw new IllegalArgumentException("Cantidad: entre 0 y 100.");
        }
        if (id == 0 && cantidad == 0) {
            throw new IllegalArgumentException("Cantidad inicial: entre 1 y 100.");
        }
        if (tamanio < 10 || tamanio > 500) {
            throw new IllegalArgumentException("Tamaño: entre 10 y 500 ml.");
        }
        if (!"Baja".equals(calidad) && !"Media".equals(calidad) && !"Alta".equals(calidad)) {
            throw new IllegalArgumentException("Seleccione una calidad válida.");
        }
        this.id = id;
        this.codigo = id == 0 ? "" : generarCodigo(id);
        this.productor = productor;
        this.cantidad = cantidad;
        this.tamanio = tamanio;
        this.calidad = calidad;
        this.estado = determinarEstado(cantidad);
    }

    public static String determinarEstado(int cantidad) {
        if (cantidad < 0 || cantidad > 100) {
            throw new IllegalArgumentException("Cantidad: entre 0 y 100.");
        }
        if (cantidad == 0) {
            return "Agotado";
        }
        if (cantidad <= 5) {
            return "Stock bajo";
        }
        return "Disponible";
    }

    public int getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public static String generarCodigo(int id) {
        String codigo = String.format(Locale.ROOT, "POC-%04d", id);
        validarCodigo(codigo);
        return codigo;
    }

    public static void validarCodigo(String codigo) {
        if (codigo == null || !codigo.matches("POC-[0-9]{4}") || codigo.equals("POC-0000")) {
            throw new IllegalArgumentException("Código inválido: usa de POC-0001 a POC-9999.");
        }
    }

    public String getEstado() {
        return estado;
    }

    public Productor getProductor() {
        return productor;
    }

    public int getCantidad() {
        return cantidad;
    }

    public int getTamanio() {
        return tamanio;
    }

    public String getCalidad() {
        return calidad;
    }

    @Override
    public boolean tieneBotellaReutilizable() {
        return botellaReutilizable;
    }

    @Override
    public void activarBotellaReutilizable() {
        botellaReutilizable = true;
    }

    @Override
    public void desactivarBotellaReutilizable() {
        botellaReutilizable = false;
    }

    protected int aplicarDescuento(int subtotal) {
        return tieneBotellaReutilizable() ? (int) Math.round(subtotal * 0.8) : subtotal;
    }

    public static void validarDuplicado(Pocion nueva, List<Pocion> lista) {
        for (Pocion p : lista) {
            if (p.getId() != nueva.getId() && nueva.mismoProducto(p)) {
                throw new IllegalArgumentException("Poción ya registrada (" + p.getCodigo() + ").");
            }
        }
    }

    public static void validarCapacidad(Pocion nueva, List<Pocion> lista) {
        if ("Agotado".equals(nueva.getEstado())) {
            return;
        }
        int cantidad = 0;
        for (Pocion p : lista) {
            if (p.getId() != nueva.getId() && p.getTipo().equals(nueva.getTipo())
                    && !"Agotado".equals(p.getEstado())) {
                cantidad++;
            }
        }
        if (cantidad >= 3) {
            throw new IllegalArgumentException("Máximo 3 registros no agotados por tipo.");
        }
    }

    public abstract String getTipo();

    protected abstract int precioConRecargo();

    public int calcularPrecioUnitario() {
        return aplicarDescuento(precioConRecargo());
    }

    public int calcularPrecio() {
        return aplicarDescuento(precioConRecargo() * getCantidad());
    }

    public boolean mismoProducto(Pocion otra) {
        if (!getTipo().equals(otra.getTipo())
                || !getProductor().getNombre().equals(otra.getProductor().getNombre())
                || tamanio != otra.getTamanio()
                || !calidad.equals(otra.getCalidad())
                || botellaReutilizable != otra.tieneBotellaReutilizable()) {
            return false;
        }
        if (this instanceof PocionVida vida && otra instanceof PocionVida otraVida) {
            return vida.getVidaRestaurada() == otraVida.getVidaRestaurada()
                    && vida.isRecuperacionInmediata() == otraVida.isRecuperacionInmediata();
        }
        if (this instanceof PocionMana mana && otra instanceof PocionMana otraMana) {
            return mana.getManaRestaurado() == otraMana.getManaRestaurado()
                    && mana.isPotenciacionMagica() == otraMana.isPotenciacionMagica();
        }
        return false;
    }
}
