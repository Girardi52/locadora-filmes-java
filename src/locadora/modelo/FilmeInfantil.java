package locadora.modelo;

public class FilmeInfantil extends Midia {
    public FilmeInfantil(int id, String titulo, String genero, int ano, int duracao,
              int classificacao, int total, int disp) {
        super(id, titulo, genero, ano, duracao, classificacao, total, disp);
    }
    @Override public Categoria getCategoria() { return Categoria.INFANTIL; }
    @Override public double getDiaria() { return 4.00; }
    @Override public int getPrazoDias() { return 3; }
    @Override public double calcularMulta(int diasAtraso) { return diasAtraso * 2.50; }
    @Override public double calcularValorLocacao(int dias) { return dias * getDiaria(); }
}
