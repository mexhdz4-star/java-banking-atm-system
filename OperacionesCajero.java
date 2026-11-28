import java.util.List;
import java.util.Scanner;

public class OperacionesCajero {
    private static final int[] DENOMINACIONES = {500, 200, 100, 50};

    public static void consultarSaldo(CuentaBancaria cuenta) {
        System.out.printf("%nSaldo disponible: $%.2f%n", cuenta.getSaldo());
        double proyeccion = cuenta.getSaldo() * (1 + cuenta.getTipoCuenta().getTasaSimulada());
        System.out.printf("Proyección (%s, %.1f%%): $%.2f%n",
            cuenta.getTipoCuenta().getDescripcion(),
            cuenta.getTipoCuenta().getTasaSimulada() * 100,
            proyeccion
        );
    }

    public static void depositarDinero(CuentaBancaria cuenta, Scanner sc) {
        try {
            verificarActiva(cuenta);
            double monto = Validaciones.leerMontoPositivo(sc, "\nMonto a depositar: $");
            double limite = cuenta.getTipoCuenta().getLimiteDeposito();

            if (monto > limite) {
                throw new ExcepcionesBanco.BancoException(
                    String.format("Excede el límite por depósito para %s ($%.2f).", cuenta.getTipoCuenta().getDescripcion(), limite)
                );
            }

            cuenta.setSaldo(cuenta.getSaldo() + monto);
            cuenta.registrarMovimiento("Depósito: +$" + String.format("%.2f", monto));
            PersistenciaBanco.emitirComprobante(cuenta, "Depósito en efectivo", monto);
        } catch (ExcepcionesBanco.BancoException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void retirarDinero(CuentaBancaria cuenta, Scanner sc) {
        try {
            verificarActiva(cuenta);
            double monto = Validaciones.leerMontoPositivo(sc, "\nMonto a retirar (múltiplo de $50): $");
            double limite = cuenta.getTipoCuenta().getLimiteRetiro();

            if (monto % 50 != 0) {
                throw new ExcepcionesBanco.BancoException("El cajero solo entrega billetes múltiplos de $50.");
            }
            if (monto > limite) {
                throw new ExcepcionesBanco.BancoException(
                    String.format("Excede el límite por retiro para %s ($%.2f).", cuenta.getTipoCuenta().getDescripcion(), limite)
                );
            }
            if (monto > cuenta.getSaldo()) {
                throw new ExcepcionesBanco.SaldoInsuficienteException("Fondos insuficientes.");
            }

            cuenta.setSaldo(cuenta.getSaldo() - monto);
            cuenta.registrarMovimiento("Retiro: -$" + String.format("%.2f", monto));
            imprimirDesgloseBilletes((int) monto);
            PersistenciaBanco.emitirComprobante(cuenta, "Retiro de efectivo", monto);
        } catch (ExcepcionesBanco.BancoException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void consultarMovimientos(CuentaBancaria cuenta) {
        System.out.println("\n--- MOVIMIENTOS ---");
        List<String> lista = cuenta.getMovimientos();
        if (lista.isEmpty()) {
            System.out.println("Sin movimientos.");
            return;
        }
        for (int i = 0; i < lista.size(); i++) {
            System.out.println((i + 1) + ". " + lista.get(i));
        }
    }

    public static void mostrarInformacionCuenta(CuentaBancaria cuenta) {
        System.out.println("\n--- INFORMACIÓN DE CUENTA ---");
        System.out.println("Titular:       " + cuenta.getTitular());
        System.out.println("Cuenta:        " + cuenta.getNumeroCuenta());
        System.out.println("Tipo:          " + cuenta.getTipoCuenta().getDescripcion());
        System.out.println("Estado:        " + (cuenta.isActiva() ? "ACTIVA" : "CERRADA"));
        System.out.printf("Saldo:         $%.2f%n", cuenta.getSaldo());
        System.out.println("Fallos de NIP: " + cuenta.getFallosNip());
    }

    public static void cambiarNip(CuentaBancaria cuenta, List<CuentaBancaria> clientes, Scanner sc) {
        try {
            verificarActiva(cuenta);
            String actual = Validaciones.leerNip(sc, "\nNIP actual: ");
            if (!cuenta.validarNip(actual)) {
                cuenta.registrarFalloNip();
                throw new ExcepcionesBanco.NipInvalidoException("NIP actual incorrecto (fallos: " + cuenta.getFallosNip() + ").");
            }

            String nuevo = Validaciones.leerNip(sc, "Nuevo NIP (4 dígitos): ");
            if (nuevo.equals(actual)) {
                throw new ExcepcionesBanco.BancoException("El nuevo NIP debe ser distinto al actual.");
            }
            if (BaseDatosClientes.existeNipEnSistema(clientes, nuevo)) {
                throw new ExcepcionesBanco.BancoException("Ese NIP ya pertenece a otro cliente.");
            }

            cuenta.cambiarNip(actual, nuevo);
            System.out.println("NIP actualizado correctamente.");
        } catch (ExcepcionesBanco.BancoException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void transferirDinero(CuentaBancaria origen, List<CuentaBancaria> clientes, Scanner sc) {
        try {
            verificarActiva(origen);
            System.out.println("\n--- TRANSFERIR DINERO ---");
            String numDestino = Validaciones.leerNumeroCuenta(sc, "Cuenta destino (0000-0000): ");
            CuentaBancaria destino = BaseDatosClientes.buscarPorNumeroCuenta(clientes, numDestino);

            if (destino == null) {
                throw new ExcepcionesBanco.BancoException("No se encontró la cuenta destino.");
            }
            if (destino == origen) {
                throw new ExcepcionesBanco.BancoException("No puedes transferir a tu misma cuenta.");
            }
            if (!destino.isActiva()) {
                throw new ExcepcionesBanco.CuentaCerradaException("La cuenta destino está CERRADA.");
            }

            double monto = Validaciones.leerMontoPositivo(sc, "Monto a transferir a " + destino.getTitular() + ": $");
            if (monto > origen.getSaldo()) {
                throw new ExcepcionesBanco.SaldoInsuficienteException("Saldo insuficiente.");
            }

            origen.setSaldo(origen.getSaldo() - monto);
            destino.setSaldo(destino.getSaldo() + monto);

            String fmt = String.format("%.2f", monto);
            origen.registrarMovimiento("Transferencia a " + destino.getTitular() + " (" + destino.getNumeroCuenta() + "): -$" + fmt);
            destino.registrarMovimiento("Transferencia de " + origen.getTitular() + " (" + origen.getNumeroCuenta() + "): +$" + fmt);

            PersistenciaBanco.emitirComprobante(origen, "Transferencia enviada a " + destino.getNumeroCuenta(), monto);
        } catch (ExcepcionesBanco.BancoException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void pagarServicio(CuentaBancaria cuenta, Scanner sc) {
        try {
            verificarActiva(cuenta);
            System.out.println("\n--- PAGO DE SERVICIOS ---");
            System.out.println("1. Luz (CFE)  2. Agua  3. Internet  4. Telefonía");
            int op = Validaciones.leerEntero(sc, "Servicio (1-4): ");
            String servicio = switch (op) {
                case 1 -> "Luz (CFE)";
                case 2 -> "Agua";
                case 3 -> "Internet";
                case 4 -> "Telefonía";
                default -> throw new ExcepcionesBanco.BancoException("Servicio no válido.");
            };

            String referencia = Validaciones.leerReferenciaServicio(sc, "Número de referencia: ");
            double monto = Validaciones.leerMontoPositivo(sc, "Monto a pagar: $");

            if (monto > cuenta.getSaldo()) {
                throw new ExcepcionesBanco.SaldoInsuficienteException("Saldo insuficiente para pagar " + servicio + ".");
            }

            cuenta.setSaldo(cuenta.getSaldo() - monto);
            cuenta.registrarMovimiento("Pago " + servicio + " [Ref: " + referencia + "]: -$" + String.format("%.2f", monto));
            PersistenciaBanco.emitirComprobante(cuenta, "Pago de " + servicio + " (" + referencia + ")", monto);
        } catch (ExcepcionesBanco.BancoException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void abrirCuenta(List<CuentaBancaria> clientes, Scanner sc) {
        try {
            System.out.println("\n--- ABRIR NUEVA CUENTA ---");
            String titular = Validaciones.leerNombreTitular(sc, "Nombre del titular: ");
            String numCuenta = Validaciones.leerNumeroCuenta(sc, "Número de cuenta (ej. 1006-2026): ");

            if (BaseDatosClientes.buscarPorNumeroCuenta(clientes, numCuenta) != null) {
                throw new ExcepcionesBanco.BancoException("El número de cuenta ya existe.");
            }

            TipoCuenta tipo = Validaciones.leerTipoCuenta(sc);
            String nip = Validaciones.leerNip(sc, "NIP de 4 dígitos: ");
            if (BaseDatosClientes.existeNipEnSistema(clientes, nip)) {
                throw new ExcepcionesBanco.BancoException("Ese NIP ya está asignado a otro cliente.");
            }

            double saldoInicial = Validaciones.leerMontoPositivo(sc, "Depósito inicial: $");
            CuentaBancaria nueva = new CuentaBancaria(titular, numCuenta, tipo, nip, saldoInicial);
            clientes.add(nueva);
            System.out.println("Cuenta abierta con éxito para " + titular + ".");
        } catch (ExcepcionesBanco.BancoException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void cerrarCuenta(CuentaBancaria cuenta, Scanner sc) {
        try {
            System.out.println("\n--- CERRAR CUENTA ---");
            String nip = Validaciones.leerNip(sc, "Confirma tu NIP: ");
            if (!cuenta.validarNip(nip)) {
                cuenta.registrarFalloNip();
                throw new ExcepcionesBanco.NipInvalidoException("NIP incorrecto.");
            }
            cuenta.cerrarCuenta();
            System.out.println("Cuenta cerrada.");
        } catch (ExcepcionesBanco.BancoException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void reabrirCuenta(CuentaBancaria cuenta, Scanner sc) {
        try {
            System.out.println("\n--- REABRIR CUENTA ---");
            String nip = Validaciones.leerNip(sc, "Confirma tu NIP: ");
            if (!cuenta.validarNip(nip)) {
                cuenta.registrarFalloNip();
                throw new ExcepcionesBanco.NipInvalidoException("NIP incorrecto.");
            }
            cuenta.reabrirCuenta();
            System.out.println("Cuenta reactivada.");
        } catch (ExcepcionesBanco.BancoException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void buscarCuentas(List<CuentaBancaria> clientes, Scanner sc) {
        System.out.println("\n--- BUSCAR CUENTAS ---");
        String criterio = Validaciones.leerTextoNoVacio(sc, "Buscar por nombre o número de cuenta: ");
        List<CuentaBancaria> halladas = BaseDatosClientes.buscarPorTitular(clientes, criterio);

        CuentaBancaria porNum = BaseDatosClientes.buscarPorNumeroCuenta(clientes, criterio);
        if (porNum != null && !halladas.contains(porNum)) {
            halladas.add(porNum);
        }

        if (halladas.isEmpty()) {
            System.out.println("No se encontraron cuentas coincidentes.");
            return;
        }

        for (CuentaBancaria c : halladas) {
            System.out.printf("- %s | %s | %s | [%s] | $%.2f%n",
                c.getTitular(), c.getNumeroCuenta(), c.getTipoCuenta().getDescripcion(),
                c.isActiva() ? "ACTIVA" : "CERRADA", c.getSaldo()
            );
        }
    }

    public static void listarCuentasBanco(List<CuentaBancaria> clientes) {
        System.out.println("\n--- CUENTAS DEL BANCO ---");
        for (int i = 0; i < clientes.size(); i++) {
            CuentaBancaria c = clientes.get(i);
            System.out.printf("%d. %s | %s | %s | [%s] | $%.2f%n",
                (i + 1), c.getTitular(), c.getNumeroCuenta(), c.getTipoCuenta().getDescripcion(),
                c.isActiva() ? "ACTIVA" : "CERRADA", c.getSaldo()
            );
        }
    }

    private static void verificarActiva(CuentaBancaria cuenta) throws ExcepcionesBanco.CuentaCerradaException {
        if (!cuenta.isActiva()) {
            throw new ExcepcionesBanco.CuentaCerradaException("La cuenta está CERRADA para esta operación.");
        }
    }

    private static void imprimirDesgloseBilletes(int monto) {
        int restante = monto;
        System.out.println("Desglose de billetes:");
        for (int billete : DENOMINACIONES) {
            int cantidad = restante / billete;
            restante %= billete;
            if (cantidad > 0) {
                System.out.println("  " + cantidad + " billete(s) de $" + billete);
            }
        }
    }
}