
package dao;

import config.ConexaoDB;
import model.Usuario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public boolean cadastrar(Usuario usuario) {
        String sql = "INSERT INTO usuarios (nome, login, senha_hash, perfil, ativo) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return false;

            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, usuario.getNome());
                stmt.setString(2, usuario.getLogin());
                stmt.setString(3, usuario.getSenhaHash());
                stmt.setString(4, usuario.getPerfil());
                stmt.setBoolean(5, usuario.isAtivo());
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao cadastrar usuário: " + e.getMessage());
            return false;
        }
    }

    public Usuario buscarPorLogin(String login) {
        String sql = "SELECT * FROM usuarios WHERE login = ? AND ativo = TRUE";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return null;

            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, login);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return new Usuario(
                            rs.getInt("id"),
                            rs.getString("nome"),
                            rs.getString("login"),
                            rs.getString("senha_hash"),
                            rs.getString("perfil"),
                            rs.getBoolean("ativo")
                        );
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar usuário: " + e.getMessage());
        }
        return null;
    }

    public List<Usuario> listarTodos() {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT * FROM usuarios ORDER BY nome";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return usuarios;

            try (PreparedStatement stmt = con.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    usuarios.add(new Usuario(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("login"),
                        rs.getString("senha_hash"),
                        rs.getString("perfil"),
                        rs.getBoolean("ativo")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar usuários: " + e.getMessage());
        }
        return usuarios;
    }

    public boolean atualizar(Usuario usuario) {
        String sql = "UPDATE usuarios SET nome = ?, login = ?, senha_hash = ?, perfil = ?, ativo = ? WHERE id = ?";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return false;

            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, usuario.getNome());
                stmt.setString(2, usuario.getLogin());
                stmt.setString(3, usuario.getSenhaHash());
                stmt.setString(4, usuario.getPerfil());
                stmt.setBoolean(5, usuario.isAtivo());
                stmt.setInt(6, usuario.getId());
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar usuário: " + e.getMessage());
            return false;
        }
    }

    public boolean desativar(int id) {
        String sql = "UPDATE usuarios SET ativo = FALSE WHERE id = ?";

        try (Connection con = ConexaoDB.conectar()) {
            if (con == null) return false;

            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setInt(1, id);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao desativar usuário: " + e.getMessage());
            return false;
        }
    }
}
