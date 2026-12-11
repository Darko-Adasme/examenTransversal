package com.example.motorsur1.controller;

import com.example.motorsur1.bbdd.PersistenciaException;
import com.example.motorsur1.exception.NegocioException;
import com.example.motorsur1.model.Vehiculo;
import com.example.motorsur1.service.TallerService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    @FXML
    private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<Vehiculo> tblVehiculos;
    @FXML private TableColumn<Vehiculo, String> colPatente;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colVehiculo;
    @FXML private TableColumn<Vehiculo, String> colPropietario;
    @FXML private TableColumn<Vehiculo, String> colEstado;
    @FXML private TableColumn<Vehiculo, String> colCosto;

    // Indicadores permanentes (I4)
    @FXML private Label lblTotalRegistros;
    @FXML private Label lblSumaCostos;

    private final TallerService tallerService = new TallerService();
    private final ObservableList<Vehiculo> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<Vehiculo> listaFiltrada;
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarEstilosFilasPorEstado();
        configurarFiltros();
        cargarDatos();
    }

    private void configurarColumnas() {
        colPatente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPatente()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipo()));
        colVehiculo.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getMarca() + " " + data.getValue().getModelo() + " (" + data.getValue().getAnioFabricacion() + ")"));
        colPropietario.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getPropietario().getNombreCompleto() + " (" + data.getValue().getPropietario().getRut() + ")"));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));
        colCosto.setCellValueFactory(data -> {
            Vehiculo v = data.getValue();
            String texto = formatoMoneda.format(v.getCostoFinal());
            if (v.isDescuentoAplicado()) {
                texto += " (-10%)";
            }
            return new SimpleStringProperty(texto);
        });
    }

    // I2: Cada fila de la tabla se distingue visualmente según el estado del elemento
    private void configurarEstilosFilasPorEstado() {
        tblVehiculos.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Vehiculo item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("fila-recibido", "fila-reparacion", "fila-listo", "fila-entregado");
                if (item != null && !empty && item.getEstado() != null) {
                    switch (item.getEstado()) {
                        case "Recibido" -> getStyleClass().add("fila-recibido");
                        case "En reparación" -> getStyleClass().add("fila-reparacion");
                        case "Listo" -> getStyleClass().add("fila-listo");
                        case "Entregado" -> getStyleClass().add("fila-entregado");
                    }
                }
            }
        });
    }

    // RF3 + I3: Búsqueda en tiempo real combinada con selector de tipo
    private void configurarFiltros() {
        cmbFiltroTipo.getItems().addAll("Todos", "Auto", "Motocicleta", "Camión");
        cmbFiltroTipo.setValue("Todos");

        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);
        tblVehiculos.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(vehiculo -> {
            boolean coincideTipo = tipoSeleccionado == null || "Todos".equals(tipoSeleccionado)
                    || vehiculo.getTipo().equalsIgnoreCase(tipoSeleccionado);

            boolean coincideTexto = texto.isEmpty()
                    || vehiculo.getPatente().toLowerCase().contains(texto)
                    || vehiculo.getPropietario().getRut().toLowerCase().contains(texto)
                    || vehiculo.getPropietario().getNombreCompleto().toLowerCase().contains(texto);

            return coincideTipo && coincideTexto;
        });

        actualizarIndicadores();
    }

    private void cargarDatos() {
        try {
            listaMaestra.setAll(tallerService.listarVehiculos());
            aplicarFiltros();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    e.getMessage() + "\nVerifique que MySQL esté iniciado y ejecutado motorsur.sql.");
        }
    }

    // I4: Indicadores permanentes actualizados tras cada operación
    private void actualizarIndicadores() {
        int total = listaFiltrada.size();
        double suma = listaFiltrada.stream().mapToDouble(Vehiculo::getCostoFinal).sum();
        lblTotalRegistros.setText("Vehículos mostrados: " + total + " (Total taller: " + listaMaestra.size() + ")");
        lblSumaCostos.setText("Suma costos estimados: " + formatoMoneda.format(suma));
    }

    @FXML
    private void nuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void editar() {
        Vehiculo seleccionado = tblVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un vehículo de la tabla para editar.");
            return;
        }
        if ("Entregado".equalsIgnoreCase(seleccionado.getEstado())) {
            mostrarAlerta(Alert.AlertType.WARNING, "Acción no permitida (R1)",
                    "Un vehículo en estado Entregado no puede ser editado.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void eliminar() {
        Vehiculo seleccionado = tblVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un vehículo de la tabla para eliminar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText("Eliminar vehículo " + seleccionado.getPatente());
        confirm.setContentText("¿Está seguro de eliminar el vehículo " + seleccionado.getMarca() + " " + seleccionado.getModelo() + "?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                tallerService.eliminarVehiculo(seleccionado);
                cargarDatos();
            } catch (NegocioException e) {
                mostrarAlerta(Alert.AlertType.WARNING, "Validación de Negocio", e.getMessage());
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de Persistencia", e.getMessage());
            }
        }
    }

    @FXML
    private void verOrden() {
        Vehiculo seleccionado = tblVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un vehículo para ver su orden de trabajo.");
            return;
        }
        mostrarAlerta(Alert.AlertType.INFORMATION, "Orden de Trabajo - MotorSur",
                seleccionado.generarDetalleOrdenTrabajo() + "\nPropietario: " + seleccionado.getPropietario());
    }

    private void abrirFormulario(Vehiculo vehiculoEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/motorsur1/FormView.fxml"));
            Parent root = loader.load();

            FormController controller = loader.getController();
            controller.inicializarDatos(tallerService, vehiculoEditar);

            Stage stage = new Stage();
            stage.setTitle(vehiculoEditar == null ? "Registrar Vehículo - MotorSur" : "Editar Vehículo - " + vehiculoEditar.getPatente());
            stage.initModality(Modality.APPLICATION_MODAL);
            Scene scene = new Scene(root);
            URL resource = getClass().getResource("/com/example/motorsur1/css/styles.css");
            assert resource != null;
            scene.getStylesheets().add(resource.toExternalForm());
            stage.setScene(scene);
            stage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarDatos();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Interfaz", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}