import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::criarJanela);
    }

    static void criarJanela() {
        JFrame janela = new JFrame("Controlo de Funcionários");
        JTextField nome = new JTextField();
        JTextField departamento = new JTextField();
        JTextField salario = new JTextField();
        JTextField desconto = new JTextField("0");

        JPanel campos = new JPanel(new GridLayout(4, 2, 5, 5));
        campos.add(new JLabel("Nome:"));
        campos.add(nome);
        campos.add(new JLabel("Departamento:"));
        campos.add(departamento);
        campos.add(new JLabel("Salário base (Kz):"));
        campos.add(salario);
        campos.add(new JLabel("Desconto (%):"));
        campos.add(desconto);

        DefaultTableModel modelo = new DefaultTableModel(
                new String[]{"Nome", "Departamento", "Base", "Líquido"}, 0);
        JTable tabela = new JTable(modelo);
        tabela.setDefaultEditor(Object.class, null);

        JButton adicionar = new JButton("Adicionar");
        adicionar.addActionListener(e -> {
            try {
                BigDecimal base = new BigDecimal(salario.getText().trim());
                BigDecimal taxa = new BigDecimal(desconto.getText().trim());
                if (nome.getText().isBlank() || departamento.getText().isBlank()
                        || base.signum() <= 0 || taxa.signum() < 0
                        || taxa.compareTo(BigDecimal.valueOf(100)) > 0) {
                    throw new IllegalArgumentException();
                }
                BigDecimal liquido = base.subtract(base.multiply(taxa).movePointLeft(2))
                        .setScale(2, RoundingMode.HALF_UP);
                modelo.addRow(new Object[]{nome.getText().trim(),
                        departamento.getText().trim(), base, liquido});
                nome.setText("");
                salario.setText("");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(janela, "Verifique os dados introduzidos.");
            }
        });

        JButton remover = new JButton("Remover");
        remover.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha >= 0) modelo.removeRow(linha);
        });

        JPanel botoes = new JPanel();
        botoes.add(adicionar);
        botoes.add(remover);

        janela.add(campos, BorderLayout.NORTH);
        janela.add(new JScrollPane(tabela), BorderLayout.CENTER);
        janela.add(botoes, BorderLayout.SOUTH);
        janela.setSize(600, 400);
        janela.setLocationRelativeTo(null);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setVisible(true);
    }
}
