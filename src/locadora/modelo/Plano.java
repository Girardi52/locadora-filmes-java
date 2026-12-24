package locadora.modelo;

/** Plano do cliente: desconto, dias extras de prazo e fator aplicado na multa. */
public enum Plano {
    COMUM("Comum", 0.00, 0, 1.0),
    PREMIUM("Premium", 0.15, 2, 0.5),
    ESTUDANTE("Estudante", 0.10, 0, 0.8);

    private final String nome;
    private final double desconto;
    private final int diasExtras;
    private final double fatorMulta;

    Plano(String nome, double desconto, int diasExtras, double fatorMulta) {
        this.nome = nome; this.desconto = desconto;
        this.diasExtras = diasExtras; this.fatorMulta = fatorMulta;
    }
    public double getDesconto() { return desconto; }
    public int getDiasExtras() { return diasExtras; }
    public double getFatorMulta() { return fatorMulta; }
    @Override public String toString() { return nome; }
}
