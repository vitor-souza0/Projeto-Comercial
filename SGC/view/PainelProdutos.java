
package view;

import dao.ProdutoDAO;
import dao.CategoriaDAO;
import model.Produto;
import model.Categoria;
import service.ProdutoService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PainelProdutos extends JPanel {
    private ProdutoService service;
    private ProdutoDAO dao;
    private CategoriaDAO categoriaDAO;
    private DefaultTableModel modelo;
    private JTable tabela;

    public PainelProdutos() {
        service = new ProdutoService();
        dao = new ProdutoDAO();
        categoriaDAO = new CategoriaDAO();

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 246, 248));

        JLabel titulo = new JLabel("Gerenciamento de Produtos e Serviços");
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        titulo.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        add(titulo, BorderLayout.NORTH);

        modelo = new DefaultTableModel(
            new String[]{"ID", "Código", "Nome", "Tipo", "Preço", "Quantidade"}, 0
        ) {
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        tabela = new JTable(modelo);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton cadastrar = new JButton("Novo produto/serviço");
JButton desativar = new JButton("Desativar selecionado");
JButton atualizar = new JButton("Atualizar lista");

        cadastrar.addActionListener(e -> cadastrarProduto());
        atualizar.addActionListener(e -> carregarProdutos());
        desativar.addActionListener(e -> desativarProduto());

        botoes.add(cadastrar);
        botoes.add(atualizar);
        botoes.add(desativar);

        add(botoes, BorderLayout.SOUTH);
        carregarProdutos();
    }

    private void carregarProdutos() {
        modelo.setRowCount(0);
        List<Produto> produtos = service.listarAtivos();

        for (Produto p : produtos) {
            modelo.addRow(new Object[]{
                p.getId(),
                p.getCodigo(),
                p.getNome(),
                p.getTipo(),
                String.format("R$ %.2f", p.getPreco()),
                p.isControlaEstoque() ? p.getQuantidade() : "-"
            });
        }
    }

    private void cadastrarProduto() {
        JTextField codigo = new JTextField();
        JTextField nome = new JTextField();
        JTextField descricao = new JTextField();
        JTextField preco = new JTextField();
        JTextField quantidade = new JTextField("0");
        JTextField estoqueMinimo = new JTextField("0");

        JComboBox<String> tipo = new JComboBox<>(
            new String[]{"PRODUTO", "SERVICO"}
        );

        JComboBox<Categoria> categoria = new JComboBox<>();
        categoria.addItem(null);

        for (Categoria c : categoriaDAO.listarTodos()) {
            if (c.isAtivo()) categoria.addItem(c);
        }

        categoria.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(
                JList<?> lista, Object valor, int indice,
                boolean selecionado, boolean foco
            ) {
                super.getListCellRendererComponent(
                    lista, valor, indice, selecionado, foco
                );
                setText(valor == null ? "Sem categoria" :
                    ((Categoria) valor).getNome());
                return this;
            }
        });

        JPanel formulario = new JPanel(new GridLayout(0, 1, 5, 5));
        formulario.add(new JLabel("Código:"));
        formulario.add(codigo);
        formulario.add(new JLabel("Nome:"));
        formulario.add(nome);
        formulario.add(new JLabel("Descrição:"));
        formulario.add(descricao);
        formulario.add(new JLabel("Categoria:"));
        formulario.add(categoria);
        formulario.add(new JLabel("Tipo:"));
        formulario.add(tipo);
        formulario.add(new JLabel("Preço:"));
        formulario.add(preco);
        formulario.add(new JLabel("Quantidade inicial:"));
        formulario.add(quantidade);
        formulario.add(new JLabel("Estoque mínimo:"));
        formulario.add(estoqueMinimo);

        int resposta = JOptionPane.showConfirmDialog(
            this, new JScrollPane(formulario),
            "Cadastrar produto ou serviço",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (resposta != JOptionPane.OK_OPTION) return;

        try {
            if (codigo.getText().trim().isEmpty() ||
                nome.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Preencha código e nome.");
                return;
            }

            String tipoSelecionado = (String) tipo.getSelectedItem();
            double valorPreco = Double.parseDouble(
                preco.getText().trim().replace(",", ".")
            );
            double qtd = Double.parseDouble(
                quantidade.getText().trim().replace(",", ".")
            );
            double minimo = Double.parseDouble(
                estoqueMinimo.getText().trim().replace(",", ".")
            );

            Categoria cat = (Categoria) categoria.getSelectedItem();
            int categoriaId = cat == null ? 0 : cat.getId();
            boolean controlaEstoque = tipoSelecionado.equals("PRODUTO");

            Produto produto = new Produto(
                0,
                codigo.getText().trim(),
                nome.getText().trim(),
                descricao.getText().trim(),
                categoriaId,
                tipoSelecionado,
                valorPreco,
                qtd,
                minimo,
                controlaEstoque,
                true
            );

            if (service.cadastrar(produto)) {
                JOptionPane.showMessageDialog(this, "Cadastro realizado!");
                carregarProdutos();
            } else {
                JOptionPane.showMessageDialog(
                    this, "Não foi possível cadastrar o item."
                );
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this, "Informe valores numéricos válidos."
            );
        }
    }
    private void desativarProduto() {
    int linha = tabela.getSelectedRow();

    if (linha == -1) {
        JOptionPane.showMessageDialog(
            this, "Selecione um produto ou serviço."
        );
        return;
    }

    int id = (int) modelo.getValueAt(linha, 0);

    String nome = modelo.getValueAt(linha, 2).toString();

    int resposta = JOptionPane.showConfirmDialog(
        this,
        "Deseja realmente desativar '" + nome + "'?",
        "Confirmar desativação",
        JOptionPane.YES_NO_OPTION
    );

    if (resposta == JOptionPane.YES_OPTION) {
        if (dao.desativar(id)) {
            JOptionPane.showMessageDialog(
                this, "Item desativado com sucesso!"
            );
            carregarProdutos();
        } else {
            JOptionPane.showMessageDialog(
                this, "Não foi possível desativar o item."
            );
        }
    }
}
}
