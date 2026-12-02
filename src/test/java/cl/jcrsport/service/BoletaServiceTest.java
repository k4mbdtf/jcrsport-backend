package cl.jcrsport.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.jcrsport.dto.BoletaRequest;
import cl.jcrsport.dto.BoletaResponse;
import cl.jcrsport.exception.ConflictException;
import cl.jcrsport.exception.NotFoundException;
import cl.jcrsport.exception.UnauthorizedException;
import cl.jcrsport.model.Boleta;
import cl.jcrsport.model.Producto;
import cl.jcrsport.model.Usuario;
import cl.jcrsport.repository.BoletaRepository;
import cl.jcrsport.repository.ProductoRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BoletaServiceTest {

    @Mock
    private BoletaRepository boletaRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private BoletaService boletaService;

    @Test
    void crearConPagoOkRecalculaTotalYDescuentaStock() {
        Producto camiseta = producto(1L, "Camiseta", 64990, 59990, 10);
        Producto hoodie = producto(2L, "Hoodie", 48990, null, 10);
        when(productoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(camiseta));
        when(productoRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(hoodie));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        BoletaResponse respuesta = boletaService.crear(
                request("ok", new BoletaRequest.Item(1L, 2), new BoletaRequest.Item(2L, 1)), null);

        // 2 x 59990 (oferta) + 1 x 48990
        assertEquals(168970, respuesta.total());
        assertEquals("pagada", respuesta.status());
        assertEquals(2, respuesta.items().size());
        assertEquals(59990, respuesta.items().get(0).price());
        assertEquals(8, camiseta.getStock());
        assertEquals(9, hoodie.getStock());
    }

    @Test
    void crearConStockInsuficienteLanzaConflictoYNoGuarda() {
        Producto camiseta = producto(1L, "Camiseta", 64990, null, 1);
        when(productoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(camiseta));

        assertThrows(ConflictException.class,
                () -> boletaService.crear(request("ok", new BoletaRequest.Item(1L, 2)), null));

        assertEquals(1, camiseta.getStock());
        verify(boletaRepository, never()).save(any(Boleta.class));
    }

    @Test
    void crearConPagoErrorGuardaEstadoErrorYNoDescuentaStock() {
        Producto camiseta = producto(1L, "Camiseta", 64990, null, 10);
        when(productoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(camiseta));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        BoletaResponse respuesta = boletaService.crear(
                request("error", new BoletaRequest.Item(1L, 3)), null);

        assertEquals("error", respuesta.status());
        assertEquals(194970, respuesta.total());
        assertEquals(10, camiseta.getStock());
    }

    @Test
    void crearConProductoInexistenteLanzaNoEncontrado() {
        when(productoRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> boletaService.crear(request("ok", new BoletaRequest.Item(99L, 1)), null));

        verify(boletaRepository, never()).save(any(Boleta.class));
    }

    @Test
    void crearSumaLasCantidadesDeUnProductoRepetido() {
        Producto camiseta = producto(1L, "Camiseta", 64990, null, 10);
        when(productoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(camiseta));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        BoletaResponse respuesta = boletaService.crear(
                request("ok", new BoletaRequest.Item(1L, 2), new BoletaRequest.Item(1L, 3)), null);

        assertEquals(1, respuesta.items().size());
        assertEquals(5, respuesta.items().get(0).qty());
        assertEquals(5, camiseta.getStock());
        verify(productoRepository, times(1)).findByIdForUpdate(1L);
    }

    @Test
    void obtenerBoletaInexistenteLanzaNoEncontrado() {
        when(boletaRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> boletaService.obtener(5L));
    }

    @Test
    void misComprasSinUsuarioLanzaNoAutenticado() {
        assertThrows(UnauthorizedException.class, () -> boletaService.misCompras(null));
    }

    @Test
    void misComprasDevuelveLasBoletasDelUsuario() {
        Usuario usuario = new Usuario();
        usuario.setId(3L);
        Boleta boleta = new Boleta();
        boleta.setId(7L);
        boleta.setFecha(LocalDateTime.now());
        boleta.setClienteNombre("Camilo Perez");
        boleta.setTotal(1000);
        boleta.setEstado("pagada");
        when(boletaRepository.findByUsuarioIdOrderByIdDesc(3L)).thenReturn(List.of(boleta));

        List<BoletaResponse> compras = boletaService.misCompras(usuario);

        assertEquals(1, compras.size());
        assertEquals(7L, compras.get(0).id());
    }

    private Producto producto(Long id, String nombre, int precio, Integer oferta, int stock) {
        Producto producto = new Producto();
        producto.setId(id);
        producto.setName(nombre);
        producto.setPrice(precio);
        producto.setOfferPrice(oferta);
        producto.setStock(stock);
        return producto;
    }

    private BoletaRequest request(String resultadoPago, BoletaRequest.Item... items) {
        BoletaRequest.Customer cliente = new BoletaRequest.Customer(
                "Camilo Perez", "camilo@mail.cl", "Av. Siempre Viva 123", "Santiago", "");
        return new BoletaRequest(cliente, List.of(items), resultadoPago);
    }
}
