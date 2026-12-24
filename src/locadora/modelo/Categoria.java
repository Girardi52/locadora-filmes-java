package locadora.modelo;

public enum Categoria {
    LANCAMENTO("Lançamento"), CATALOGO("Catálogo"), CLASSICO("Clássico"), INFANTIL("Infantil");

    private final String nome;
    Categoria(String nome) { this.nome = nome; }
    @Override public String toString() { return nome; }
}
