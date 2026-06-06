package br.com.siga.service;

import br.com.siga.config.SigaProperties;
import br.com.siga.domain.Usuario;
import br.com.siga.dto.LoginRequest;
import br.com.siga.dto.LoginResponse;
import br.com.siga.dto.UsuarioResponse;
import br.com.siga.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final SigaProperties sigaProperties;

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            SigaProperties sigaProperties
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.sigaProperties = sigaProperties;
    }

    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.senha())
        );

        Usuario usuario = (Usuario) authentication.getPrincipal();
        String token = jwtService.generateToken(usuario);

        return LoginResponse.of(
                token,
                sigaProperties.getJwt().getExpirationMs(),
                UsuarioResponse.from(usuario)
        );
    }
}
