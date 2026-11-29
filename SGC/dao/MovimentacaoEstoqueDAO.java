
package dao;

import config.ConexaoDB;
import model.MovimentacaoEstoque;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MovimentacaoEstoqueDAO {

    public boolean registrar(MovimentacaoEstoque movimentacao) {
        String sql = "INSERT INTO movimentacoes_estoque (produto_id, usuario_id, tipo, quantidade, motivo) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return false;

            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setInt(1, movimentacao.getProdutoId());
                stmt.setInt(2, movimentacao.getUsuarioId());
                stmt.setString(3, movimentacao.getTipo());
                stmt.setDouble(4, movimentacao.getQuantidade());
                stmt.setString(5, movimentacao.getMotivo());
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao registrar movimentação: " + e.getMessage());
            return false;
        }
    }

    public List<MovimentacaoEstoque> listarPorProduto(int produtoId) {
        List<MovimentacaoEstoque> movimentacoes = new ArrayList<>();
        String sql = "SELECT * FROM movimentacoes_estoque WHERE produto_id = ? ORDER BY data_movimentacao DESC";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return movimentacoes;

            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setInt(1, produtoId);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        movimentacoes.add(new MovimentacaoEstoque(
                            rs.getInt("id"),
                            rs.getInt("produto_id"),
                            rs.getInt("usuario_id"),
                            rs.getString("tipo"),
                            rs.getDouble("quantidade"),
                            rs.getString("motivo"),
                            rs.getTimestamp("data_movimentacao").toLocalDateTime()
                        ));
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar movimentações: " + e.getMessage());
        }
        return movimentacoes;
    }

    public List<MovimentacaoEstoque> listarTodas() {
        List<MovimentacaoEstoque> movimentacoes = new ArrayList<>();
        String sql = "SELECT * FROM movimentacoes_estoque ORDER BY data_movimentacao DESC";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return movimentacoes;

            try (PreparedStatement stmt = con.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    movimentacoes.add(new MovimentacaoEstoque(
                        rs.getInt("id"),
                        rs.getInt("produto_id"),
                        rs.getInt("usuario_id"),
                        rs.getString("tipo"),
                        rs.getDouble("quantidade"),
                        rs.getString("motivo"),
                        rs.getTimestamp("data_movimentacao").toLocalDateTime()
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar movimentações: " + e.getMessage());
        }
        return movimentacoes;
    }
}
