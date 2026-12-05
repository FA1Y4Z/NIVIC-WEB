
package com.nivic.controller;

import com.nivic.dto.UsuarioCadastroDTO;
import com.nivic.service.SenhaService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final JdbcTemplate jdbcTemplate;
    private final SenhaService senhaService;

    public UsuarioController(
            JdbcTemplate jdbcTemplate,
            SenhaService senhaService
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.senhaService = senhaService;
    }

    @PostMapping
    public ResponseEntity<?> cadastrarUsuario(
            @Valid @RequestBody UsuarioCadastroDTO dados
    ) {
        String sql = """
                INSERT INTO usuarios (nome, email, senha)
                VALUES (?, ?, ?)
                """;

        // O BCrypt aceita no máximo 72 bytes (acentos contam mais de um)
        if (dados.getSenha().getBytes(StandardCharsets.UTF_8).length > 72) {
            return ResponseEntity.badRequest().body(Map.of(
                    "erro", "A senha é muito longa."
            ));
        }

        String senhaHash = senhaService.criptografar(
                dados.getSenha()
        );

        try {
            jdbcTemplate.update(
                    sql,
                    dados.getNome(),
                    dados.getEmail(),
                    senhaHash
            );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(Map.of(
                            "mensagem",
                            "Usuário cadastrado com sucesso!"
                    ));

        } catch (DuplicateKeyException e) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "erro",
                            "Este e-mail já está cadastrado."
                    ));
        }
    }


    @PostMapping("/me/avatar")
    public ResponseEntity<?> atualizarFotoPerfil(
            @RequestBody Map<String, String> dados,
            HttpServletRequest request
    ) {
        Integer usuarioId = (Integer) request.getAttribute("usuarioId");
        String foto = dados.get("fotoPerfil");

        if (foto == null || foto.length() > 2_800_000 || !foto.matches("^data:image/(png|jpeg|webp);base64,[A-Za-z0-9+/]+=*$")) {
            return ResponseEntity.badRequest().body(Map.of(
                    "erro", "Imagem inválida. Envie PNG, JPG ou WebP de até 2 MB."
            ));
        }

        try {
            String base64 = foto.substring(foto.indexOf(',') + 1);
            byte[] imagem = Base64.getDecoder().decode(base64);

            if (imagem.length > 2 * 1024 * 1024 || !imagemValida(imagem, foto.substring(5, foto.indexOf(';')))) {
                return ResponseEntity.badRequest().body(Map.of(
                        "erro", "O arquivo enviado não é uma imagem válida ou excede 2 MB."
                ));
            }

            jdbcTemplate.update(
                    "UPDATE usuarios SET foto_perfil = ? WHERE id = ?",
                    foto,
                    usuarioId
            );

            return ResponseEntity.ok(Map.of("foto_perfil", foto));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "erro", "Não foi possível processar a imagem."
            ));
        }
    }

    @DeleteMapping("/me/avatar")
    public ResponseEntity<?> removerFotoPerfil(HttpServletRequest request) {
        Integer usuarioId = (Integer) request.getAttribute("usuarioId");
        jdbcTemplate.update(
                "UPDATE usuarios SET foto_perfil = NULL WHERE id = ?",
                usuarioId
        );
        return ResponseEntity.noContent().build();
    }

    private boolean imagemValida(byte[] bytes, String mimeType) {
        if ("image/png".equals(mimeType)) {
            return bytes.length >= 8 && (bytes[0] & 0xFF) == 0x89
                    && bytes[1] == 0x50 && bytes[2] == 0x4E && bytes[3] == 0x47;
        }
        if ("image/jpeg".equals(mimeType)) {
            return bytes.length >= 3 && (bytes[0] & 0xFF) == 0xFF
                    && (bytes[1] & 0xFF) == 0xD8 && (bytes[2] & 0xFF) == 0xFF;
        }
        if ("image/webp".equals(mimeType)) {
            return bytes.length >= 12 && bytes[0] == 'R' && bytes[1] == 'I'
                    && bytes[2] == 'F' && bytes[3] == 'F' && bytes[8] == 'W'
                    && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P';
        }
        return false;
    }

    @GetMapping("/me")
    public ResponseEntity<?> buscarUsuarioAutenticado(
            HttpServletRequest request
    ) {
        Integer usuarioId = (Integer)
                request.getAttribute("usuarioId");

        String sql = """
                SELECT id, nome, email, foto_perfil
                FROM usuarios
                WHERE id = ?
                """;

        List<Map<String, Object>> usuarios =
                jdbcTemplate.queryForList(sql, usuarioId);

        if (usuarios.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(usuarios.get(0));
    }
}
