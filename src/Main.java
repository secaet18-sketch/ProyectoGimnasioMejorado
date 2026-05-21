import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.text.TextAlignment;
import javafx.stage.*;
import java.io.File;
import java.net.URI;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Consumer;

public class Main extends Application {

    private SistemaFitnessCore core;
    private Map<String, String> ejerciciosRealizadosHoy;

    @Override
    public void start(Stage stagePrincipal) throws Exception {
        this.core = new SistemaFitnessCore();
        this.ejerciciosRealizadosHoy = new HashMap<>();

        stagePrincipal.setTitle("ProFit - Software Avanzado de Fitness");
        stagePrincipal.setOnCloseRequest(e -> core.cerrarSesionUI());

        String cssURI = "";
        try {
            java.net.URL urlCss = getClass().getResource("/estilos.css");
            if (urlCss != null) cssURI = urlCss.toExternalForm();
            else { File cssFile = new File("src/estilos.css"); if (cssFile.exists()) cssURI = cssFile.toURI().toString(); }
        } catch (Exception e) {}

        HBox contenedorAuth = new HBox(40); contenedorAuth.setAlignment(Pos.CENTER); contenedorAuth.getStyleClass().add("root");
        VBox tarjetaRegistro = new VBox(10); tarjetaRegistro.getStyleClass().add("tarjeta"); tarjetaRegistro.setAlignment(Pos.CENTER);
        TextField txtUsuReg = new TextField(); txtUsuReg.setPromptText("Nuevo Usuario"); txtUsuReg.getStyleClass().add("text-field");
        PasswordField txtPassReg = new PasswordField(); txtPassReg.setPromptText("Contraseña"); txtPassReg.getStyleClass().add("password-field");
        TextField txtNombreReal = new TextField(); txtNombreReal.setPromptText("Nombre Real"); txtNombreReal.getStyleClass().add("text-field");
        TextField txtEdadReg = new TextField(); txtEdadReg.setPromptText("Edad"); txtEdadReg.getStyleClass().add("text-field");
        TextField txtPesoReg = new TextField(); txtPesoReg.setPromptText("Peso Actual (Kg)"); txtPesoReg.getStyleClass().add("text-field");
        TextField txtAltReg = new TextField(); txtAltReg.setPromptText("Altura (Mts)"); txtAltReg.getStyleClass().add("text-field");
        
        HBox hbCombos = new HBox(10);
        ComboBox<String> cbObj = new ComboBox<>(); cbObj.getItems().addAll("Ganancia Muscular", "Perdida de Peso"); cbObj.setPromptText("Objetivo"); cbObj.getStyleClass().add("combo-box");
        ComboBox<String> cbGen = new ComboBox<>(); cbGen.getItems().addAll("Masculino", "Femenino"); cbGen.setPromptText("Sexo"); cbGen.getStyleClass().add("combo-box");
        hbCombos.getChildren().addAll(cbObj, cbGen);
        Button btnRegistrar = new Button("Registrar Perfil IA"); btnRegistrar.getStyleClass().add("boton-primario");
        tarjetaRegistro.getChildren().addAll(new Label("Crear Perfil"), txtUsuReg, txtPassReg, txtNombreReal, txtEdadReg, txtPesoReg, txtAltReg, hbCombos, btnRegistrar);

        VBox tarjetaLogin = new VBox(15); tarjetaLogin.getStyleClass().add("tarjeta"); tarjetaLogin.setAlignment(Pos.CENTER);
        TextField txtUsuLog = new TextField(); txtUsuLog.setPromptText("Usuario"); txtUsuLog.getStyleClass().add("text-field");
        PasswordField txtPassLog = new PasswordField(); txtPassLog.setPromptText("Contraseña"); txtPassLog.getStyleClass().add("password-field");
        Button btnIngresar = new Button("Ingresar al Sistema"); btnIngresar.getStyleClass().add("boton-primario");
        tarjetaLogin.getChildren().addAll(new Label("Iniciar Sesión"), txtUsuLog, txtPassLog, btnIngresar);
        contenedorAuth.getChildren().addAll(tarjetaRegistro, tarjetaLogin);
        Scene escenaLogin = new Scene(contenedorAuth, 1200, 800); if (!cssURI.isEmpty()) escenaLogin.getStylesheets().add(cssURI);

        BorderPane layoutDashboard = new BorderPane(); layoutDashboard.getStyleClass().add("root");
        VBox menuLateral = new VBox(20); menuLateral.setPrefWidth(240); menuLateral.setPadding(new Insets(20));
        menuLateral.setStyle("-fx-background-color: #14141B; -fx-border-color: #21212D; -fx-border-width: 0 1 0 0;");
        Button btnPerfil = new Button("Dashboard & Coach"); btnPerfil.getStyleClass().add("boton-secundario"); btnPerfil.setMaxWidth(Double.MAX_VALUE);
        Button btnRutina = new Button("Centro de Entrenamiento"); btnRutina.getStyleClass().add("boton-secundario"); btnRutina.setMaxWidth(Double.MAX_VALUE);
        Button btnEvolucion = new Button("Evolución Biométrica"); btnEvolucion.getStyleClass().add("boton-exito"); btnEvolucion.setMaxWidth(Double.MAX_VALUE);
        Button btnSalir = new Button("Cerrar Sesión"); btnSalir.getStyleClass().add("boton-secundario"); btnSalir.setMaxWidth(Double.MAX_VALUE);
        menuLateral.getChildren().addAll(new Label("ProFit App"), new Label(), btnPerfil, btnRutina, btnEvolucion, new Label(), btnSalir);
        layoutDashboard.setLeft(menuLateral);
        StackPane contenedorCentral = new StackPane(); layoutDashboard.setCenter(contenedorCentral);
        Scene escenaDashboard = new Scene(layoutDashboard, 1200, 800); if (!cssURI.isEmpty()) escenaDashboard.getStylesheets().add(cssURI);

        final String finalCssURI = cssURI;
        
        Consumer<Ejercicio> abrirVentanaModal = (ej) -> {
            Stage modal = new Stage(); modal.setTitle("Terminal IA - " + ej.getNombre());
            VBox v = new VBox(20); v.setPadding(new Insets(30)); v.getStyleClass().add("root"); v.setAlignment(Pos.CENTER);
            Label lN = new Label(ej.getNombre().toUpperCase()); lN.getStyleClass().add("titulo-principal"); lN.getStyleClass().add("texto-blanco-bold");
            Label lG = new Label(ej.obtenerGuiaEjecucion()); lG.getStyleClass().addAll("texto-destacado", "texto-blanco-bold"); lG.setTextAlignment(TextAlignment.CENTER);
            Button bV = new Button("▶ Reproducir Técnica"); bV.getStyleClass().add("boton-peligro");
            bV.setOnAction(ev -> { try { java.awt.Desktop.getDesktop().open(new File(URI.create(ej.obtenerRutaVideoLocal()))); } catch (Exception ex) {} });
            Button b1 = new Button("Marcar Ejecutado"); b1.getStyleClass().add("boton-info");
            b1.setOnAction(ev -> { ejerciciosRealizadosHoy.put(ej.getNombre(), "Hecho"); modal.close(); });
            Label lblVal = new Label("Validación:"); lblVal.getStyleClass().add("texto-blanco-bold");
            v.getChildren().addAll(lN, lG, bV, lblVal, b1);
            Scene modalScene = new Scene(v, 500, 400); if (!finalCssURI.isEmpty()) modalScene.getStylesheets().add(finalCssURI);
            modal.setScene(modalScene); modal.showAndWait();
        };

        Consumer<Integer> abrirModalEvolucion = (index) -> {
            List<EstadoFisico> estados = core.getHistorialEstados();
            List<Reporte> reportes = core.getReportesUsuario();
            if (index < 0 || index >= estados.size()) return;
            
            EstadoFisico est = estados.get(index);
            Reporte rep = (index > 0 && index - 1 < reportes.size()) ? reportes.get(index - 1) : null; 

            Stage mEv = new Stage(); mEv.setTitle("Análisis Evolutivo - " + est.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            VBox v = new VBox(20); v.setPadding(new Insets(40)); v.getStyleClass().add("root");
            ScrollPane scroll = new ScrollPane(v); scroll.setFitToWidth(true); scroll.getStyleClass().add("scroll-pane");
            
            Label lTit = new Label("DIAGNÓSTICO DEL COACH"); lTit.getStyleClass().add("titulo-principal");
            Label lMsg = new Label(est.getRecomendacion()); lMsg.getStyleClass().addAll("texto-naranja-bold"); lMsg.setWrapText(true);
            
            VBox bMath = new VBox(10); bMath.getStyleClass().add("tarjeta-estadistica");
            String analisisMath = core.getIaCoach().generarAnalisisTermodinamico(est, rep, core.getUsuarioActivo());
            Label lMath = new Label(analisisMath); lMath.getStyleClass().add("texto-blanco-bold"); lMath.setWrapText(true);
            bMath.getChildren().addAll(new Label("Algoritmo de Variación Corporal:"), lMath);
            
            v.getChildren().addAll(lTit, lMsg, bMath);
            Scene sEv = new Scene(scroll, 600, 500); if (!finalCssURI.isEmpty()) sEv.getStylesheets().add(finalCssURI);
            mEv.setScene(sEv); mEv.showAndWait();
        };

        Runnable[] renderizarPerfil = new Runnable[1];
        renderizarPerfil[0] = () -> {
            contenedorCentral.getChildren().clear();
            Usuario uActual = core.getUsuarioActivo();
            TabPane tabs = new TabPane();
            
            Tab tabDash = new Tab("Mi Dashboard"); tabDash.setClosable(false);
            VBox vBalanza = new VBox(15); vBalanza.setPadding(new Insets(30)); HBox hb = new HBox(20);
            
            VBox tBalanza = new VBox(10); tBalanza.getStyleClass().add("tarjeta-estadistica"); tBalanza.setPrefWidth(250); tBalanza.setAlignment(Pos.CENTER);
            Label lblP = new Label(String.format("%.1f", uActual.getPesoActual()) + " kg"); lblP.getStyleClass().add("texto-peso-grande");
            Label lblImc = new Label("IMC: " + String.format("%.2f", uActual.getImcActual())); lblImc.getStyleClass().add("texto-blanco-bold");
            Label lblRachaT = new Label("Racha Disciplinaria: " + uActual.getRachaDisciplina() + " días"); lblRachaT.getStyleClass().add("texto-azul-bold");
            
            ProgressBar pbRacha = new ProgressBar(Math.min(uActual.getRachaDisciplina() / 7.0, 1.0)); pbRacha.setPrefWidth(200); pbRacha.getStyleClass().add("progress-bar");
            tBalanza.getChildren().addAll(new Label("Peso Corporal Actual:"), lblP, lblImc, lblRachaT, pbRacha);
            
            VBox tCoach = new VBox(10); tCoach.getStyleClass().add("tarjeta-estadistica"); tCoach.setPrefWidth(600);
            ScrollPane scrollCoach = new ScrollPane(); scrollCoach.getStyleClass().add("scroll-pane"); scrollCoach.setFitToWidth(true);
            Label lblCoach = new Label(core.getRecomendacionCoach()); lblCoach.getStyleClass().add("texto-normal"); lblCoach.setWrapText(true);
            scrollCoach.setContent(lblCoach);
            Label lblTerm = new Label("Terminal del Coach:"); lblTerm.getStyleClass().add("texto-blanco-bold");
            tCoach.getChildren().addAll(lblTerm, scrollCoach);
            
            hb.getChildren().addAll(tBalanza, tCoach); vBalanza.getChildren().add(hb);
            tabDash.setContent(vBalanza);

            Tab tabCal = new Tab("Rendimiento Mensual"); tabCal.setClosable(false);
            VBox vCal = new VBox(20); vCal.setPadding(new Insets(20));
            List<Reporte> histTotal = core.getReportesUsuario();
            int diasCompletados = (histTotal != null) ? histTotal.size() : 0;
            LocalDate fechaRegistroBase = LocalDate.now().minusDays(diasCompletados);
            HBox controlMes = new HBox(15); controlMes.setAlignment(Pos.CENTER_LEFT);
            ComboBox<String> cbMeses = new ComboBox<>();
            int totalMeses = Math.max(1, (int) Math.ceil((diasCompletados + 1) / 30.0));
            for(int i=1; i<=totalMeses; i++) cbMeses.getItems().add("Mes " + i);
            cbMeses.getSelectionModel().selectFirst(); cbMeses.getStyleClass().add("combo-box");
            Button btnCargarMes = new Button("Cargar Calendario"); btnCargarMes.getStyleClass().add("boton-primario");
            Label lblFechador = new Label("Día Actual: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))); lblFechador.getStyleClass().add("texto-azul-bold");
            controlMes.getChildren().addAll(new Label("Mes:"), cbMeses, btnCargarMes, lblFechador);
            GridPane gridDias = new GridPane(); gridDias.setHgap(10); gridDias.setVgap(10); gridDias.setAlignment(Pos.CENTER);
            
            VBox panelRep = new VBox(15); panelRep.getStyleClass().add("tarjeta-estadistica");
            Label lblDiaSel = new Label("Ningún día seleccionado."); lblDiaSel.getStyleClass().add("texto-azul-bold");
            
            VBox boxDesglose = new VBox(10);
            ScrollPane scrollRep = new ScrollPane(boxDesglose); scrollRep.getStyleClass().add("scroll-pane"); scrollRep.setFitToWidth(true); scrollRep.setPrefHeight(250);
            
            final int[] diaSel = {-1};
            Button btnVerRep = new Button("Ver Desglose Completo (reportes.bin)"); btnVerRep.getStyleClass().add("boton-info");
            btnVerRep.setOnAction(ev -> {
                boxDesglose.getChildren().clear();
                if(diaSel[0] == -1) return;
                if(histTotal != null && diaSel[0] < histTotal.size()) {
                    Reporte r = histTotal.get(diaSel[0]);
                    Label lRes = new Label(r.getResumen()); lRes.getStyleClass().add("texto-blanco-bold");
                    
                    VBox vR = new VBox(5); vR.getChildren().add(new Label("✔ Ejercicios Realizados:"));
                    if(r.getRealizados() != null) for(String ex : r.getRealizados()) { Label l = new Label("• " + ex); l.getStyleClass().add("texto-verde"); vR.getChildren().add(l); }
                    
                    VBox vO = new VBox(5); vO.getChildren().add(new Label("❌ Ejercicios Omitidos:"));
                    if(r.getOmitidos() == null || r.getOmitidos().isEmpty()) { Label l = new Label("• Ninguno"); l.getStyleClass().add("texto-normal"); vO.getChildren().add(l); }
                    else for(String ex : r.getOmitidos()) { Label l = new Label("• " + ex); l.getStyleClass().add("texto-rojo"); vO.getChildren().add(l); }
                    
                    Label lCoach = new Label("\nMensaje del Coach:\n" + r.getDictamenCoach()); lCoach.getStyleClass().add("texto-naranja-bold"); lCoach.setWrapText(true);
                    boxDesglose.getChildren().addAll(lRes, vR, vO, lCoach);
                }
                else {
                    Label l = new Label(diaSel[0] == diasCompletados ? "Día actual en proceso." : "Día futuro bloqueado."); l.getStyleClass().add("texto-blanco-bold");
                    boxDesglose.getChildren().add(l);
                }
            });
            panelRep.getChildren().addAll(lblDiaSel, btnVerRep, scrollRep);
            
            btnCargarMes.setOnAction(ev -> {
                gridDias.getChildren().clear(); int mesSel = Math.max(0, cbMeses.getSelectionModel().getSelectedIndex()); int diaInicio = mesSel * 30;
                for(int i=0; i<30; i++) {
                    int dGlobal = diaInicio + i; LocalDate fechaD = fechaRegistroBase.plusDays(dGlobal);
                    Button btnD = new Button("Día " + (dGlobal+1) + "\n" + fechaD.format(DateTimeFormatter.ofPattern("dd/MM"))); btnD.setPrefSize(90, 60);
                    if (dGlobal < diasCompletados) {
                        int pct = histTotal.get(dGlobal).getPorcentaje();
                        if (pct <= 44) btnD.getStyleClass().add("boton-peligro");
                        else if (pct <= 74) btnD.setStyle("-fx-background-color: #F59E0B; -fx-text-fill: white;");
                        else btnD.getStyleClass().add("boton-exito");
                    } else if (dGlobal == diasCompletados) btnD.getStyleClass().add("boton-info");
                    else btnD.setStyle("-fx-background-color: #3A3A4D; -fx-text-fill: #A0A0AA;");
                    btnD.setOnAction(evt -> { diaSel[0] = dGlobal; lblDiaSel.setText("Selección: Día " + (dGlobal+1)); boxDesglose.getChildren().clear(); });
                    gridDias.add(btnD, i%7, i/7);
                }
            });
            btnCargarMes.fire(); 
            HBox layoutCal = new HBox(20); layoutCal.getChildren().addAll(gridDias, panelRep);
            vCal.getChildren().addAll(controlMes, layoutCal); tabCal.setContent(vCal);

            Tab tabAjustes = new Tab("Ajustes de Cuenta"); tabAjustes.setClosable(false);
            VBox vAj = new VBox(20); vAj.setPadding(new Insets(40)); vAj.setAlignment(Pos.CENTER);
            Label lblAj = new Label("Actualización de Datos Base"); lblAj.getStyleClass().add("titulo-principal");
            TextField txtPassEdit = new TextField(uActual.getPassword()); txtPassEdit.getStyleClass().add("text-field"); txtPassEdit.setMaxWidth(300);
            TextField txtPesoEdit = new TextField(String.valueOf(uActual.getPesoActual())); txtPesoEdit.getStyleClass().add("text-field"); txtPesoEdit.setMaxWidth(300);
            TextField txtAltEdit = new TextField(String.valueOf(uActual.getAltura())); txtAltEdit.getStyleClass().add("text-field"); txtAltEdit.setMaxWidth(300);
            ComboBox<String> cbObjEdit = new ComboBox<>(); cbObjEdit.getItems().addAll("Ganancia Muscular", "Perdida de Peso"); cbObjEdit.setValue(uActual.getObjetivo()); cbObjEdit.getStyleClass().add("combo-box"); cbObjEdit.setMaxWidth(300);
            
            Button btnGuardarAj = new Button("Guardar Cambios"); btnGuardarAj.getStyleClass().add("boton-primario");
            btnGuardarAj.setOnAction(ev -> {
                try {
                    double p = Double.parseDouble(txtPesoEdit.getText()); double a = Double.parseDouble(txtAltEdit.getText());
                    String msg = core.actualizarAjustesUsuario(txtPassEdit.getText(), cbObjEdit.getValue(), p, a);
                    mostrarAlerta("Actualizado", msg, true); renderizarPerfil[0].run();
                } catch(Exception ex) { mostrarAlerta("Error", "Formatos numéricos inválidos.", false); }
            });
            vAj.getChildren().addAll(lblAj, new Label("Nueva Contraseña:"), txtPassEdit, new Label("Nuevo Peso:"), txtPesoEdit, new Label("Nueva Altura:"), txtAltEdit, new Label("Objetivo IA:"), cbObjEdit, btnGuardarAj);
            tabAjustes.setContent(vAj);

            tabs.getTabs().addAll(tabDash, tabCal, tabAjustes); contenedorCentral.getChildren().add(tabs);
        };

        Runnable renderizarRutina = () -> {
            contenedorCentral.getChildren().clear(); ejerciciosRealizadosHoy.clear();
            VBox vRutina = new VBox(15); vRutina.getStyleClass().add("tarjeta"); HBox cab = new HBox(15); cab.setAlignment(Pos.CENTER);
            
            int diasCompletados = core.getReportesUsuario().size();
            String diaEsperadoIA = SistemaFitnessCore.DIAS_SEMANA.get(diasCompletados % 7);
            
            ComboBox<String> cbDias = new ComboBox<>(); cbDias.getItems().addAll(SistemaFitnessCore.DIAS_SEMANA); cbDias.setValue(diaEsperadoIA); cbDias.getStyleClass().add("combo-box");
            cab.getChildren().addAll(new Label("Día a Trabajar:"), cbDias);
            ListView<Ejercicio> lvEj = new ListView<>(); lvEj.getStyleClass().add("list-view"); lvEj.setPrefHeight(400);
            Button btnFin = new Button("Finalizar y Procesar Termodinámica");
            
            Runnable cargarEjercicios = () -> {
                lvEj.getItems().clear(); ejerciciosRealizadosHoy.clear();
                RutinaDiaria r = core.getUsuarioActivo().obtenerRutinaDelDia(cbDias.getValue());
                if (r != null) lvEj.getItems().addAll(r.getEjercicios());
                
                if(!cbDias.getValue().equals(diaEsperadoIA)) {
                    btnFin.setDisable(true); btnFin.setText("BLOQUEADO: Toca entrenar " + diaEsperadoIA);
                    btnFin.getStyleClass().clear(); btnFin.getStyleClass().add("boton-peligro");
                } else {
                    btnFin.setDisable(false); btnFin.setText("Finalizar y Procesar Termodinámica");
                    btnFin.getStyleClass().clear(); btnFin.getStyleClass().add("boton-exito");
                }
            };
            cbDias.setOnAction(e -> cargarEjercicios.run()); cargarEjercicios.run();
            Button btnVer = new Button("Ver Técnica"); btnVer.getStyleClass().add("boton-primario");
            btnVer.setOnAction(e -> { Ejercicio ej = lvEj.getSelectionModel().getSelectedItem(); if (ej != null) abrirVentanaModal.accept(ej); });
            
            btnFin.setOnAction(e -> {
                int tot = lvEj.getItems().size();
                List<String> rHoy = new ArrayList<>(); List<String> oHoy = new ArrayList<>();
                for(Ejercicio ex : lvEj.getItems()) {
                    if(ejerciciosRealizadosHoy.containsKey(ex.getNombre())) rHoy.add(ex.getNombre());
                    else oHoy.add(ex.getNombre());
                }
                int pct = (tot == 0) ? 0 : (int)(((double)rHoy.size() / tot) * 100);
                String msg = core.registrarFeedbackDiario(cbDias.getValue(), pct, rHoy, oHoy);
                mostrarAlerta("Historial Sincronizado", msg, true); renderizarPerfil[0].run();
            });
            HBox bot = new HBox(15, btnVer, btnFin); bot.setAlignment(Pos.CENTER);
            vRutina.getChildren().addAll(cab, lvEj, bot); contenedorCentral.getChildren().add(vRutina);
        };

        Runnable renderizarEvolucion = () -> {
            contenedorCentral.getChildren().clear();
            HBox splitPane = new HBox(30); splitPane.setAlignment(Pos.CENTER);
            
            VBox panelIzquierdo = new VBox(20); panelIzquierdo.setAlignment(Pos.CENTER); panelIzquierdo.setPrefWidth(450); panelIzquierdo.getStyleClass().add("tarjeta");
            ImageView imgDieta = new ImageView(); imgDieta.setFitWidth(350); imgDieta.setPreserveRatio(true);
            Label lblTitNut = new Label("SOPORTE NUTRICIONAL DE LA FASE"); lblTitNut.getStyleClass().add("texto-blanco-bold");
            Label lblDietaDesc = new Label(); lblDietaDesc.getStyleClass().add("texto-normal"); lblDietaDesc.setWrapText(true);
            panelIzquierdo.getChildren().addAll(lblTitNut, imgDieta, lblDietaDesc);
            
            VBox panelDerecho = new VBox(20); panelDerecho.setPrefWidth(450);
            VBox panelHistorial = new VBox(10); panelHistorial.getStyleClass().add("tarjeta-estadistica");
            Label lblHistTit = new Label("Línea de Tiempo (estadoFisico.bin)"); lblHistTit.getStyleClass().add("texto-azul-bold");
            ListView<String> lvEstados = new ListView<>(); lvEstados.getStyleClass().add("list-view"); lvEstados.setPrefHeight(300);
            
            List<EstadoFisico> historial = core.getHistorialEstados();
            for(int i = 0; i < historial.size(); i++) {
                lvEstados.getItems().add("Día " + i + " - " + historial.get(i).getClasificacion() + " - " + historial.get(i).getFecha().format(DateTimeFormatter.ofPattern("dd/MM")));
            }
            
            Button btnAnalisis = new Button("Ver Análisis de Evolución"); btnAnalisis.getStyleClass().add("boton-primario"); btnAnalisis.setMaxWidth(Double.MAX_VALUE);
            
            panelHistorial.getChildren().addAll(lblHistTit, lvEstados, btnAnalisis);
            panelDerecho.getChildren().addAll(panelHistorial);
            splitPane.getChildren().addAll(panelIzquierdo, panelDerecho);
            contenedorCentral.getChildren().add(splitPane);
            
            lvEstados.getSelectionModel().selectedIndexProperty().addListener((obs, oldVal, newVal) -> {
                int index = newVal.intValue();
                if(index >= 0 && index < historial.size()) {
                    EstadoFisico est = historial.get(index);
                    lblDietaDesc.setText(est.getSnapshotDieta());
                    try { imgDieta.setImage(new Image(core.obtenerImagenDieta(), true)); } catch(Exception ignored){}
                }
            });
            
            btnAnalisis.setDisable(true);
            lvEstados.getSelectionModel().selectedIndexProperty().addListener((obs, old, nv) -> btnAnalisis.setDisable(nv.intValue() == -1));
            btnAnalisis.setOnAction(e -> abrirModalEvolucion.accept(lvEstados.getSelectionModel().getSelectedIndex()));
            
            if(!lvEstados.getItems().isEmpty()) lvEstados.getSelectionModel().select(historial.size() - 1);
        };

        btnRegistrar.setOnAction(e -> {
            try {
                int ed = Integer.parseInt(txtEdadReg.getText().trim()); double p = Double.parseDouble(txtPesoReg.getText().trim()); double a = Double.parseDouble(txtAltReg.getText().trim());
                String res = core.registrarseUI(txtUsuReg.getText(), txtPassReg.getText(), txtNombreReal.getText(), cbObj.getValue(), ed, cbGen.getValue(), "Novato", p, a);
                if (res.equals("Exito")) { core.iniciarSesionUI(txtUsuReg.getText(), txtPassReg.getText()); renderizarPerfil[0].run(); stagePrincipal.setScene(escenaDashboard); } 
                else mostrarAlerta("Error", res, false);
            } catch (Exception ex) { mostrarAlerta("Error de Entrada", "Campos numéricos erróneos.", false); }
        });
        btnIngresar.setOnAction(e -> {
            String res = core.iniciarSesionUI(txtUsuLog.getText(), txtPassLog.getText());
            if (res.equals("Exito")) { renderizarPerfil[0].run(); stagePrincipal.setScene(escenaDashboard); } else mostrarAlerta("Denegado", res, false);
        });
        btnPerfil.setOnAction(e -> renderizarPerfil[0].run()); btnRutina.setOnAction(e -> renderizarRutina.run()); btnEvolucion.setOnAction(e -> renderizarEvolucion.run());
        btnSalir.setOnAction(e -> { core.cerrarSesionUI(); stagePrincipal.setScene(escenaLogin); });

        stagePrincipal.setScene(escenaLogin); stagePrincipal.show();
    }

    private void mostrarAlerta(String t, String m, boolean e) { Alert a = new Alert(e ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR, m); a.setTitle(t); a.setHeaderText(null); a.showAndWait(); }
    public static void main(String[] args) { launch(args); }
}