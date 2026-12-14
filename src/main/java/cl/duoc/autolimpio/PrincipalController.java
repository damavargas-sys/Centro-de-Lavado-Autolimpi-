package cl.duoc.autolimpio;

import dao.ServicioLavadoDAOImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.ServicioLavado;
import repository.ServicioLavadoRepository;

import java.sql.SQLException;
import java.util.Optional;

public class PrincipalController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<ServicioLavado> tablaServicios;
    @FXML private TableColumn<ServicioLavado, String> colCodigo;
    @FXML private TableColumn<ServicioLavado, String> colTipo;
    @FXML private TableColumn<ServicioLavado, String> colPatente;
    @FXML private TableColumn<ServicioLavado, String> colCliente;
    @FXML private TableColumn<ServicioLavado, String> colLavado;
    @FXML private TableColumn<ServicioLavado, String> colEstado;
    @FXML private TableColumn<ServicioLavado, Integer> colCosto;

    private ServicioLavadoRepository repository;
    private ObservableList<ServicioLavado> listaServicios;

    @FXML
    public void initialize() {
        repository = new ServicioLavadoRepository(new ServicioLavadoDAOImpl());
        listaServicios = FXCollections.observableArrayList();

        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigoOrden"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoServicio"));
        colPatente.setCellValueFactory(new PropertyValueFactory<>("patente"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("nombreClienteTabla"));
        colLavado.setCellValueFactory(new PropertyValueFactory<>("tipoLavado"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colCosto.setCellValueFactory(new PropertyValueFactory<>("costoTotalTabla"));

        // Regla I2: Colorear filas según el estado
        tablaServicios.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(ServicioLavado item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("fila-espera", "fila-lavando", "fila-secando", "fila-entregado");
                if (item != null && !empty) {
                    switch (item.getEstado()) {
                        case "En espera" -> getStyleClass().add("fila-espera");
                        case "Lavando" -> getStyleClass().add("fila-lavando");
                        case "Secando" -> getStyleClass().add("fila-secando");
                        case "Entregado" -> getStyleClass().add("fila-entregado");
                    }
                }
            }
        });

        cargarDatos();
        configurarBusquedaTiempoReal();
    }

    public void cargarDatos() {
        try {
            listaServicios.setAll(repository.obtenerServicios());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", "No se pudieron cargar los servicios: " + e.getMessage());
        }
    }

    private void configurarBusquedaTiempoReal() {
        FilteredList<ServicioLavado> filtrados = new FilteredList<>(listaServicios, p -> true);
        txtBuscar.textProperty().addListener((obs, viejo, nuevo) -> {
            filtrados.setPredicate(servicio -> {
                if (nuevo == null || nuevo.isBlank()) return true;
                String filtro = nuevo.toLowerCase();
                return servicio.getCodigoOrden().toLowerCase().contains(filtro)
                        || servicio.getNombreClienteTabla().toLowerCase().contains(filtro);
            });
        });
        tablaServicios.setItems(filtrados);
    }

    @FXML
    private void abrirFormularioNuevo() {
        abrirVentanaFormulario(null);
    }

    @FXML
    private void abrirFormularioEditar() {
        ServicioLavado seleccionado = tablaServicios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione un servicio de la tabla para editar.");
            return;
        }
        abrirVentanaFormulario(seleccionado);
    }

    private void abrirVentanaFormulario(ServicioLavado servicioAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("vista-formulario.fxml"));
            Scene scene = new Scene(loader.load());

            FormularioController controller = loader.getController();
            controller.inicializarDatos(repository, this, servicioAEditar);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(servicioAEditar == null ? "Nuevo Servicio" : "Editar Servicio");
            stage.setScene(scene);
            stage.showAndWait();
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void eliminarSeleccionado() {
        ServicioLavado seleccionado = tablaServicios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione un servicio de la tabla para eliminar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText("¿Eliminar orden " + seleccionado.getCodigoOrden() + "?");
        confirm.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> resultado = confirm.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminarServicio(seleccionado.getCodigoOrden());
                cargarDatos();
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo eliminar: " + e.getMessage());
            }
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
