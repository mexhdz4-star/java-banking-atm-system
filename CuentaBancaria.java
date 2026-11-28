import java.util.ArrayList;
import java.util.List;

public class CuentaBancaria {
    private static final int MAX_MOVIMIENTOS = 20;

    private String titular;
    private String numeroCuenta;
    private TipoCuenta tipoCuenta;
    private String nip; // String para conservar ceros a la izquierda (ej. "0123")
    private double saldo;
    private boolean activa;
    private int fallosNip;
    private List<String> movimientos;

    public CuentaBancaria(String titular, String numeroCuenta, TipoCuenta tipoCuenta, String nip, double saldoInicial) {
        this.titular = titular;
        this.numeroCuenta = numeroCuenta;
        this.tipoCuenta = tipoCuenta;
        this.nip = nip;
        this.saldo = saldoInicial;
        this.activa = true;
        this.fallosNip = 0;
        this.movimientos = new ArrayList<>();
        registrarMovimiento("Apertura " + tipoCuenta.getDescripcion() + " ($" + String.format("%.2f", saldoInicial) + ")");
    }

    public boolean validarNip(String nipIngresado) {
        return this.nip.equals(nipIngresado);
    }

    public void registrarFalloNip() {
        this.fallosNip++;
    }

    public void cambiarNip(String nipActual, String nuevoNip) throws ExcepcionesBanco.NipInvalidoException {
        if (!validarNip(nipActual)) {
            registrarFalloNip();
            throw new ExcepcionesBanco.NipInvalidoException("NIP actual incorrecto.");
        }
        this.nip = nuevoNip;
        registrarMovimiento("Cambio de NIP");
    }

    public void cerrarCuenta() throws ExcepcionesBanco.CuentaCerradaException {
        if (!this.activa) {
            throw new ExcepcionesBanco.CuentaCerradaException("La cuenta ya se encuentra CERRADA.");
        }
        if (this.saldo > 0) {
            double retiroFinal = this.saldo;
            this.saldo = 0.0;
            registrarMovimiento("Liquidación al cerrar cuenta: -$" + String.format("%.2f", retiroFinal));
        }
        this.activa = false;
        registrarMovimiento("Cuenta cerrada");
    }

    public void reabrirCuenta() throws ExcepcionesBanco.BancoException {
        if (this.activa) {
            throw new ExcepcionesBanco.BancoException("La cuenta ya está ACTIVA.");
        }
        this.activa = true;
        registrarMovimiento("Cuenta reabierta");
    }

    public void registrarMovimiento(String detalle) {
        if (movimientos.size() >= MAX_MOVIMIENTOS) {
            movimientos.remove(0);
        }
        movimientos.add(detalle);
    }

    // Métodos auxiliares para persistencia
    public void cargarEstadoInterno(double saldo, boolean activa, int fallosNip, List<String> movimientosCargados) {
        this.saldo = saldo;
        this.activa = activa;
        this.fallosNip = fallosNip;
        this.movimientos.clear();
        for (String mov : movimientosCargados) {
            registrarMovimiento(mov);
        }
    }

    public String getTitular() { return titular; }
    public String getNumeroCuenta() { return numeroCuenta; }
    public TipoCuenta getTipoCuenta() { return tipoCuenta; }
    public String getNip() { return nip; }
    public double getSaldo() { return saldo; }
    public void setSaldo(double saldo) { this.saldo = saldo; }
    public boolean isActiva() { return activa; }
    public int getFallosNip() { return fallosNip; }
    public List<String> getMovimientos() { return movimientos; }
}