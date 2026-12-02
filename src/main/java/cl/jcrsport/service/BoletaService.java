package cl.jcrsport.service;

import cl.jcrsport.dto.BoletaRequest;
import cl.jcrsport.dto.BoletaResponse;
import cl.jcrsport.exception.ConflictException;
import cl.jcrsport.exception.NotFoundException;
import cl.jcrsport.exception.UnauthorizedException;
import cl.jcrsport.model.Boleta;
import cl.jcrsport.model.DetalleBoleta;
import cl.jcrsport.model.Producto;
import cl.jcrsport.model.Usuario;
import cl.jcrsport.repository.BoletaRepository;
import cl.jcrsport.repository.ProductoRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BoletaService {

    private static final String ESTADO_PAGADA = "pagada";
    private static final String ESTADO_ERROR = "error";

    private final BoletaRepository boletaRepository;
    private final ProductoRepository productoRepository;

    /**
     * Crea la compra. Todo ocurre en una sola transacción: si algo falla (ej. stock insuficiente),
     * no se guarda la boleta ni se descuenta stock de ningún producto.
     * El usuario puede ser null (la boleta no lo exige).
     */
    @Transactional
    public BoletaResponse crear(BoletaRequest request, Usuario usuario) {
        boolean pagoOk = "ok".equals(request.resultadoPago());
        BoletaRequest.Customer cliente = request.customer();

        Boleta boleta = new Boleta();
        boleta.setFecha(LocalDateTime.now());
        boleta.setUsuario(usuario);
        boleta.setClienteNombre(cliente.nombre().trim());
        boleta.setClienteEmail(cliente.email().trim());
        boleta.setCalle(cliente.calle().trim());
        boleta.setComuna(cliente.comuna().trim());
        boleta.setIndicaciones(cliente.indicaciones());
        boleta.setEstado(pagoOk ? ESTADO_PAGADA : ESTADO_ERROR);

        int total = 0;
        for (Map.Entry<Long, Integer> linea : agruparItems(request).entrySet()) {
            Producto producto = productoRepository.findByIdForUpdate(linea.getKey())
                    .orElseThrow(() -> new NotFoundException("Producto no encontrado: " + linea.getKey()));
            int cantidad = linea.getValue();

            if (pagoOk) {
                descontarStock(producto, cantidad);
            }

            int precio = precioFinal(producto);
            DetalleBoleta detalle = new DetalleBoleta();
            detalle.setBoleta(boleta);
            detalle.setProducto(producto);
            detalle.setNombreProducto(producto.getName());
            detalle.setPrecioUnitario(precio);
            detalle.setCantidad(cantidad);
            detalle.setSubtotal(precio * cantidad);
            boleta.getDetalles().add(detalle);

            total += detalle.getSubtotal();
        }
        boleta.setTotal(total);

        return toResponse(boletaRepository.save(boleta));
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> listar() {
        return boletaRepository.findAllByOrderByIdDesc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BoletaResponse obtener(Long id) {
        return toResponse(boletaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Boleta no encontrada: " + id)));
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> misCompras(Usuario usuario) {
        if (usuario == null) {
            throw new UnauthorizedException("Debes iniciar sesión para ver tus compras");
        }
        return boletaRepository.findByUsuarioIdOrderByIdDesc(usuario.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    /** Suma las cantidades si el mismo producto viene repetido. Ordena por id para bloquear siempre en el mismo orden. */
    private Map<Long, Integer> agruparItems(BoletaRequest request) {
        Map<Long, Integer> cantidades = new TreeMap<>();
        for (BoletaRequest.Item item : request.items()) {
            cantidades.merge(item.productId(), item.qty(), Integer::sum);
        }
        return cantidades;
    }

    private void descontarStock(Producto producto, int cantidad) {
        if (producto.getStock() < cantidad) {
            throw new ConflictException("Stock insuficiente para " + producto.getName()
                    + " (disponible: " + producto.getStock() + ")");
        }
        producto.setStock(producto.getStock() - cantidad);
    }

    /** Precio de oferta si existe; si no, el precio normal. */
    private int precioFinal(Producto producto) {
        return producto.getOfferPrice() != null ? producto.getOfferPrice() : producto.getPrice();
    }

    private BoletaResponse toResponse(Boleta boleta) {
        BoletaResponse.Customer cliente = new BoletaResponse.Customer(
                boleta.getClienteNombre(),
                boleta.getClienteEmail(),
                boleta.getCalle(),
                boleta.getComuna(),
                boleta.getIndicaciones());
        List<BoletaResponse.Item> items = boleta.getDetalles().stream()
                .map(d -> new BoletaResponse.Item(
                        d.getProducto().getId(),
                        d.getNombreProducto(),
                        d.getPrecioUnitario(),
                        d.getCantidad()))
                .toList();
        return new BoletaResponse(boleta.getId(), boleta.getFecha(), cliente, items,
                boleta.getTotal(), boleta.getEstado());
    }
}
