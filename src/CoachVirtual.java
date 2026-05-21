import java.util.List;

public class CoachVirtual {
    
    public PlanNutricional calcularNutricion(Usuario u) {
        double p = u.getPesoActual(), a = u.getAltura();
        double metabolismo = (10 * p) + (6.25 * (a * 100)) - (5 * u.getEdad()) + (u.getGenero().equals("Masculino") ? 5 : -161);
        double agua = (p * 35) / 1000.0;
        int cal, prot = (int)(p * 2.2), carbs; String menu;

        if (u.getObjetivo().equals("Ganancia Muscular")) {
            cal = (int)(metabolismo * 1.5) + 300; carbs = (cal - (prot * 4) - 600) / 4; 
            menu = u.getRachaDisciplina() > 3 ? "🔥 MODO BESTIA (Racha Activada)\n- Desayuno: 150g Avena, 4 huevos enteros, 1 plátano.\n- Almuerzo: 300g Pechuga, 250g Arroz, Palta.\n- Post-Entreno: Batido de proteína, creatina.\n- Cena: Salmón o carne roja (200g).\nPREMIO: 1 Cheat Meal habilitado el Domingo." 
                                              : "🔨 MODO CONSTRUCCIÓN ESTRICTO\n- Desayuno: 100g Avena, 4 claras.\n- Almuerzo: 250g Pollo, 200g Arroz.\n- Cena: Atún y papa hervida.\nCumple tu rutina 4 días seguidos para desbloquear comida trampa.";
        } else { 
            cal = (int)(metabolismo * 1.2) - 500; carbs = 60; 
            menu = "🔪 DÉFICIT DE ÉLITE (Quema de Grasa)\n- Desayuno: Café negro, 5 claras de huevo (Cero carbos).\n- Almuerzo: 200g Pescado blanco, ensalada verde (espinaca, brócoli).\n- Merienda: 15 almendras.\n- Cena: Yogur Griego 0%.\nEL HAMBRE ES LA DEBILIDAD ABANDONANDO TU CUERPO.";
        }
        return new PlanNutricional(cal, prot, carbs, agua, menu);
    }

    public EstadoFisico calcularEvolucionFisica(Usuario u, int pct, List<String> omitidos, String snapshotDieta, Reporte repAnterior) {
        double pesoActual = u.getPesoActual();
        double factorEsfuerzo = (pct / 100.0);
        double deltaTermodinamico = 0.0;
        double multiplicadorRacha = u.getRachaDisciplina() >= 5 ? 1.2 : 1.0; 

        if (factorEsfuerzo < 0.4) deltaTermodinamico = (u.getObjetivo().equals("Perdida de Peso")) ? 0.05 : -0.1; 
        else {
            if (u.getObjetivo().equals("Perdida de Peso")) deltaTermodinamico = -0.15 * factorEsfuerzo * multiplicadorRacha; 
            else deltaTermodinamico = 0.08 * factorEsfuerzo * multiplicadorRacha; 
        }
        if (u.getGenero().equals("Femenino")) deltaTermodinamico *= 0.85; 

        double nuevoPeso = pesoActual + deltaTermodinamico;
        double nuevoImc = nuevoPeso / (u.getAltura() * u.getAltura());
        
        String clasif = clasificarIMC(nuevoImc);
        String recom = generarRecomendacion(clasif, u.getObjetivo(), pct, u.getRachaDisciplina(), omitidos);
        String analisisSuperDetallado = generarAnalisisTermodinamico(nuevoPeso, u, pct);
        
        return new EstadoFisico(nuevoPeso, nuevoImc, clasif, recom, snapshotDieta, analisisSuperDetallado);
    }

