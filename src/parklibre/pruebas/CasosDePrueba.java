package parklibre.pruebas;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import parklibre.excepciones.ParqueaderoException;
import parklibre.modelo.RecaudoPorTipo;
import parklibre.modelo.TipoVehiculo;
import parklibre.modelo.Vehiculo;
import parklibre.persistencia.ConexionBD;
import parklibre.persistencia.VehiculoDAOJdbc;
import parklibre.servicio.ParqueaderoServicio;
import parklibre.vista.Formato;

/**
 * Verificación en consola de los 8 casos de prueba del enunciado.
 * Usa una base de datos aparte (casos_prueba.db), así no toca los datos de la aplicación.
 * Los mismos casos se pueden hacer a mano desde la ventana.
 *
 * @author Santiago Rodriguez
 */
public class CasosDePrueba {

    private static final String ARCHIVO = "casos_prueba.db";
    private static int fallas = 0;

    public static void main(String[] args) throws Exception {
        new File(ARCHIVO).delete();
        ParqueaderoServicio s = abrir();

        titulo("Caso 1: Carro abc123, 2026-11-20 08:10 -> 11:15, con lavado");
        Vehiculo c1 = s.registrar(TipoVehiculo.CARRO, "abc123", "Ana Pérez", t("2026-11-20 08:10"), null, true);
        c1 = s.registrarSalida(c1.getId(), t("2026-11-20 11:15"));
        verificar("identificador en mayúsculas", "ABC123", c1.getIdentificador());
        verificar("total carro ABC123", 27_000, c1.calcularTotal());

        titulo("Caso 2: Moto XYZ12D, 07:00 -> 07:40, sin lavado");
        Vehiculo m = s.registrar(TipoVehiculo.MOTO, "XYZ12D", "Luis Gómez", t("2026-11-20 07:00"), null, false);
        titulo("Caso 7: salida de la moto a las 06:50 del mismo día");
        esperarExcepcion("SalidaInvalidaException", () -> s.registrarSalida(m.getId(), t("2026-11-20 06:50")));
        Vehiculo m2 = s.registrarSalida(m.getId(), t("2026-11-20 07:40"));
        verificar("total moto XYZ12D", 1_500, m2.calcularTotal());
        esperarExcepcion("SalidaInvalidaException (moto ya salió, salida 06:50)",
                () -> s.registrarSalida(m.getId(), t("2026-11-20 06:50")));

        titulo("Caso 3: Bicicleta BIC-0042, 09:00 -> 09:25 y 14:00 -> 16:31");
        Vehiculo b1 = s.registrar(TipoVehiculo.BICICLETA, "BIC-0042", "Sara Ruiz", t("2026-11-20 09:00"),
                t("2026-11-20 09:25"), false);
        Vehiculo b2 = s.registrar(TipoVehiculo.BICICLETA, "bic-0042", "Sara Ruiz", t("2026-11-20 14:00"),
                t("2026-11-20 16:31"), false);
        verificar("bicicleta 25 minutos", 0, b1.calcularTotal());
        verificar("bicicleta 2 h 31 min", 1_500, b2.calcularTotal());

        titulo("Caso 4: Carro DEF456, 2026-11-20 06:00 -> 2026-11-21 14:30, con lavado");
        Vehiculo d = s.registrar(TipoVehiculo.CARRO, "DEF456", "Jorge Díaz", t("2026-11-20 06:00"), null, true);

        titulo("Caso 5: carro con identificador AB12");
        esperarExcepcion("IdentificadorInvalidoException", () ->
                s.registrar(TipoVehiculo.CARRO, "AB12", "Pedro Mora", t("2026-11-20 10:00"), null, false));

        titulo("Caso 6: ingresar el carro DEF456 dos veces sin haber salido");
        esperarExcepcion("VehiculoYaDentroException", () ->
                s.registrar(TipoVehiculo.CARRO, "DEF456", "Jorge Díaz", t("2026-11-20 07:00"), null, false));

        titulo("Consulta a) vehículos dentro");
        List<Vehiculo> dentro = s.vehiculosDentro();
        for (Vehiculo v : dentro) {
            System.out.println("   " + v.getTipo().getNombre() + " " + v.getIdentificador() + " - ingreso "
                    + Formato.fecha(v.getFechaIngreso()));
        }
        verificar("cantidad dentro", 1, dentro.size());

        Vehiculo d2 = s.registrarSalida(d.getId(), t("2026-11-21 14:30"));
        verificar("parqueo DEF456 (25.000 + 25.000)", 50_000, d2.calcularParqueo());
        verificar("total DEF456", 65_000, d2.calcularTotal());

        titulo("Otras validaciones");
        esperarExcepcion("PropietarioInvalidoException", () ->
                s.registrar(TipoVehiculo.MOTO, "QWE34R", "  ", t("2026-11-20 10:00"), null, false));
        esperarExcepcion("IdentificadorInvalidoException (moto con formato de carro)", () ->
                s.registrar(TipoVehiculo.MOTO, "ABC123", "Ana", t("2026-11-20 10:00"), null, false));

        titulo("Caso 8: cerrar y volver a abrir (nueva conexión): todos los vehículos con su total");
        ParqueaderoServicio reabierto = abrir();
        long[] esperados = {65_000, 1_500, 27_000, 0, 1_500};
        List<Vehiculo> todos = reabierto.listarTodos();
        verificar("cantidad de registros", esperados.length, todos.size());
        for (int i = 0; i < todos.size(); i++) {
            Vehiculo v = todos.get(i);
            System.out.printf("   N°%d %-9s %-9s %-11s %s -> %s  total %s%n", v.getId(), v.getClass().getSimpleName(),
                    v.getIdentificador(), v.getPropietario(), Formato.fecha(v.getFechaIngreso()),
                    Formato.fecha(v.getFechaSalida()), Formato.pesos(v.calcularTotal()));
            verificar("total después de recargar (R3) " + v.getIdentificador(), esperados[i], v.calcularTotal());
        }

        titulo("Consulta b) total recaudado por tipo");
        recaudo(reabierto, "2026-11-20", 27_000, 1_500, 1_500);
        recaudo(reabierto, "2026-11-21", 65_000, 0, 0);

        titulo("Editar y eliminar");
        Vehiculo editado = reabierto.actualizar(c1.getId(), TipoVehiculo.CARRO, "ABC123", "Ana María Pérez",
                t("2026-11-20 08:10"), t("2026-11-20 11:15"), false);
        verificar("total sin lavado tras editar", 12_000, reabierto.buscar(editado.getId()).calcularTotal());
        reabierto.eliminar(b1.getId());
        verificar("registros tras eliminar", 4, reabierto.listarTodos().size());

        System.out.println();
        System.out.println(fallas == 0 ? "TODOS LOS CASOS CORRECTOS" : fallas + " CASO(S) CON FALLA");
        new File(ARCHIVO).delete();
        if (fallas > 0) {
            System.exit(1);
        }
    }

