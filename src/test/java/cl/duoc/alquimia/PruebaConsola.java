package cl.duoc.alquimia;

import cl.duoc.alquimia.model.*;
import java.util.List;

public class PruebaConsola {
    private static int pruebas = 0;
    private static final Productor PRODUCTOR = new Productor(1, "Merlín");

    public static void main(String[] args) {
        String[] calidades = {"Baja", "Media", "Alta"};
        int[] cantidades = {0, 1, 2, 5, 6, 100};
        for (int i = 0; i < calidades.length; i++) {
            for (int cantidad : cantidades) {
                for (boolean efecto : new boolean[]{false, true}) {
                    for (boolean botella : new boolean[]{false, true}) {
                        Pocion vida = new PocionVida(1, PRODUCTOR, cantidad, 100, calidades[i], 100, efecto);
                        Pocion mana = new PocionMana(1, PRODUCTOR, cantidad, 100, calidades[i], 100, efecto);
                        if (botella) { vida.activarBotellaReutilizable(); mana.activarBotellaReutilizable(); }
                        int totalVida = (1000 * (i + 1) + (efecto ? 500 : 0)) * cantidad;
                        int totalMana = (1500 * (i + 1) + (efecto ? 1000 : 0)) * cantidad;
                        comprobar(vida.calcularPrecio() == (botella ? totalVida * 4 / 5 : totalVida), "Precio vida");
                        comprobar(mana.calcularPrecio() == (botella ? totalMana * 4 / 5 : totalMana), "Precio maná");
                    }
                }
            }
        }
        Pocion ejemplo = new PocionVida(1, PRODUCTOR, 2, 250, "Media", 500, true);
        ejemplo.activarBotellaReutilizable();
        comprobar(ejemplo.calcularPrecioUnitario() == 2000, "Precio unitario con descuento");
        comprobar(ejemplo.calcularPrecio() == 4000, "Ejemplo de la ficha");
        ejemplo.desactivarBotellaReutilizable();
        comprobar(ejemplo.calcularPrecioUnitario() == 2500, "Precio unitario sin descuento");
        comprobar(ejemplo.calcularPrecio() == 5000, "Quitar descuento");
        comprobar(!ejemplo.tieneBotellaReutilizable(), "Estado de botella");
        rechazar(() -> new Productor(0, "   "));
        rechazar(() -> new Productor(-1, "Merlín"));
        rechazar(() -> new Productor(0, "a".repeat(81)));
        rechazar(() -> new PocionVida(-1, PRODUCTOR, 2, 250, "Media", 500, true));
        rechazar(() -> new PocionVida(0, null, 2, 250, "Media", 500, true));
        rechazar(() -> new PocionVida(0, PRODUCTOR, -1, 250, "Media", 500, true));
        rechazar(() -> new PocionVida(0, PRODUCTOR, 101, 250, "Media", 500, true));
        rechazar(() -> new PocionVida(0, PRODUCTOR, 2, 9, "Media", 500, true));
        rechazar(() -> new PocionVida(0, PRODUCTOR, 2, 501, "Media", 500, true));
        rechazar(() -> new PocionVida(0, PRODUCTOR, 2, 250, "Otra", 500, true));
        rechazar(() -> new PocionVida(0, PRODUCTOR, 2, 250, "Media", 0, true));
        rechazar(() -> new PocionMana(0, PRODUCTOR, 2, 250, "Media", 1001, true));
        Pocion nuevo = new PocionVida(0, new Productor(0, " merlín "), 10, 250, "Media", 500, true);
        comprobar(ejemplo.mismoProducto(nuevo), "Duplicado aunque cambie cantidad o mayúsculas");
        rechazar(() -> Pocion.validarDuplicado(nuevo, List.of(ejemplo)));
        Pocion editado = new PocionVida(1, PRODUCTOR, 10, 250, "Media", 500, true);
        Pocion.validarDuplicado(editado, List.of(ejemplo));
        comprobar(true, "Editar su propio ID");
        comprobar(!ejemplo.mismoProducto(new PocionVida(0, PRODUCTOR, 2, 250, "Alta", 500, true)), "Calidad distinta");
        comprobar(!ejemplo.mismoProducto(new PocionVida(0, PRODUCTOR, 2, 200, "Media", 500, true)), "Tamaño distinto");
        comprobar(!ejemplo.mismoProducto(new PocionVida(0, PRODUCTOR, 2, 250, "Media", 400, true)), "Puntos distintos");
        comprobar(!ejemplo.mismoProducto(new PocionVida(0, PRODUCTOR, 2, 250, "Media", 500, false)), "Efecto distinto");
        comprobar(!ejemplo.mismoProducto(new PocionMana(0, PRODUCTOR, 2, 250, "Media", 500, true)), "Tipo distinto");
        comprobar(!ejemplo.mismoProducto(new PocionVida(0, new Productor(2, "Morgana"), 2, 250, "Media", 500, true)), "Productor distinto");
        nuevo.activarBotellaReutilizable();
        comprobar(!ejemplo.mismoProducto(nuevo), "Botella distinta");
        comprobar("POC-0001".equals(ejemplo.getCodigo()), "Código automático");
        comprobar("POC-9999".equals(new PocionVida(9999, PRODUCTOR, 1, 100, "Baja", 100, false).getCodigo()), "Código máximo");
        Pocion agotadaMana = new PocionMana(2, PRODUCTOR, 0, 100, "Alta", 100, true);
        comprobar(agotadaMana.calcularPrecioUnitario() == 5500, "Precio unitario de poción agotada");
        comprobar(agotadaMana.calcularPrecio() == 0, "Agotado");
        rechazar(() -> new PocionVida(10000, PRODUCTOR, 1, 100, "Baja", 100, false));
        rechazar(() -> new PocionVida(0, PRODUCTOR, 0, 100, "Baja", 100, false));
        comprobar("Agotado".equals(new PocionVida(1, PRODUCTOR, 0, 100, "Baja", 100, false).getEstado()), "Edición a cantidad cero");
        comprobar("MERLÍN ARCANO".equals(new Productor(0, "  merlín   arcano  ").getNombre()), "Normalización del productor");
        comprobar("MERLÍN ARCANO".equals(new Productor(0, "MERLÍN\tARCANO").getNombre()), "Normalización de espacios");
        comprobar("MERLÍN".equals(PRODUCTOR.getNombre()), "Mayúsculas");
        rechazar(() -> new Productor(0, null));
        Pocion.validarCodigo("POC-0001");
        comprobar(true, "Código válido en modelo");
        rechazar(() -> Pocion.validarCodigo("POC-0000"));
        rechazar(() -> Pocion.validarCodigo("POC-123"));
        rechazar(() -> Pocion.validarCodigo("POC-12345"));
        rechazar(() -> Pocion.validarCodigo("poc-0001"));
        rechazar(() -> Pocion.validarCodigo("ABC-0001"));
        rechazar(() -> Pocion.validarCodigo(null));
        rechazar(() -> Pocion.generarCodigo(0));
        rechazar(() -> Pocion.generarCodigo(10000));
        Pocion v1 = new PocionVida(1, PRODUCTOR, 1, 100, "Baja", 100, false);
        Pocion v2 = new PocionVida(2, PRODUCTOR, 1, 200, "Baja", 100, false);
        Pocion v3 = new PocionVida(3, PRODUCTOR, 1, 300, "Baja", 100, false);
        Pocion v4 = new PocionVida(4, PRODUCTOR, 0, 400, "Baja", 100, false);
        Pocion m1 = new PocionMana(5, PRODUCTOR, 1, 100, "Baja", 100, false);
        Pocion m2 = new PocionMana(6, PRODUCTOR, 1, 200, "Baja", 100, false);
        Pocion m3 = new PocionMana(7, PRODUCTOR, 1, 300, "Baja", 100, false);
        Pocion nuevaVida = new PocionVida(0, PRODUCTOR, 1, 500, "Alta", 100, false);
        Pocion nuevaMana = new PocionMana(0, PRODUCTOR, 1, 500, "Alta", 100, false);
        List<Pocion> inventario = List.of(v1, v2, v3, v4, m1, m2);
        rechazar(() -> Pocion.validarCapacidad(nuevaVida, inventario));
        Pocion.validarCapacidad(nuevaMana, inventario);
        comprobar(true, "Capacidad independiente por tipo, sin R2");
        rechazar(() -> Pocion.validarCapacidad(nuevaMana, List.of(m1, m2, m3)));
        Pocion.validarCapacidad(new PocionVida(1, PRODUCTOR, 5, 100, "Baja", 100, false), inventario);
        comprobar(true, "Editar registro activo no consume otro cupo");
        Pocion agotada = new PocionVida(3, PRODUCTOR, 0, 300, "Baja", 100, false);
        Pocion.validarCapacidad(agotada, inventario);
        Pocion.validarCapacidad(nuevaVida, List.of(v1, v2, agotada, v4, m1, m2));
        comprobar(true, "Agotados liberan cupo");
        Pocion reactivada = new PocionVida(4, PRODUCTOR, 1, 400, "Baja", 100, false);
        rechazar(() -> Pocion.validarCapacidad(reactivada, inventario));
        Pocion.validarCapacidad(reactivada, List.of(v1, v2, agotada, v4));
        comprobar(true, "Reactivar cuando hay cupo");
        rechazar(() -> Pocion.validarCapacidad(new PocionVida(5, PRODUCTOR, 1, 100, "Alta", 100, false), inventario));
        Pocion.validarCapacidad(new PocionMana(1, PRODUCTOR, 1, 100, "Alta", 100, false), inventario);
        comprobar(true, "Cambio de tipo a destino con cupo");
        comprobar(reactivada.getCantidad() == 1, "Cantidad ingresada al reactivar");
        comprobar(inventario.size() == 6 && inventario.stream().mapToInt(Pocion::calcularPrecio).sum() == 6000, "Datos para indicadores I4");
        comprobar("Stock bajo".equals(Pocion.determinarEstado(1)), "Estado inicial automático");
        comprobar("Disponible".equals(Pocion.determinarEstado(100)), "Registro con máximo de unidades");
        comprobar("Agotado".equals(Pocion.determinarEstado(0)), "Agotado automático");
        rechazar(() -> Pocion.determinarEstado(-1));
        rechazar(() -> Pocion.determinarEstado(101));
        comprobar("Stock bajo".equals(Pocion.determinarEstado(5)), "Límite inferior de stock");
        comprobar("Disponible".equals(Pocion.determinarEstado(6)), "Límite disponible");
        System.out.println("Comprobaciones superadas: " + pruebas);
    }

    private static void comprobar(boolean condicion, String nombre) {
        if (!condicion) throw new AssertionError(nombre);
        pruebas++;
    }

    private static void rechazar(Runnable accion) {
        try {
            accion.run();
            throw new AssertionError("Se esperaba una validación.");
        } catch (IllegalArgumentException e) {
            pruebas++;
        }
    }
}
