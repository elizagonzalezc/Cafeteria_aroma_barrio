package cafeteria_aroma_barrio.cafeteria_aroma_barrio.model;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;


public enum Producto {

    ESPRESSO("Espresso", 2500),
    AMERICANO("Café americano", 2800),
    CAPPUCCINO("Cappuccino", 3200),
    LATTE("Café latte", 3300),
    MOCACCINO("Mocaccino", 3600),
    CHOCOLATE("Chocolate caliente", 3000),
    TE("Té de la casa", 2000),
    JUGO("Jugo natural", 3500),
    MEDIALUNA("Medialuna", 1500),
    CROISSANT("Croissant", 2200),
    SANDWICH("Sándwich de la casa", 4800),
    KUCHEN("Kuchen", 3200),
    TROZO_TORTA("Trozo de torta", 3500),
    TORTA_ENTERA("Torta entera", 15000);

    private final String nombre;
    private final BigDecimal precio;

    Producto(String nombre, int precio) {
        this.nombre = nombre;
        this.precio = BigDecimal.valueOf(precio);
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    @Override
    public String toString() {
        NumberFormat formato =
                NumberFormat.getIntegerInstance(Locale.of("es", "CL"));
        return nombre + " - $" + formato.format(precio);
    }
}