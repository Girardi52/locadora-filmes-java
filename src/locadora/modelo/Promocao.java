package locadora.modelo;

import java.util.List;

/** Strategy: cada promoção sabe calcular o seu desconto sobre os itens. */
public interface Promocao {
    String getNome();
    double calcularDesconto(List<ItemLocacao> itens);
}
