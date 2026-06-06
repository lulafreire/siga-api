package br.com.siga.service;

import br.com.siga.domain.PerfilUsuario;
import br.com.siga.domain.Usuario;
import br.com.siga.dto.RegisterRequest;
import br.com.siga.dto.UsuarioResponse;
import br.com.siga.exception.BusinessException;
import br.com.siga.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioResponse criar(RegisterRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new BusinessException("E-mail já cadastrado", HttpStatus.CONFLICT);
        }

        validarPerfil(request.perfil());

        Usuario usuario = new Usuario(
                request.nome(),
                request.email(),
                passwordEncoder.encode(request.senha()),
                request.perfil()
        );

        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .map(UsuarioResponse::from)
                .orElseThrow(() -> new BusinessException("Usuário não encontrado", HttpStatus.NOT_FOUND));
    }

    @Transactional
    public UsuarioResponse atualizarPerfil(Long id, PerfilUsuario perfil) {
        validarPerfil(perfil);

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Usuário não encontrado", HttpStatus.NOT_FOUND));

        usuario.setPerfil(perfil);
        usuario.setAtualizadoEm(LocalDateTime.now());

        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    @Transactional
    public void desativar(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Usuário não encontrado", HttpStatus.NOT_FOUND));

        usuario.setAtivo(false);
        usuario.setAtualizadoEm(LocalDateTime.now());
        usuarioRepository.save(usuario);
    }

    private void validarPerfil(PerfilUsuario perfil) {
        if (perfil == null) {
            throw new BusinessException("Perfil inválido");
        }
    }
}
