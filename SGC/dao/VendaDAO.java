
package dao;

import config.ConexaoDB;
import model.Venda;
import model.ItemVenda;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class VendaDAO {

    public int registrarVenda(Venda venda, List<ItemVenda> itens) {
        String sqlVenda = "INSERT INTO vendas (usuario_id, subtotal, desconto, total, forma_pagamento, status) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlItem = "INSERT INTO itens_venda (venda_id, produto_id, nome_item, quantidade, preco_unitario, subtotal) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlProduto = "SELECT quantidade, controla_estoque, ativo, tipo FROM produtos WHERE id = ? FOR UPDATE";
        String sqlBaixa = "UPDATE produtos SET quantidade = quantidade - ? WHERE id = ? AND quantidade >= ?";
        String sqlMovimentacao = "INSERT INTO movimentacoes_estoque (produto_id, usuario_id, tipo, quantidade, motivo) VALUES (?, ?, 'SAIDA', ?, ?)";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return -1;

            con.setAutoCommit(false);

            try {
                Map<Integer, Double> quantidades = new LinkedHashMap<>();

                for (ItemVenda item : itens) {
                    if (item.getProdutoId() > 0) {
                        int id = item.getProdutoId();
                        quantidades.merge(id, item.getQuantidade(), Double::sum);
                    }
                }

                for (Map.Entry<Integer, Double> entrada : quantidades.entrySet()) {
                    try (PreparedStatement stmt = con.prepareStatement(sqlProduto)) {
                        stmt.setInt(1, entrada.getKey());

                        try (ResultSet rs = stmt.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Produto não encontrado.");
                            }

                            double estoque = rs.getDouble("quantidade");
                            boolean controla = rs.getBoolean("controla_estoque");
                            boolean ativo = rs.getBoolean("ativo");
                            String tipo = rs.getString("tipo");

                            if (!ativo) {
                                throw new SQLException("Produto inativo.");
                            }

                            if (controla && "PRODUTO".equals(tipo)
                                && estoque < entrada.getValue()) {
                                throw new SQLException("Estoque insuficiente.");
                            }
                        }
                    }
                }

                int vendaId;

                try (PreparedStatement stmt = con.prepareStatement(
                    sqlVenda, Statement.RETURN_GENERATED_KEYS
                )) {
                    stmt.setInt(1, venda.getUsuarioId());
                    stmt.setDouble(2, venda.getSubtotal());
                    stmt.setDouble(3, venda.getDesconto());
                    stmt.setDouble(4, venda.getTotal());
                    stmt.setString(5, venda.getFormaPagamento());
                    stmt.setString(6, venda.getStatus());
                    stmt.executeUpdate();

                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("Não foi possível obter o ID da venda.");
                        }
                        vendaId = rs.getInt(1);
                    }
                }

                try (PreparedStatement stmt = con.prepareStatement(sqlItem)) {
                    for (ItemVenda item : itens) {
                        stmt.setInt(1, vendaId);

                        if (item.getProdutoId() > 0) {
                            stmt.setInt(2, item.getProdutoId());
                        } else {
                            stmt.setNull(2, Types.INTEGER);
                        }

                        stmt.setString(3, item.getNomeItem());
                        stmt.setDouble(4, item.getQuantidade());
                        stmt.setDouble(5, item.getPrecoUnitario());
                        stmt.setDouble(6, item.getSubtotal());
                        stmt.addBatch();
                    }
                    stmt.executeBatch();
                }

                for (Map.Entry<Integer, Double> entrada : quantidades.entrySet()) {
                    int produtoId = entrada.getKey();
                    double quantidade = entrada.getValue();

                    boolean controlaEstoque;

                    try (PreparedStatement stmt = con.prepareStatement(
                        "SELECT controla_estoque, tipo FROM produtos WHERE id = ?"
                    )) {
                        stmt.setInt(1, produtoId);

                        try (ResultSet rs = stmt.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Produto não encontrado.");
                            }

                            controlaEstoque = rs.getBoolean("controla_estoque")
                                && "PRODUTO".equals(rs.getString("tipo"));
                        }
                    }

                    if (!controlaEstoque) continue;

                    try (PreparedStatement stmt = con.prepareStatement(sqlBaixa)) {
                        stmt.setDouble(1, quantidade);
                        stmt.setInt(2, produtoId);
                        stmt.setDouble(3, quantidade);

                        if (stmt.executeUpdate() == 0) {
                            throw new SQLException("Falha ao atualizar estoque.");
                        }
                    }

                    try (PreparedStatement stmt = con.prepareStatement(sqlMovimentacao)) {
                        stmt.setInt(1, produtoId);
                        stmt.setInt(2, venda.getUsuarioId());
                        stmt.setDouble(3, quantidade);
                        stmt.setString(4, "Venda #" + vendaId);

                        stmt.executeUpdate();
                    }
                }

                con.commit();
                return vendaId;

            } catch (SQLException e) {
                con.rollback();
                System.out.println("Erro ao registrar venda: " + e.getMessage());
                return -1;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Erro de conexão ao registrar venda: " + e.getMessage());
            return -1;
        }
    }

    public List<Venda> listarTodas() {
        List<Venda> vendas = new ArrayList<>();
        String sql = "SELECT * FROM vendas ORDER BY data_venda DESC";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return vendas;

            try (PreparedStatement stmt = con.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    vendas.add(new Venda(
                        rs.getInt("id"),
                        rs.getInt("usuario_id"),
                        rs.getTimestamp("data_venda").toLocalDateTime(),
                        rs.getDouble("subtotal"),
                        rs.getDouble("desconto"),
                        rs.getDouble("total"),
                        rs.getString("forma_pagamento"),
                        rs.getString("status")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar vendas: " + e.getMessage());
        }
        return vendas;
    }

    public List<ItemVenda> listarItens(int vendaId) {
        List<ItemVenda> itens = new ArrayList<>();
        String sql = "SELECT * FROM itens_venda WHERE venda_id = ?";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return itens;

            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setInt(1, vendaId);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        itens.add(new ItemVenda(
                            rs.getInt("id"),
                            rs.getInt("venda_id"),
                            rs.getInt("produto_id"),
                            rs.getString("nome_item"),
                            rs.getDouble("quantidade"),
                            rs.getDouble("preco_unitario"),
                            rs.getDouble("subtotal")
                        ));
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar itens da venda: " + e.getMessage());
        }
        return itens;
    }
}
