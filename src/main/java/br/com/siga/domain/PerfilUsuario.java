package br.com.siga.domain;

/**
 * Perfil funcional do usuário no sistema.
 * Futuramente será a referência principal na tabela de usuários.
 */
public enum PerfilUsuario {
    ADMINISTRADOR(NivelAcesso.ADMIN),
    ATENDENTE(NivelAcesso.USER),
    PROFISSIONAL(NivelAcesso.USER);

    private final NivelAcesso nivelAcesso;

    PerfilUsuario(NivelAcesso nivelAcesso) {
        this.nivelAcesso = nivelAcesso;
    }

    public NivelAcesso getNivelAcesso() {
        return nivelAcesso;
    }

    public String getAuthority() {
        return "ROLE_" + nivelAcesso.name();
    }
}