    public String generarAnalisisTermodinamico(EstadoFisico est, Reporte rep, Usuario u) {
        double tmb = (10 * est.getPeso()) + (6.25 * (u.getAltura() * 100)) - (5 * u.getEdad()) + (u.getGenero().equals("Masculino") ? 5 : -161);
        double neat = tmb * 0.2; 
        double gastoEntrenamiento = 450.0 * (rep != null ? rep.getPorcentaje() / 100.0 : 0);
        double ingesta = u.getDietaActual().getCaloriasTotales();
        double gastoTotal = tmb + neat + gastoEntrenamiento;
        double balanceNeto = ingesta - gastoTotal;
        
        StringBuilder sb = new StringBuilder();
        sb.append("📊 REPORTE METABÓLICO CELULAR\n");
        sb.append("▸ Tasa Metabólica Basal (Sobrevivencia): ").append((int)tmb).append(" Kcal\n");
        sb.append("▸ NEAT (Actividad Diaria): ").append((int)neat).append(" Kcal\n");
        sb.append("▸ Gasto por Entrenamiento: ").append((int)gastoEntrenamiento).append(" Kcal\n");
        sb.append("▸ Consumo Calórico (Dieta IA): ").append((int)ingesta).append(" Kcal\n");
        sb.append("=====================================\n");
        sb.append("🔹 BALANCE NETO: ").append((int)balanceNeto).append(" Kcal (").append(balanceNeto > 0 ? "SUPERÁVIT" : "DÉFICIT").append(")\n\n");
        
        sb.append("🧠 ANÁLISIS DE LA RED NEURONAL:\n");
        if(balanceNeto > 0 && u.getObjetivo().equals("Ganancia Muscular")) sb.append("El entorno hormonal es anabólico. Las proteínas ingeridas están reparando las micro-roturas miofibrilares causadas por la tensión mecánica.");
        else if (balanceNeto < 0 && u.getObjetivo().equals("Perdida de Peso")) sb.append("Déficit logrado. Las leyes de la termodinámica te favorecen. Tu cuerpo ha iniciado la beta-oxidación de ácidos grasos como fuente de ATP.");
        else sb.append("El balance calórico actual está creando fricción metabólica con tu objetivo. Requiere ajuste estricto en la intensidad de las cargas.");
        return sb.toString();
    }

    private String generarAnalisisTermodinamico(double nuevoPeso, Usuario u, int pct) {
        double tmb = (10 * nuevoPeso) + (6.25 * (u.getAltura() * 100)) - (5 * u.getEdad()) + (u.getGenero().equals("Masculino") ? 5 : -161);
        double neat = tmb * 0.2; 
        double gastoEntrenamiento = 450.0 * (pct / 100.0);
        double ingesta = u.getDietaActual().getCaloriasTotales();
        double gastoTotal = tmb + neat + gastoEntrenamiento;
        double balanceNeto = ingesta - gastoTotal;
        
        StringBuilder sb = new StringBuilder();
        sb.append("📊 REPORTE METABÓLICO CELULAR\n");
        sb.append("▸ Tasa Metabólica Basal (Sobrevivencia): ").append((int)tmb).append(" Kcal\n");
        sb.append("▸ NEAT (Actividad Diaria): ").append((int)neat).append(" Kcal\n");
        sb.append("▸ Gasto por Entrenamiento: ").append((int)gastoEntrenamiento).append(" Kcal\n");
        sb.append("▸ Consumo Calórico (Dieta IA): ").append((int)ingesta).append(" Kcal\n");
        sb.append("=====================================\n");
        sb.append("🔹 BALANCE NETO: ").append((int)balanceNeto).append(" Kcal (").append(balanceNeto > 0 ? "SUPERÁVIT" : "DÉFICIT").append(")\n\n");
        
        sb.append("🧠 ANÁLISIS DE LA RED NEURONAL:\n");
        if(balanceNeto > 0 && u.getObjetivo().equals("Ganancia Muscular")) sb.append("El entorno hormonal es anabólico. Las proteínas ingeridas están reparando las micro-roturas miofibrilares causadas por la tensión mecánica.");
        else if (balanceNeto < 0 && u.getObjetivo().equals("Perdida de Peso")) sb.append("Déficit logrado. Las leyes de la termodinámica te favorecen. Tu cuerpo ha iniciado la beta-oxidación de ácidos grasos como fuente de ATP.");
        else sb.append("El balance calórico actual está creando fricción metabólica con tu objetivo. Requiere ajuste estricto en la intensidad de las cargas.");
        return sb.toString();
    }

