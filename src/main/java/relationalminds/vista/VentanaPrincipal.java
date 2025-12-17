package relationalminds.vista;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class VentanaPrincipal {

    public void mostrar(Stage stage) {
        Label titulo = new Label("Online Store - Menú Principal");

        Button btnClientes  = new Button("Gestión de Clientes");
        Button btnArticulos = new Button("Gestión de Artículos");
        Button btnPedidos   = new Button("Gestión de Pedidos");
        Button btnSalir     = new Button("Salir");

        btnClientes.setOnAction(e -> new VentanaClientes().mostrar());
        btnArticulos.setOnAction(e -> new VentanaArticulos().mostrar());
        btnPedidos.setOnAction(e -> new VentanaPedidos().mostrar());
        btnSalir.setOnAction(e -> stage.close());

        VBox root = new VBox(12, titulo, btnClientes, btnArticulos, btnPedidos, btnSalir);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        Scene scene = new Scene(root, 420, 320);
        stage.setTitle("Relational Minds - Online Store");
        stage.setScene(scene);
        stage.show();
    }
}
