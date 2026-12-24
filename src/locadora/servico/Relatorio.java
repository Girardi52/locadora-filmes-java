package locadora.servico;

import java.util.ArrayList;
import java.util.List;

/** Resultado tabular de um relatório (usado na tela e na exportação para texto). */
public class Relatorio {
    private final String titulo;
    private final String[] colunas;
    private final List<String[]> linhas = new ArrayList<>();
    private String rodape = "";

    public Relatorio(String titulo, String... colunas) { this.titulo = titulo; this.colunas = colunas; }

    public void adicionar(String... linha) { linhas.add(linha); }
    public void setRodape(String r) { rodape = r; }

    public String getTitulo() { return titulo; }
    public String[] getColunas() { return colunas; }
    public List<String[]> getLinhas() { return linhas; }
    public String getRodape() { return rodape; }

    public String paraTexto() {
        StringBuilder sb = new StringBuilder(titulo).append("\n").append("=".repeat(titulo.length())).append("\n");
        sb.append(String.join(" | ", colunas)).append("\n");
        for (String[] l : linhas) sb.append(String.join(" | ", l)).append("\n");
        if (!rodape.isEmpty()) sb.append("\n").append(rodape).append("\n");
        return sb.toString();
    }
}
