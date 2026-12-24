package locadora.ui;

import locadora.excecao.LocadoraException;
import locadora.modelo.Cliente;
import locadora.modelo.Plano;
import locadora.servico.LocadoraService;
import locadora.util.Cpf;

import javax.swing.*;
import java.awt.*;
import java.util.EnumMap;
import java.util.Map;

/** Tela de cadastro de clientes (RF02). */
public class PainelClientes extends JPanel {
    private final LocadoraService service;
    private final JTable tabela = Ui.tabela("Nome", "CPF", "Nascimento", "Plano", "Situação");
    private int idEmEdicao = 0;

    private final JTextField txtNome = new JTextField();
    private final JTextField txtCpf = new JTextField();
    private final JTextField txtNascimento = new JTextField();
    private final Map<Plano, JRadioButton> radios = new EnumMap<>(Plano.class);

    public PainelClientes(LocadoraService service) {
        this.service = service;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        ButtonGroup grupo = new ButtonGroup();
        JPanel pPlano = new JPanel(new GridLayout(3, 1));
        for (Plano p : Plano.values()) {
            JRadioButton rb = new JRadioButton(p.toString());
            grupo.add(rb); pPlano.add(rb); radios.put(p, rb);
        }
        radios.get(Plano.COMUM).setSelected(true);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Nome:")); form.add(txtNome);
        form.add(new JLabel("CPF:")); form.add(txtCpf);
        form.add(new JLabel("Nascimento (dd/mm/aaaa):")); form.add(txtNascimento);
        form.add(new JLabel("Plano:")); form.add(pPlano);

        JButton btNovo = new JButton("Novo");
        JButton btSalvar = new JButton("Salvar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        botoes.add(btNovo); botoes.add(btSalvar);

        JLabel dica = new JLabel("<html>Comum: sem desconto.<br>Premium: 15% de desconto, +2 dias de prazo, multa pela metade.<br>"
                + "Estudante: 10% de desconto, multa 20% menor.</html>");

        JPanel lado = new JPanel(new BorderLayout(4, 4));
        lado.setBorder(BorderFactory.createTitledBorder("Dados do cliente"));
        lado.add(form, BorderLayout.NORTH);
        lado.add(botoes, BorderLayout.CENTER);
        lado.add(dica, BorderLayout.SOUTH);
        lado.setPreferredSize(new Dimension(360, 0));
        add(lado, BorderLayout.EAST);

        btNovo.addActionListener(e -> limpar());
        btSalvar.addActionListener(e -> salvar());
        tabela.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) carregarSelecionado(); });
    }

    public void atualizar() {
        Ui.modelo(tabela).setRowCount(0);
        for (Cliente c : service.getClientes())
            Ui.modelo(tabela).addRow(new Object[]{c.getNome(), Cpf.formatar(c.getCpf()), c.getNascimento().format(Ui.DATA),
                    c.getPlano(), service.temPendencia(c) ? "BLOQUEADO (atraso)" : "Regular"});
    }

    private Cliente getSelecionado() {
        int l = tabela.getSelectedRow();
        return l < 0 ? null : service.getClientes().get(l);
    }

    private void limpar() {
        idEmEdicao = 0;
        txtNome.setText(""); txtCpf.setText(""); txtNascimento.setText("");
        radios.get(Plano.COMUM).setSelected(true);
        tabela.clearSelection();
    }

    private void carregarSelecionado() {
        Cliente c = getSelecionado();
        if (c == null) return;
        idEmEdicao = c.getId();
        txtNome.setText(c.getNome());
        txtCpf.setText(Cpf.formatar(c.getCpf()));
        txtNascimento.setText(c.getNascimento().format(Ui.DATA));
        radios.get(c.getPlano()).setSelected(true);
    }

    private void salvar() {
        try {
            Plano plano = Plano.COMUM;
            for (Map.Entry<Plano, JRadioButton> e : radios.entrySet())
                if (e.getValue().isSelected()) plano = e.getKey();
            service.salvarCliente(idEmEdicao, txtNome.getText(), txtCpf.getText(),
                    Ui.lerData(txtNascimento.getText()), plano);
            limpar();
            atualizar();
            Ui.info(this, "Cliente salvo com sucesso!");
        } catch (LocadoraException ex) {
            Ui.erro(this, ex.getMessage());
        }
    }
}
