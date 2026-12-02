package cl.jcrsport.service;

import cl.jcrsport.dto.CategoriaRequest;
import cl.jcrsport.dto.CategoriaResponse;
import cl.jcrsport.exception.ConflictException;
import cl.jcrsport.exception.NotFoundException;
import cl.jcrsport.model.Categoria;
import cl.jcrsport.repository.CategoriaRepository;
import cl.jcrsport.repository.ProductoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest request) {
        String nombre = request.nombre().trim();
        validarNombreLibre(nombre, null);
        return toResponse(categoriaRepository.save(new Categoria(null, nombre)));
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest request) {
        Categoria categoria = buscar(id);
        String nombre = request.nombre().trim();
        validarNombreLibre(nombre, id);
        categoria.setNombre(nombre);
        return toResponse(categoriaRepository.save(categoria));
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscar(id);
        if (productoRepository.existsByCategoriaId(id)) {
            throw new ConflictException("No se puede eliminar: la categoría tiene productos asociados");
        }
        categoriaRepository.delete(categoria);
    }

    private Categoria buscar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Categoría no encontrada: " + id));
    }

    /** El nombre no puede repetirse (idActual es la categoría que se edita, o null si es nueva). */
    private void validarNombreLibre(String nombre, Long idActual) {
        categoriaRepository.findByNombreIgnoreCase(nombre)
                .filter(existente -> !existente.getId().equals(idActual))
                .ifPresent(existente -> {
                    throw new ConflictException("Ya existe una categoría con el nombre: " + nombre);
                });
    }

    private CategoriaResponse toResponse(Categoria categoria) {
        return new CategoriaResponse(categoria.getId(), categoria.getNombre());
    }
}
