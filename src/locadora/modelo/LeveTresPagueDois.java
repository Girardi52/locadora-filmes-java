package locadora.modelo;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** A cada 3 filmes (exceto lançamentos), o mais barato do trio sai de graça. */
public class LeveTresPagueDois implements Promocao {
    @Override public String getNome() { return "Leve 3 e pague 2"; }

    @Override public double calcularDesconto(List<ItemLocacao> itens) {
        List<Double> valores = itens.stream()
                .filter(i -> i.getFilme().getCategoria() != Categoria.LANCAMENTO)
                .map(ItemLocacao::getValor)
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());
        double desconto = 0;
        for (int i = 2; i < valores.size(); i += 3) desconto += valores.get(i);
        return desconto;
    }
}
