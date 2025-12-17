package relationalminds.vista;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import relationalminds.modelo.Articulo;
import relationalminds.servicio.DatosJPA;

public class VentanaArticulos {

    private final DatosJPA datos = new DatosJPA();
    private final ObservableList<ArticuloRow> articulos = FXCollections.observableArrayList();

    public void mostrar() {
        Stage stage = new Stage();
        stage.setTitle("Gestión de Artículos");

        // ----- Formulario -----
        TextField txtCodigo = new TextField();
        txtCodigo.setPromptText("código (ID)");

        TextField txtDescripcion = new TextField();
        txtDescripcion.setPromptText("descripción");

        TextField txtPrecio = new TextField();
        txtPrecio.setPromptText("precio venta (ej: 19.99)");

        TextField txtEnvio = new TextField();
        txtEnvio.setPromptText("gastos envío (ej: 3.50)");

        TextField txtPrep = new TextField();
        txtPrep.setPromptText("prep min (ej: 30)");

        Button btnAgregar = new Button("Añadir");
        Button btnCerrar = new Button("Cerrar");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        form.add(new Label("Código:"), 0, 0);
        form.add(txtCodigo, 1, 0);

        form.add(new Label("Descripción:"), 0, 1);
        form.add(txtDescripcion, 1, 1);

        form.add(new Label("Precio venta:"), 0, 2);
        form.add(txtPrecio, 1, 2);

        form.add(new Label("Gastos envío:"), 0, 3);
        form.add(txtEnvio, 1, 3);

        form.add(new Label("Prep (min):"), 0, 4);
        form.add(txtPrep, 1, 4);

        HBox botones = new HBox(10, btnAgregar, btnCerrar);
        botones.setAlignment(Pos.CENTER_LEFT);

        VBox izquierda = new VBox(12,
                new Label("Nuevo artículo"),
                form,
                botones
        );
        izquierda.setPadding(new Insets(15));
        izquierda.setPrefWidth(360);

        // ----- Tabla -----
        TableView<ArticuloRow> tabla = new TableView<>(articulos);

        TableColumn<ArticuloRow, String> colCodigo = new TableColumn<>("Código");
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));

        TableColumn<ArticuloRow, String> colDesc = new TableColumn<>("Descripción");
        colDesc.setCellValueFactory(new PropertyValueFactory<>("descripcion"));

        TableColumn<ArticuloRow, Double> colPrecio = new TableColumn<>("Precio");
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioVenta"));

        TableColumn<ArticuloRow, Double> colEnvio = new TableColumn<>("Envío");
        colEnvio.setCellValueFactory(new PropertyValueFactory<>("gastosEnvio"));

        TableColumn<ArticuloRow, Integer> colPrep = new TableColumn<>("Prep (min)");
        colPrep.setCellValueFactory(new PropertyValueFactory<>("tiempoPreparacionMin"));

        tabla.getColumns().addAll(colCodigo, colDesc, colPrecio, colEnvio, colPrep);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        VBox derecha = new VBox(10, new Label("Listado de artículos"), tabla);
        derecha.setPadding(new Insets(15));
        VBox.setVgrow(tabla, Priority.ALWAYS);

        // ----- Acciones -----
        btnAgregar.setOnAction(e -> {
            String codigo = txtCodigo.getText().trim();
            String descripcion = txtDescripcion.getText().trim();
            String precioStr = txtPrecio.getText().trim();
            String envioStr = txtEnvio.getText().trim();
            String prepStr = txtPrep.getText().trim();

            if (codigo.isEmpty() || descripcion.isEmpty() || precioStr.isEmpty() || envioStr.isEmpty() || prepStr.isEmpty()) {
                alerta("Faltan datos", "Rellena todos los campos.");
                return;
            }

            try {
                double precio = Double.parseDouble(precioStr);
                double envio = Double.parseDouble(envioStr);
                int prep = Integer.parseInt(prepStr);

                // Guardar en BD con JPA
                Articulo nuevo = new Articulo(codigo, descripcion, precio, envio, prep);
                datos.addArticulo(nuevo);

                // Recargar tabla desde BD
                cargarArticulosDesdeBD();

                // Limpiar
                txtCodigo.clear();
                txtDescripcion.clear();
                txtPrecio.clear();
                txtEnvio.clear();
                txtPrep.clear();

            } catch (NumberFormatException ex) {
                alerta("Formato incorrecto", "Precio, envío y prep deben ser números.\nEjemplo: 19.99 / 3.50 / 30");
            } catch (Exception ex) {
                alerta("Error", "No se pudo guardar en la base de datos.\n" + ex.getMessage());
            }
        });

        btnCerrar.setOnAction(e -> stage.close());

        // ----- Layout final -----
        BorderPane root = new BorderPane();
        root.setLeft(izquierda);
        root.setCenter(derecha);

        Scene scene = new Scene(root, 980, 420);
        stage.setScene(scene);

        cargarArticulosDesdeBD();

        stage.show();
    }

    private void cargarArticulosDesdeBD() {
        articulos.clear();
        for (Articulo a : datos.listarArticulos()) {
            articulos.add(new ArticuloRow(
                    a.getCodigo(),
                    a.getDescripcion(),
                    a.getPrecioVenta(),
                    a.getGastosEnvio(),
                    a.getTiempoPreparacionMin()
            ));
        }
    }

    private void alerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public static class ArticuloRow {
        private final String codigo;
        private final String descripcion;
        private final double precioVenta;
        private final double gastosEnvio;
        private final int tiempoPreparacionMin;

        public ArticuloRow(String codigo, String descripcion, double precioVenta, double gastosEnvio, int tiempoPreparacionMin) {
            this.codigo = codigo;
            this.descripcion = descripcion;
            this.precioVenta = precioVenta;
            this.gastosEnvio = gastosEnvio;
            this.tiempoPreparacionMin = tiempoPreparacionMin;
        }

        public String getCodigo() { return codigo; }
        public String getDescripcion() { return descripcion; }
        public double getPrecioVenta() { return precioVenta; }
        public double getGastosEnvio() { return gastosEnvio; }
        public int getTiempoPreparacionMin() { return tiempoPreparacionMin; }
    }
}