    private String clasificarIMC(double imc) {
        if (imc < 18.5) return "Catabolismo Severo"; if (imc < 24.9) return "Anabolismo Óptimo (Fit)";
        if (imc < 29.9) return "Sobrepeso (Alerta)"; return "Obesidad (Riesgo Clínico)";
    }

    private String generarRecomendacion(String clasif, String obj, int pct, int racha, List<String> omitidos) {
        StringBuilder sb = new StringBuilder();
        if (pct == 100) sb.append("Día Impecable. Has cumplido la directiva al 100%. "); 
        else if (pct >= 50) sb.append("Rendimiento del ").append(pct).append("%. Un entrenamiento tibio no genera cambios térmicos reales. "); 
        else sb.append("DECEPCIÓN ABSOLUTA (").append(pct).append("%). Un intento patético de entrenamiento. ");
        
        if (!omitidos.isEmpty()) {
            boolean saltoPiernas = omitidos.stream().anyMatch(e -> e.toLowerCase().contains("sentadilla") || e.toLowerCase().contains("prensa") || e.toLowerCase().contains("zancada"));
            boolean saltoCardio = omitidos.stream().anyMatch(e -> e.toLowerCase().contains("cinta") || e.toLowerCase().contains("escaladora") || e.toLowerCase().contains("trote"));

            if (saltoPiernas) sb.append("\n⚠️ AVISO CRÍTICO: Has evadido los ejercicios base de tren inferior. Negarte a entrenar piernas atrofia tu producción natural de testosterona.\n");
            else if (saltoCardio && obj.equals("Perdida de Peso")) sb.append("\n⚠️ ALERTA: Omitiste el cardio. Si no sudas, no oxidas grasa. No te quejes si la balanza no baja.\n");
            else sb.append("\n⚠️ Omitiste ").append(omitidos.size()).append(" ejercicios programados.\n");
        }
        sb.append("\nEl sistema indica que tu estado actual es [").append(clasif).append("]. ").append(clasif.contains("Óptimo") ? "Posees un nivel sobresaliente." : "Ajusta la disciplina urgentemente.");
        return sb.toString();
    }

