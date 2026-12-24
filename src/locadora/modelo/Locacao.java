package locadora.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Locacao {
    private int id;
    private final Cliente cliente;
    private final LocalDate data;
    private final List<ItemLocacao> itens = new ArrayList<>();
    private double bruto, descontoPromocao, descontoPlano, total;

    public Locacao(int id, Cliente cliente, LocalDate data) {
        this.id = id; this.cliente = cliente; this.data = data;
    }

    public void adicionarItem(ItemLocacao item) {
        item.setLocacao(this);
        itens.add(item);
    }

    /** Calcula bruto, descontos e total. Primeiro a promoção, depois o desconto do plano. */
    public void calcularTotais(List<Promocao> promocoes) {
        bruto = itens.stream().mapToDouble(ItemLocacao::getValor).sum();
        descontoPromocao = promocoes.stream().mapToDouble(p -> p.calcularDesconto(itens)).sum();
        descontoPlano = (bruto - descontoPromocao) * cliente.getPlano().getDesconto();
        total = bruto - descontoPromocao - descontoPlano;
        bruto = arredondar(bruto); descontoPromocao = arredondar(descontoPromocao);
        descontoPlano = arredondar(descontoPlano); total = arredondar(total);
    }

    private static double arredondar(double v) { return Math.round(v * 100) / 100.0; }

    // usado ao carregar do arquivo
    public void restaurarTotais(double b, double dp, double dpl, double t) {
        bruto = b; descontoPromocao = dp; descontoPlano = dpl; total = t;
    }

    public boolean temItemAberto() { return itens.stream().anyMatch(ItemLocacao::isAberto); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Cliente getCliente() { return cliente; }
    public LocalDate getData() { return data; }
    public List<ItemLocacao> getItens() { return itens; }
    public double getBruto() { return bruto; }
    public double getDescontoPromocao() { return descontoPromocao; }
    public double getDescontoPlano() { return descontoPlano; }
    public double getTotal() { return total; }
}
