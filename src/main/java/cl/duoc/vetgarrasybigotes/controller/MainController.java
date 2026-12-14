package cl.duoc.vetgarrasybigotes.controller;
import cl.duoc.vetgarrasybigotes.dao.MascotaDAO;
import cl.duoc.vetgarrasybigotes.dao.MascotaDAOMySQL;
import cl.duoc.vetgarrasybigotes.dao.PersistenciaException;
import cl.duoc.vetgarrasybigotes.model.Mascota;
import cl.duoc.vetgarrasybigotes.model.Perro;
import cl.duoc.vetgarrasybigotes.model.Gato;
import cl.duoc.vetgarrasybigotes.model.Propietario;

import javafx.scene.control.Alert;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ButtonBar;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import javafx.util.StringConverter;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;
public class MainController {
    private final MascotaDAO dao = new MascotaDAOMySQL();

    private static final Locale LOCALE_CL =
            Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtPeso;
    @FXML private ComboBox<Propietario> cbPropietario;
    @FXML private CheckBox chkVacunasAlDia;
    @FXML private CheckBox chkConsultaAgendada;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Mascota> tabla;
    @FXML private TableColumn<Mascota, Integer> colId;
    @FXML private TableColumn<Mascota, String> colTipo;
    @FXML private TableColumn<Mascota, String> colNombre;
    @FXML private TableColumn<Mascota, Double> colPeso;
    @FXML private TableColumn<Mascota, String> colPropietario;
    @FXML private TableColumn<Mascota, String> colValorConsulta;
    @FXML private TextField txtBuscar;
    @FXML private Label lblMensaje;

    private Mascota enEdicion;

    @FXML
    private void initialize() {

        cbTipo.setItems(FXCollections.observableArrayList(
                "Perro", "Gato"));
        cbPropietario.setConverter(new StringConverter<Propietario>() {

            @Override
            public String toString(Propietario propietario) {

                return propietario == null ? "" : propietario.getNombre();
            }

            @Override
            public Propietario fromString(String texto) {

                return null;
            }
        });

        colId.setCellValueFactory(c ->
                new SimpleObjectProperty<>(c.getValue().getId()));

        colTipo.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue() instanceof Perro ? "Perro" : "Gato"));

        colNombre.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getNombre()));

        colPeso.setCellValueFactory(c ->
                new SimpleObjectProperty<>(c.getValue().getPeso()));

        colPropietario.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getPropietario().getNombre()));

        colValorConsulta.setCellValueFactory(c ->
                new SimpleStringProperty(
                        formatearCosto(c.getValue().calcularValorConsulta())));

        tabla.setPlaceholder(new Label("No hay mascotas para mostrar."));

        limpiarFormulario();
        cargarTabla();
        cargarPropietarios();
    }
    @FXML
    private void onRegistrar() {

        if (!hayDao()) {
            return;
        }

        Mascota mascota;

        try {
            mascota = crearDesdeFormulario();

        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {

                dao.insertar(mascota);
                cargarTabla();
                limpiarFormulario();

                mostrarExito(describir(mascota)
                        + " registrada correctamente.");

            } else {

                mascota.setId(enEdicion.getId());
                dao.actualizar(mascota);
                cargarTabla();
                limpiarFormulario();

                mostrarExito(describir(mascota)
                        + " actualizada correctamente.");
            }

        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }
    @FXML
    private void onEditar() {

        Mascota seleccionada = tabla.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarError("Selecciona una mascota de la tabla para editar.");
            return;
        }

        enEdicion = seleccionada;

        if (seleccionada instanceof Perro) {
            cbTipo.setValue("Perro");

        } else if (seleccionada instanceof Gato) {
            cbTipo.setValue("Gato");
        }

        cbTipo.setDisable(true);

        txtNombre.setText(seleccionada.getNombre());
        txtPeso.setText(String.valueOf(seleccionada.getPeso()));

        cbPropietario.getItems().stream()
                .filter(p -> p.getId() == seleccionada.getPropietario().getId())
                .findFirst()
                .ifPresent(p -> cbPropietario.setValue(p));

        chkVacunasAlDia.setSelected(seleccionada.isVacunasAlDia());
        chkConsultaAgendada.setSelected(seleccionada.isConsultaAgendada());

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);

        txtNombre.requestFocus();

        mostrarInfo("Editando " + describir(seleccionada)
                + ". Modifica los datos y presiona Guardar cambios.");
    }
    @FXML
    private void onCancelar() {

        enEdicion = null;

        limpiarFormulario();

        cbTipo.setDisable(false);

        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);

        mostrarInfo("Operación cancelada. Puedes registrar una nueva mascota.");
    }
    @FXML
    private void onEliminar() {

        if (!hayDao()) {
            return;
        }

        Mascota seleccionada =
                tabla.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarError("Selecciona una mascota de la tabla para eliminar.");
            return;
        }
