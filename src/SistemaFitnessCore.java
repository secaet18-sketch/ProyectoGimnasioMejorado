import java.io.*;
import java.util.*;

public class SistemaFitnessCore implements ArchivoUsuarios, ArchivoReportes, ArchivoEstados {

    public static final List<String> DIAS_SEMANA = Arrays.asList("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo");
    private Map<String, Usuario> tablaUsuarios;
    private Map<String, List<Reporte>> tablaReportes;
    private Map<String, List<EstadoFisico>> tablaEstados;
    private Usuario usuarioSesionActual;
    private CoachVirtual iaCoach;

    public SistemaFitnessCore() {
        iaCoach = new CoachVirtual();
        cargarBasesDeDatos();
    }

    @SuppressWarnings("unchecked")
    private void cargarBasesDeDatos() {
        tablaUsuarios = (Map<String, Usuario>) cargarArchivo(ARCHIVO_USUARIOS, new HashMap<String, Usuario>());
        tablaReportes = (Map<String, List<Reporte>>) cargarArchivo(ARCHIVO_REPORTES, new HashMap<String, List<Reporte>>());
        tablaEstados = (Map<String, List<EstadoFisico>>) cargarArchivo(ARCHIVO_ESTADOS, new HashMap<String, List<EstadoFisico>>());
    }

