import java.util.ArrayList;
import java.util.List;

public class BaseDatosClientes {

    public static List<CuentaBancaria> crearClientesIniciales() {
        List<CuentaBancaria> clientes = new ArrayList<>();
        clientes.add(new CuentaBancaria("Josué", "1001-2026", TipoCuenta.DEBITO, "1111", 8500.00));
        clientes.add(new CuentaBancaria("Salvador", "1002-2026", TipoCuenta.AHORRO, "2222", 6200.00));
        clientes.add(new CuentaBancaria("Izhar", "1003-2026", TipoCuenta.DEBITO, "3333", 4750.00));
        clientes.add(new CuentaBancaria("Julián", "1004-2026", TipoCuenta.NOMINA, "4444", 9100.00));
        clientes.add(new CuentaBancaria("Carlos", "1005-2026", TipoCuenta.AHORRO, "5555", 3400.00));

        validarSinNipsRepetidos(clientes);
        return clientes;
    }

    public static CuentaBancaria buscarPorNip(List<CuentaBancaria> clientes, String nip) {
        for (CuentaBancaria c : clientes) {
            if (c.validarNip(nip)) {
                return c;
            }
        }
        return null;
    }

    public static CuentaBancaria buscarPorNumeroCuenta(List<CuentaBancaria> clientes, String numeroCuenta) {
        for (CuentaBancaria c : clientes) {
            if (c.getNumeroCuenta().equalsIgnoreCase(numeroCuenta)) {
                return c;
            }
        }
        return null;
    }

    public static List<CuentaBancaria> buscarPorTitular(List<CuentaBancaria> clientes, String termino) {
        List<CuentaBancaria> resultados = new ArrayList<>();
        String filtro = termino.toLowerCase();
        for (CuentaBancaria c : clientes) {
            if (c.getTitular().toLowerCase().contains(filtro)) {
                resultados.add(c);
            }
        }
        return resultados;
    }

    public static boolean existeNipEnSistema(List<CuentaBancaria> clientes, String nip) {
        return buscarPorNip(clientes, nip) != null;
    }

    public static void validarSinNipsRepetidos(List<CuentaBancaria> clientes) {
        for (int i = 0; i < clientes.size(); i++) {
            for (int j = i + 1; j < clientes.size(); j++) {
                if (clientes.get(i).getNip().equals(clientes.get(j).getNip())) {
                    throw new IllegalStateException(
                        "NIP duplicado (" + clientes.get(i).getNip() + ") entre " +
                        clientes.get(i).getTitular() + " y " + clientes.get(j).getTitular()
                    );
                }
            }
        }
    }
}