//
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);

        alerta.initOwner(tabla.getScene().getWindow());

        alerta.setTitle("Garras y Bigotes");
        alerta.setHeaderText("Confirmar eliminación");

        alerta.setContentText(
                "¿Estás seguro de eliminar a "
                        + seleccionada.getNombre() + "?");

        alerta.getDialogPane().getStylesheets().addAll(
                tabla.getScene().getRoot().getStylesheets());

        if (alerta.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {

            mostrarInfo("Eliminación cancelada.");
            return;
        }
//
        try {

            dao.eliminar(seleccionada.getId());

            if (enEdicion != null &&
                    enEdicion.getId() == seleccionada.getId()) {

                limpiarFormulario();
            }

            cargarTabla();

            mostrarExito(describir(seleccionada)
                    + " eliminada correctamente.");

        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }

    }
    @FXML
    private void onBuscar() {

        if (!hayDao()) {
            return;
        }

        String texto = txtBuscar.getText().trim();

        if (texto.isEmpty()) {
            mostrarError("Ingresa el ID de la mascota.");
            return;
        }

        try {

            int id = Integer.parseInt(texto);

            if (id <= 0) {
                mostrarError("El ID debe ser mayor que cero.");
                return;
            }

            Mascota mascota = dao.buscar(id);

            if (mascota == null) {

                mostrarError("No existe una mascota con ese ID.");
                return;
            }

            tabla.setItems(FXCollections.observableArrayList(mascota));

            mostrarExito("Mascota encontrada correctamente.");

        } catch (NumberFormatException e) {

            mostrarError("El ID debe ser un número entero.");

        } catch (PersistenciaException e) {

            mostrarError(e.getMessage());
        }
    }
    @FXML
    private void onMostrarTodos() {

        txtBuscar.clear();

        cargarTabla();

        mostrarInfo("Mostrando todos los pacientes registrados.");
    }
    private void cargarTabla() {

        if (!hayDao()) {
            tabla.getItems().clear();
            return;
        }

        try {
            tabla.setItems(FXCollections.observableArrayList(
                    dao.obtenerTodos()));

        } catch (PersistenciaException e) {
            tabla.getItems().clear();

            mostrarError("Error al leer la información: "
                    + e.getMessage());
        }
    }
    private void cargarPropietarios() {

        try {
            cbPropietario.setItems(
                    FXCollections.observableArrayList(
                            dao.obtenerPropietarios()));

        } catch (PersistenciaException e) {

            cbPropietario.getItems().clear();

            mostrarError("Error al cargar los propietarios: "
                    + e.getMessage());
        }
    }
    @FXML
    private void onNuevoPropietario() {

        Dialog<Propietario> dialogo = new Dialog<>();

        dialogo.initOwner(cbPropietario.getScene().getWindow());

        dialogo.setTitle("Garras y Bigotes");
        dialogo.setHeaderText("Registrar nuevo propietario");

        ButtonType btnGuardar = new ButtonType(
                "Guardar propietario",
                ButtonBar.ButtonData.OK_DONE);

        dialogo.getDialogPane().getButtonTypes().addAll(
                btnGuardar, ButtonType.CANCEL);

        TextField txtNombreProp = new TextField();
        TextField txtRut = new TextField();
        TextField txtTelefono = new TextField();

        txtNombreProp.setPromptText("Nombre completo");
        txtRut.setPromptText("12345678-9");
        txtTelefono.setPromptText("+56 9");

        GridPane formulario = new GridPane();

        formulario.setHgap(10);
        formulario.setVgap(12);
        formulario.setPadding(new Insets(20));

        formulario.add(new Label("Nombre:"), 0, 0);
        formulario.add(txtNombreProp, 1, 0);

        formulario.add(new Label("RUT:"), 0, 1);
        formulario.add(txtRut, 1, 1);

        formulario.add(new Label("Teléfono:"), 0, 2);
        formulario.add(txtTelefono, 1, 2);

        dialogo.getDialogPane().setContent(formulario);
        dialogo.getDialogPane().getStylesheets().addAll(
                cbPropietario.getScene().getRoot().getStylesheets()
        );

        dialogo.setResultConverter(boton -> {

            if (boton == btnGuardar) {

                return new Propietario(
                        0,
                        txtNombreProp.getText().trim(),
                        txtRut.getText().trim()
                                .replace(".", "").toUpperCase(Locale.ROOT),
                        txtTelefono.getText().trim());
            }

            return null;
        });

        dialogo.showAndWait().ifPresent(propietario -> {

            if (propietario.getNombre().isEmpty()
                    || propietario.getRut().isEmpty()
                    || propietario.getTelefono().isEmpty()) {

                mostrarError("Completa todos los datos del propietario.");
                return;
            }

            try {

                dao.insertarPropietario(propietario);

                cargarPropietarios();

                cbPropietario.getItems().stream()
                        .filter(p -> p.getId() == propietario.getId())
                        .findFirst()
                        .ifPresent(p -> cbPropietario.setValue(p));

                mostrarExito("Propietario registrado correctamente.");

            } catch (PersistenciaException e) {

                mostrarError(e.getMessage());
            }
        });
    }
    private boolean hayDao() {

        if (dao == null) {
            mostrarError("Aún no hay una implementación de MascotaDAO "
                    + "asignada en MainController.");

            return false;
        }

        return true;
    }
    private Mascota crearDesdeFormulario() {

        String tipo = cbTipo.getValue();

        if (tipo == null) {
            throw new IllegalArgumentException(
                    "Selecciona el tipo de mascota.");
        }

        String nombre = txtNombre.getText().trim();

        if (nombre.isEmpty()) {
            throw new IllegalArgumentException(
                    "Ingresa el nombre de la mascota.");
        }

        double peso = leerDecimal(txtPeso.getText(),
                "Peso: debe ser un número.");

        if (!Double.isFinite(peso) || peso <= 0) {
            throw new IllegalArgumentException(
                    "El peso debe ser mayor que cero y válido.");
        }

        Propietario propietario = cbPropietario.getValue();

        if (propietario == null) {
            throw new IllegalArgumentException(
                    "Selecciona un propietario.");
        }

        boolean vacunasAlDia = chkVacunasAlDia.isSelected();
        boolean consultaAgendada = chkConsultaAgendada.isSelected();

        if ("Perro".equals(tipo)) {

            return new Perro(0, nombre, peso, propietario,
                    vacunasAlDia, consultaAgendada);

        } else {

            return new Gato(0, nombre, peso, propietario,
                    vacunasAlDia, consultaAgendada);
        }
    }
    private double leerDecimal(String texto, String mensajeError) {

        try {
            return Double.parseDouble(
                    texto.trim().replace(',', '.'));

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }
    private void limpiarFormulario() {

        cbTipo.getSelectionModel().clearSelection();

        txtNombre.clear();
        txtPeso.clear();

        cbPropietario.getSelectionModel().clearSelection();

        chkVacunasAlDia.setSelected(false);
        chkConsultaAgendada.setSelected(false);

        enEdicion = null;

        cbTipo.setDisable(false);

        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);

        tabla.getSelectionModel().clearSelection();
    }
    private String describir(Mascota registro) {

        String tipo = registro instanceof Perro ? "Perro" : "Gato";

        return registro.getNombre() + " (" + tipo + ")";
    }
    private String formatearCosto(double costo) {

        return String.format(LOCALE_CL, "$%,.0f", costo);
    }
    private void mostrarExito(String mensaje) {

        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }
    private void mostrarInfo(String mensaje) {

        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }
    private void mostrarError(String mensaje) {

        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }
    private void mostrarMensaje(String mensaje, String fondo,
                                String borde, String texto) {

        lblMensaje.setStyle("-fx-padding: 8 10 8 10; "
                + "-fx-background-color: " + fondo
                + "; -fx-border-color: " + borde
                + "; -fx-text-fill: " + texto + ";");

        lblMensaje.setText(mensaje);
    }



}
