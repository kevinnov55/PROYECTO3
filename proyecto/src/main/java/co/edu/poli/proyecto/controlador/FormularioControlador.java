package co.edu.poli.proyecto.controlador;

import co.edu.poli.proyecto.model.Producto;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.application.Platform;

import java.io.*;
import java.util.ArrayList;

public class FormularioControlador {


@FXML private TextField txtCodigo;
@FXML private TextField txtNombre;
@FXML private TextField txtDescripcion;
@FXML private TextField txtCantidad;
@FXML private TextField txtProveedor;
@FXML private TextField txtEstado;
@FXML private TextField txtFechaCaducidad;

@FXML private TableView<Producto> tabla;
@FXML private TableColumn<Producto, String> colCodigo;
@FXML private TableColumn<Producto, String> colNombre;
@FXML private TableColumn<Producto, String> colDescripcion;
@FXML private TableColumn<Producto, String> colCantidad;
@FXML private TableColumn<Producto, String> colProveedor;
@FXML private TableColumn<Producto, String> colEstado;

private ObservableList<Producto> lista = FXCollections.observableArrayList();

@FXML
public void initialize() {

    colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
    colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
    colDescripcion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));
    colCantidad.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getCantidad())));
    colProveedor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProveedor()));
    colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));

    tabla.setOnMouseClicked(event -> {
        Producto p = tabla.getSelectionModel().getSelectedItem();
        if (p != null) {
            llenarCampos(p);
            txtCodigo.setDisable(true);
        }
    });
}


@FXML
private void accionCrear() {

    try {

        Producto p = new Producto(
                txtCodigo.getText(),
                txtNombre.getText(),
                txtFechaCaducidad.getText(),
                Integer.parseInt(txtCantidad.getText())
        );
        
        p.setDescripcion(txtDescripcion.getText());
        p.setProveedor(txtProveedor.getText());
        p.setEstado(txtEstado.getText());

        lista.add(p);
        tabla.setItems(lista);
        tabla.refresh();
        limpiarCampos();
        mostrarInfo("Producto creado correctamente.");

    } catch (Exception e) {
        mostrarError("Datos inválidos: " + e.getMessage());
    }
}


@FXML
private void accionBuscar() {

    String cod = txtCodigo.getText();

    for (Producto p : lista) {
        if (p.getCodigo().equals(cod)) {
            llenarCampos(p);
            txtCodigo.setDisable(true);
            return;
        }
    }

    mostrarInfo("No existe un producto con ese código.");
}

private void llenarCampos(Producto p) {
    txtCodigo.setText(p.getCodigo());
    txtNombre.setText(p.getNombre());
    txtDescripcion.setText(p.getDescripcion() != null ? p.getDescripcion() : "");
    txtCantidad.setText(String.valueOf(p.getCantidad()));
    txtProveedor.setText(p.getProveedor() != null ? p.getProveedor() : "");
    txtEstado.setText(p.getEstado() != null ? p.getEstado() : "");
    txtFechaCaducidad.setText(p.getFechaCaducidad() != null ? p.getFechaCaducidad() : "");
}


@FXML
private void accionListar() {
    tabla.setItems(lista);
    tabla.refresh();
}



@FXML
private void accionModificar() {

    String cod = txtCodigo.getText();

    for (int i = 0; i < lista.size(); i++) {

        Producto actual = lista.get(i);
        if (actual.getCodigo().equals(cod)) {

            try {
                Producto nuevo = new Producto(
                        cod,
                        txtNombre.getText(),
                        txtFechaCaducidad.getText(),
                        Integer.parseInt(txtCantidad.getText())
                );
                
                nuevo.setDescripcion(txtDescripcion.getText());
                nuevo.setProveedor(txtProveedor.getText());
                nuevo.setEstado(txtEstado.getText());

                lista.set(i, nuevo);
                tabla.refresh();
                limpiarCampos();
                mostrarInfo("Producto modificado correctamente.");
                return;

            } catch (Exception e) {
                mostrarError("Datos inválidos al modificar: " + e.getMessage());
                return;
            }
        }
    }

    mostrarError("No se encontró el producto para modificar.");
}


@FXML
private void accionEliminar() {

    Producto seleccionado = tabla.getSelectionModel().getSelectedItem();

    if (seleccionado == null) {
        mostrarError("Seleccione un producto en la tabla para eliminar.");
        return;
    }

    lista.remove(seleccionado);
    tabla.refresh();
    limpiarCampos();
    mostrarInfo("Producto eliminado correctamente.");
}


@FXML
private void accionSerializar() {

    try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("productos.dat"))) {
        out.writeObject(new ArrayList<>(lista));
        mostrarInfo("Datos guardados correctamente.");

    } catch (IOException e) {
        mostrarError("Error al guardar: " + e.getMessage());
    }
}


@FXML
private void accionDeserializar() {

    try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("productos.dat"))) {

        lista.setAll((ArrayList<Producto>) in.readObject());

        mostrarInfo("Datos cargados correctamente.Presione LISTAR para verlos.");

    } catch (Exception e) {
        mostrarError("Error al cargar: " + e.getMessage());
    }
}

private void limpiarCampos() {
    txtCodigo.clear();
    txtNombre.clear();
    txtDescripcion.clear();
    txtCantidad.clear();
    txtProveedor.clear();
    txtEstado.clear();
    txtFechaCaducidad.clear();
    txtCodigo.setDisable(false);
}

private void mostrarError(String m) {
    new Alert(Alert.AlertType.ERROR, m).show();
}

private void mostrarInfo(String m) {
    new Alert(Alert.AlertType.INFORMATION, m).show();
}

@FXML
private void accionSalir() {
    Platform.exit();
}

}
