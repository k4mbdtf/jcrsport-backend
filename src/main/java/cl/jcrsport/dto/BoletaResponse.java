package cl.jcrsport.dto;

import java.time.LocalDateTime;
import java.util.List;

/** Salida del contrato: { id, date, customer, items:[{productId, name, price, qty}], total, status }. */
public record BoletaResponse(
        Long id,
        LocalDateTime date,
        Customer customer,
        List<Item> items,
        Integer total,
        String status) {

    public record Customer(String nombre, String email, String calle, String comuna, String indicaciones) {
    }

    public record Item(Long productId, String name, Integer price, Integer qty) {
    }
}
