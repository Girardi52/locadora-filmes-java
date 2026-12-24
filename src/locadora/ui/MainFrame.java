package locadora.ui;

import locadora.servico.LocadoraService;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    public MainFrame(LocadoraService service) {
        super("Sistema de Locação de Filmes");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 650);
        setLocationRelativeTo(null);

        PainelLocacao locacao = new PainelLocacao(service);
        PainelDevolucao devolucao = new PainelDevolucao(service);
        PainelFilmes filmes = new PainelFilmes(service);
        PainelClientes clientes = new PainelClientes(service);
        PainelRelatorios relatorios = new PainelRelatorios(service);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Locação", locacao);
        abas.addTab("Devolução", devolucao);
        abas.addTab("Filmes", filmes);
        abas.addTab("Clientes", clientes);
        abas.addTab("Relatórios", relatorios);
        // sempre que o usuário troca de aba, a tela é recarregada com os dados mais novos
        Runnable[] recarregar = {locacao::atualizar, devolucao::atualizar, filmes::atualizar,
                clientes::atualizar, relatorios::atualizar};
        abas.addChangeListener(e -> recarregar[abas.getSelectedIndex()].run());
        add(abas, BorderLayout.CENTER);

        locacao.atualizar();
    }
}
