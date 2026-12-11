package com.example.motorsur1.controller;

import com.example.motorsur1.bbdd.PersistenciaException;
import com.example.motorsur1.exception.NegocioException;
import com.example.motorsur1.model.*;
import com.example.motorsur1.service.TallerService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FormController {

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtPatente;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtKilometraje;
    @FXML private ComboBox<String> cmbEstado;

    // Propietario
    @FXML private CheckBox chkNuevoPropietario;
    @FXML private ComboBox<Propietario> cmbPropietario;
    @FXML private VBox boxNuevoPropietario;
    @FXML private TextField txtRutProp;
    @FXML private TextField txtNombreProp;
    @FXML private TextField txtTelefonoProp;

    // Paneles específicos por tipo (RF6)
    @FXML private VBox boxAuto;
    @FXML private Spinner<Integer> spnPuertas;
    @FXML private ComboBox<String> cmbCombustible;

    @FXML private VBox boxMotocicleta;
    @FXML private TextField txtCilindrada;
    @FXML private ComboBox<String> cmbTipoUso;

    @FXML private VBox boxCamion;
    @FXML private TextField txtCapacidadCarga;
    @FXML private Spinner<Integer> spnEjes;

    private TallerService tallerService;
    private Vehiculo vehiculoEnEdicion;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        // Cargamos los ComboBox con String, igual que cmbSexo en clases
        cmbTipo.getItems().addAll("Auto", "Motocicleta", "Camión");
        cmbEstado.getItems().addAll("Recibido", "En reparación", "Listo", "Entregado");

        spnPuertas.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(2, 5, 4));
        cmbCombustible.getItems().addAll("BENCINA", "DIESEL", "ELECTRICO");

        cmbTipoUso.getItems().addAll("URBANA", "DEPORTIVA", "TODOTERRENO");
        spnEjes.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(2, 9, 2));

        // RF6: Al elegir el tipo, solo quedan habilitados los datos propios de ese tipo
        cmbTipo.valueProperty().addListener((obs, oldVal, newVal) -> cambiarTipoVehiculo(newVal));

        chkNuevoPropietario.selectedProperty().addListener((obs, oldVal, isNuevo) -> {
            cmbPropietario.setDisable(isNuevo);
            boxNuevoPropietario.setDisable(!isNuevo);
        });
    }

    public void inicializarDatos(TallerService service, Vehiculo vehiculoEditar) {
        this.tallerService = service;
        this.vehiculoEnEdicion = vehiculoEditar;

        try {
            cmbPropietario.setItems(FXCollections.observableArrayList(tallerService.listarPropietarios()));
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar propietarios: " + e.getMessage());
        }

        if (vehiculoEditar == null) {
            lblTituloFormulario.setText("Registrar Nuevo Vehículo");
            cmbTipo.setValue("Auto");
            cmbEstado.setValue("Recibido");
            cmbEstado.setDisable(true); // C6: Se registra siempre en el primer estado
            boxNuevoPropietario.setDisable(true);
        } else {
            lblTituloFormulario.setText("Editar Vehículo (" + vehiculoEditar.getPatente() + ")");
            cargarDatosEdicion(vehiculoEditar);
        }
    }

    private void cargarDatosEdicion(Vehiculo v) {
        // C5 y RF4: El identificador no es editable
        txtPatente.setText(v.getPatente());
        txtPatente.setDisable(true);

        cmbTipo.setValue(v.getTipo());
        cmbTipo.setDisable(true);

        txtMarca.setText(v.getMarca());
        txtModelo.setText(v.getModelo());
        txtAnio.setText(String.valueOf(v.getAnioFabricacion()));
        txtKilometraje.setText(String.valueOf(v.getKilometraje()));
        cmbEstado.setValue(v.getEstado());
        cmbEstado.setDisable(false);

        chkNuevoPropietario.setDisable(true);
        boxNuevoPropietario.setDisable(true);
        for (Propietario p : cmbPropietario.getItems()) {
            if (p.getRut().equals(v.getPropietario().getRut())) {
                cmbPropietario.setValue(p);
                break;
            }
        }

        if (v instanceof Auto a) {
            spnPuertas.getValueFactory().setValue(a.getCantidadPuertas());
            cmbCombustible.setValue(a.getCombustible());
        } else if (v instanceof Motocicleta m) {
            txtCilindrada.setText(String.valueOf(m.getCilindrada()));
            cmbTipoUso.setValue(m.getTipoUso());
        } else if (v instanceof Camion c) {
            txtCapacidadCarga.setText(String.valueOf(c.getCapacidadCarga()));
            spnEjes.getValueFactory().setValue(c.getCantidadEjes());
        }
    }

    private void cambiarTipoVehiculo(String tipo) {
        boolean esAuto = "Auto".equals(tipo);
        boolean esMoto = "Motocicleta".equals(tipo);
        boolean esCamion = "Camión".equals(tipo);

        boxAuto.setDisable(!esAuto);
        boxMotocicleta.setDisable(!esMoto);
        boxCamion.setDisable(!esCamion);
    }

    @FXML
    private void guardar() {
        try {
            int anio = parsearEntero(txtAnio.getText(), "El año de fabricación debe ser un número entero.");
            int km = parsearEntero(txtKilometraje.getText(), "El kilometraje debe ser un número entero.");

            Propietario prop;
            boolean esNuevoProp = chkNuevoPropietario.isSelected();
            if (esNuevoProp) {
                prop = new Propietario(txtRutProp.getText().trim().toUpperCase(),
                        txtNombreProp.getText().trim(), txtTelefonoProp.getText().trim());
            } else {
                prop = cmbPropietario.getValue();
            }

            String tipo = cmbTipo.getValue();
            String patente = txtPatente.getText().trim().toUpperCase();
            String marca = txtMarca.getText().trim();
            String modelo = txtModelo.getText().trim();
            String estado = cmbEstado.getValue();

            Vehiculo vehiculo = switch (tipo) {
                case "Auto" -> new Auto(patente, marca, modelo, anio, km, estado, prop,
                        spnPuertas.getValue(), cmbCombustible.getValue());
                case "Motocicleta" -> {
                    int cc = parsearEntero(txtCilindrada.getText(), "La cilindrada debe ser un número entero.");
                    yield new Motocicleta(patente, marca, modelo, anio, km, estado, prop,
                            cc, cmbTipoUso.getValue());
                }
                case "Camión" -> {
                    double carga = parsearDouble(txtCapacidadCarga.getText(), "La capacidad de carga debe ser un número válido.");
                    yield new Camion(patente, marca, modelo, anio, km, estado, prop,
                            carga, spnEjes.getValue());
                }
                default -> throw new NegocioException("Debe seleccionar un tipo de vehículo.");
            };

            if (vehiculoEnEdicion == null) {
                tallerService.registrarVehiculo(vehiculo, esNuevoProp);
            } else {
                tallerService.actualizarVehiculo(vehiculo);
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (NegocioException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private int parsearEntero(String valor, String mensajeError) throws NegocioException {
        try {
            return Integer.parseInt(valor.trim());
        } catch (Exception e) {
            throw new NegocioException(mensajeError);
        }
    }

    private double parsearDouble(String valor, String mensajeError) throws NegocioException {
        try {
            return Double.parseDouble(valor.trim().replace(",", "."));
        } catch (Exception e) {
            throw new NegocioException(mensajeError);
        }
    }

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Validación");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtPatente.getScene().getWindow();
        stage.close();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }
}
