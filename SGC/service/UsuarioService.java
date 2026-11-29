
package service;

import dao.UsuarioDAO;
import model.Usuario;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.Base64;

public class UsuarioService {

    private UsuarioDAO usuarioDAO = new UsuarioDAO();
    private static final int ITERACOES = 120000;
    private static final int TAMANHO_CHAVE = 256;

    public boolean cadastrar(Usuario usuario, String senha) {
        if (usuario == null || senha == null || senha.length() < 6) {
            return false;
        }

        if (usuario.getNome() == null || usuario.getNome().trim().isEmpty()
            || usuario.getLogin() == null || usuario.getLogin().trim().isEmpty()) {
            return false;
        }

        if (usuarioDAO.buscarPorLogin(usuario.getLogin()) != null) {
            return false;
        }

        usuario.setSenhaHash(gerarHash(senha));
        return usuarioDAO.cadastrar(usuario);
    }

    public Usuario autenticar(String login, String senha) {
        if (login == null || senha == null) return null;

        Usuario usuario = usuarioDAO.buscarPorLogin(login);

        if (usuario == null) return null;

        return verificarSenha(senha, usuario.getSenhaHash()) ? usuario : null;
    }

    private String gerarHash(String senha) {
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);

            PBEKeySpec spec = new PBEKeySpec(
                senha.toCharArray(), salt, ITERACOES, TAMANHO_CHAVE
            );

            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = factory.generateSecret(spec).getEncoded();
            spec.clearPassword();

            return "PBKDF2$" + ITERACOES + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            throw new IllegalStateException("Erro ao proteger senha.", e);
        }
    }

    private boolean verificarSenha(String senha, String senhaArmazenada) {
        try {
            String[] partes = senhaArmazenada.split("\\$");

            if (partes.length != 4 || !partes[0].equals("PBKDF2")) {
                return false;
            }

            int iteracoes = Integer.parseInt(partes[1]);
            byte[] salt = Base64.getDecoder().decode(partes[2]);
            byte[] hashOriginal = Base64.getDecoder().decode(partes[3]);

            PBEKeySpec spec = new PBEKeySpec(
                senha.toCharArray(), salt, iteracoes, hashOriginal.length * 8
            );

            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hashCalculado = factory.generateSecret(spec).getEncoded();
            spec.clearPassword();

            return java.security.MessageDigest.isEqual(hashOriginal, hashCalculado);

        } catch (Exception e) {
            return false;
        }
    }
}
