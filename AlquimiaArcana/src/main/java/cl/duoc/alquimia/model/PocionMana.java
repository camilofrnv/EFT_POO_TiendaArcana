package cl.duoc.alquimia.model;

public class PocionMana extends Pocion {

    public static final String TIPO = "Poción de maná";
    private static final int PRECIO_BAJA = 1500;
    private static final int PRECIO_MEDIA = 3000;
    private static final int PRECIO_ALTA = 4500;
    private static final int RECARGO_POTENCIACION = 1000;

    private final int manaRestaurado;
    private final boolean potenciacionMagica;

    public PocionMana(int id, Productor productor, int cantidad, int tamanio,
                      String calidad, int manaRestaurado, boolean potenciacionMagica) {
        super(id, productor, cantidad, tamanio, calidad);
        if (manaRestaurado < 1 || manaRestaurado > 1000) {
            throw new IllegalArgumentException("Puntos restaurados: entre 1 y 1000.");
        }
        this.manaRestaurado = manaRestaurado;
        this.potenciacionMagica = potenciacionMagica;
    }

    public int getManaRestaurado() {
        return manaRestaurado;
    }

    public boolean isPotenciacionMagica() {
        return potenciacionMagica;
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
        if (potenciacionMagica) {
            precio += RECARGO_POTENCIACION;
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
        if (potenciacionMagica) {
            precio += RECARGO_POTENCIACION;
        }
        return aplicarDescuento(precio * getCantidad());
    }
}
