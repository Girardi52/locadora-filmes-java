package locadora.modelo;

/** Classe abstrata: cada categoria de filme define suas regras de preço e multa. */
public abstract class Midia implements Calculavel {
    private int id;
    private String titulo;
    private String genero;
    private int ano;
    private int duracao;          // minutos
    private int classificacao;    // idade mínima: 0, 10, 12, 14, 16, 18
    private int copiasTotal;
    private int copiasDisponiveis;

    protected Midia(int id, String titulo, String genero, int ano, int duracao,
                    int classificacao, int copiasTotal, int copiasDisponiveis) {
        this.id = id; this.titulo = titulo; this.genero = genero; this.ano = ano;
        this.duracao = duracao; this.classificacao = classificacao;
        this.copiasTotal = copiasTotal; this.copiasDisponiveis = copiasDisponiveis;
    }

    public abstract Categoria getCategoria();
    public abstract double getDiaria();

    /** Factory simples: cria a subclasse certa conforme a categoria. */
    public static Midia criar(Categoria c, int id, String titulo, String genero, int ano,
                              int duracao, int classificacao, int total, int disp) {
        switch (c) {
            case LANCAMENTO: return new FilmeLancamento(id, titulo, genero, ano, duracao, classificacao, total, disp);
            case CLASSICO:   return new FilmeClassico(id, titulo, genero, ano, duracao, classificacao, total, disp);
            case INFANTIL:   return new FilmeInfantil(id, titulo, genero, ano, duracao, classificacao, total, disp);
            default:         return new FilmeCatalogo(id, titulo, genero, ano, duracao, classificacao, total, disp);
        }
    }

    public boolean isDisponivel() { return copiasDisponiveis > 0; }
    public void retirarCopia() { copiasDisponiveis--; }
    public void devolverCopia() { copiasDisponiveis++; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String t) { this.titulo = t; }
    public String getGenero() { return genero; }
    public void setGenero(String g) { this.genero = g; }
    public int getAno() { return ano; }
    public void setAno(int a) { this.ano = a; }
    public int getDuracao() { return duracao; }
    public void setDuracao(int d) { this.duracao = d; }
    public int getClassificacao() { return classificacao; }
    public void setClassificacao(int c) { this.classificacao = c; }
    public int getCopiasTotal() { return copiasTotal; }
    public int getCopiasDisponiveis() { return copiasDisponiveis; }
    public void setCopiasDisponiveis(int d) { this.copiasDisponiveis = d; }
    public void setCopiasTotal(int t) { this.copiasTotal = t; }

    @Override public String toString() { return titulo; }
}
