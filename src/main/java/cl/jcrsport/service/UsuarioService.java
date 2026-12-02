package cl.jcrsport.service;

import cl.jcrsport.dto.UsuarioCreateRequest;
import cl.jcrsport.dto.UsuarioResponse;
import cl.jcrsport.dto.UsuarioUpdateRequest;
import cl.jcrsport.exception.BadRequestException;
import cl.jcrsport.exception.ConflictException;
import cl.jcrsport.exception.NotFoundException;
import cl.jcrsport.model.Rol;
import cl.jcrsport.model.Usuario;
import cl.jcrsport.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado con id: " + id));
        return UsuarioResponse.fromEntity(usuario);
    }

    @Transactional
    public UsuarioResponse crear(UsuarioCreateRequest request) {
        String emailNormalizado = request.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            throw new ConflictException("El correo ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setName(request.name().trim());
        usuario.setEmail(emailNormalizado);
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setRol(parsearRol(request.role()));

        return UsuarioResponse.fromEntity(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioUpdateRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado con id: " + id));

        String emailNormalizado = request.email().trim().toLowerCase();
        usuarioRepository.findByEmail(emailNormalizado).ifPresent(existente -> {
            if (!existente.getId().equals(id)) {
                throw new ConflictException("El correo ya está registrado por otro usuario");
            }
        });

        usuario.setName(request.name().trim());
        usuario.setEmail(emailNormalizado);
        usuario.setRol(parsearRol(request.role()));

        if (request.password() != null && !request.password().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }

        return UsuarioResponse.fromEntity(usuarioRepository.save(usuario));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new NotFoundException("Usuario no encontrado con id: " + id);
        }
        usuarioRepository.deleteById(id);
    }

    private Rol parsearRol(String roleStr) {
        try {
            return Rol.valueOf(roleStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Rol inválido. Valores permitidos: ADMIN, VENDEDOR, CLIENTE");
        }
    }
}
