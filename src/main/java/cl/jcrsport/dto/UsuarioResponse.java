package cl.jcrsport.dto;

import cl.jcrsport.model.Usuario;

public record UsuarioResponse(
        Long id,
        String name,
        String email,
        String role
) {
    public static UsuarioResponse fromEntity(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getName(),
                usuario.getEmail(),
                usuario.getRol().name()
        );
    }
}
