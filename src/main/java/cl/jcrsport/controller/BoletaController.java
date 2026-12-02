package cl.jcrsport.controller;

import cl.jcrsport.dto.BoletaRequest;
import cl.jcrsport.dto.BoletaResponse;
import cl.jcrsport.service.BoletaService;
import cl.jcrsport.service.UsuarioAutenticado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/boletas")
@RequiredArgsConstructor
@Tag(name = "Boletas", description = "Checkout de compras y consulta de boletas")
public class BoletaController {

    private final BoletaService boletaService;
    private final UsuarioAutenticado usuarioAutenticado;

    @Operation(summary = "Crear boleta (Checkout)", description = "Permite comprar como invitado o usuario autenticado")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Boleta generada"),
            @ApiResponse(responseCode = "400", description = "Stock insuficiente o datos inválidos")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BoletaResponse crear(@Valid @RequestBody BoletaRequest request) {
        return boletaService.crear(request, usuarioAutenticado.obtener().orElse(null));
    }

    @Operation(summary = "Listar todas las boletas", description = "Solo accesible para ADMIN o VENDEDOR", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de boletas"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Sin permisos")
    })
    @GetMapping
    public List<BoletaResponse> listar() {
        return boletaService.listar();
    }

    @Operation(summary = "Mis compras", description = "Devuelve las boletas asociadas al usuario autenticado", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historial de compras del usuario"),
            @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    @GetMapping("/mis-compras")
    public List<BoletaResponse> misCompras() {
        return boletaService.misCompras(usuarioAutenticado.obtener().orElse(null));
    }

    @Operation(summary = "Obtener boleta por ID", description = "Solo accesible para ADMIN o VENDEDOR", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Boleta encontrada"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Sin permisos"),
            @ApiResponse(responseCode = "404", description = "Boleta no encontrada")
    })
    @GetMapping("/{id}")
    public BoletaResponse obtener(@PathVariable Long id) {
        return boletaService.obtener(id);
    }
}
