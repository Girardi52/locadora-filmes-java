package locadora.servico;

import locadora.dao.ArquivoDao;
import locadora.excecao.*;
import locadora.modelo.*;
import locadora.util.Cpf;

import java.io.File;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/** Regras de negócio. A interface gráfica só chama esta classe (separação UI x negócio). */
public class LocadoraService {
    private final ArquivoDao dao;
    private final List<Midia> filmes;
    private final List<Cliente> clientes;
    private final List<Locacao> locacoes;
    private final List<Promocao> promocoes = new ArrayList<>();

    public LocadoraService(File pastaDados) {
        dao = new ArquivoDao(pastaDados);
        filmes = dao.carregarFilmes();
        clientes = dao.carregarClientes();
        locacoes = dao.carregarLocacoes(filmes, clientes);
        promocoes.add(new LeveTresPagueDois());
    }

    // ================= FILMES  =================
    public List<Midia> getFilmes() { return filmes; }

    public Midia buscarFilme(int id) {
        return filmes.stream().filter(f -> f.getId() == id).findFirst().orElse(null);
    }

    /** Gêneros existentes, sem repetição e em ordem alfabética (TreeSet). */
    public Set<String> getGeneros() {
        Set<String> generos = new TreeSet<>();
        for (Midia f : filmes) generos.add(f.getGenero());
        return generos;
    }

    /** Cria (id = 0) ou atualiza um filme. */
    public Midia salvarFilme(int id, Categoria cat, String titulo, String genero, int ano,
                             int duracao, int classificacao, int copias) throws LocadoraException {
        if (titulo.trim().isEmpty()) throw new LocadoraException("Informe o título do filme.");
        if (genero.trim().isEmpty()) throw new LocadoraException("Informe o gênero.");
        if (ano < 1888 || ano > LocalDate.now().getYear() + 1) throw new LocadoraException("Ano inválido.");
        if (duracao <= 0) throw new LocadoraException("A duração deve ser maior que zero.");
        if (copias <= 0) throw new LocadoraException("A quantidade de cópias deve ser maior que zero.");

        Midia existente = id == 0 ? null : buscarFilme(id);
        int emUso = 0;
        if (existente != null) emUso = existente.getCopiasTotal() - existente.getCopiasDisponiveis();
        if (copias < emUso)
            throw new LocadoraException("Existem " + emUso + " cópias alugadas; o total não pode ser menor.");

        Midia novo = Midia.criar(cat, id == 0 ? proximoIdFilme() : id, titulo.trim(), genero.trim(),
                ano, duracao, classificacao, copias, copias - emUso);
        if (existente != null) filmes.remove(existente);
        filmes.add(novo);
        filmes.sort(Comparator.comparing(Midia::getTitulo, String.CASE_INSENSITIVE_ORDER));
        dao.salvarFilmes(filmes);
        return novo;
    }

    private int proximoIdFilme() { return filmes.stream().mapToInt(Midia::getId).max().orElse(0) + 1; }

    // ================= CLIENTES =================
    public List<Cliente> getClientes() { return clientes; }

    public Cliente salvarCliente(int id, String nome, String cpf, LocalDate nascimento, Plano plano)
            throws LocadoraException {
        if (nome.trim().isEmpty()) throw new LocadoraException("Informe o nome do cliente.");
        if (!Cpf.isValido(cpf)) throw new LocadoraException("CPF inválido.");
        if (nascimento == null || nascimento.isAfter(LocalDate.now()))
            throw new LocadoraException("Data de nascimento inválida.");
        String cpfLimpo = Cpf.limpar(cpf);
        for (Cliente c : clientes)
            if (c.getCpf().equals(cpfLimpo) && c.getId() != id)
                throw new LocadoraException("Já existe um cliente com este CPF.");

        Cliente cliente;
        if (id == 0) {
            int novoId = clientes.stream().mapToInt(Cliente::getId).max().orElse(0) + 1;
            cliente = new Cliente(novoId, nome.trim(), cpfLimpo, nascimento, plano);
            clientes.add(cliente);
        } else {
            cliente = clientes.stream().filter(c -> c.getId() == id).findFirst().get();
            cliente.setNome(nome.trim()); cliente.setCpf(cpfLimpo);
            cliente.setNascimento(nascimento); cliente.setPlano(plano);
        }
        dao.salvarClientes(clientes);
        return cliente;
    }

