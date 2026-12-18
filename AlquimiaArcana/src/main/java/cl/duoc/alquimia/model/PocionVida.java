package cl.duoc.alquimia.model;

public class PocionVida extends Pocion {

    public static final String TIPO = "Poción de vida";
    private static final int PRECIO_BAJA = 1000;
    private static final int PRECIO_MEDIA = 2000;
    private static final int PRECIO_ALTA = 3000;
    private static final int RECARGO_RECUPERACION = 500;

    private final int vidaRestaurada;
    private final boolean recuperacionInmediata;

    public PocionVida(int id, Productor productor, int cantidad, int tamanio,
                      String calidad, int vidaRestaurada, boolean recuperacionInmediata) {
        super(id, productor, cantidad, tamanio, calidad);
        if (vidaRestaurada < 1 || vidaRestaurada > 1000) {
            throw new IllegalArgumentException("Puntos restaurados: entre 1 y 1000.");
        }
        this.vidaRestaurada = vidaRestaurada;
        this.recuperacionInmediata = recuperacionInmediata;
    }

    public int getVidaRestaurada() {
        return vidaRestaurada;
    }

    public boolean isRecuperacionInmediata() {
        return recuperacionInmediata;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularPrecioUnitario() {
        int precio = PRECIO_BAJA;
        if ("Media".equals(getCalidad())) {
            precio = PRECIO_MEDIA;
        } else if ("Alta".equals(getCalidad())) {
            precio = PRECIO_ALTA;
        }
        if (recuperacionInmediata) {
            precio += RECARGO_RECUPERACION;
        }
        return aplicarDescuento(precio);
    }

    @Override
    public int calcularPrecio() {
        int precio = PRECIO_BAJA;
        if ("Media".equals(getCalidad())) {
            precio = PRECIO_MEDIA;
        } else if ("Alta".equals(getCalidad())) {
            precio = PRECIO_ALTA;
        }
        if (recuperacionInmediata) {
            precio += RECARGO_RECUPERACION;
        }
        return aplicarDescuento(precio * getCantidad());
    }
}
