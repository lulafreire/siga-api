package br.com.siga.dto;

import br.com.siga.domain.NivelAcesso;
import br.com.siga.domain.PerfilUsuario;
import br.com.siga.domain.Usuario;

import java.time.LocalDateTime;

public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        PerfilUsuario perfil,
        NivelAcesso nivelAcesso,
        boolean ativo,
        LocalDateTime criadoEm
) {
    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil(),
                usuario.getNivelAcesso(),
                usuario.isAtivo(),
                usuario.getCriadoEm()
        );
    }
}
