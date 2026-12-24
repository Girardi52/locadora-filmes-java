package locadora.dao;

import locadora.modelo.*;

import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;


public class ArquivoDao {
    private final File pasta;

    public ArquivoDao(File pasta) { //construtor 
        this.pasta = pasta;
        pasta.mkdirs();
    }

    
    /** Lê o arquivo linha a linha (InputStream -> InputStreamReader -> BufferedReader). */
    private List<String[]> ler(String arquivo) {
        List<String[]> linhas = new ArrayList<>();
        File f = new File(pasta, arquivo);
        if (!f.exists()) return linhas;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"))) {
            String linha = br.readLine();
            while (linha != null) {
                if (!linha.trim().isEmpty()) linhas.add(linha.split(";", -1));
                linha = br.readLine();
            }
        } catch (IOException e) { throw new RuntimeException("Erro lendo " + arquivo, e); }
        return linhas;
    }

    /** Grava o arquivo (OutputStream -> OutputStreamWriter -> BufferedWriter). */
    private void gravar(String arquivo, List<String> linhas) {
        File f = new File(pasta, arquivo);
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(f), "UTF-8"))) {
            for (String l : linhas) { bw.write(l); bw.newLine(); }
        } catch (IOException e) { throw new RuntimeException("Erro gravando " + arquivo, e); }
    }

    private static String limpa(String s) { return s.replace(";", ",").replace("\n", " "); }
    private static String data(LocalDate d) { return d == null ? "" : d.toString(); }
    private static LocalDate data(String s) { return s.isEmpty() ? null : LocalDate.parse(s); }

    public boolean existeFilmes() { return new File(pasta, "filmes.txt").exists(); }

    // ---------- filmes ----------
    public List<Midia> carregarFilmes() {
        List<Midia> lista = new ArrayList<>();
        for (String[] c : ler("filmes.txt"))
            lista.add(Midia.criar(Categoria.valueOf(c[0]), Integer.parseInt(c[1]), c[2], c[3],
                    Integer.parseInt(c[4]), Integer.parseInt(c[5]), Integer.parseInt(c[6]),
                    Integer.parseInt(c[7]), Integer.parseInt(c[8])));
        return lista;
    }

    public void salvarFilmes(List<Midia> filmes) {
        gravar("filmes.txt", filmes.stream().map(f -> String.join(";",
                f.getCategoria().name(), "" + f.getId(), limpa(f.getTitulo()), limpa(f.getGenero()),
                "" + f.getAno(), "" + f.getDuracao(), "" + f.getClassificacao(),
                "" + f.getCopiasTotal(), "" + f.getCopiasDisponiveis())).collect(Collectors.toList()));
    }

    // ---------- clientes ----------
    public List<Cliente> carregarClientes() {
        List<Cliente> lista = new ArrayList<>();
        for (String[] c : ler("clientes.txt"))
            lista.add(new Cliente(Integer.parseInt(c[0]), c[1], c[2], LocalDate.parse(c[3]), Plano.valueOf(c[4])));
        return lista;
    }

    public void salvarClientes(List<Cliente> clientes) {
        gravar("clientes.txt", clientes.stream().map(c -> String.join(";",
                "" + c.getId(), limpa(c.getNome()), c.getCpf(), c.getNascimento().toString(),
                c.getPlano().name())).collect(Collectors.toList()));
    }

    // ---------- locações (cabeçalho em locacoes.txt, itens em itens.txt) ----------
    public List<Locacao> carregarLocacoes(List<Midia> filmes, List<Cliente> clientes) {
        Map<Integer, Locacao> porId = new LinkedHashMap<>();
        for (String[] c : ler("locacoes.txt")) {
            Cliente cli = clientes.stream().filter(x -> x.getId() == Integer.parseInt(c[1])).findFirst().orElse(null);
            if (cli == null) continue;
            Locacao l = new Locacao(Integer.parseInt(c[0]), cli, LocalDate.parse(c[2]));
            l.restaurarTotais(Double.parseDouble(c[3]), Double.parseDouble(c[4]),
                    Double.parseDouble(c[5]), Double.parseDouble(c[6]));
            porId.put(l.getId(), l);
        }
        for (String[] c : ler("itens.txt")) {
            Locacao l = porId.get(Integer.parseInt(c[0]));
            Midia f = filmes.stream().filter(x -> x.getId() == Integer.parseInt(c[1])).findFirst().orElse(null);
            if (l == null || f == null) continue;
            ItemLocacao it = new ItemLocacao(f, Double.parseDouble(c[2]), LocalDate.parse(c[3]));
            l.adicionarItem(it);
            if (!c[4].isEmpty()) it.restaurarDevolucao(data(c[4]), Double.parseDouble(c[5]));
        }
        return new ArrayList<>(porId.values());
    }

    public void salvarLocacoes(List<Locacao> locacoes) {
        List<String> cab = new ArrayList<>(), itens = new ArrayList<>();
        for (Locacao l : locacoes) {
            cab.add(String.join(";", "" + l.getId(), "" + l.getCliente().getId(), l.getData().toString(),
                    "" + l.getBruto(), "" + l.getDescontoPromocao(), "" + l.getDescontoPlano(), "" + l.getTotal()));
            for (ItemLocacao i : l.getItens())
                itens.add(String.join(";", "" + l.getId(), "" + i.getFilme().getId(), "" + i.getValor(),
                        i.getDataPrevista().toString(), data(i.getDataDevolucao()), "" + i.getMulta()));
        }
        gravar("locacoes.txt", cab);
        gravar("itens.txt", itens);
    }
}
