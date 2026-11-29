
package dao;

import config.ConexaoDB;
import model.Categoria;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {

    public boolean cadastrar(Categoria categoria) {
        String sql = "INSERT INTO categorias (nome, descricao, ativo) VALUES (?, ?, ?)";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return false;

            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, categoria.getNome());
                stmt.setString(2, categoria.getDescricao());
                stmt.setBoolean(3, categoria.isAtivo());
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao cadastrar categoria: " + e.getMessage());
            return false;
        }
    }

    public Categoria buscarPorId(int id) {
        String sql = "SELECT * FROM categorias WHERE id = ?";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return null;

            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setInt(1, id);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return new Categoria(
                            rs.getInt("id"),
                            rs.getString("nome"),
                            rs.getString("descricao"),
                            rs.getBoolean("ativo")
                        );
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar categoria: " + e.getMessage());
        }
        return null;
    }

    public List<Categoria> listarTodos() {
        List<Categoria> categorias = new ArrayList<>();
        String sql = "SELECT * FROM categorias ORDER BY nome";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return categorias;

            try (PreparedStatement stmt = con.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    categorias.add(new Categoria(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("descricao"),
                        rs.getBoolean("ativo")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar categorias: " + e.getMessage());
        }
        return categorias;
    }

    public boolean atualizar(Categoria categoria) {
        String sql = "UPDATE categorias SET nome = ?, descricao = ?, ativo = ? WHERE id = ?";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return false;

            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, categoria.getNome());
                stmt.setString(2, categoria.getDescricao());
                stmt.setBoolean(3, categoria.isAtivo());
                stmt.setInt(4, categoria.getId());
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar categoria: " + e.getMessage());
            return false;
        }
    }

    public boolean desativar(int id) {
        String sql = "UPDATE categorias SET ativo = FALSE WHERE id = ?";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return false;

            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setInt(1, id);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao desativar categoria: " + e.getMessage());
            return false;
        }
    }
    
    public boolean ativar(int id) {
    String sql = "UPDATE categorias SET ativo = TRUE WHERE id = ?";

    try (Connection con = ConexaoDB.conectar()) {
        if (con == null) return false;

        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    } catch (SQLException e) {
        System.out.println("Erro ao reativar categoria: " + e.getMessage());
        return false;
    }
}
}
