package locadora.ui;

import locadora.excecao.LocadoraException;
import locadora.modelo.Cliente;
import locadora.modelo.ItemLocacao;
import locadora.servico.Comprovantes;
import locadora.servico.LocadoraService;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Tela de devolução (RF05, RF07). */
public class PainelDevolucao extends JPanel {
    private final LocadoraService service;
    private final JComboBox<Object> cbCliente = new JComboBox<>();
    private final JTextField txtData = new JTextField(LocalDate.now().format(Ui.DATA), 9);
    private final JTable tabela = Ui.tabela("Locação", "Cliente", "Filme", "Retirada", "Previsto", "Atraso (dias)", "Multa");
    private final JLabel lblTotal = new JLabel(" ");
    private List<ItemLocacao> itens = new ArrayList<>();
    private boolean carregando = false;

    public PainelDevolucao(LocadoraService service) {
        this.service = service;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JButton btAtualizar = new JButton("Atualizar valores");
        add(Ui.linhaFlow(new JLabel("Cliente:"), cbCliente, new JLabel("Data da devolução:"), txtData, btAtualizar),
                BorderLayout.NORTH);

        tabela.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JButton btDevolver = new JButton("Registrar devolução dos selecionados");
        JPanel sul = new JPanel(new BorderLayout());
        sul.add(lblTotal, BorderLayout.CENTER);
        sul.add(btDevolver, BorderLayout.EAST);
        add(sul, BorderLayout.SOUTH);

        cbCliente.addActionListener(e -> { if (!carregando) carregarTabela(); });
        btAtualizar.addActionListener(e -> carregarTabela());
        txtData.addActionListener(e -> carregarTabela());
        tabela.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) mostrarTotal(); });
        btDevolver.addActionListener(e -> devolver());
    }

    public void atualizar() {
        carregando = true;
        Object anterior = cbCliente.getSelectedItem();
        cbCliente.removeAllItems();
        cbCliente.addItem("Todos os clientes");
        for (Cliente c : service.getClientes()) cbCliente.addItem(c);
        if (anterior != null) cbCliente.setSelectedItem(anterior);
        carregando = false;
        carregarTabela();
    }

    private LocalDate dataDevolucao() {
        try { return Ui.lerData(txtData.getText()); }
        catch (LocadoraException e) { Ui.erro(this, e.getMessage()); return null; }
    }

    private void carregarTabela() {
        LocalDate data = dataDevolucao();
        if (data == null) return;
        Object sel = cbCliente.getSelectedItem();
        itens = service.itensAbertos(sel instanceof Cliente ? (Cliente) sel : null);
        Ui.modelo(tabela).setRowCount(0);
        for (ItemLocacao i : itens)
            Ui.modelo(tabela).addRow(new Object[]{i.getLocacao().getId(), i.getLocacao().getCliente().getNome(),
                    i.getFilme().getTitulo(), Comprovantes.data(i.getLocacao().getData()),
                    Comprovantes.data(i.getDataPrevista()), i.diasAtraso(data), Comprovantes.real(i.calcularMulta(data))});
        mostrarTotal();
    }

    private List<ItemLocacao> selecionados() {
        List<ItemLocacao> lista = new ArrayList<>();
        for (int l : tabela.getSelectedRows()) lista.add(itens.get(l));
        return lista;
    }

    private void mostrarTotal() {
        LocalDate data = dataDevolucao();
        if (data == null) return;
        double total = 0;
        for (ItemLocacao i : selecionados()) total += i.calcularMulta(data);
        lblTotal.setText("Multa total dos itens selecionados: " + Comprovantes.real(total));
    }

    private void devolver() {
        LocalDate data = dataDevolucao();
        if (data == null) return;
        List<ItemLocacao> escolhidos = selecionados();
        try {
            service.registrarDevolucao(escolhidos, data);
            String texto = Comprovantes.devolucao(escolhidos, data);
            File arq = Comprovantes.salvar(new File("comprovantes"),
                    "devolucao_" + System.currentTimeMillis(), texto);
            atualizar();
            Ui.mostrarTexto(this, "Devolução registrada - comprovante salvo em " + arq.getPath(), texto);
        } catch (LocadoraException ex) {
            Ui.erro(this, ex.getMessage());
        } catch (IOException ex) {
            Ui.erro(this, "Devolução feita, mas não foi possível gravar o comprovante: " + ex.getMessage());
        }
    }
}
