package cl.jcrsport.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Entrada de POST /boletas. Los precios NO se reciben: el servidor los toma de la base de datos. */
public record BoletaRequest(
        @NotNull(message = "Los datos del cliente son obligatorios")
        @Valid
        Customer customer,

        @NotEmpty(message = "La compra debe tener al menos un producto")
        @Valid
        List<Item> items,

        @NotNull(message = "El resultado de pago es obligatorio")
        @Pattern(regexp = "ok|error", message = "resultadoPago debe ser 'ok' o 'error'")
        String resultadoPago) {

    public record Customer(
            @NotBlank(message = "El nombre del cliente es obligatorio")
            @Size(min = 3, max = 100, message = "El nombre del cliente debe tener entre 3 y 100 caracteres")
            String nombre,

            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "El correo no es válido")
            String email,

            @NotBlank(message = "La calle es obligatoria")
            @Size(min = 3, max = 150, message = "La calle debe tener entre 3 y 150 caracteres")
            String calle,

            @NotBlank(message = "La comuna es obligatoria")
            @Size(max = 80, message = "La comuna no puede superar 80 caracteres")
            String comuna,

            @Size(max = 500, message = "Las indicaciones no pueden superar 500 caracteres")
            String indicaciones) {
    }

    public record Item(
            @NotNull(message = "productId es obligatorio")
            Long productId,

            @NotNull(message = "qty es obligatorio")
            @Positive(message = "qty debe ser mayor a 0")
            Integer qty) {
    }
}
