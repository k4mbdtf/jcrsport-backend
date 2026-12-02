package cl.jcrsport.service;

import cl.jcrsport.dto.AuthResponse;
import cl.jcrsport.dto.LoginRequest;
import cl.jcrsport.dto.RegisterRequest;
import cl.jcrsport.dto.UsuarioResponse;
import cl.jcrsport.exception.ConflictException;
import cl.jcrsport.exception.UnauthorizedException;
import cl.jcrsport.model.Rol;
import cl.jcrsport.model.Usuario;
import cl.jcrsport.repository.UsuarioRepository;
import cl.jcrsport.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String emailNormalizado = request.email().trim().toLowerCase();

        Usuario usuario = usuarioRepository.findByEmail(emailNormalizado)
                .orElseThrow(() -> new UnauthorizedException("Credenciales incorrectas"));

        if (!passwordEncoder.matches(request.password(), usuario.getPassword())) {
            throw new UnauthorizedException("Credenciales incorrectas");
        }

        String token = jwtService.generarToken(usuario);
        return new AuthResponse(token, UsuarioResponse.fromEntity(usuario));
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String emailNormalizado = request.email().trim().toLowerCase();

        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            throw new ConflictException("El correo ya está registrado");
        }

        Usuario nuevo = new Usuario();
        nuevo.setName(request.name().trim());
        nuevo.setEmail(emailNormalizado);
        nuevo.setPassword(passwordEncoder.encode(request.password()));
        nuevo.setRol(Rol.CLIENTE); // Siempre crea CLIENTE

        Usuario guardado = usuarioRepository.save(nuevo);
        String token = jwtService.generarToken(guardado);
        return new AuthResponse(token, UsuarioResponse.fromEntity(guardado));
    }
}