    private Object cargarArchivo(String nombre, Object defaultValue) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(nombre))) { return ois.readObject(); } 
        catch (Exception e) { return defaultValue; }
    }

    private void sincronizarCambios() {
        try (ObjectOutputStream o1 = new ObjectOutputStream(new FileOutputStream(ARCHIVO_USUARIOS))) { o1.writeObject(tablaUsuarios); } catch(Exception e){}
        try (ObjectOutputStream o2 = new ObjectOutputStream(new FileOutputStream(ARCHIVO_REPORTES))) { o2.writeObject(tablaReportes); } catch(Exception e){}
        try (ObjectOutputStream o3 = new ObjectOutputStream(new FileOutputStream(ARCHIVO_ESTADOS))) { o3.writeObject(tablaEstados); } catch(Exception e){}
    }

    public String registrarseUI(String u, String p, String nombre, String obj, int ed, String gen, String exp, double peso, double alt) {
        if (tablaUsuarios.containsKey(u)) return "Error: Usuario ya existe.";
        Usuario nuevo = new Usuario(u, p, nombre, obj, ed, gen, exp, peso, alt);
        nuevo.asignarDieta(iaCoach.calcularNutricion(nuevo));
        for (String dia : DIAS_SEMANA) nuevo.asignarRutina(iaCoach.diseñarRutina(nuevo, dia));
        tablaUsuarios.put(u, nuevo);
        
        EstadoFisico estadoInicial = new EstadoFisico(peso, peso/(alt*alt), "Evaluación Inicial", "Bienvenido al infierno. Te acabo de trazar tu plan. Ejecútalo.", nuevo.getDietaActual().obtenerPlanCompleto(), "Cálculos pendientes al primer entreno.");
        List<EstadoFisico> histE = new ArrayList<>(); histE.add(estadoInicial);
        
        tablaEstados.put(u, histE); 
        tablaReportes.put(u, new ArrayList<>());
        sincronizarCambios(); return "Exito";
    }

    public String iniciarSesionUI(String u, String p) {
        Usuario temp = tablaUsuarios.get(u);
        if (temp == null || !temp.getPassword().equals(p)) return "Credenciales incorrectas.";
        this.usuarioSesionActual = temp;
        
        if (!tablaReportes.containsKey(u)) tablaReportes.put(u, new ArrayList<>());
        if (!tablaEstados.containsKey(u)) {
            List<EstadoFisico> repE = new ArrayList<>();
            repE.add(new EstadoFisico(temp.getPesoActual(), temp.getImcActual(), "Restauración de Sistema", "Datos reparados.", temp.getDietaActual().obtenerPlanCompleto(), "Carga recuperada."));
            tablaEstados.put(u, repE);
        }
        return "Exito";
    }

    public void cerrarSesionUI() { sincronizarCambios(); this.usuarioSesionActual = null; }

    public String registrarFeedbackDiario(String dia, int pct, List<String> realizados, List<String> omitidos) {
        String usr = usuarioSesionActual.getUsername();
        
        Reporte repAnterior = getReportesUsuario().isEmpty() ? null : getReportesUsuario().get(getReportesUsuario().size() - 1);
        EstadoFisico nuevoEstado = iaCoach.calcularEvolucionFisica(usuarioSesionActual, pct, omitidos, usuarioSesionActual.getDietaActual().obtenerPlanCompleto(), repAnterior);
        getHistorialEstados().add(nuevoEstado);
        
        usuarioSesionActual.actualizarFisico(nuevoEstado.getPeso(), pct >= 80); 
        usuarioSesionActual.asignarDieta(iaCoach.calcularNutricion(usuarioSesionActual)); 
        usuarioSesionActual.asignarRutina(iaCoach.diseñarRutina(usuarioSesionActual, dia)); 
        
        Reporte rep = new Reporte(dia, pct, realizados, omitidos, nuevoEstado.getRecomendacion());
        getReportesUsuario().add(rep);
        sincronizarCambios(); return "Reporte Termodinámico procesado en la IA.";
    }

    public String actualizarAjustesUsuario(String pass, String obj, double p, double a) {
        usuarioSesionActual.actualizarDatosPersonales(pass, obj, p, a);
        usuarioSesionActual.asignarDieta(iaCoach.calcularNutricion(usuarioSesionActual));
        for (String dia : DIAS_SEMANA) usuarioSesionActual.asignarRutina(iaCoach.diseñarRutina(usuarioSesionActual, dia));
        sincronizarCambios(); return "Ajustes guardados y Rutinas recalibradas.";
    }

    public Usuario getUsuarioActivo() { return usuarioSesionActual; }
    public CoachVirtual getIaCoach() { return iaCoach; }
    
    public List<Reporte> getReportesUsuario() { 
        return tablaReportes.computeIfAbsent(usuarioSesionActual.getUsername(), k -> new ArrayList<>()); 
    }
    public List<EstadoFisico> getHistorialEstados() { 
        return tablaEstados.computeIfAbsent(usuarioSesionActual.getUsername(), k -> new ArrayList<>()); 
    }
    public String getRecomendacionCoach() { 
        List<EstadoFisico> e = getHistorialEstados(); return e.isEmpty() ? "" : e.get(e.size()-1).getRecomendacion(); 
    }

    public String obtenerImagenEstadoFisico(EstadoFisico estado) {
        boolean esHombre = usuarioSesionActual.getGenero().equals("Masculino");
        String clasif = estado.getClasificacion();
        
        if (clasif.contains("Catabolismo") || clasif.contains("Bajo Peso")) {
            return esHombre ? "https://images.unsplash.com/photo-1583454110551-21f2fa2afe61?w=400" : "https://images.unsplash.com/photo-1518310383802-640c2de311b2?w=400";
        } else if (clasif.contains("Óptimo") || clasif.contains("Fit")) {
            return esHombre ? "https://images.unsplash.com/photo-1581009146145-b5ef050c2e1e?w=400" : "https://images.unsplash.com/photo-1518611012118-696072aa579a?w=400";
        } else {
            return esHombre ? "https://images.unsplash.com/photo-1534438327276-14e5300c3a48?w=400" : "https://images.unsplash.com/photo-1611077543886-53805eb3eb56?w=400";
        }
    }

    public String obtenerImagenDieta() {
        return usuarioSesionActual.getObjetivo().equals("Ganancia Muscular") 
            ? "https://images.unsplash.com/photo-1547496502-affa22d38842?w=500" 
            : "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=500";
    }
}