
package dao;

import config.ConexaoDB;
import model.Produto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    public boolean cadastrar(Produto produto) {
        String sql = "INSERT INTO produtos (codigo, nome, descricao, categoria_id, tipo, preco, quantidade, estoque_minimo, controla_estoque, ativo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return false;

            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                preencherDados(stmt, produto);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao cadastrar produto: " + e.getMessage());
            return false;
        }
    }

    private void preencherDados(PreparedStatement stmt, Produto produto) throws SQLException {
        stmt.setString(1, produto.getCodigo());
        stmt.setString(2, produto.getNome());
        stmt.setString(3, produto.getDescricao());

        if (produto.getCategoriaId() > 0) {
            stmt.setInt(4, produto.getCategoriaId());
        } else {
            stmt.setNull(4, Types.INTEGER);
        }

        stmt.setString(5, produto.getTipo());
        stmt.setDouble(6, produto.getPreco());
        stmt.setDouble(7, produto.getQuantidade());
        stmt.setDouble(8, produto.getEstoqueMinimo());
        stmt.setBoolean(9, produto.isControlaEstoque());
        stmt.setBoolean(10, produto.isAtivo());
    }

    private Produto mapear(ResultSet rs) throws SQLException {
        return new Produto(
            rs.getInt("id"),
            rs.getString("codigo"),
            rs.getString("nome"),
            rs.getString("descricao"),
            rs.getInt("categoria_id"),
            rs.getString("tipo"),
            rs.getDouble("preco"),
            rs.getDouble("quantidade"),
            rs.getDouble("estoque_minimo"),
            rs.getBoolean("controla_estoque"),
            rs.getBoolean("ativo")
        );
    }

    public Produto buscarPorId(int id) {
        String sql = "SELECT * FROM produtos WHERE id = ?";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return null;

            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setInt(1, id);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) return mapear(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar produto: " + e.getMessage());
        }
        return null;
    }

    public List<Produto> listarTodos() {
        List<Produto> produtos = new ArrayList<>();
        String sql = "SELECT * FROM produtos ORDER BY nome";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return produtos;

            try (PreparedStatement stmt = con.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) produtos.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar produtos: " + e.getMessage());
        }
        return produtos;
    }

    public List<Produto> listarAtivos() {
        List<Produto> produtos = new ArrayList<>();
        String sql = "SELECT * FROM produtos WHERE ativo = TRUE ORDER BY nome";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return produtos;

            try (PreparedStatement stmt = con.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) produtos.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar produtos ativos: " + e.getMessage());
        }
        return produtos;
    }

    public boolean atualizar(Produto produto) {
        String sql = "UPDATE produtos SET codigo=?, nome=?, descricao=?, categoria_id=?, tipo=?, preco=?, quantidade=?, estoque_minimo=?, controla_estoque=?, ativo=? WHERE id=?";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return false;

            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                preencherDados(stmt, produto);
                stmt.setInt(11, produto.getId());
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar produto: " + e.getMessage());
            return false;
        }
    }

    public boolean atualizarQuantidade(int id, double quantidade) {
        String sql = "UPDATE produtos SET quantidade = ? WHERE id = ? AND controla_estoque = TRUE";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return false;

            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setDouble(1, quantidade);
                stmt.setInt(2, id);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar estoque: " + e.getMessage());
            return false;
        }
    }

    public boolean desativar(int id) {
        String sql = "UPDATE produtos SET ativo = FALSE WHERE id = ?";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return false;

            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setInt(1, id);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao desativar produto: " + e.getMessage());
            return false;
        }
    }
}
