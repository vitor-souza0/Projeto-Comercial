
package view;

import service.Sessao;
import dao.ProdutoDAO;
import model.Produto;
import service.ProdutoService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PainelEstoque extends JPanel {
    private ProdutoDAO produtoDAO;
    private ProdutoService service;
    private DefaultTableModel modelo;
    private JTable tabela;

    public PainelEstoque() {
        produtoDAO = new ProdutoDAO();
        service = new ProdutoService();

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 246, 248));

        JLabel titulo = new JLabel("Controle de Estoque");
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        titulo.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        add(titulo, BorderLayout.NORTH);

        modelo = new DefaultTableModel(
            new String[]{"ID", "Código", "Produto", "Quantidade", "Estoque mínimo"}, 0
        ) {
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        tabela = new JTable(modelo);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton entrada = new JButton("Entrada");
        JButton saida = new JButton("Saída");
        JButton ajuste = new JButton("Ajustar estoque");
        JButton atualizar = new JButton("Atualizar");

        entrada.addActionListener(e -> movimentar("ENTRADA"));
        saida.addActionListener(e -> movimentar("SAIDA"));
        ajuste.addActionListener(e -> movimentar("AJUSTE"));
        atualizar.addActionListener(e -> carregarEstoque());

        botoes.add(entrada);
        botoes.add(saida);
        botoes.add(ajuste);
        botoes.add(atualizar);

        add(botoes, BorderLayout.SOUTH);
        carregarEstoque();
    }

    private void carregarEstoque() {
        modelo.setRowCount(0);

        List<Produto> produtos = produtoDAO.listarAtivos();

        for (Produto p : produtos) {
            if (p.isControlaEstoque()) {
                modelo.addRow(new Object[]{
                    p.getId(),
                    p.getCodigo(),
                    p.getNome(),
                    p.getQuantidade(),
                    p.getEstoqueMinimo()
                });
            }
        }
    }

    private void movimentar(String tipo) {
        int linha = tabela.getSelectedRow();

        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um produto.");
            return;
        }

        int produtoId = (int) modelo.getValueAt(linha, 0);
        String valor = JOptionPane.showInputDialog(
            this,
            tipo.equals("AJUSTE") ?
            "Informe a nova quantidade:" : "Informe a quantidade:"
        );

        if (valor == null) return;

        try {
            double quantidade = Double.parseDouble(valor.trim().replace(",", "."));

            if (quantidade <= 0) {
                JOptionPane.showMessageDialog(this, "Informe um valor maior que zero.");
                return;
            }

            String motivo = JOptionPane.showInputDialog(
                this, "Motivo da movimentação:"
            );

            if (motivo == null || motivo.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Informe o motivo.");
                return;
            }

            int usuarioId = Sessao.getUsuarioId();

if (usuarioId <= 0) {
    JOptionPane.showMessageDialog(this, "Nenhum funcionário está conectado.");
    return;
}

if (service.movimentarEstoque(
    produtoId, usuarioId, tipo, quantidade, motivo.trim()
)) {
    JOptionPane.showMessageDialog(this, "Estoque atualizado!");
    carregarEstoque();
} else {
    JOptionPane.showMessageDialog(this, "Não foi possível movimentar o estoque.");
}

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantidade inválida.");
        }
    }
}
