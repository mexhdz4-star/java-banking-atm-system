public class ExcepcionesBanco {

    public static class BancoException extends Exception {
        public BancoException(String mensaje) {
            super(mensaje);
        }
    }

    public static class SaldoInsuficienteException extends BancoException {
        public SaldoInsuficienteException(String mensaje) {
            super(mensaje);
        }
    }

    public static class CuentaCerradaException extends BancoException {
        public CuentaCerradaException(String mensaje) {
            super(mensaje);
        }
    }

    public static class NipInvalidoException extends BancoException {
        public NipInvalidoException(String mensaje) {
            super(mensaje);
        }
    }
}