    /** Pendência = algum filme não devolvido com prazo vencido. */
    public boolean temPendencia(Cliente c) {
        LocalDate hoje = LocalDate.now();
        return locacoes.stream().filter(l -> l.getCliente().getId() == c.getId())
                .flatMap(l -> l.getItens().stream())
                .anyMatch(i -> i.isAberto() && i.diasAtraso(hoje) > 0);
    }

    // ================= LOCAÇÃO  =================
    public List<Promocao> getPromocoes() { return promocoes; }

    /** Valida as regras e monta a locação (sem gravar) para mostrar o resumo. */
    public Locacao simularLocacao(Cliente cliente, List<Midia> carrinho) throws LocadoraException {
        if (cliente == null) throw new LocadoraException("Selecione um cliente.");
        validarCliente(cliente);
        Locacao loc = new Locacao(0, cliente, LocalDate.now());
        Set<Integer> jaNoCarrinho = new HashSet<>();
        for (Midia f : carrinho) {
            validarFilme(cliente, f);
            if (!jaNoCarrinho.add(f.getId()))
                throw new LocadoraException("O filme \"" + f.getTitulo() + "\" está repetido no carrinho.");
            int prazo = f.getPrazoDias() + cliente.getPlano().getDiasExtras();
            double valor = f.calcularValorLocacao(prazo);
            loc.adicionarItem(new ItemLocacao(f, valor, loc.getData().plusDays(prazo)));
        }
        loc.calcularTotais(promocoes);
        return loc;
    }

    public void validarCliente(Cliente cliente) throws ClienteBloqueadoException {
        if (temPendencia(cliente))
            throw new ClienteBloqueadoException(cliente.getNome() + " possui devolução em atraso e está bloqueado.");
    }

    public void validarFilme(Cliente cliente, Midia f) throws LocadoraException {
        if (!f.isDisponivel())
            throw new FilmeIndisponivelException("\"" + f.getTitulo() + "\" não tem cópias disponíveis.");
        if (cliente.getIdade() < f.getClassificacao())
            throw new ClassificacaoIndevidaException("\"" + f.getTitulo() + "\" é para maiores de "
                    + f.getClassificacao() + " anos; o cliente tem " + cliente.getIdade() + ".");
    }

    public Locacao confirmarLocacao(Cliente cliente, List<Midia> carrinho) throws LocadoraException {
        if (carrinho.isEmpty()) throw new LocadoraException("O carrinho está vazio.");
        Locacao simulada = simularLocacao(cliente, carrinho);
        int id = locacoes.stream().mapToInt(Locacao::getId).max().orElse(0) + 1;
        Locacao loc = new Locacao(id, cliente, simulada.getData());
        for (ItemLocacao i : simulada.getItens()) {
            loc.adicionarItem(new ItemLocacao(i.getFilme(), i.getValor(), i.getDataPrevista()));
            i.getFilme().retirarCopia();
        }
        loc.calcularTotais(promocoes);
        locacoes.add(loc);
        dao.salvarFilmes(filmes);
        dao.salvarLocacoes(locacoes);
        return loc;
    }

    // ================= DEVOLUÇÃO  =================
    /** Itens ainda não devolvidos (de um cliente, ou de todos se cliente == null). */
    public List<ItemLocacao> itensAbertos(Cliente cliente) {
        return locacoes.stream()
                .filter(l -> cliente == null || l.getCliente().getId() == cliente.getId())
                .flatMap(l -> l.getItens().stream())
                .filter(ItemLocacao::isAberto)
                .collect(Collectors.toList());
    }

    public double registrarDevolucao(List<ItemLocacao> itens, LocalDate data) throws LocadoraException {
        if (itens.isEmpty()) throw new LocadoraException("Selecione ao menos um filme para devolver.");
        double totalMulta = 0;
        for (ItemLocacao i : itens) {
            if (data.isBefore(i.getLocacao().getData()))
                throw new LocadoraException("A devolução não pode ser antes da locação.");
            i.devolver(data);
            i.getFilme().devolverCopia();
            totalMulta += i.getMulta();
        }
        dao.salvarFilmes(filmes);
        dao.salvarLocacoes(locacoes);
        return totalMulta;
    }

    // ================= RELATÓRIOS  =================
    private List<ItemLocacao> itensDoPeriodo(LocalDate ini, LocalDate fim) {
        return locacoes.stream()
                .filter(l -> !l.getData().isBefore(ini) && !l.getData().isAfter(fim))
                .flatMap(l -> l.getItens().stream())
                .collect(Collectors.toList());
    }

