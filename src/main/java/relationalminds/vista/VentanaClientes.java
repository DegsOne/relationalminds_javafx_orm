package relationalminds.vista;

import relationalminds.modelo.Cliente;
import relationalminds.servicio.DatosJPA;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class VentanaClientes {

    private final DatosJPA datos = new DatosJPA();

    // Lista en memoria (de momento). Luego se conectará a ORM/servicio.
    private final ObservableList<ClienteRow> clientes = FXCollections.observableArrayList();

    public void mostrar() {
        Stage stage = new Stage();
        stage.setTitle("Gestión de Clientes");

        // ---- Formulario ----
        TextField txtEmail = new TextField();
        txtEmail.setPromptText("email (ID)");

        TextField txtNombre = new TextField();
        txtNombre.setPromptText("nombre");

        TextField txtDomicilio = new TextField();
        txtDomicilio.setPromptText("domicilio");

        TextField txtNif = new TextField();
        txtNif.setPromptText("nif");

        ComboBox<String> cbTipo = new ComboBox<>();
        cbTipo.getItems().addAll("ESTANDAR", "PREMIUM");
        cbTipo.setValue("ESTANDAR");

        Button btnAgregar = new Button("Añadir");
        Button btnEliminar = new Button("Eliminar seleccionado");
        Button btnCerrar = new Button("Cerrar");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("Email:"), 0, 0);
        form.add(txtEmail, 1, 0);
        form.add(new Label("Nombre:"), 0, 1);
        form.add(txtNombre, 1, 1);
        form.add(new Label("Domicilio:"), 0, 2);
        form.add(txtDomicilio, 1, 2);
        form.add(new Label("NIF:"), 0, 3);
        form.add(txtNif, 1, 3);
        form.add(new Label("Tipo:"), 0, 4);
        form.add(cbTipo, 1, 4);

        HBox botones = new HBox(10, btnAgregar, btnEliminar, btnCerrar);
        botones.setAlignment(Pos.CENTER_LEFT);

        VBox izquierda = new VBox(12,
                new Label("Nuevo cliente"),
                form,
                botones
        );
        izquierda.setPadding(new Insets(15));
        izquierda.setPrefWidth(360);

        // ---- Tabla ----
        TableView<ClienteRow> tabla = new TableView<>(clientes);

        TableColumn<ClienteRow, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colEmail.setPrefWidth(180);

        TableColumn<ClienteRow, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNombre.setPrefWidth(140);

        TableColumn<ClienteRow, String> colNif = new TableColumn<>("NIF");
        colNif.setCellValueFactory(new PropertyValueFactory<>("nif"));
        colNif.setPrefWidth(110);

        TableColumn<ClienteRow, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colTipo.setPrefWidth(100);

        tabla.getColumns().addAll(colEmail, colNombre, colNif, colTipo);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        VBox derecha = new VBox(10,
                new Label("Listado de clientes"),
                tabla
        );
        derecha.setPadding(new Insets(15));
        VBox.setVgrow(tabla, Priority.ALWAYS);

        // ---- Acciones ----
        btnAgregar.setOnAction(e -> {
            String email = txtEmail.getText().trim();
            String nombre = txtNombre.getText().trim();
            String domicilio = txtDomicilio.getText().trim();
            String nif = txtNif.getText().trim();
            String tipo = cbTipo.getValue();

            // Validación simple (nivel DAM)
            if (email.isEmpty() || nombre.isEmpty() || domicilio.isEmpty() || nif.isEmpty()) {
                alerta("Faltan datos", "Rellena email, nombre, domicilio y nif.");
                return;
            }
            // Evitar duplicados por email
            boolean existe = clientes.stream().anyMatch(c -> c.getEmail().equalsIgnoreCase(email));
            if (existe) {
                alerta("Duplicado", "Ya existe un cliente con ese email.");
                return;
            }

            try {
                Cliente nuevo = new Cliente(email, nombre, domicilio, nif);
                datos.addCliente(nuevo);

                cargarClientesDesdeBD();

                txtEmail.clear();
                txtNombre.clear();
                txtDomicilio.clear();
                txtNif.clear();
                cbTipo.setValue("ESTANDAR");

            } catch (Exception ex) {
                alerta("Error", "No se pudo guardar en la base de datos.\n" + ex.getMessage());
            }


            // limpiar formulario
            txtEmail.clear();
            txtNombre.clear();
            txtDomicilio.clear();
            txtNif.clear();
            cbTipo.setValue("ESTANDAR");
        });

        btnEliminar.setOnAction(e -> {
            ClienteRow seleccionado = tabla.getSelectionModel().getSelectedItem();
            if (seleccionado == null) {
                alerta("Selecciona uno", "Elige un cliente de la tabla para eliminar.");
                return;
            }
            clientes.remove(seleccionado);
        });

        btnCerrar.setOnAction(e -> stage.close());

        // ---- Layout final ----
        BorderPane root = new BorderPane();
        root.setLeft(izquierda);
        root.setCenter(derecha);

        Scene scene = new Scene(root, 900, 420);
        stage.setScene(scene);
        cargarClientesDesdeBD();
        stage.show();
    }

    private void cargarClientesDesdeBD() {
        clientes.clear();
        for (Cliente c : datos.listarClientes()) {
            // Si en tu modelo existe ClientePremium/ClienteEstandar, esto lo detecta por el nombre de la clase
            String tipo = (c.getClass().getSimpleName().toUpperCase().contains("PREMIUM"))
                    ? "PREMIUM"
                    : "ESTANDAR";

            clientes.add(new ClienteRow(
                    c.getEmail(),
                    c.getNombre(),
                    c.getDomicilio(),
                    c.getNif(),
                    tipo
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

    // Clase simple para la tabla (luego se reemplaza por la entidad real)
    public static class ClienteRow {
        private final String email;
        private final String nombre;
        private final String domicilio;
        private final String nif;
        private final String tipo;

        public ClienteRow(String email, String nombre, String domicilio, String nif, String tipo) {
            this.email = email;
            this.nombre = nombre;
            this.domicilio = domicilio;
            this.nif = nif;
            this.tipo = tipo;
        }

        public String getEmail() { return email; }
        public String getNombre() { return nombre; }
        public String getDomicilio() { return domicilio; }
        public String getNif() { return nif; }
        public String getTipo() { return tipo; }
    }
}
