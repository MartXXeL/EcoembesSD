package es.deusto.sd.ecoembes.service;

import es.deusto.sd.ecoembes.dto.TokenDTO;
import es.deusto.sd.ecoembes.dto.UsuarioDTO;
import es.deusto.sd.ecoembes.entity.Token;
import es.deusto.sd.ecoembes.entity.Usuario;
import es.deusto.sd.ecoembes.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepo;

    // Los tokens NO necesitan persistencia en BD, pero guardamos email asociado
    private final Map<String, Token> tokensActivos = new HashMap<>();
    private final Map<String, String> tokenAUsuario = new HashMap<>();


    // ============================================
    // CONSTRUCTOR → SOLO GUARDA EL REPO (sin inicialización)
    // ============================================
    public UsuarioService(UsuarioRepository usuarioRepo) {
        this.usuarioRepo = usuarioRepo;
    }


    // ============================================
    // LOGIN (VALIDA CONTRA BD)
    // ============================================
    public Token login(String email, String password) {

        Optional<Usuario> opt = usuarioRepo.findById(email);

        if (opt.isPresent()) {
            Usuario usuario = opt.get();

            if (usuario.getPassword().equals(password)) {

                // Crear token
                String tokenValue = "TKN-" + System.currentTimeMillis();

                Token token = new Token();
                token.setToken(tokenValue);
                token.setFechaCreacion(LocalDateTime.now());
                token.setActivo(true);

                tokensActivos.put(tokenValue, token);

                // Guardar email asociado a token
                tokenAUsuario.put(tokenValue, email);

                System.out.println("Login correcto: " + email);
                return token;
            }
        }

        System.out.println("Error de login: " + email);
        return null;
    }


    // ============================================
    // VALIDAR TOKEN
    // ============================================
    public boolean validarToken(String token) {
        Token t = tokensActivos.get(token);
        return t != null && t.isActivo();
    }


    // ============================================
    // LOGOUT
    // ============================================
    public void logout(String token) {
        Token t = tokensActivos.remove(token);
        tokenAUsuario.remove(token);
        if (t != null) {
            t.setActivo(false);
            System.out.println("Logout correcto. Token eliminado.");
        }
    }


    // ============================================
    // OBTENER USUARIO DESDE TOKEN (REAL)
    // ============================================
    public Usuario obtenerUsuario(String token) {
        if (!validarToken(token)) return null;

        String email = tokenAUsuario.get(token);
        if (email == null) return null;

        return usuarioRepo.findById(email).orElse(null);
    }


    // ============================================
    // DTOs (sin cambios)
    // ============================================
    public TokenDTO toDTO(Token token) {
        if (token == null) return null;
        return new TokenDTO(token.getToken(), token.getFechaCreacion(), token.isActivo());
    }

    public UsuarioDTO toDTO(Usuario usuario) {
        if (usuario == null) return null;
        return new UsuarioDTO(usuario.getEmail(), usuario.getNombre());
    }
}
