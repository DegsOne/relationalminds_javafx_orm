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
import relationalminds.modelo.Cliente;
import relationalminds.modelo.Pedido;
import relationalminds.servicio.DatosJPA;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class VentanaPedidos {

    private final DatosJPA datos = new DatosJPA();

    private final ObservableList<PedidoRow> pedidos = FXCollections.observableArrayList();

    public void mostrar() {
        Stage stage = new Stage();
        stage.setTitle("Gestión de Pedidos");

        // --------- Formulario ----------
        TextField txtNumero = new TextField();
        txtNumero.setPromptText("número pedido (ID)");

        ComboBox<Cliente> cbClientes = new ComboBox<>();
        cbClientes.setPromptText("Selecciona cliente");

        ComboBox<Articulo> cbArticulos = new ComboBox<>();
        cbArticulos.setPromptText("Selecciona artículo");

        TextField txtCantidad = new TextField();
        txtCantidad.setPromptText("cantidad (ej: 2)");

        Button btnCrear = new Button("Crear pedido");
        Button btnRefrescar = new Button("Refrescar");
        Button btnCerrar = new Button("Cerrar");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        form.add(new Label("Número:"), 0, 0);
        form.add(txtNumero, 1, 0);

        form.add(new Label("Cliente:"), 0, 1);
        form.add(cbClientes, 1, 1);

        form.add(new Label("Artículo:"), 0, 2);
        form.add(cbArticulos, 1, 2);

        form.add(new Label("Cantidad:"), 0, 3);
        form.add(txtCantidad, 1, 3);

        HBox botones = new HBox(10, btnCrear, btnRefrescar, btnCerrar);
        botones.setAlignment(Pos.CENTER_LEFT);

        VBox izquierda = new VBox(12,
                new Label("Nuevo pedido"),
                form,
                botones
        );
        izquierda.setPadding(new Insets(15));
        izquierda.setPrefWidth(380);

        // --------- Tabla ----------
        TableView<PedidoRow> tabla = new TableView<>(pedidos);

        TableColumn<PedidoRow, String> colNum = new TableColumn<>("Número");
        colNum.setCellValueFactory(new PropertyValueFactory<>("numero"));

        TableColumn<PedidoRow, String> colCliente = new TableColumn<>("Cliente (email)");
        colCliente.setCellValueFactory(new PropertyValueFactory<>("emailCliente"));

        TableColumn<PedidoRow, String> colArticulo = new TableColumn<>("Artículo (código)");
        colArticulo.setCellValueFactory(new PropertyValueFactory<>("codigoArticulo"));

        TableColumn<PedidoRow, Integer> colCant = new TableColumn<>("Cantidad");
        colCant.setCellValueFactory(new PropertyValueFactory<>("cantidad"));

        TableColumn<PedidoRow, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));

        TableColumn<PedidoRow, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        tabla.getColumns().addAll(colNum, colCliente, colArticulo, colCant, colFecha, colEstado);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        VBox derecha = new VBox(10, new Label("Listado de pedidos"), tabla);
        derecha.setPadding(new Insets(15));
        VBox.setVgrow(tabla, Priority.ALWAYS);

        // --------- Acciones ----------
        btnCrear.setOnAction(e -> {
            String numero = txtNumero.getText().trim();
            Cliente cliente = cbClientes.getValue();
            Articulo articulo = cbArticulos.getValue();
            String cantStr = txtCantidad.getText().trim();

            if (numero.isEmpty() || cliente == null || articulo == null || cantStr.isEmpty()) {
                alerta("Faltan datos", "Rellena número, cliente, artículo y cantidad.");
                return;
            }

            try {
                int cantidad = Integer.parseInt(cantStr);
                if (cantidad <= 0) {
                    alerta("Cantidad inválida", "La cantidad debe ser mayor que 0.");
                    return;
                }

                // Crear pedido en BD (usa tu método ya hecho)
                datos.crearPedido(numero, cliente.getEmail(), articulo.getCodigo(), cantidad);

                // Recargar tabla
                cargarPedidosDesdeBD();

                // Limpiar
                txtNumero.clear();
                txtCantidad.clear();
                cbClientes.setValue(null);
                cbArticulos.setValue(null);

            } catch (NumberFormatException ex) {
                alerta("Formato incorrecto", "La cantidad debe ser un número entero (ej: 1, 2, 3).");
            } catch (Exception ex) {
                alerta("Error", "No se pudo crear el pedido.\n" + ex.getMessage());
            }
        });

        btnRefrescar.setOnAction(e -> {
            cargarCombos(cbClientes, cbArticulos);
            cargarPedidosDesdeBD();
        });

        btnCerrar.setOnAction(e -> stage.close());

        // --------- Layout final ----------
        BorderPane root = new BorderPane();
        root.setLeft(izquierda);
        root.setCenter(derecha);

        Scene scene = new Scene(root, 1050, 450);
        stage.setScene(scene);

        // Carga inicial
        cargarCombos(cbClientes, cbArticulos);
        cargarPedidosDesdeBD();

        stage.show();
    }

    private void cargarCombos(ComboBox<Cliente> cbClientes, ComboBox<Articulo> cbArticulos) {
        cbClientes.getItems().clear();
        cbArticulos.getItems().clear();

        List<Cliente> listaClientes = datos.listarClientes();
        List<Articulo> listaArticulos = datos.listarArticulos();

        cbClientes.getItems().addAll(listaClientes);
        cbArticulos.getItems().addAll(listaArticulos);

        // Para que se vea bonito en el combo (email / codigo)
        cbClientes.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Cliente item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getEmail() + " - " + item.getNombre());
            }
        });
        cbClientes.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Cliente item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getEmail() + " - " + item.getNombre());
            }
        });

        cbArticulos.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Articulo item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getCodigo() + " - " + item.getDescripcion());
            }
        });
        cbArticulos.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Articulo item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getCodigo() + " - " + item.getDescripcion());
            }
        });
    }

    private void cargarPedidosDesdeBD() {
        pedidos.clear();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        for (Pedido p : datos.listarPedidos()) {
            String estado = (p.isCancelado() ? "ENVIADO" : "PENDIENTE");

            pedidos.add(new PedidoRow(
                    p.getNumPedido(),
                    p.getCliente().getEmail(),
                    p.getArticulo().getCodigo(),
                    p.getCantidad(),
                    p.getFechaHora().format(fmt),
                    estado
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

    public static class PedidoRow {
        private final String numero;
        private final String emailCliente;
        private final String codigoArticulo;
        private final int cantidad;
        private final String fecha;
        private final String estado;

        public PedidoRow(String numero, String emailCliente, String codigoArticulo, int cantidad, String fecha, String estado) {
            this.numero = numero;
            this.emailCliente = emailCliente;
            this.codigoArticulo = codigoArticulo;
            this.cantidad = cantidad;
            this.fecha = fecha;
            this.estado = estado;
        }

        public String getNumero() { return numero; }
        public String getEmailCliente() { return emailCliente; }
        public String getCodigoArticulo() { return codigoArticulo; }
        public int getCantidad() { return cantidad; }
        public String getFecha() { return fecha; }
        public String getEstado() { return estado; }
    }
}
