package br.com.siga.dto;

import br.com.siga.domain.NivelAcesso;
import br.com.siga.domain.PerfilUsuario;

public record LoginResponse(
        String token,
        String tipo,
        long expiraEm,
        UsuarioResponse usuario
) {
    public static LoginResponse of(String token, long expiraEm, UsuarioResponse usuario) {
        return new LoginResponse(token, "Bearer", expiraEm, usuario);
    }
}
