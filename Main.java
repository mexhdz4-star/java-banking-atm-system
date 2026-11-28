import java.util.List;
import java.util.Scanner;

public class Main {
    private static final int MAX_FALLOS = 3;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        List<CuentaBancaria> clientes = PersistenciaBanco.cargarClientes();

        boolean sistemaActivo = true;
        while (sistemaActivo) {
            CuentaBancaria cuentaActiva = iniciarSesion(clientes, sc);
            if (cuentaActiva == null) {
                System.out.println("\nAcceso bloqueado tras " + MAX_FALLOS + " fallos de NIP.");
                break;
            }

            ejecutarMenu(cuentaActiva, clientes, sc);
            PersistenciaBanco.guardarClientes(clientes);

            String seguir = Validaciones.leerTextoNoVacio(sc, "\n¿Atender a otro cliente? (s/n): ");
            if (!seguir.equalsIgnoreCase("s")) {
                sistemaActivo = false;
            }
        }

        PersistenciaBanco.guardarClientes(clientes);
        System.out.println("\nDatos guardados. ¡Hasta luego!");
        sc.close();
    }

    private static CuentaBancaria iniciarSesion(List<CuentaBancaria> clientes, Scanner sc) {
        System.out.println("\n=========================================");
        System.out.println("        SISTEMA BANCARIO Y CAJERO");
        System.out.println("=========================================");

        int fallos = 0;
        while (fallos < MAX_FALLOS) {
            String nip = Validaciones.leerNip(sc, "Ingresa tu NIP (4 dígitos): ");
            CuentaBancaria encontrada = BaseDatosClientes.buscarPorNip(clientes, nip);

            if (encontrada != null) {
                if (fallos > 0) {
                    System.out.println("Aviso: hubo " + fallos + " fallo(s) antes de ingresar.");
                }
                System.out.println("\nBienvenido, " + encontrada.getTitular() + ".");
                return encontrada;
            }

            fallos++;
            System.out.println("Fallo de NIP #" + fallos + ". Intentos restantes: " + (MAX_FALLOS - fallos));
        }
        return null;
    }

    private static void ejecutarMenu(CuentaBancaria cuenta, List<CuentaBancaria> clientes, Scanner sc) {
        boolean enSesion = true;

        while (enSesion) {
            imprimirMenu(cuenta);
            int opcion = Validaciones.leerEntero(sc, "Elige una opción: ");

            switch (opcion) {
                case 1 -> OperacionesCajero.consultarSaldo(cuenta);
                case 2 -> OperacionesCajero.depositarDinero(cuenta, sc);
                case 3 -> OperacionesCajero.retirarDinero(cuenta, sc);
                case 4 -> OperacionesCajero.consultarMovimientos(cuenta);
                case 5 -> OperacionesCajero.mostrarInformacionCuenta(cuenta);
                case 6 -> OperacionesCajero.cambiarNip(cuenta, clientes, sc);
                case 7 -> {
                    System.out.println("\nCerrando sesión de " + cuenta.getTitular() + "...");
                    enSesion = false;
                }
                case 8 -> OperacionesCajero.transferirDinero(cuenta, clientes, sc);
                case 9 -> OperacionesCajero.pagarServicio(cuenta, sc);
                case 10 -> OperacionesCajero.abrirCuenta(clientes, sc);
                case 11 -> OperacionesCajero.cerrarCuenta(cuenta, sc);
                case 12 -> OperacionesCajero.reabrirCuenta(cuenta, sc);
                case 13 -> OperacionesCajero.buscarCuentas(clientes, sc);
                case 14 -> OperacionesCajero.listarCuentasBanco(clientes);
                default -> System.out.println("Opción inválida (1 a 14).");
            }
        }
    }

    private static void imprimirMenu(CuentaBancaria cuenta) {
        String estado = cuenta.isActiva() ? "ACTIVA" : "CERRADA";
        System.out.println("\n=========================================");
        System.out.println(" " + cuenta.getTitular() + " | " + cuenta.getTipoCuenta().getDescripcion() + " [" + estado + "]");
        System.out.println("=========================================");
        System.out.println("1. Consultar saldo");
        System.out.println("2. Depositar dinero");
        System.out.println("3. Retirar dinero");
        System.out.println("4. Consultar movimientos");
        System.out.println("5. Mostrar información de cuenta");
        System.out.println("6. Cambiar NIP");
        System.out.println("7. Salir");
        System.out.println("8. Transferir dinero");
        System.out.println("9. Pagar servicio");
        System.out.println("10. [Banco] Abrir nueva cuenta");
        System.out.println("11. [Banco] Cerrar cuenta actual");
        System.out.println("12. [Banco] Reabrir cuenta actual");
        System.out.println("13. [Banco] Buscar cuentas");
        System.out.println("14. [Banco] Listar cuentas del banco");
    }
}