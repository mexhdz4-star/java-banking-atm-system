public enum TipoCuenta {
    DEBITO("Débito Estándar", 10000.00, 50000.00, 0.0),
    AHORRO("Ahorro", 8000.00, 50000.00, 0.02),       // 2% interés simulado al consultar rendimiento
    NOMINA("Nómina", 15000.00, 80000.00, 0.005);     // 0.5% beneficio simulado

    private final String descripcion;
    private final double limiteRetiro;
    private final double limiteDeposito;
    private final double tasaSimulada;

    TipoCuenta(String descripcion, double limiteRetiro, double limiteDeposito, double tasaSimulada) {
        this.descripcion = descripcion;
        this.limiteRetiro = limiteRetiro;
        this.limiteDeposito = limiteDeposito;
        this.tasaSimulada = tasaSimulada;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getLimiteRetiro() {
        return limiteRetiro;
    }

    public double getLimiteDeposito() {
        return limiteDeposito;
    }

    public double getTasaSimulada() {
        return tasaSimulada;
    }
}