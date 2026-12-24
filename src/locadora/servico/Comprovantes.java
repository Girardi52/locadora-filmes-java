package locadora.servico;

import locadora.modelo.*;

import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Comprovantes {
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static String real(double v) { return String.format(java.util.Locale.forLanguageTag("pt-BR"), "R$ %.2f", v); }
    public static String data(LocalDate d) { return d == null ? "-" : d.format(F); }

    public static String locacao(Locacao l) {
        StringBuilder sb = new StringBuilder();
        sb.append("========== COMPROVANTE DE LOCAÇÃO Nº ").append(l.getId()).append(" ==========\n");
        sb.append("Cliente: ").append(l.getCliente().getNome()).append(" - Plano ").append(l.getCliente().getPlano()).append("\n");
        sb.append("Data: ").append(data(l.getData())).append("\n\n");
        for (ItemLocacao i : l.getItens())
            sb.append(String.format("%-30s %10s  devolver até %s%n", i.getFilme().getTitulo(),
                    real(i.getValor()), data(i.getDataPrevista())));
        sb.append("\nSubtotal:            ").append(real(l.getBruto()));
        sb.append("\nDesconto promoção:   ").append(real(l.getDescontoPromocao()));
        sb.append("\nDesconto do plano:   ").append(real(l.getDescontoPlano()));
        sb.append("\nTOTAL:               ").append(real(l.getTotal())).append("\n");
        return sb.toString();
    }

    public static String devolucao(List<ItemLocacao> itens, LocalDate dataDevolucao) {
        StringBuilder sb = new StringBuilder("========== COMPROVANTE DE DEVOLUÇÃO ==========\n");
        sb.append("Data da devolução: ").append(data(dataDevolucao)).append("\n\n");
        double totalMulta = 0;
        for (ItemLocacao i : itens) {
            sb.append(String.format("%-30s cliente %s | previsto %s | atraso %d dia(s) | multa %s%n",
                    i.getFilme().getTitulo(), i.getLocacao().getCliente().getNome(),
                    data(i.getDataPrevista()), i.diasAtraso(dataDevolucao), real(i.getMulta())));
            totalMulta += i.getMulta();
        }
        sb.append("\nTOTAL DE MULTAS: ").append(real(totalMulta)).append("\n");
        return sb.toString();
    }

    /** Grava o texto em <pasta>/<nome>.txt e devolve o arquivo. */
    public static File salvar(File pasta, String nome, String texto) throws IOException {
        pasta.mkdirs();
        File arquivo = new File(pasta, nome + ".txt");
        try (PrintStream ps = new PrintStream(arquivo, "UTF-8")) {
            ps.print(texto);
        }
        return arquivo;
    }
}
