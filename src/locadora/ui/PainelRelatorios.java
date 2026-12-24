package locadora.ui;

import locadora.excecao.LocadoraException;
import locadora.modelo.Cliente;
import locadora.servico.LocadoraService;
import locadora.servico.Relatorio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

/** Tela de relatórios (RF08). */
public class PainelRelatorios extends JPanel {
    private static final String[] TIPOS = {"Filmes mais alugados", "Faturamento por período",
            "Locações em atraso", "Histórico do cliente"};

    private final LocadoraService service;
    private final JComboBox<String> cbTipo = new JComboBox<>(TIPOS);
    private final JComboBox<Cliente> cbCliente = new JComboBox<>();
    private final JTextField txtInicio = new JTextField(LocalDate.now().minusDays(30).format(Ui.DATA), 9);
    private final JTextField txtFim = new JTextField(LocalDate.now().format(Ui.DATA), 9);
    private final JTable tabela = new JTable();
    private final JLabel lblRodape = new JLabel(" ");

    public PainelRelatorios(LocadoraService service) {
        this.service = service;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JButton btGerar = new JButton("Gerar");
        add(Ui.linhaFlow(new JLabel("Relatório:"), cbTipo, new JLabel("De:"), txtInicio, new JLabel("Até:"), txtFim,
                new JLabel("Cliente:"), cbCliente, btGerar), BorderLayout.NORTH);

        tabela.setRowHeight(22);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(lblRodape, BorderLayout.SOUTH);

        cbTipo.addActionListener(e -> habilitarCampos());
        btGerar.addActionListener(e -> gerar());
        habilitarCampos();
    }

    public void atualizar() {
        Cliente anterior = (Cliente) cbCliente.getSelectedItem();
        cbCliente.removeAllItems();
        for (Cliente c : service.getClientes()) cbCliente.addItem(c);
        if (anterior != null) cbCliente.setSelectedItem(anterior);
    }

    private void habilitarCampos() {
        int t = cbTipo.getSelectedIndex();
        boolean periodo = t == 0 || t == 1;
        txtInicio.setEnabled(periodo); txtFim.setEnabled(periodo);
        cbCliente.setEnabled(t == 3);
    }

    private void gerar() {
        try {
            Relatorio r;
            switch (cbTipo.getSelectedIndex()) {
                case 0: r = service.filmesMaisAlugados(Ui.lerData(txtInicio.getText()), Ui.lerData(txtFim.getText())); break;
                case 1: r = service.faturamentoPorPeriodo(Ui.lerData(txtInicio.getText()), Ui.lerData(txtFim.getText())); break;
                case 2: r = service.locacoesEmAtraso(); break;
                default:
                    Cliente c = (Cliente) cbCliente.getSelectedItem();
                    if (c == null) throw new LocadoraException("Selecione um cliente.");
                    r = service.historicoCliente(c);
            }
            tabela.setModel(new DefaultTableModel(r.getLinhas().toArray(new String[0][]), r.getColunas()) {
                @Override public boolean isCellEditable(int l, int c) { return false; }
            });
            lblRodape.setText(r.getTitulo() + "  -  " + r.getRodape());
        } catch (LocadoraException ex) {
            Ui.erro(this, ex.getMessage());
        }
    }
}
