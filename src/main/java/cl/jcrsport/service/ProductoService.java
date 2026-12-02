package cl.jcrsport.service;

import cl.jcrsport.dto.ProductoRequest;
import cl.jcrsport.dto.ProductoResponse;
import cl.jcrsport.exception.BadRequestException;
import cl.jcrsport.exception.ConflictException;
import cl.jcrsport.exception.NotFoundException;
import cl.jcrsport.model.Categoria;
import cl.jcrsport.model.Producto;
import cl.jcrsport.repository.CategoriaRepository;
import cl.jcrsport.repository.ProductoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private static final String IMAGEN_POR_DEFECTO = "img/tienda.png";

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar() {
        return productoRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        Producto producto = new Producto();
        aplicar(producto, request);
        return toResponse(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = buscar(id);
        aplicar(producto, request);
        return toResponse(productoRepository.save(producto));
    }

    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscar(id);
        try {
            productoRepository.delete(producto);
            productoRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("No se puede eliminar: el producto tiene compras asociadas");
        }
    }

    private Producto buscar(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Producto no encontrado: " + id));
    }

    private void aplicar(Producto producto, ProductoRequest request) {
        producto.setName(request.name());
        producto.setDescription(request.description());
        producto.setPrice(request.price());
        producto.setOfferPrice(request.offerPrice());
        producto.setStock(request.stock());
        producto.setImage(request.image() == null || request.image().isBlank()
                ? IMAGEN_POR_DEFECTO
                : request.image());
        producto.setCategoria(resolverCategoria(request));
    }

    /** Usa categoryId si viene; si no, busca por nombre y la crea si no existe. */
    private Categoria resolverCategoria(ProductoRequest request) {
        if (request.categoryId() != null) {
            return categoriaRepository.findById(request.categoryId())
                    .orElseThrow(() -> new BadRequestException(
                            "La categoría con id " + request.categoryId() + " no existe"));
        }
        String nombre = request.category().trim();
        return categoriaRepository.findByNombreIgnoreCase(nombre)
                .orElseGet(() -> categoriaRepository.save(new Categoria(null, nombre)));
    }

    private ProductoResponse toResponse(Producto producto) {
        Categoria categoria = producto.getCategoria();
        return new ProductoResponse(
                producto.getId(),
                producto.getName(),
                categoria.getNombre(),
                categoria.getId(),
                producto.getPrice(),
                producto.getOfferPrice(),
                producto.getStock(),
                producto.getImage(),
                producto.getDescription());
    }
}
