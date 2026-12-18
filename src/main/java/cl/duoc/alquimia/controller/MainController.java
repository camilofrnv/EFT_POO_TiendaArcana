package cl.duoc.alquimia.controller;

import cl.duoc.alquimia.dao.PersistenciaException;
import cl.duoc.alquimia.dao.PocionDAO;
import cl.duoc.alquimia.dao.PocionSqlDAO;
import cl.duoc.alquimia.model.Pocion;
import cl.duoc.alquimia.model.PocionMana;
import cl.duoc.alquimia.model.PocionVida;
import cl.duoc.alquimia.model.Productor;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;

import java.util.Locale;

public class MainController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final PocionDAO dao = new PocionSqlDAO();
    private final ObservableList<Pocion> datosTabla = FXCollections.observableArrayList();

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtProductor;
    @FXML private TextField txtTamanio;
    @FXML private TextField txtCantidad;
    @FXML private TextField txtVida;
    @FXML private TextField txtMana;
    @FXML private TextField txtBuscar;
    @FXML private RadioButton rbBaja;
    @FXML private RadioButton rbMedia;
    @FXML private RadioButton rbAlta;
    @FXML private ToggleGroup grupoCalidad;
    @FXML private CheckBox chkBotella;
    @FXML private CheckBox chkRecuperacion;
    @FXML private CheckBox chkPotenciacion;

    @FXML private TableView<Pocion> tabla;
    @FXML private TableColumn<Pocion, String> colId;
    @FXML private TableColumn<Pocion, String> colTipo;
    @FXML private TableColumn<Pocion, String> colProductor;
    @FXML private TableColumn<Pocion, String> colCalidad;
    @FXML private TableColumn<Pocion, String> colCantidad;
    @FXML private TableColumn<Pocion, String> colPrecioUnitario;
    @FXML private TableColumn<Pocion, String> colEstado;
    @FXML private TableColumn<Pocion, String> colTotal;

    @FXML private Label lblMensaje;
    @FXML private Label lblRegistros;
    @FXML private Label lblValorInventario;

    @FXML
    private void initialize() {
        txtProductor.setTextFormatter(new TextFormatter<String>(cambio -> {
            cambio.setText(cambio.getText().toUpperCase(Locale.ROOT));
            return cambio;
        }));

        cbTipo.setItems(FXCollections.observableArrayList(PocionVida.TIPO, PocionMana.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarCamposPorTipo());

        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colProductor.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getProductor().getNombre()));
        colCalidad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCalidad()));
        colCantidad.setCellValueFactory(c ->
                new SimpleStringProperty(String.valueOf(c.getValue().getCantidad())));
        colPrecioUnitario.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPrecio(c.getValue().calcularPrecioUnitario())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colTotal.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPrecio(c.getValue().calcularPrecio())));

        FilteredList<Pocion> filtrados = new FilteredList<>(datosTabla, p -> true);
        SortedList<Pocion> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);
        tabla.setPlaceholder(new Label("No hay pociones para mostrar."));

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> {
            if (tabla.getSelectionModel().getSelectedItem() != null) {
                limpiarFormulario();
            }
            String texto = Productor.normalizarNombre(nuevo);
            filtrados.setPredicate(p -> p.getCodigo().contains(texto)
                    || p.getProductor().getNombre().contains(texto));
        });

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> {
            if (nuevo != null) {
                cargarFormulario(nuevo);
            }
        });

        tabla.setOnKeyPressed(evento -> {
            if (evento.getCode() == KeyCode.ESCAPE) {
                limpiarFormulario();
            }
        });

        limpiarFormulario();
        try {
            refrescarTabla();
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        try {
            Pocion nueva = construirDesdeFormulario(0);
            Pocion.validarDuplicado(nueva, datosTabla);
            Pocion.validarCapacidad(nueva, datosTabla);
            dao.insertar(nueva);
            despuesDeGuardar("Poción registrada correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Pocion seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Seleccione una poción para editar.");
            return;
        }
        try {
            Pocion editada = construirDesdeFormulario(seleccionada.getId());
            Pocion.validarDuplicado(editada, datosTabla);
            Pocion.validarCapacidad(editada, datosTabla);
            dao.actualizar(editada);
            despuesDeGuardar("Poción editada correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Pocion seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Seleccione una poción para eliminar.");
            return;
        }
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar poción");
        alerta.setHeaderText(null);
        alerta.setContentText("¿Eliminar la poción " + seleccionada.getCodigo() + "?");
        ButtonType aceptar = new ButtonType("Eliminar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        alerta.getButtonTypes().setAll(aceptar, cancelar);
        if (alerta.showAndWait().orElse(cancelar) != aceptar) {
            return;
        }
        try {
            dao.eliminar(seleccionada.getId());
            despuesDeGuardar("Poción eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    private Pocion construirDesdeFormulario(int id) {
        Productor productor = new Productor(0, txtProductor.getText());
        int tamanio = leerEntero(txtTamanio, "Tamaño: ingrese un entero.");
        int cantidad = leerEntero(txtCantidad, "Cantidad: ingrese un entero.");
        if (grupoCalidad.getSelectedToggle() == null) {
            throw new IllegalArgumentException("Seleccione la calidad.");
        }
        String calidad = ((RadioButton) grupoCalidad.getSelectedToggle()).getText();
        Pocion pocion;
        if (PocionVida.TIPO.equals(cbTipo.getValue())) {
            pocion = new PocionVida(id, productor, cantidad, tamanio, calidad,
                    leerEntero(txtVida, "Vida restaurada: ingrese un entero."),
                    chkRecuperacion.isSelected());
        } else if (PocionMana.TIPO.equals(cbTipo.getValue())) {
            pocion = new PocionMana(id, productor, cantidad, tamanio, calidad,
                    leerEntero(txtMana, "Maná restaurado: ingrese un entero."),
                    chkPotenciacion.isSelected());
        } else {
            throw new IllegalArgumentException("Seleccione el tipo de poción.");
        }
        if (chkBotella.isSelected()) {
            pocion.activarBotellaReutilizable();
        } else {
            pocion.desactivarBotellaReutilizable();
        }
        return pocion;
    }

    private int leerEntero(TextField campo, String mensajeError) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esVida = PocionVida.TIPO.equals(cbTipo.getValue());
        boolean esMana = PocionMana.TIPO.equals(cbTipo.getValue());
        txtVida.setDisable(!esVida);
        chkRecuperacion.setDisable(!esVida);
        txtMana.setDisable(!esMana);
        chkPotenciacion.setDisable(!esMana);
        if (!esVida) {
            txtVida.clear();
            chkRecuperacion.setSelected(false);
        }
        if (!esMana) {
            txtMana.clear();
            chkPotenciacion.setSelected(false);
        }
    }

    private void cargarFormulario(Pocion p) {
        cbTipo.setValue(p.getTipo());
        txtProductor.setText(p.getProductor().getNombre());
        txtTamanio.setText(String.valueOf(p.getTamanio()));
        txtCantidad.setText(String.valueOf(p.getCantidad()));
        if ("Baja".equals(p.getCalidad())) {
            rbBaja.setSelected(true);
        } else if ("Media".equals(p.getCalidad())) {
            rbMedia.setSelected(true);
        } else {
            rbAlta.setSelected(true);
        }
        chkBotella.setSelected(p.tieneBotellaReutilizable());
        if (p instanceof PocionVida vida) {
            txtVida.setText(String.valueOf(vida.getVidaRestaurada()));
            chkRecuperacion.setSelected(vida.isRecuperacionInmediata());
        } else if (p instanceof PocionMana mana) {
            txtMana.setText(String.valueOf(mana.getManaRestaurado()));
            chkPotenciacion.setSelected(mana.isPotenciacionMagica());
        }
        actualizarCamposPorTipo();
    }

    private void limpiarFormulario() {
        tabla.getSelectionModel().clearSelection();
        cbTipo.setValue(PocionVida.TIPO);
        txtProductor.clear();
        txtTamanio.clear();
        txtCantidad.clear();
        rbMedia.setSelected(true);
        chkBotella.setSelected(false);
        txtVida.clear();
        txtMana.clear();
        chkRecuperacion.setSelected(false);
        chkPotenciacion.setSelected(false);
        actualizarCamposPorTipo();
    }

    private void refrescarTabla() throws PersistenciaException {
        datosTabla.setAll(dao.obtenerTodos());
        actualizarIndicadores();
    }

    private void actualizarIndicadores() {
        int total = 0;
        for (Pocion p : datosTabla) {
            total += p.calcularPrecio();
        }
        lblRegistros.setText("Total de registros: " + datosTabla.size());
        lblValorInventario.setText("Valor del inventario: " + formatearPrecio(total));
    }

    private void despuesDeGuardar(String mensaje) {
        limpiarFormulario();
        try {
            refrescarTabla();
            mostrarMensaje(mensaje);
        } catch (PersistenciaException e) {
            mostrarMensaje(mensaje + " No se pudo actualizar la tabla.");
        }
    }

    private String formatearPrecio(int precio) {
        return String.format(LOCALE_CL, "$%,.0f", (double) precio);
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }
}
