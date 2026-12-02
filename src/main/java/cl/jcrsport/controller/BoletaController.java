package cl.jcrsport.controller;

import cl.jcrsport.dto.BoletaRequest;
import cl.jcrsport.dto.BoletaResponse;
import cl.jcrsport.service.BoletaService;
import cl.jcrsport.service.UsuarioAutenticado;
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
public class BoletaController {

    private final BoletaService boletaService;
    private final UsuarioAutenticado usuarioAutenticado;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BoletaResponse crear(@Valid @RequestBody BoletaRequest request) {
        return boletaService.crear(request, usuarioAutenticado.obtener().orElse(null));
    }

    @GetMapping
    public List<BoletaResponse> listar() {
        return boletaService.listar();
    }

    @GetMapping("/mis-compras")
    public List<BoletaResponse> misCompras() {
        return boletaService.misCompras(usuarioAutenticado.obtener().orElse(null));
    }

    @GetMapping("/{id}")
    public BoletaResponse obtener(@PathVariable Long id) {
        return boletaService.obtener(id);
    }
}
