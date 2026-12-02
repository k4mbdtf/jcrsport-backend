package cl.jcrsport.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** Entrada para crear o editar un producto. La categoría llega por categoryId o por category (nombre). */
public record ProductoRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 120, message = "El nombre debe tener entre 3 y 120 caracteres")
        String name,

        @Size(max = 1000, message = "La descripción no puede superar 1000 caracteres")
        String description,

        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser mayor a 0")
        Integer price,

        @Positive(message = "El precio de oferta debe ser mayor a 0")
        Integer offerPrice,

        @NotNull(message = "El stock es obligatorio")
        @PositiveOrZero(message = "El stock debe ser un entero mayor o igual a 0")
        Integer stock,

        String image,

        Long categoryId,

        String category) {

    @JsonIgnore
    @AssertTrue(message = "El precio de oferta debe ser menor al precio")
    public boolean isOfferPriceValid() {
        return offerPrice == null || price == null || offerPrice < price;
    }

    @JsonIgnore
    @AssertTrue(message = "Debes indicar categoryId o category")
    public boolean isCategoryPresent() {
        return categoryId != null || (category != null && !category.isBlank());
    }
}
