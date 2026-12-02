package cl.jcrsport.security;

import cl.jcrsport.controller.BoletaController;
import cl.jcrsport.controller.ProductoController;
import cl.jcrsport.controller.UsuarioController;
import cl.jcrsport.model.Rol;
import cl.jcrsport.model.Usuario;
import cl.jcrsport.service.BoletaService;
import cl.jcrsport.service.ProductoService;
import cl.jcrsport.service.UsuarioAutenticado;
import cl.jcrsport.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        ProductoController.class,
        BoletaController.class,
        UsuarioController.class
})
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, JwtService.class})
@TestPropertySource(properties = {
        "app.jwt.secret=clave-secreta-para-tests-unitarios-jcrsport-2026"
})
class SecurityAccessTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockBean
    private ProductoService productoService;

    @MockBean
    private BoletaService boletaService;

    @MockBean
    private UsuarioAutenticado usuarioAutenticado;

    @MockBean
    private UsuarioService usuarioService;

    private String tokenAdmin;
    private String tokenVendedor;
    private String tokenCliente;

    @BeforeEach
    void setUp() {
        Usuario admin = new Usuario();
        admin.setEmail("admin@jcrsport.cl");
        admin.setRol(Rol.ADMIN);
        tokenAdmin = jwtService.generarToken(admin);

        Usuario vendedor = new Usuario();
        vendedor.setEmail("vendedor@jcrsport.cl");
        vendedor.setRol(Rol.VENDEDOR);
        tokenVendedor = jwtService.generarToken(vendedor);

        Usuario cliente = new Usuario();
        cliente.setEmail("cliente@jcrsport.cl");
        cliente.setRol(Rol.CLIENTE);
        tokenCliente = jwtService.generarToken(cliente);

        when(productoService.listar()).thenReturn(List.of());
        when(boletaService.listar()).thenReturn(List.of());
        when(usuarioService.listar()).thenReturn(List.of());
    }

    @Test
    void publicoPuedeListarProductosSinToken() throws Exception {
        mockMvc.perform(get("/api/v1/productos"))
                .andExpect(status().isOk());
    }

    @Test
    void sinTokenNoPuedeListarBoletas_401() throws Exception {
        mockMvc.perform(get("/api/v1/boletas"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void clienteNoPuedeListarTodasLasBoletas_403() throws Exception {
        mockMvc.perform(get("/api/v1/boletas")
                        .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isForbidden());
    }

    @Test
    void vendedorPuedeListarBoletas_200() throws Exception {
        mockMvc.perform(get("/api/v1/boletas")
                        .header("Authorization", "Bearer " + tokenVendedor))
                .andExpect(status().isOk());
    }

    @Test
    void vendedorNoPuedeCrearNiEliminarProductos_403() throws Exception {
        String body = """
                {
                  "name": "Polera",
                  "price": 15000,
                  "stock": 10,
                  "categoria": "Poleras"
                }
                """;

        mockMvc.perform(post("/api/v1/productos")
                        .header("Authorization", "Bearer " + tokenVendedor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/v1/productos/1")
                        .header("Authorization", "Bearer " + tokenVendedor))
                .andExpect(status().isForbidden());
    }

    @Test
    void soloAdminPuedeAccederAUsuarios() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/usuarios")
                        .header("Authorization", "Bearer " + tokenVendedor))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/usuarios")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk());
    }
}
