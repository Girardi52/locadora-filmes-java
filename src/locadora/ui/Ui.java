package locadora.ui;

import locadora.excecao.LocadoraException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Métodos auxiliares para montar telas e mostrar mensagens. */
public class Ui {
    public static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static void erro(Component pai, String msg) {
        JOptionPane.showMessageDialog(pai, msg, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component pai, String msg) {
        JOptionPane.showMessageDialog(pai, msg, "Informação", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Mostra um texto longo (comprovante) em fonte monoespaçada. */
    public static void mostrarTexto(Component pai, String titulo, String texto) {
        JTextArea area = new JTextArea(texto);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setEditable(false);
        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(640, 320));
        JOptionPane.showMessageDialog(pai, sp, titulo, JOptionPane.PLAIN_MESSAGE);
    }

    public static LocalDate lerData(String texto) throws LocadoraException {
        try { return LocalDate.parse(texto.trim(), DATA); }
        catch (DateTimeParseException e) { throw new LocadoraException("Data inválida: use o formato dd/mm/aaaa."); }
    }

    public static int lerInteiro(String texto, String campo) throws LocadoraException {
        try { return Integer.parseInt(texto.trim()); }
        catch (NumberFormatException e) { throw new LocadoraException("O campo \"" + campo + "\" deve ser um número inteiro."); }
    }

    /** Tabela somente leitura. */
    public static JTable tabela(String... colunas) {
        DefaultTableModel modelo = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int l, int c) { return false; }
        };
        JTable t = new JTable(modelo);
        t.setRowHeight(22);
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    public static DefaultTableModel modelo(JTable t) { return (DefaultTableModel) t.getModel(); }

    public static JPanel linhaFlow(Component... comps) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        for (Component c : comps) p.add(c);
        return p;
    }
}
