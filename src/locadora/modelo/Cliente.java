package locadora.modelo;

import java.time.LocalDate;
import java.time.Period;

public class Cliente {
    private int id;
    private String nome;
    private String cpf;            // somente dígitos
    private LocalDate nascimento;
    private Plano plano;

    public Cliente(int id, String nome, String cpf, LocalDate nascimento, Plano plano) {
        this.id = id; this.nome = nome; this.cpf = cpf;
        this.nascimento = nascimento; this.plano = plano;
    }

    public int getIdade() { return Period.between(nascimento, LocalDate.now()).getYears(); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String n) { this.nome = n; }
    public String getCpf() { return cpf; }
    public void setCpf(String c) { this.cpf = c; }
    public LocalDate getNascimento() { return nascimento; }
    public void setNascimento(LocalDate n) { this.nascimento = n; }
    public Plano getPlano() { return plano; }
    public void setPlano(Plano p) { this.plano = p; }

    @Override public String toString() { return nome + " (" + cpf + ")"; }
}
