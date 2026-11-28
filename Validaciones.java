import java.util.Scanner;
import java.util.regex.Pattern;

public class Validaciones {
    private static final Pattern PATRON_NIP = Pattern.compile("^\\d{4}$");
    private static final Pattern PATRON_CUENTA = Pattern.compile("^\\d{4}-\\d{4}$");
    private static final Pattern PATRON_NOMBRE = Pattern.compile("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]{2,50}$");
    private static final Pattern PATRON_REFERENCIA = Pattern.compile("^[a-zA-Z0-9-]{4,20}$");

    public static int leerEntero(Scanner sc, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            if (sc.hasNextInt()) {
                int val = sc.nextInt();
                sc.nextLine();
                return val;
            }
            System.out.println("Entrada inválida: ingresa un número entero.");
            sc.nextLine();
        }
    }

    public static double leerMontoPositivo(Scanner sc, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            if (sc.hasNextDouble()) {
                double monto = sc.nextDouble();
                sc.nextLine();
                if (monto > 0) {
                    return monto;
                }
                System.out.println("Entrada inválida: el monto debe ser mayor a $0.00.");
            } else {
                System.out.println("Entrada inválida: ingresa un número válido.");
                sc.nextLine();
            }
        }
    }

    public static String leerNip(Scanner sc, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = sc.nextLine().trim();
            if (PATRON_NIP.matcher(entrada).matches()) {
                return entrada;
            }
            System.out.println("Entrada inválida (Regex \\d{4}): el NIP debe tener exactamente 4 dígitos.");
        }
    }

    public static String leerNumeroCuenta(Scanner sc, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = sc.nextLine().trim();
            if (PATRON_CUENTA.matcher(entrada).matches()) {
                return entrada;
            }
            System.out.println("Formato inválido (Regex \\d{4}-\\d{4}): usa formato como 1006-2026.");
        }
    }

    public static String leerNombreTitular(Scanner sc, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = sc.nextLine().trim();
            if (PATRON_NOMBRE.matcher(entrada).matches()) {
                return entrada;
            }
            System.out.println("Nombre inválido: usa solo letras y espacios (2 a 50 caracteres).");
        }
    }

    public static String leerReferenciaServicio(Scanner sc, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = sc.nextLine().trim();
            if (PATRON_REFERENCIA.matcher(entrada).matches()) {
                return entrada;
            }
            System.out.println("Referencia inválida: usa 4 a 20 caracteres alfanuméricos o guiones.");
        }
    }

    public static String leerTextoNoVacio(Scanner sc, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = sc.nextLine().trim();
            if (!entrada.isEmpty()) {
                return entrada;
            }
            System.out.println("Entrada inválida: no puede estar vacío.");
        }
    }

    public static TipoCuenta leerTipoCuenta(Scanner sc) {
        while (true) {
            System.out.println("Selecciona tipo de cuenta:");
            System.out.println("1. Débito Estándar");
            System.out.println("2. Ahorro");
            System.out.println("3. Nómina");
            int op = leerEntero(sc, "Tipo (1-3): ");
            switch (op) {
                case 1 -> { return TipoCuenta.DEBITO; }
                case 2 -> { return TipoCuenta.AHORRO; }
                case 3 -> { return TipoCuenta.NOMINA; }
                default -> System.out.println("Opción inválida (1 a 3).");
            }
        }
    }
}