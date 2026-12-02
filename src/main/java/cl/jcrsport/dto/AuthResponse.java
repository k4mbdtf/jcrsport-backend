package cl.jcrsport.dto;

public record AuthResponse(
        String token,
        UsuarioResponse user
) {
}
