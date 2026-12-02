package cl.jcrsport.config;

import cl.jcrsport.model.Rol;
import cl.jcrsport.model.Usuario;
import cl.jcrsport.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UsuarioDataLoader implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        crearSiNoExiste("Administrador JCRSport", "admin@jcrsport.cl", "Admin123", Rol.ADMIN);
        crearSiNoExiste("Vendedor JCRSport", "vendedor@jcrsport.cl", "Vendedor123", Rol.VENDEDOR);
        crearSiNoExiste("Cliente JCRSport", "cliente@jcrsport.cl", "Cliente123", Rol.CLIENTE);
    }

    private void crearSiNoExiste(String nombre, String email, String rawPassword, Rol rol) {
        if (!usuarioRepository.existsByEmail(email)) {
            Usuario usuario = new Usuario();
            usuario.setName(nombre);
            usuario.setEmail(email);
            usuario.setPassword(passwordEncoder.encode(rawPassword));
            usuario.setRol(rol);
            usuarioRepository.save(usuario);
        }
    }
}
