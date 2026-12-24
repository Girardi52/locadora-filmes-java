package locadora.modelo;

public class FilmeClassico extends Midia {
    public FilmeClassico(int id, String titulo, String genero, int ano, int duracao,
              int classificacao, int total, int disp) {
        super(id, titulo, genero, ano, duracao, classificacao, total, disp);
    }
    @Override public Categoria getCategoria() { return Categoria.CLASSICO; }
    @Override public double getDiaria() { return 3.50; }
    @Override public int getPrazoDias() { return 5; }
    @Override public double calcularMulta(int diasAtraso) { return diasAtraso * 2.00; }
    @Override public double calcularValorLocacao(int dias) { return Math.min(dias, 2) * getDiaria() + Math.max(dias - 2, 0) * getDiaria() / 2; }
}
