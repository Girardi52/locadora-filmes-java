package locadora;

import locadora.servico.LocadoraService;
import locadora.ui.MainFrame;

import javax.swing.*;
import java.io.File;

public class Main {
    public static void main(String[] args) throws Exception {
        LocadoraService service = new LocadoraService(new File("dados"));
        try { UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel"); } catch (Exception ignorado) { }
        SwingUtilities.invokeLater(() -> new MainFrame(service).setVisible(true));
    }
}
