package locadora.modelo;

/** Regras de preço e multa de uma mídia. */
public interface Calculavel {
    /** Valor bruto (sem descontos) para alugar por 'dias' dias. */
    double calcularValorLocacao(int dias);

    /** Multa (sem ajuste de plano) para 'diasAtraso' dias de atraso. */
    double calcularMulta(int diasAtraso);

    /** Prazo padrão de devolução, em dias. */
    int getPrazoDias();
}