    public RutinaDiaria diseñarRutina(Usuario u, String dia) {
        if (dia.equals("Domingo")) return new RutinaDiaria(dia, "Descanso Total / Recuperación Fascial");
        double mult = (u.getImcActual() > 25) ? 1.2 : 1.0; if (u.getGenero().equals("Femenino")) mult *= 0.7; 
        
        RutinaDiaria r = new RutinaDiaria(dia, "");
        boolean esMujer = u.getGenero().equals("Femenino");
        boolean esVolumen = u.getObjetivo().equals("Ganancia Muscular");

        if (dia.equals("Lunes")) {
            r = new RutinaDiaria(dia, esMujer ? "Tren Inferior Énfasis Cuádriceps y Glúteo" : "Tren Superior Énfasis Pecho y Tríceps");
            if (esMujer) {
                r.agregarEjercicio(new EjercicioMusculacion("Sentadilla Libre", 4, 12, 20*mult, 90, "Rompe el paralelo. Espalda recta."));
                r.agregarEjercicio(new EjercicioMusculacion("Prensa de Piernas", 4, 15, 60*mult, 90, "Coloca los pies altos para mayor enfoque en glúteo."));
                r.agregarEjercicio(new EjercicioMusculacion("Hip Thrust (Puente)", 4, 12, 30*mult, 60, "Sostén 2 segundos arriba."));
                r.agregarEjercicio(new EjercicioMusculacion("Zancadas Búlgaras", 4, 10, 10*mult, 60, "Dolor puro. Baja hasta que la rodilla roce el piso."));
                r.agregarEjercicio(new EjercicioMusculacion("Curl Femoral", 4, 15, 25*mult, 45, "Controla la excéntrica."));
                r.agregarEjercicio(new EjercicioCardio("Escaladora", esVolumen ? 10 : 25, "Alta", "Quema final de glucógeno."));
            } else {
                r.agregarEjercicio(new EjercicioMusculacion("Press de Banca con Barra", 4, 8, 60*mult, 120, "Retracción escapular obligatoria."));
                r.agregarEjercicio(new EjercicioMusculacion("Press Inclinado con Mancuernas", 4, 10, 25*mult, 90, "Enfoque en el haz clavicular."));
                r.agregarEjercicio(new EjercicioMusculacion("Aperturas / Cruce Poleas", 4, 15, 15*mult, 60, "Máximo estiramiento del pectoral."));
                r.agregarEjercicio(new EjercicioMusculacion("Fondos en Paralelas (Tríceps)", 4, 10, 0, 90, "Codos pegados al torso."));
                r.agregarEjercicio(new EjercicioMusculacion("Extensión Tríceps Polea (Tirón)", 4, 15, 20*mult, 60, "Bloquea los codos, mueve solo el antebrazo."));
                r.agregarEjercicio(new EjercicioCardio("Cinta Inclinada LISS", esVolumen ? 10 : 20, "Media", "Cardio post-entreno para oxidar."));
            }
        } else if (dia.equals("Martes")) {
            r = new RutinaDiaria(dia, esMujer ? "Tren Superior (Espalda y Hombros)" : "Tren Superior Énfasis Espalda y Bíceps");
            r.agregarEjercicio(new EjercicioMusculacion("Dominadas / Jalón al Pecho", 4, 10, 35*mult, 90, "Jala pensando en los codos, no en las manos."));
            r.agregarEjercicio(new EjercicioMusculacion("Remo con Barra", 4, 10, 40*mult, 90, "Espalda paralela al piso. Tira fuerte."));
            r.agregarEjercicio(new EjercicioMusculacion("Remo con Mancuerna", 4, 12, 15*mult, 60, "Rango completo de movimiento."));
            if(esMujer) {
                r.agregarEjercicio(new EjercicioMusculacion("Press Militar Mancuernas", 4, 12, 8*mult, 60, "Empuja sobre la cabeza."));
                r.agregarEjercicio(new EjercicioMusculacion("Elevaciones Laterales", 4, 15, 5*mult, 45, "Vuela como un pájaro."));
            } else {
                r.agregarEjercicio(new EjercicioMusculacion("Curl de Bíceps Barra", 4, 10, 25*mult, 60, "Cero balanceo."));
                r.agregarEjercicio(new EjercicioMusculacion("Curl Martillo Alterno", 4, 12, 12*mult, 60, "Enfoque en el braquial."));
            }
            r.agregarEjercicio(new EjercicioCardio("Bicicleta Estática", 20, "Media", "Para lavar ácido láctico."));
        } else if (dia.equals("Miércoles")) {
            r = new RutinaDiaria(dia, "Acondicionamiento y Core (Resistencia Mental)");
            r.agregarEjercicio(new EjercicioMusculacion("Crunches Abdominales", 4, 25, 0, 45, "Contracción abdominal pura."));
            r.agregarEjercicio(new EjercicioMusculacion("Plancha Estricta", 4, 60, 0, 45, "Cuerpo recto como tabla. Aguanta."));
            r.agregarEjercicio(new EjercicioMusculacion("Elevación de Piernas", 4, 15, 0, 45, "Siéntelo en el abdomen bajo."));
            r.agregarEjercicio(new EjercicioMusculacion("Giro Ruso (Russian Twist)", 4, 20, 10*mult, 45, "Toca el piso a cada lado."));
            r.agregarEjercicio(new EjercicioCardio("Saltos Cuerda / Burpees", 15, "Alta", "Ritmo explosivo constante."));
            r.agregarEjercicio(new EjercicioCardio("Sprints HIIT en Cinta", 15, "Extrema", "20 seg a muerte, 40 seg trote."));
        } else if (dia.equals("Jueves")) {
            r = new RutinaDiaria(dia, esMujer ? "Tren Inferior Énfasis Femoral y Pantorrilla" : "Tren Inferior (Cuádriceps y Femoral)");
            r.agregarEjercicio(new EjercicioMusculacion("Peso Muerto Rumano", 4, 10, 50*mult, 90, "Tensión directa en el isquio."));
            r.agregarEjercicio(new EjercicioMusculacion("Curl Femoral Tumbado", 4, 15, 25*mult, 60, "Aprieta al subir."));
            if(!esMujer) r.agregarEjercicio(new EjercicioMusculacion("Sentadilla Frontal", 4, 10, 40*mult, 90, "Enfoque brutal en cuádriceps."));
            else r.agregarEjercicio(new EjercicioMusculacion("Prensa Pies Altos", 4, 15, 50*mult, 90, "Mayor estiramiento de isquios."));
            r.agregarEjercicio(new EjercicioMusculacion("Elevación de Pantorrilla de pie", 5, 20, 30*mult, 45, "Rebote prohibido. Pausa arriba."));
            r.agregarEjercicio(new EjercicioMusculacion("Elevación de Pantorrilla sentado", 4, 15, 40*mult, 45, "Aísla el sóleo."));
            r.agregarEjercicio(new EjercicioCardio("Elíptica", 20, "Baja", "Recuperación activa."));
        } else if (dia.equals("Viernes")) {
            r = new RutinaDiaria(dia, "Hipertrofia de Hombros y Trapecio");
            r.agregarEjercicio(new EjercicioMusculacion("Press Militar Barra", 4, 8, 35*mult, 90, "Empuje desde clavícula."));
            r.agregarEjercicio(new EjercicioMusculacion("Elevación Lateral Mancuerna", 5, 15, 8*mult, 45, "Quema absoluta del deltoides."));
            r.agregarEjercicio(new EjercicioMusculacion("Pájaros (Deltoides Posterior)", 4, 15, 10*mult, 45, "Saca pecho, inclina torso."));
            r.agregarEjercicio(new EjercicioMusculacion("Face Pull en Polea", 4, 15, 20*mult, 60, "Jala hacia tus ojos."));
            r.agregarEjercicio(new EjercicioMusculacion("Encogimiento Hombros", 4, 15, 40*mult, 60, "Toca las orejas con los trapecios."));
            r.agregarEjercicio(new EjercicioCardio("Cinta LISS", 15, "Media", "Sudor final de semana."));
        } else {
            r = new RutinaDiaria(dia, "Full Body Funcional");
            r.agregarEjercicio(new EjercicioMusculacion("Flexiones Libres", 4, 15, 0, 60, "Fuerza base."));
            r.agregarEjercicio(new EjercicioMusculacion("Dominadas o Jalón", 4, 12, 25*mult, 60, "Control de espalda."));
            r.agregarEjercicio(new EjercicioMusculacion("Zancadas Libres", 4, 20, 0, 60, "Camina hasta fallar."));
            r.agregarEjercicio(new EjercicioMusculacion("Plancha con Toque de Hombro", 4, 20, 0, 45, "Estabilidad core."));
            r.agregarEjercicio(new EjercicioMusculacion("Burpees", 4, 12, 0, 60, "Sube pulsaciones."));
            r.agregarEjercicio(new EjercicioCardio("Remo Ergómetro", 15, "Alta", "Finisher letal."));
        }
        return r;
    }
}