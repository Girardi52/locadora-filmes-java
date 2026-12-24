package locadora.ui;

import locadora.excecao.LocadoraException;
import locadora.modelo.*;
import locadora.servico.Comprovantes;
import locadora.servico.LocadoraService;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Tela de locação com carrinho (RF03, RF04, RF06, RF07). */
public class PainelLocacao extends JPanel {
    private final LocadoraService service;
    private final PainelCatalogo catalogo;
    private final JComboBox<Cliente> cbCliente = new JComboBox<>();
    private final JLabel lblCliente = new JLabel(" ");
    private final JTable tabCarrinho = Ui.tabela("Filme", "Categoria", "Valor");
    private final JTextArea txtResumo = new JTextArea(9, 40);
    private final JButton btConfirmar = new JButton("Confirmar locação");
    private final List<Midia> carrinho = new ArrayList<>();
    private boolean carregando = false;

    public PainelLocacao(LocadoraService service) {
        this.service = service;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // topo: escolha do cliente
        add(Ui.linhaFlow(new JLabel("Cliente:"), cbCliente, lblCliente), BorderLayout.NORTH);

        // centro: catálogo à esquerda, carrinho à direita
        catalogo = new PainelCatalogo(service);
        JButton btAdicionar = new JButton("Adicionar ao carrinho >>");
        JPanel esquerda = new JPanel(new BorderLayout(4, 4));
        esquerda.setBorder(BorderFactory.createTitledBorder("Catálogo"));
        esquerda.add(catalogo, BorderLayout.CENTER);
        esquerda.add(btAdicionar, BorderLayout.SOUTH);

        JButton btRemover = new JButton("Remover selecionado");
        JButton btLimpar = new JButton("Limpar carrinho");
        JPanel botoesCarrinho = new JPanel(new GridLayout(1, 2, 6, 6));
        botoesCarrinho.add(btRemover); botoesCarrinho.add(btLimpar);
        JPanel direita = new JPanel(new BorderLayout(4, 4));
        direita.setBorder(BorderFactory.createTitledBorder("Carrinho"));
        direita.add(new JScrollPane(tabCarrinho), BorderLayout.CENTER);
        direita.add(botoesCarrinho, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, esquerda, direita);
        split.setResizeWeight(0.62);
        add(split, BorderLayout.CENTER);

        // base: resumo + confirmar
        txtResumo.setEditable(false);
        txtResumo.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JPanel base = new JPanel(new BorderLayout(6, 6));
        base.setBorder(BorderFactory.createTitledBorder("Resumo da locação"));
        base.add(new JScrollPane(txtResumo), BorderLayout.CENTER);
        base.add(btConfirmar, BorderLayout.EAST);
        add(base, BorderLayout.SOUTH);

        cbCliente.addActionListener(e -> { if (!carregando) clienteMudou(); });
        btAdicionar.addActionListener(e -> adicionar());
        catalogo.aoDuploClique(this::adicionar);
        btRemover.addActionListener(e -> remover());
        btLimpar.addActionListener(e -> { carrinho.clear(); atualizarCarrinho(); });
        btConfirmar.addActionListener(e -> confirmar());
    }

    public void atualizar() {
        carregando = true;
        Cliente anterior = (Cliente) cbCliente.getSelectedItem();
        cbCliente.removeAllItems();
        for (Cliente c : service.getClientes()) cbCliente.addItem(c);
        if (anterior != null && service.getClientes().contains(anterior)) cbCliente.setSelectedItem(anterior);
        carregando = false;
        catalogo.atualizar();
        clienteMudou();
    }

    private void clienteMudou() {
        Cliente c = (Cliente) cbCliente.getSelectedItem();
        if (c == null) lblCliente.setText("Cadastre um cliente primeiro.");
        else lblCliente.setText("Plano " + c.getPlano() + " | " + c.getIdade() + " anos | "
                + (service.temPendencia(c) ? "BLOQUEADO: devolução em atraso" : "situação regular"));
        atualizarCarrinho();
    }

