/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package sgracme.gui.controlador;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * FXML Clase controlador
 *
 * @author Alejandro González Lara
 */
public class FXMLDetalleConstanciaControlador implements Initializable {

    @FXML
    private Label lblTitulo;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnGenerar;
    @FXML
    private Button btnValidar;
    @FXML
    private Button btnNoValidar;
    @FXML
    private Label lblEtiquetaEstudiante;
    @FXML
    private Label lblEstudiante;
    @FXML
    private Label lblEtiquetaMatricula;
    @FXML
    private Label lblMatricula;
    @FXML
    private Label lblEtiquetaCodigo;
    @FXML
    private Label lblCodigo;
    @FXML
    private Label lblEtiquetaCurso;
    @FXML
    private Label lblCurso;
    @FXML
    private Label lblEtiquetaCreditos;
    @FXML
    private Label lblCreditos;
    @FXML
    private Label lblEtiquetaCapacitador;
    @FXML
    private Label lblCapacitador;
    @FXML
    private Label lblEtiquetaPeriodo;
    @FXML
    private Label lblPeriodo;
    @FXML
    private Label lblEtiquetaEstado;
    @FXML
    private Label lblEstado;
    @FXML
    private TableView<?> tblSesiones;
    @FXML
    private TableColumn<?, ?> colFecha;
    @FXML
    private TableColumn<?, ?> colInicio;
    @FXML
    private TableColumn<?, ?> colFin;
    @FXML
    private TableColumn<?, ?> colEntrada;
    @FXML
    private TableColumn<?, ?> colSalida;
    @FXML
    private TableColumn<?, ?> colResultado;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
}
