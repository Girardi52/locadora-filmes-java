package locadora.modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Um filme dentro de uma locação. */
public class ItemLocacao {
    private Locacao locacao;           // preenchido por Locacao.adicionarItem
    private final Midia filme;
    private final double valor;        // valor bruto do item
    private final LocalDate dataPrevista;
    private LocalDate dataDevolucao;   // null enquanto não devolvido
    private double multa;

    public ItemLocacao(Midia filme, double valor, LocalDate dataPrevista) {
        this.filme = filme; this.valor = valor; this.dataPrevista = dataPrevista;
    }

    public boolean isAberto() { return dataDevolucao == null; }

    /** Dias de atraso em relação a uma data de referência. */
    public int diasAtraso(LocalDate referencia) {
        return (int) Math.max(0, ChronoUnit.DAYS.between(dataPrevista, referencia));
    }

    /** Multa já com o fator do plano do cliente. */
    public double calcularMulta(LocalDate referencia) {
        double m = filme.calcularMulta(diasAtraso(referencia)) * locacao.getCliente().getPlano().getFatorMulta();
        return Math.round(m * 100) / 100.0;
    }

    public void devolver(LocalDate data) {
        this.multa = calcularMulta(data);
        this.dataDevolucao = data;
    }

    // usado ao carregar do arquivo
    public void restaurarDevolucao(LocalDate data, double multa) { this.dataDevolucao = data; this.multa = multa; }

    public Locacao getLocacao() { return locacao; }
    void setLocacao(Locacao l) { this.locacao = l; }
    public Midia getFilme() { return filme; }
    public double getValor() { return valor; }
    public LocalDate getDataPrevista() { return dataPrevista; }
    public LocalDate getDataDevolucao() { return dataDevolucao; }
    public double getMulta() { return multa; }
}