    private void adicionar() {
        Cliente c = (Cliente) cbCliente.getSelectedItem();
        Midia f = catalogo.getSelecionado();
        if (c == null) { Ui.erro(this, "Selecione um cliente."); return; }
        if (f == null) { Ui.erro(this, "Selecione um filme no catálogo."); return; }
        try {
            service.validarCliente(c);
            service.validarFilme(c, f);
            if (carrinho.contains(f)) throw new LocadoraException("Este filme já está no carrinho.");
            carrinho.add(f);
            atualizarCarrinho();
        } catch (LocadoraException ex) {   // pega as exceções personalizadas (todas herdam desta)
            Ui.erro(this, ex.getMessage());
        }
    }

    private void remover() {
        int l = tabCarrinho.getSelectedRow();
        if (l < 0) { Ui.erro(this, "Selecione um item do carrinho."); return; }
        carrinho.remove(l);
        atualizarCarrinho();
    }

    private void atualizarCarrinho() {
        Cliente c = (Cliente) cbCliente.getSelectedItem();
        Ui.modelo(tabCarrinho).setRowCount(0);
        btConfirmar.setEnabled(false);
        if (c == null) { txtResumo.setText(""); return; }
        try {
            Locacao loc = service.simularLocacao(c, carrinho);
            for (ItemLocacao i : loc.getItens())
                Ui.modelo(tabCarrinho).addRow(new Object[]{i.getFilme().getTitulo(), i.getFilme().getCategoria(),
                        Comprovantes.real(i.getValor())});
            txtResumo.setText(montarResumo(loc));
            btConfirmar.setEnabled(!carrinho.isEmpty());
        } catch (LocadoraException ex) {
            // cliente bloqueado ou algum filme ficou inválido: remove com Iterator
            Iterator<Midia> it = carrinho.iterator();
            while (it.hasNext()) {
                try { service.validarFilme(c, it.next()); } catch (LocadoraException e2) { it.remove(); }
            }
            txtResumo.setText(ex.getMessage());
        }
    }

    private String montarResumo(Locacao loc) {
        StringBuilder sb = new StringBuilder();
        if (loc.getItens().isEmpty()) return "Carrinho vazio. Dê dois cliques em um filme para adicioná-lo.";
        for (ItemLocacao i : loc.getItens())
            sb.append(String.format("%-28s %10s  devolver até %s%n", i.getFilme().getTitulo(),
                    Comprovantes.real(i.getValor()), Comprovantes.data(i.getDataPrevista())));
        sb.append("\n");
        sb.append(String.format("Subtotal .............. %10s%n", Comprovantes.real(loc.getBruto())));
        sb.append(String.format("Promoção (3 por 2) .... %10s%n", "- " + Comprovantes.real(loc.getDescontoPromocao())));
        sb.append(String.format("Plano %-9s ....... %10s%n", loc.getCliente().getPlano(), "- " + Comprovantes.real(loc.getDescontoPlano())));
        sb.append(String.format("TOTAL ................. %10s%n", Comprovantes.real(loc.getTotal())));
        return sb.toString();
    }

    private void confirmar() {
        Cliente c = (Cliente) cbCliente.getSelectedItem();
        int r = JOptionPane.showConfirmDialog(this, "Confirmar a locação?\n\n" + txtResumo.getText(),
                "Confirmar locação", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) return;
        try {
            Locacao loc = service.confirmarLocacao(c, carrinho);
            String texto = Comprovantes.locacao(loc);
            File arq = Comprovantes.salvar(new File("comprovantes"), "locacao_" + loc.getId(), texto);
            carrinho.clear();
            atualizar();
            Ui.mostrarTexto(this, "Locação registrada - comprovante salvo em " + arq.getPath(), texto);
        } catch (LocadoraException ex) {
            Ui.erro(this, ex.getMessage());
        } catch (java.io.IOException ex) {
            Ui.erro(this, "Locação feita, mas não foi possível gravar o comprovante: " + ex.getMessage());
        }
    }
}
