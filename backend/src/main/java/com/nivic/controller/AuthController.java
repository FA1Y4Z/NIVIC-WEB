package com.nivic.controller;

import com.nivic.dto.LoginDTO;
import com.nivic.service.SenhaService;
import com.nivic.security.JwtService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JdbcTemplate jdbcTemplate;
    private final SenhaService senhaService;
    private final JwtService jwtService;

    private static final int MAX_FALHAS = 5;
    private static final long JANELA_MS = 15 * 60 * 1000L;

    // Falhas de login por e-mail, em memória (zera ao reiniciar o servidor)
    private final Map<String, Falhas> falhas = new ConcurrentHashMap<>();

    private record Falhas(int total, long inicio) {
        boolean expirou(long agora) {
            return agora - inicio > JANELA_MS;
        }
    }

    public AuthController(
            JdbcTemplate jdbcTemplate,
            SenhaService senhaService,
            JwtService jwtService) {
        this.jdbcTemplate = jdbcTemplate;
        this.senhaService = senhaService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginDTO dados) {

        String chave = dados.getEmail().toLowerCase(Locale.ROOT);
        long agora = System.currentTimeMillis();
        falhas.values().removeIf(f -> f.expirou(agora));

        Falhas anteriores = falhas.get(chave);

        if (anteriores != null && anteriores.total() >= MAX_FALHAS) {
            return ResponseEntity
                    .status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("erro", "Muitas tentativas. Aguarde 15 minutos."));
        }

        String sql = """
                SELECT id, nome, email, senha
                FROM usuarios
                WHERE email = ?
                """;

        List<Map<String, Object>> usuarios =
                jdbcTemplate.queryForList(sql, dados.getEmail());

        if (usuarios.isEmpty()) {
            registrarFalha(chave, agora);
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "E-mail ou senha inválidos."));
        }

        Map<String, Object> usuario = usuarios.get(0);

        String senhaHash = (String) usuario.get("senha");

        if (!senhaService.verificar(dados.getSenha(), senhaHash)) {
            registrarFalha(chave, agora);
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "E-mail ou senha inválidos."));
        }

        falhas.remove(chave);

        int id = ((Number) usuario.get("id")).intValue();

        String token = jwtService.gerarToken(
                (String) usuario.get("email"),
                id
        );

        return ResponseEntity.ok(Map.of(
                "mensagem", "Login realizado com sucesso!",
                "token", token,
                "usuario", Map.of(
                        "id", id,
                        "nome", usuario.get("nome"),
                        "email", usuario.get("email")
                )
        ));

    }

    private void registrarFalha(String chave, long agora) {
        falhas.merge(chave, new Falhas(1, agora),
                (atual, nova) -> new Falhas(atual.total() + 1, atual.inicio()));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpServletRequest request) {

        String email = (String) request.getAttribute("usuarioEmail");
        Integer id = (Integer) request.getAttribute("usuarioId");

        if (email == null || id == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Usuário não autenticado."));
        }

        return ResponseEntity.ok(Map.of(
                "mensagem", "Usuário autenticado!",
                "id", id,
                "email", email
        ));
    }
}