    private static ParqueaderoServicio abrir() throws ParqueaderoException {
        ConexionBD conexion = new ConexionBD(ARCHIVO);
        conexion.crearTablas();
        return new ParqueaderoServicio(new VehiculoDAOJdbc(conexion));
    }

    private static void recaudo(ParqueaderoServicio s, String dia, long carro, long moto, long bici)
            throws ParqueaderoException {
        long[] esperado = {carro, moto, bici};
        List<RecaudoPorTipo> lista = s.recaudoPorTipo(LocalDate.parse(dia));
        for (int i = 0; i < lista.size(); i++) {
            verificar("recaudo " + dia + " " + lista.get(i).getTipo().getNombre(), esperado[i], lista.get(i).getTotal());
        }
    }

    private static LocalDateTime t(String texto) {
        return LocalDateTime.parse(texto, Vehiculo.FORMATO_FECHA);
    }

    private static void titulo(String texto) {
        System.out.println();
        System.out.println("== " + texto);
    }

    /** Compara valores en pesos. */
    private static void verificar(String que, long esperado, long obtenido) {
        imprimir(que, esperado == obtenido, Formato.pesos(esperado), Formato.pesos(obtenido));
    }

    private static void verificar(String que, int esperado, int obtenido) {
        imprimir(que, esperado == obtenido, String.valueOf(esperado), String.valueOf(obtenido));
    }

    private static void verificar(String que, String esperado, String obtenido) {
        imprimir(que, esperado.equals(obtenido), esperado, obtenido);
    }

    private static void imprimir(String que, boolean ok, String esperado, String obtenido) {
        if (!ok) {
            fallas++;
        }
        System.out.println("   [" + (ok ? "OK" : "FALLA, se esperaba " + esperado) + "] " + que + ": " + obtenido);
    }

    interface Accion {
        void ejecutar() throws Exception;
    }

    private static void esperarExcepcion(String nombre, Accion accion) {
        try {
            accion.ejecutar();
            fallas++;
            System.out.println("   [FALLA] se esperaba " + nombre + " y no se lanzó");
        } catch (Exception e) {
            boolean ok = nombre.startsWith(e.getClass().getSimpleName());
            if (!ok) {
                fallas++;
            }
            System.out.println("   [" + (ok ? "OK" : "FALLA") + "] " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
