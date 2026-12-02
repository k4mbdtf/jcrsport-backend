package cl.jcrsport.config;

import cl.jcrsport.model.Categoria;
import cl.jcrsport.model.Producto;
import cl.jcrsport.repository.CategoriaRepository;
import cl.jcrsport.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Carga la categoría y los 3 productos iniciales de JCRSport. Se puede ejecutar varias veces sin duplicar. */
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    @Override
    public void run(String... args) {
        Categoria ropa = categoriaRepository.findByNombreIgnoreCase("Ropa")
                .orElseGet(() -> categoriaRepository.save(new Categoria(null, "Ropa")));

        crearSiNoExiste("Camiseta Colo Colo Entrenamiento 2026", 64990, "img/camisetacolocolo.jpg",
                "Camiseta de entrenamiento de Colo Colo, temporada 2026.", ropa);
        crearSiNoExiste("Hoodie Total 90 Negro", 48990, "img/hoodietotal90.jpg",
                "Hoodie negro Total 90, cómodo y abrigado.", ropa);
        crearSiNoExiste("Pantalón Adidas Stadium", 38990, "img/pantalonstadium.jpg",
                "Pantalón deportivo Adidas Stadium.", ropa);
    }

    private void crearSiNoExiste(String name, int price, String image, String description, Categoria categoria) {
        if (productoRepository.existsByName(name)) {
            return;
        }
        Producto producto = new Producto();
        producto.setName(name);
        producto.setPrice(price);
        producto.setStock(10);
        producto.setImage(image);
        producto.setDescription(description);
        producto.setCategoria(categoria);
        productoRepository.save(producto);
    }
}
