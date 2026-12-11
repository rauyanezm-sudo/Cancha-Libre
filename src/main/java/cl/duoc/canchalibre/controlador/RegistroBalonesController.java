package cl.duoc.canchalibre.controlador;

import cl.duoc.canchalibre.dao.BalonDAO;
import cl.duoc.canchalibre.modelo.Balon;
import cl.duoc.canchalibre.modelo.BalonBasquet;
import cl.duoc.canchalibre.modelo.BalonFutbol;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.List;

public class RegistroBalonesController {

    @FXML private ComboBox<String> cbTipoBalon;
    @FXML private TextField txtMarca;
    @FXML private TextField txtAnio;
    @FXML private TextField txtStock;
    @FXML private TextField txtPrecioBase;
    @FXML private TextField txtDatoEspecifico;
    @FXML private CheckBox chkCertificadoOExterior;
    @FXML private CheckBox chkIncluyeInflador;

    @FXML private Button btnGuardar;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;

    @FXML private TableView<Balon> tablaBalones;
    @FXML private TableColumn<Balon, Integer> colId;
    @FXML private TableColumn<Balon, String> colTipo;
    @FXML private TableColumn<Balon, String> colMarca;
    @FXML private TableColumn<Balon, Integer> colAnio;
    @FXML private TableColumn<Balon, Integer> colStock;
    @FXML private TableColumn<Balon, Double> colPrecioBase;
    @FXML private TableColumn<Balon, Double> colPrecioVenta;

    @FXML private Label lblMensaje;

    private final BalonDAO balonDAO = new BalonDAO();
    private final ObservableList<Balon> listaBalones = FXCollections.observableArrayList();
    private Balon balonSeleccionado = null;

    @FXML
    public void initialize() {
        cbTipoBalon.setItems(FXCollections.observableArrayList("FUTBOL", "BASQUET"));
        cbTipoBalon.setOnAction(e -> ajustarCamposPorTipo());

        configurarColumnas();
        configurarSeleccionTabla();
        ajustarCamposPorTipo();
        cargarTabla();
    }

