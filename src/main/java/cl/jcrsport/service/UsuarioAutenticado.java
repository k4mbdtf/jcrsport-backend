package cl.jcrsport.service;

import cl.jcrsport.model.Usuario;
import cl.jcrsport.repository.UsuarioRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Punto de extensión para seguridad: entrega el usuario autenticado.
 * Asume que authentication.getName() es el email del usuario (lo conecta la rama de seguridad).
 * Sin sesión devuelve vacío.
 */
@Component
@RequiredArgsConstructor
public class UsuarioAutenticado {

    private final UsuarioRepository usuarioRepository;

    public Optional<Usuario> obtener() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        return usuarioRepository.findByEmail(auth.getName());
    }
}
