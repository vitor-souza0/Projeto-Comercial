
package view;

import dao.CategoriaDAO;
import model.Categoria;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PainelCategorias extends JPanel {
    private CategoriaDAO dao;
    private DefaultTableModel modelo;
    private JTable tabela;

    public PainelCategorias() {
        dao = new CategoriaDAO();
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 246, 248));

        JLabel titulo = new JLabel("Gerenciamento de Categorias");
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        titulo.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        add(titulo, BorderLayout.NORTH);

        modelo = new DefaultTableModel(
            new String[]{"ID", "Nome", "Descrição", "Ativo"}, 0
        ) {
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        tabela = new JTable(modelo);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton cadastrar = new JButton("Nova categoria");
        JButton atualizar = new JButton("Atualizar lista");
        JButton desativar = new JButton("Desativar selecionada");
        JButton reativar = new JButton("Reativar selecionada");

        cadastrar.addActionListener(e -> cadastrarCategoria());
        atualizar.addActionListener(e -> carregarCategorias());
        desativar.addActionListener(e -> desativarCategoria());
        reativar.addActionListener(e -> reativarCategoria());

        botoes.add(cadastrar);
        botoes.add(atualizar);
        botoes.add(desativar);
        botoes.add(reativar);

        add(botoes, BorderLayout.SOUTH);
        carregarCategorias();
    }

    private void carregarCategorias() {
        modelo.setRowCount(0);
        List<Categoria> categorias = dao.listarTodos();

        for (Categoria c : categorias) {
            modelo.addRow(new Object[]{
                c.getId(),
                c.getNome(),
                c.getDescricao(),
                c.isAtivo() ? "Sim" : "Não"
            });
        }
    }

    private void cadastrarCategoria() {
        JTextField nome = new JTextField();
        JTextField descricao = new JTextField();

        JPanel formulario = new JPanel(new GridLayout(0, 1, 5, 5));
        formulario.add(new JLabel("Nome:"));
        formulario.add(nome);
        formulario.add(new JLabel("Descrição:"));
        formulario.add(descricao);

        int resposta = JOptionPane.showConfirmDialog(
            this, formulario, "Nova categoria",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (resposta != JOptionPane.OK_OPTION) return;

        if (nome.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe o nome da categoria.");
            return;
        }

        Categoria categoria = new Categoria(
            0, nome.getText().trim(),
            descricao.getText().trim(), true
        );

        if (dao.cadastrar(categoria)) {
            JOptionPane.showMessageDialog(this, "Categoria cadastrada!");
            carregarCategorias();
        } else {
            JOptionPane.showMessageDialog(this, "Não foi possível cadastrar.");
        }
    }

    private void desativarCategoria() {
        int linha = tabela.getSelectedRow();

        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma categoria.");
            return;
        }

        int id = (int) modelo.getValueAt(linha, 0);

        int resposta = JOptionPane.showConfirmDialog(
            this, "Deseja desativar esta categoria?",
            "Confirmar", JOptionPane.YES_NO_OPTION
        );

        if (resposta == JOptionPane.YES_OPTION) {
            if (dao.desativar(id)) {
                JOptionPane.showMessageDialog(this, "Categoria desativada!");
                carregarCategorias();
            } else {
                JOptionPane.showMessageDialog(this, "Falha ao desativar.");
            }
        }
    }
    
    private void reativarCategoria() {
    int linha = tabela.getSelectedRow();

    if (linha == -1) {
        JOptionPane.showMessageDialog(this, "Selecione uma categoria.");
        return;
    }

    int id = (int) modelo.getValueAt(linha, 0);

    if ("Sim".equals(modelo.getValueAt(linha, 3))) {
        JOptionPane.showMessageDialog(this, "Esta categoria já está ativa.");
        return;
    }

    int resposta = JOptionPane.showConfirmDialog(
        this,
        "Deseja reativar esta categoria?",
        "Confirmar",
        JOptionPane.YES_NO_OPTION
    );

    if (resposta == JOptionPane.YES_OPTION) {
        if (dao.ativar(id)) {
            JOptionPane.showMessageDialog(this, "Categoria reativada!");
            carregarCategorias();
        } else {
            JOptionPane.showMessageDialog(this, "Falha ao reativar.");
        }
    }
}
}
