package cafeteria_aroma_barrio.cafeteria_aroma_barrio.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record RegistroHistorial(EstadoPedido estado, LocalDateTime fechaHora) {

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @Override
    public String toString() {
        String fecha = (fechaHora == null) ? "sin fecha" : fechaHora.format(FORMATO);
        return fecha + "  " + estado.getDescripcion();
    }
}