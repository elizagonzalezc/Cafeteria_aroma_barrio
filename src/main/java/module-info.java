module cafeteria_aroma_barrio.cafeteria_aroma_barrio {

    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cafeteria_aroma_barrio.cafeteria_aroma_barrio
            to javafx.fxml;

    opens cafeteria_aroma_barrio.cafeteria_aroma_barrio.controller
            to javafx.fxml;

    opens cafeteria_aroma_barrio.cafeteria_aroma_barrio.model
            to javafx.base;

    exports cafeteria_aroma_barrio.cafeteria_aroma_barrio;
}
