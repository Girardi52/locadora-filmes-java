package locadora.modelo;

public class FilmeLancamento extends Midia {
    public FilmeLancamento(int id, String titulo, String genero, int ano, int duracao,
              int classificacao, int total, int disp) {
        super(id, titulo, genero, ano, duracao, classificacao, total, disp);
    }
    @Override public Categoria getCategoria() { return Categoria.LANCAMENTO; }
    @Override public double getDiaria() { return 8.00; }
    @Override public int getPrazoDias() { return 2; }
    @Override public double calcularMulta(int diasAtraso) { return diasAtraso * 6.00; }
    @Override public double calcularValorLocacao(int dias) { return dias * getDiaria(); }
}
