import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PersistenciaBanco {
    private static final String ARCHIVO_BD = "banco_datos.txt";
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void guardarClientes(List<CuentaBancaria> clientes) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARCHIVO_BD))) {
            for (CuentaBancaria c : clientes) {
                String movsUnidos = String.join("||", c.getMovimientos());
                String linea = String.join(";",
                    c.getTitular(),
                    c.getNumeroCuenta(),
                    c.getTipoCuenta().name(),
                    c.getNip(),
                    String.valueOf(c.getSaldo()),
                    String.valueOf(c.isActiva()),
                    String.valueOf(c.getFallosNip()),
                    movsUnidos
                );
                bw.write(linea);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Aviso: no se pudo guardar el archivo de base de datos (" + e.getMessage() + ").");
        }
    }

    public static List<CuentaBancaria> cargarClientes() {
        File archivo = new File(ARCHIVO_BD);
        if (!archivo.exists()) {
            List<CuentaBancaria> iniciales = BaseDatosClientes.crearClientesIniciales();
            guardarClientes(iniciales);
            return iniciales;
        }

        List<CuentaBancaria> cargados = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) continue;
                String[] partes = linea.split(";", -1);
                if (partes.length < 8) continue;

                String titular = partes[0];
                String numCuenta = partes[1];
                TipoCuenta tipo = TipoCuenta.valueOf(partes[2]);
                String nip = partes[3];
                double saldo = Double.parseDouble(partes[4]);
                boolean activa = Boolean.parseBoolean(partes[5]);
                int fallos = Integer.parseInt(partes[6]);
                List<String> movs = partes[7].isEmpty()
                    ? new ArrayList<>()
                    : new ArrayList<>(Arrays.asList(partes[7].split("\\|\\|")));

                CuentaBancaria cuenta = new CuentaBancaria(titular, numCuenta, tipo, nip, saldo);
                cuenta.cargarEstadoInterno(saldo, activa, fallos, movs);
                cargados.add(cuenta);
            }
            BaseDatosClientes.validarSinNipsRepetidos(cargados);
            return cargados;
        } catch (Exception e) {
            System.out.println("Aviso: error al leer " + ARCHIVO_BD + ". Se cargan datos iniciales.");
            return BaseDatosClientes.crearClientesIniciales();
        }
    }

    public static void emitirComprobante(CuentaBancaria cuenta, String operacion, double monto) {
        String folio = "TX-" + System.currentTimeMillis();
        String fecha = LocalDateTime.now().format(FORMATO_FECHA);

        String recibo = String.format(
            "%n================ COMPROBANTE ================%n" +
            "Folio:      %s%n" +
            "Fecha/Hora: %s%n" +
            "Titular:    %s (%s)%n" +
            "Operación:  %s%n" +
            "Monto:      $%.2f%n" +
            "Saldo:      $%.2f%n" +
            "=============================================%n",
            folio, fecha, cuenta.getTitular(), cuenta.getNumeroCuenta(), operacion, monto, cuenta.getSaldo()
        );

        System.out.print(recibo);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter("comprobantes_banco.log", true))) {
            bw.write(recibo);
        } catch (IOException ignored) {
            // Si no se puede escribir el log, el recibo ya se mostró en pantalla
        }
    }
}