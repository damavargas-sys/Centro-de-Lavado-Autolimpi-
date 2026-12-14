package cl.duoc.autolimpio;

import exception.ValidacionNegocioException;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import model.Cliente;
import model.LavadoAutomovil;
import model.LavadoCamioneta;
import model.ServicioLavado;
import repository.ServicioLavadoRepository;

import java.sql.SQLException;

public class FormularioController {

    @FXML private Label lblTituloForm;
    @FXML private CheckBox chkNuevoCliente;
    @FXML private ComboBox<Cliente> cmbClientes;
    @FXML private GridPane panelNuevoCliente;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefono;

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipoVehiculo;
    @FXML private TextField txtPatente;
    @FXML private ComboBox<String> cmbTipoLavado;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private ComboBox<String> cmbTamanoAuto;
    @FXML private CheckBox chkAspirado;
    @FXML private ComboBox<String> cmbCarroceria;
    @FXML private CheckBox chkLimpiezaPickup;
    @FXML private CheckBox chkCera;

    private ServicioLavadoRepository repository;
    private PrincipalController principalController;
    private ServicioLavado servicioEdicion;

    @FXML
    public void initialize() {
        cmbTipoVehiculo.getItems().addAll("AUTOMOVIL", "CAMIONETA");
        cmbTipoLavado.getItems().addAll("Básico", "Full");
        cmbEstado.getItems().addAll("En espera", "Lavando", "Secando", "Entregado");
        cmbTamanoAuto.getItems().addAll("Compacto", "Sedán");
        cmbCarroceria.getItems().addAll("SUV", "Pick-Up");

        chkNuevoCliente.setOnAction(e -> {
            boolean esNuevo = chkNuevoCliente.isSelected();
            panelNuevoCliente.setDisable(!esNuevo);
            cmbClientes.setDisable(esNuevo);
        });

        cmbTipoVehiculo.setOnAction(e -> actualizarCamposPorTipo());
    }

    private void actualizarCamposPorTipo() {
        String tipo = cmbTipoVehiculo.getValue();
        boolean esAuto = "AUTOMOVIL".equals(tipo);
        boolean esCamioneta = "CAMIONETA".equals(tipo);

        cmbTamanoAuto.setDisable(!esAuto);
        chkAspirado.setDisable(!esAuto);

        cmbCarroceria.setDisable(!esCamioneta);
        chkLimpiezaPickup.setDisable(!esCamioneta);
    }

    public void inicializarDatos(ServicioLavadoRepository repo, PrincipalController principal, ServicioLavado editar) {
        this.repository = repo;
        this.principalController = principal;
        this.servicioEdicion = editar;

        try {
            cmbClientes.getItems().setAll(repository.obtenerClientes());
        } catch (SQLException e) {
            mostrarError("Error al cargar clientes: " + e.getMessage());
        }

        if (editar == null) {
            cmbTipoVehiculo.setValue("AUTOMOVIL");
            cmbTipoLavado.setValue("Básico");
            cmbEstado.setValue("En espera");
            cmbEstado.setDisable(true);
            actualizarCamposPorTipo();
        } else {
            lblTituloForm.setText("Editar Servicio " + editar.getCodigoOrden());
            txtCodigo.setText(editar.getCodigoOrden());
            txtCodigo.setDisable(true);
            cmbTipoVehiculo.setValue(editar.getTipoServicio());
            cmbTipoVehiculo.setDisable(true);

            txtPatente.setText(editar.getPatente());
            cmbTipoLavado.setValue(editar.getTipoLavado());
            cmbEstado.setValue(editar.getEstado());
            chkCera.setSelected(editar.isCeraAplicada());

            for (Cliente c : cmbClientes.getItems()) {
                if (c.getRut().equals(editar.getCliente().getRut())) {
                    cmbClientes.setValue(c);
                    break;
                }
            }

            if (editar instanceof LavadoAutomovil auto) {
                cmbTamanoAuto.setValue(auto.getTamanoAuto());
                chkAspirado.setSelected(auto.isIncluyeAspirado());
            } else if (editar instanceof LavadoCamioneta cam) {
                cmbCarroceria.setValue(cam.getTipoCarroceria());
                chkLimpiezaPickup.setSelected(cam.isLimpiezaPickup());
            }
            actualizarCamposPorTipo();
        }
    }

    @FXML
    private void guardar() {
        try {
            Cliente cliente;
            if (chkNuevoCliente.isSelected()) {
                cliente = new Cliente(txtRut.getText(), txtNombreCliente.getText(), txtTelefono.getText());
                repository.registrarCliente(cliente);
            } else {
                cliente = cmbClientes.getValue();
                if (cliente == null) {
                    throw new ValidacionNegocioException("Debe seleccionar un cliente o registrar uno nuevo.");
                }
            }

            ServicioLavado servicio;
            if ("AUTOMOVIL".equals(cmbTipoVehiculo.getValue())) {
                servicio = new LavadoAutomovil(
                        txtCodigo.getText(), cliente, txtPatente.getText(),
                        cmbTipoLavado.getValue(), cmbTamanoAuto.getValue(), chkAspirado.isSelected()
                );
            } else {
                servicio = new LavadoCamioneta(
                        txtCodigo.getText(), cliente, txtPatente.getText(),
                        cmbTipoLavado.getValue(), cmbCarroceria.getValue(), chkLimpiezaPickup.isSelected()
                );
            }

            servicio.setEstado(cmbEstado.getValue());
            if (chkCera.isSelected()) {
                servicio.aplicarCera();
            }

            if (servicioEdicion == null) {
                repository.registrarServicio(servicio);
            } else {
                servicio.setFechaIngreso(servicioEdicion.getFechaIngreso());
                repository.editarServicio(servicio);
            }

            principalController.cargarDatos();
            cerrarVentana();

        } catch (ValidacionNegocioException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error de Validación");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
