package cl.jcrsport.dto;

/** Mismo JSON que usa el frontend. */
public record ProductoResponse(
        Long id,
        String name,
        String category,
        Long categoryId,
        Integer price,
        Integer offerPrice,
        Integer stock,
        String image,
        String description) {
}