    public Relatorio filmesMaisAlugados(LocalDate ini, LocalDate fim) {
        Map<String, Long> contagem = itensDoPeriodo(ini, fim).stream()
                .collect(Collectors.groupingBy(i -> i.getFilme().getTitulo(), Collectors.counting()));
        Relatorio r = new Relatorio("Filmes mais alugados (" + Comprovantes.data(ini) + " a " + Comprovantes.data(fim) + ")",
                "Posição", "Filme", "Locações");
        int[] pos = {1};
        contagem.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
                .forEach(e -> r.adicionar("" + pos[0]++, e.getKey(), "" + e.getValue()));
        r.setRodape("Total de locações de filmes no período: " + contagem.values().stream().mapToLong(Long::longValue).sum());
        return r;
    }

    public Relatorio faturamentoPorPeriodo(LocalDate ini, LocalDate fim) {
        // TreeMap mantém as datas em ordem
        Map<LocalDate, double[]> porDia = new TreeMap<>();   // [0] = locações, [1] = multas
        for (Locacao l : locacoes) {
            if (!l.getData().isBefore(ini) && !l.getData().isAfter(fim))
                porDia.computeIfAbsent(l.getData(), d -> new double[2])[0] += l.getTotal();
            for (ItemLocacao i : l.getItens()) {
                LocalDate d = i.getDataDevolucao();
                if (d != null && i.getMulta() > 0 && !d.isBefore(ini) && !d.isAfter(fim))
                    porDia.computeIfAbsent(d, x -> new double[2])[1] += i.getMulta();
            }
        }
        Relatorio r = new Relatorio("Faturamento (" + Comprovantes.data(ini) + " a " + Comprovantes.data(fim) + ")",
                "Data", "Locações", "Multas", "Total");
        double tl = 0, tm = 0;
        for (Map.Entry<LocalDate, double[]> e : porDia.entrySet()) {
            double[] v = e.getValue();
            r.adicionar(Comprovantes.data(e.getKey()), Comprovantes.real(v[0]), Comprovantes.real(v[1]), Comprovantes.real(v[0] + v[1]));
            tl += v[0]; tm += v[1];
        }
        r.setRodape("TOTAL: locações " + Comprovantes.real(tl) + " + multas " + Comprovantes.real(tm) + " = " + Comprovantes.real(tl + tm));
        return r;
    }

    public Relatorio locacoesEmAtraso() {
        LocalDate hoje = LocalDate.now();
        Relatorio r = new Relatorio("Locações em atraso em " + Comprovantes.data(hoje),
                "Locação", "Cliente", "Filme", "Previsto", "Dias de atraso", "Multa atual");
        List<ItemLocacao> atrasados = itensAbertos(null).stream()
                .filter(i -> i.diasAtraso(hoje) > 0)
                .sorted(Comparator.comparing(ItemLocacao::getDataPrevista))
                .collect(Collectors.toList());
        for (ItemLocacao i : atrasados)
            r.adicionar("" + i.getLocacao().getId(), i.getLocacao().getCliente().getNome(), i.getFilme().getTitulo(),
                    Comprovantes.data(i.getDataPrevista()), "" + i.diasAtraso(hoje), Comprovantes.real(i.calcularMulta(hoje)));
        r.setRodape(atrasados.size() + " item(ns) em atraso.");
        return r;
    }

    public Relatorio historicoCliente(Cliente c) {
        Relatorio r = new Relatorio("Histórico de " + c.getNome(),
                "Locação", "Data", "Filme", "Previsto", "Devolvido", "Valor do item", "Multa");
        locacoes.stream().filter(l -> l.getCliente().getId() == c.getId())
                .sorted(Comparator.comparing(Locacao::getData))
                .forEach(l -> l.getItens().forEach(i -> r.adicionar("" + l.getId(), Comprovantes.data(l.getData()),
                        i.getFilme().getTitulo(), Comprovantes.data(i.getDataPrevista()),
                        i.isAberto() ? "em aberto" : Comprovantes.data(i.getDataDevolucao()),
                        Comprovantes.real(i.getValor()), Comprovantes.real(i.getMulta()))));
        double gasto = locacoes.stream().filter(l -> l.getCliente().getId() == c.getId()).mapToDouble(Locacao::getTotal).sum();
        r.setRodape("Total gasto em locações: " + Comprovantes.real(gasto));
        return r;
    }
}
