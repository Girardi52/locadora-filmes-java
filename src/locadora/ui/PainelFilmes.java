package locadora.ui;

import locadora.excecao.LocadoraException;
import locadora.modelo.Categoria;
import locadora.modelo.Midia;
import locadora.servico.LocadoraService;

import javax.swing.*;
import java.awt.*;
import java.util.EnumMap;
import java.util.Map;

/** Tela de cadastro de filmes (RF01) + catálogo com filtros. */
public class PainelFilmes extends JPanel {
    private final LocadoraService service;
    private final PainelCatalogo catalogo;
    private int idEmEdicao = 0;

    private final JTextField txtTitulo = new JTextField();
    private final JComboBox<String> cbGenero = new JComboBox<>();
    private final JTextField txtAno = new JTextField();
    private final JTextField txtDuracao = new JTextField();
    private final JComboBox<String> cbClassificacao = new JComboBox<>(new String[]{"Livre", "10", "12", "14", "16", "18"});
    private final JTextField txtCopias = new JTextField();
    private final Map<Categoria, JRadioButton> radios = new EnumMap<>(Categoria.class);

    public PainelFilmes(LocadoraService service) {
        this.service = service;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        catalogo = new PainelCatalogo(service);
        add(catalogo, BorderLayout.CENTER);

        cbGenero.setEditable(true);
        ButtonGroup grupo = new ButtonGroup();
        JPanel pCat = new JPanel(new GridLayout(2, 2));
        for (Categoria c : Categoria.values()) {
            JRadioButton rb = new JRadioButton(c.toString());
            grupo.add(rb); pCat.add(rb); radios.put(c, rb);
        }
        radios.get(Categoria.CATALOGO).setSelected(true);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Título:")); form.add(txtTitulo);
        form.add(new JLabel("Gênero:")); form.add(cbGenero);
        form.add(new JLabel("Ano:")); form.add(txtAno);
        form.add(new JLabel("Duração (min):")); form.add(txtDuracao);
        form.add(new JLabel("Classificação (anos):")); form.add(cbClassificacao);
        form.add(new JLabel("Categoria:")); form.add(pCat);
        form.add(new JLabel("Cópias:")); form.add(txtCopias);

        JButton btNovo = new JButton("Novo");
        JButton btSalvar = new JButton("Salvar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        botoes.add(btNovo); botoes.add(btSalvar);

        JPanel lado = new JPanel(new BorderLayout(4, 4));
        lado.setBorder(BorderFactory.createTitledBorder("Dados do filme"));
        lado.add(form, BorderLayout.NORTH);
        lado.add(botoes, BorderLayout.CENTER);
        lado.setPreferredSize(new Dimension(340, 0));
        add(lado, BorderLayout.EAST);

        btNovo.addActionListener(e -> limpar());
        btSalvar.addActionListener(e -> salvar());
        catalogo.aoSelecionar(this::carregarSelecionado);
    }

    public void atualizar() {
        catalogo.atualizar();
        cbGenero.removeAllItems();
        for (String g : service.getGeneros()) cbGenero.addItem(g);
        cbGenero.setSelectedItem("");
    }

    private void limpar() {
        idEmEdicao = 0;
        txtTitulo.setText(""); txtAno.setText(""); txtDuracao.setText(""); txtCopias.setText("");
        cbGenero.setSelectedItem(""); cbClassificacao.setSelectedIndex(0);
        radios.get(Categoria.CATALOGO).setSelected(true);
    }

    private void carregarSelecionado() {
        Midia f = catalogo.getSelecionado();
        if (f == null) return;
        idEmEdicao = f.getId();
        txtTitulo.setText(f.getTitulo());
        cbGenero.setSelectedItem(f.getGenero());
        txtAno.setText("" + f.getAno());
        txtDuracao.setText("" + f.getDuracao());
        cbClassificacao.setSelectedItem(f.getClassificacao() == 0 ? "Livre" : "" + f.getClassificacao());
        txtCopias.setText("" + f.getCopiasTotal());
        radios.get(f.getCategoria()).setSelected(true);
    }

    private void salvar() {
        try {
            Categoria cat = Categoria.CATALOGO;
            for (Map.Entry<Categoria, JRadioButton> e : radios.entrySet())
                if (e.getValue().isSelected()) cat = e.getKey();
            String cls = (String) cbClassificacao.getSelectedItem();
            int classificacao = "Livre".equals(cls) ? 0 : Integer.parseInt(cls);
            service.salvarFilme(idEmEdicao, cat, txtTitulo.getText(), String.valueOf(cbGenero.getSelectedItem()),
                    Ui.lerInteiro(txtAno.getText(), "Ano"), Ui.lerInteiro(txtDuracao.getText(), "Duração"),
                    classificacao, Ui.lerInteiro(txtCopias.getText(), "Cópias"));
            limpar();
            atualizar();
            Ui.info(this, "Filme salvo com sucesso!");
        } catch (LocadoraException ex) {
            Ui.erro(this, ex.getMessage());
        }
    }
}
