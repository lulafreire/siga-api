package br.com.siga.config;

import br.com.siga.domain.PerfilUsuario;
import br.com.siga.domain.Usuario;
import br.com.siga.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final SigaProperties sigaProperties;

    public DataInitializer(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            SigaProperties sigaProperties
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.sigaProperties = sigaProperties;
    }

    @Override
    public void run(String... args) {
        criarAdminPadrao();
    }

    private void criarAdminPadrao() {
        String adminEmail = sigaProperties.getAdmin().getEmail();

        if (usuarioRepository.existsByEmail(adminEmail)) {
            return;
        }

        Usuario admin = new Usuario(
                sigaProperties.getAdmin().getNome(),
                adminEmail,
                passwordEncoder.encode(sigaProperties.getAdmin().getPassword()),
                PerfilUsuario.ADMINISTRADOR
        );

        usuarioRepository.save(admin);
        log.info("Usuário administrador padrão criado: {}", adminEmail);
    }
}
