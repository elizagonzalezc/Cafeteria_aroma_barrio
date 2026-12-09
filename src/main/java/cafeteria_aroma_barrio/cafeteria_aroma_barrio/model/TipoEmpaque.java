package cafeteria_aroma_barrio.cafeteria_aroma_barrio.model;

import cafeteria_aroma_barrio.cafeteria_aroma_barrio.exception.PedidoInvalidoException;

import java.math.BigDecimal;

public enum TipoEmpaque {

    ESTANDAR("Estándar", new BigDecimal("300")),
    ECO_SUSTENTABLE("Eco-Sustentable", new BigDecimal("600")),
    TERMICO("Térmico", new BigDecimal("1000"));

    private final String descripcion;
    private final BigDecimal recargo;

    TipoEmpaque(String descripcion, BigDecimal recargo) {
        this.descripcion = descripcion;
        this.recargo = recargo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public BigDecimal getRecargo() {
        return recargo;
    }

    public static TipoEmpaque desdeDescripcion(String descripcion) {
        if (descripcion != null) {
            for (TipoEmpaque tipo : values()) {
                if (tipo.descripcion.equalsIgnoreCase(descripcion.trim())) {
                    return tipo;
                }
            }
        }
        throw new PedidoInvalidoException(
                "Tipo de empaque desconocido: " + descripcion);
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