    private void ajustarCamposPorTipo() {
        String tipo = cbTipoBalon.getValue();
        if ("BASQUET".equals(tipo)) {
            txtDatoEspecifico.setPromptText("Tamaño aro (ej. 7)");
            chkCertificadoOExterior.setText("Uso exterior");
            chkIncluyeInflador.setDisable(true);
            chkIncluyeInflador.setSelected(false);
        } else {
            txtDatoEspecifico.setPromptText("Peso en gramos (ej. 420)");
            chkCertificadoOExterior.setText("Certificación oficial");
            chkIncluyeInflador.setDisable(false);
        }
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getId()).asObject());
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoBalon()));
        colMarca.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMarca()));
        colAnio.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getAnioFabricacion()).asObject());
        colStock.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getStock()).asObject());
        colPrecioBase.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getPrecioBase()).asObject());
        colPrecioVenta.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().calcularPrecioVenta()).asObject());

        tablaBalones.setItems(listaBalones);
    }

    private void configurarSeleccionTabla() {
        tablaBalones.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                balonSeleccionado = newVal;
                cargarFormulario(newVal);
            }
        });
    }

    private void cargarFormulario(Balon balon) {
        cbTipoBalon.setValue(balon.getTipoBalon());
        ajustarCamposPorTipo();
        txtMarca.setText(balon.getMarca());
        txtAnio.setText(String.valueOf(balon.getAnioFabricacion()));
        txtStock.setText(String.valueOf(balon.getStock()));
        txtPrecioBase.setText(String.valueOf(balon.getPrecioBase()));

        if (balon instanceof BalonFutbol bf) {
            txtDatoEspecifico.setText(String.valueOf(bf.getPesoGramos()));
            chkCertificadoOExterior.setSelected(bf.isCertificacionOficial());
            chkIncluyeInflador.setSelected(bf.isIncluyeInflador());
        } else if (balon instanceof BalonBasquet bb) {
            txtDatoEspecifico.setText(String.valueOf(bb.getTamanoAro()));
            chkCertificadoOExterior.setSelected(bb.isUsoExterior());
            chkIncluyeInflador.setSelected(false);
        }
    }

    @FXML
    private void onGuardar() {
        Balon nuevo = construirBalonDesdeFormulario(0);
        if (nuevo == null) return;

        try {
            if (balonDAO.insertar(nuevo)) {
                cargarTabla();
                limpiarCampos();
                mostrarMensaje("Balón guardado con éxito.", false);
            }
        } catch (SQLException e) {
            mostrarMensaje("Error al guardar: " + e.getMessage(), true);
        }
    }

    @FXML
    private void onActualizar() {
        if (balonSeleccionado == null) {
            mostrarMensaje("Selecciona un balón de la tabla para actualizar.", true);
            return;
        }

        Balon actualizado = construirBalonDesdeFormulario(balonSeleccionado.getId());
        if (actualizado == null) return;

        try {
            if (balonDAO.actualizar(actualizado)) {
                cargarTabla();
                limpiarCampos();
                mostrarMensaje("Balón actualizado con éxito.", false);
            }
        } catch (SQLException e) {
            mostrarMensaje("Error al actualizar: " + e.getMessage(), true);
        }
    }

    @FXML
    private void onEliminar() {
        if (balonSeleccionado == null) {
            mostrarMensaje("Selecciona un balón de la tabla para eliminar.", true);
            return;
        }

        try {
            if (balonDAO.eliminar(balonSeleccionado.getId())) {
                cargarTabla();
                limpiarCampos();
                mostrarMensaje("Balón eliminado con éxito.", false);
            }
        } catch (SQLException e) {
            mostrarMensaje("Error al eliminar: " + e.getMessage(), true);
        }
    }

    @FXML
    private void onLimpiar() {
        limpiarCampos();
        lblMensaje.setText("");
    }

    private void limpiarCampos() {
        balonSeleccionado = null;
        tablaBalones.getSelectionModel().clearSelection();
        cbTipoBalon.setValue("FUTBOL");
        txtMarca.clear();
        txtAnio.clear();
        txtStock.clear();
        txtPrecioBase.clear();
        txtDatoEspecifico.clear();
        chkCertificadoOExterior.setSelected(false);
        chkIncluyeInflador.setSelected(false);
        ajustarCamposPorTipo();
    }

    private Balon construirBalonDesdeFormulario(int id) {
        String tipo = cbTipoBalon.getValue();
        String marca = txtMarca.getText().trim();

        if (tipo == null || marca.isEmpty()) {
            mostrarMensaje("Debes seleccionar el tipo y la marca.", true);
            return null;
        }

        try {
            int anio = Integer.parseInt(txtAnio.getText().trim());
            int stock = Integer.parseInt(txtStock.getText().trim());
            double precioBase = Double.parseDouble(txtPrecioBase.getText().trim());
            int datoEspecifico = Integer.parseInt(txtDatoEspecifico.getText().trim());

            if (stock < 0 || precioBase < 0) {
                mostrarMensaje("El stock y el precio base no pueden ser negativos.", true);
                return null;
            }

            if ("BASQUET".equals(tipo)) {
                boolean exterior = chkCertificadoOExterior.isSelected();
                return new BalonBasquet(id, marca, anio, stock, precioBase, datoEspecifico, exterior);
            } else {
                boolean cert = chkCertificadoOExterior.isSelected();
                boolean inflador = chkIncluyeInflador.isSelected();
                return new BalonFutbol(id, marca, anio, stock, precioBase, datoEspecifico, cert, inflador);
            }
        } catch (NumberFormatException e) {
            mostrarMensaje("Revisa que año, stock, precio base y dato numérico sean válidos.", true);
            return null;
        }
    }

    private void cargarTabla() {
        try {
            List<Balon> datos = balonDAO.listarTodos();
            listaBalones.setAll(datos);
        } catch (SQLException e) {
            mostrarMensaje("Error al cargar datos: " + e.getMessage(), true);
        }
    }

    private void mostrarMensaje(String texto, boolean esError) {
        lblMensaje.setText(texto);
        if (esError) {
            lblMensaje.setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold;");
        } else {
            lblMensaje.setStyle("-fx-text-fill: #1e8449; -fx-font-weight: bold;");
        }
    }
}