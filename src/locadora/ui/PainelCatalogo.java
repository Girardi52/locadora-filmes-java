package locadora.ui;

import locadora.modelo.Categoria;
import locadora.modelo.Midia;
import locadora.servico.Comprovantes;
import locadora.servico.LocadoraService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** Catálogo com busca e filtros (gênero, categoria, disponibilidade). Usado em Filmes e Locação. */
public class PainelCatalogo extends JPanel {
    private final LocadoraService service;
    private final JTextField txtBusca = new JTextField(14);
    private final JComboBox<String> cbGenero = new JComboBox<>();
    private final JComboBox<Object> cbCategoria = new JComboBox<>();
    private final JCheckBox chkDisponiveis = new JCheckBox("Só disponíveis");
    private final JTable tabela = Ui.tabela("Título", "Gênero", "Ano", "Duração", "Class.", "Categoria", "Diária", "Disp./Total");
    private List<Midia> exibidos = new ArrayList<>();
    private boolean carregando = false;

    public PainelCatalogo(LocadoraService service) {
        this.service = service;
        setLayout(new BorderLayout(4, 4));

        cbCategoria.addItem("Todas");
        for (Categoria c : Categoria.values()) cbCategoria.addItem(c);

        add(Ui.linhaFlow(new JLabel("Buscar:"), txtBusca, new JLabel("Gênero:"), cbGenero,
                new JLabel("Categoria:"), cbCategoria, chkDisponiveis), BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        txtBusca.addActionListener(e -> filtrar());
        txtBusca.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
        });
        cbGenero.addActionListener(e -> filtrar());
        cbCategoria.addActionListener(e -> filtrar());
        chkDisponiveis.addActionListener(e -> filtrar());
    }

    /** Recarrega a lista de gêneros e aplica os filtros. */
    public void atualizar() {
        carregando = true;
        Object selecionado = cbGenero.getSelectedItem();
        cbGenero.removeAllItems();
        cbGenero.addItem("Todos");
        for (String g : service.getGeneros()) cbGenero.addItem(g);
        if (selecionado != null) cbGenero.setSelectedItem(selecionado);
        carregando = false;
        filtrar();
    }

    private void filtrar() {
        if (carregando) return;
        String busca = txtBusca.getText().trim().toLowerCase();
        Object genero = cbGenero.getSelectedItem();
        Object categoria = cbCategoria.getSelectedItem();
        exibidos = new ArrayList<>();
        for (Midia f : service.getFilmes()) {
            if (!busca.isEmpty() && !f.getTitulo().toLowerCase().contains(busca)) continue;
            if (genero != null && !"Todos".equals(genero) && !genero.equals(f.getGenero())) continue;
            if (categoria instanceof Categoria && categoria != f.getCategoria()) continue;
            if (chkDisponiveis.isSelected() && !f.isDisponivel()) continue;
            exibidos.add(f);
        }
        Ui.modelo(tabela).setRowCount(0);
        for (Midia f : exibidos)
            Ui.modelo(tabela).addRow(new Object[]{f.getTitulo(), f.getGenero(), f.getAno(), f.getDuracao() + " min",
                    f.getClassificacao() == 0 ? "Livre" : f.getClassificacao() + "+", f.getCategoria(),
                    Comprovantes.real(f.getDiaria()), f.getCopiasDisponiveis() + "/" + f.getCopiasTotal()});
    }

    public Midia getSelecionado() {
        int l = tabela.getSelectedRow();
        return l < 0 || l >= exibidos.size() ? null : exibidos.get(l);
    }

    public void aoSelecionar(Runnable acao) {
        tabela.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) acao.run(); });
    }

    public void aoDuploClique(Runnable acao) {
        tabela.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) acao.run(); }
        });
    }
}
