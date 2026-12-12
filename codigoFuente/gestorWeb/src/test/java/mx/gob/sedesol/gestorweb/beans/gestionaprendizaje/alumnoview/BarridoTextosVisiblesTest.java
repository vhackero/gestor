package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertTrue;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioCargaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MotivoDecisionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ResultadoSimulacionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EvaluacionCargaAcademicaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EvaluacionCargaMaximaCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.SupuestoAvanceCondicionadoV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.planesyprogramas.FichaDescProgramaDTO;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.ReglaAvanceCondicionadoRn612;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.ReglaOptativasRn711;
import mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.ExpedienteAlumnoBean;
import mx.gob.sedesol.gestorweb.commons.dto.MallaDiagramaNodoDTO;

/**
 * Barrido de redacción (liberación sin R4/R6). Recorre los textos visibles que generan
 * el Asistente (getters enlazados en la vista, por fila y por alternativa; detalle
 * normativo, acción, riesgo, motivos y mensajes de validación de las reglas reales),
 * el panel del Mapa y el Hub, para tres perfiles: RN 6.4 (forma de QA-F), RN 6.1
 * condicionado (forma de REG-06-02) y regular (forma de AV-01-01), en vista estudiante
 * y gestor. Falla con: códigos técnicos, mensajes genéricos conocidos, concordancia de
 * número, listas con más de una "y", cifra pegada a "UD", palabras sin acento y, en
 * vista gestor, segunda persona (excepto el Mensaje sugerido, dirigido al estudiante).
 */
public class BarridoTextosVisiblesTest {

    private static final String ADJ = "pendiente|reprobada|ofertada|acreditada|bloqueada|disponible|seleccionada|inscrita"
            + "|prioritaria|optativa|obligatoria|condicionada|habilitada|restringida|recomendada|nueva";
    private static final Map<String, Pattern> REGLAS = new LinkedHashMap<String, Pattern>();
    static {
        REGLAS.put("código técnico", Pattern.compile("\\b[A-Z][A-Z0-9]*_[A-Z0-9_]+\\b|criterio=|MOTIVO_"));
        REGLAS.put("mensaje genérico", Pattern.compile("revisa su detalle en el mapa curricular|Restricción curricular:"
                + "|debe revisarse|deben revisarse|Clave no disponible|Revisar a detalle cada unidad"));
        REGLAS.put("concordancia", Pattern.compile("\\b1 UD (?:" + ADJ + ")s\\b|(?<!de )\\b(?:[02-9]|\\d{2,}) UD (?:" + ADJ
                + ")\\b(?!s)|\\b1 unidades\\b|\\b1 UD[^.;,]{0,30}\\bestán\\b|(?<!de )\\b(?:[2-9]|\\d{2,}) UD[^.;,]{0,30}\\bestá\\b"));
        REGLAS.put("lista", Pattern.compile("\\b[A-Z0-9]{4,} y [A-Z0-9]{4,} y |, y "));
        REGLAS.put("cifra y UD", Pattern.compile("\\d-?UD\\b"));
        REGLAS.put("acento", Pattern.compile("(?i)\\b(acad[e]mic[ao]s?|situacion|inscripcion|regularizacion|seriacion"
                + "|evaluacion|validacion|informacion|accion|didactica[s]?|creditos?|unicamente|minima|maxima|numero)\\b"));
    }
    private static final Pattern SEGUNDA_PERSONA = Pattern.compile("(?i)\\b(tu|tus|te|ti|contigo|puedes|debes|tienes|presentas"
            + "|incluyes|seleccionaste|acredites|acreditas|regularízate|regularizarte|inclúyela|inclúyelas|inclúyelo"
            + "|considérala|inscríbela|retírala|cubriste|necesitas|podrías|estás)\\b");

    private final List<String> hallazgos = new ArrayList<String>();
    private int textosRevisados;

    @Test
    public void textosVisiblesCumplenLasReglasDeRedaccionEnLosTresPerfiles() throws Exception {
        Set<String> enlazados = tokensVista("WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml");
        for (String perfil : Arrays.asList("RN64", "RN61", "REGULAR")) {
            for (boolean gestor : new boolean[] { false, true }) {
                String vista = perfil + (gestor ? "/gestor" : "/estudiante");
                TablaCurricularAsistidaBean bean = asistente(perfil, gestor);
                barrerAsistente(vista, bean, enlazados, gestor);
                barrerMapa(vista, gestor);
            }
            barrerHub(perfil);
        }
        assertTrue(textosRevisados > 150, "cobertura insuficiente: " + textosRevisados);
        assertTrue(hallazgos.isEmpty(), hallazgos.size() + " textos incumplen:\n" + String.join("\n", hallazgos));
    }

    // ---------------------------------------------------------------- revisión

    private void revisar(String fuente, Object valor, boolean gestor) {
        if (valor == null) return;
        if (valor instanceof Collection) {
            for (Object item : (Collection<?>) valor) revisar(fuente, item, gestor);
            return;
        }
        if (valor instanceof TablaCurricularAsistidaBean.ResumenResultadoSimulacionDTO) {
            TablaCurricularAsistidaBean.ResumenResultadoSimulacionDTO r = (TablaCurricularAsistidaBean.ResumenResultadoSimulacionDTO) valor;
            revisar(fuente + ".titulo", r.getTitulo(), gestor);
            revisar(fuente + ".texto", r.getTextoVisible(), gestor);
            return;
        }
        if (!(valor instanceof String)) return;
        String texto = ((String) valor).trim();
        if (texto.isEmpty()) return;
        textosRevisados++;
        for (Map.Entry<String, Pattern> regla : REGLAS.entrySet()) {
            Matcher m = regla.getValue().matcher(texto);
            if (m.find()) hallazgos.add(regla.getKey() + " «" + m.group() + "» en " + fuente + ": " + texto);
        }
        if (gestor && !fuente.contains("MensajeSugerido")) {
            Matcher m = SEGUNDA_PERSONA.matcher(texto);
            if (m.find()) hallazgos.add("segunda persona «" + m.group() + "» en " + fuente + ": " + texto);
        }
    }

    private void barrerAsistente(String vista, TablaCurricularAsistidaBean bean, Set<String> enlazados, boolean gestor)
            throws Exception {
        List<TablaCurricularAsistidaBean.FilaAsistidaDTO> filas = new ArrayList<TablaCurricularAsistidaBean.FilaAsistidaDTO>();
        for (TablaCurricularAsistidaBean.SemestreAsistidoDTO s : bean.getSemestres()) filas.addAll(s.getFilas());
        AsistenteInscripcionContextoDTO contexto = (AsistenteInscripcionContextoDTO) leer(bean, "contexto");
        for (Method m : TablaCurricularAsistidaBean.class.getMethods()) {
            if (m.getDeclaringClass() == Object.class || Modifier.isStatic(m.getModifiers())) continue;
            String nombre = m.getName();
            if (!nombre.startsWith("get") || nombre.contains("MensajeSugerido") || nombre.startsWith("getClase")
                    || nombre.startsWith("getDataBuild") || !enlazado(nombre, enlazados)) continue;
            Class<?> r = m.getReturnType();
            if (r != String.class && !Collection.class.isAssignableFrom(r)) continue;
            if (m.getParameterCount() == 0) {
                revisar(vista + " " + nombre, invocar(bean, m), gestor);
            } else if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == TablaCurricularAsistidaBean.FilaAsistidaDTO.class) {
                for (TablaCurricularAsistidaBean.FilaAsistidaDTO f : filas)
                    revisar(vista + " " + nombre + "(" + f.getClave() + ")", invocar(bean, m, f), gestor);
            } else if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == EscenarioCargaDTO.class
                    && contexto.getEscenarios() != null) {
                for (EscenarioCargaDTO e : contexto.getEscenarios())
                    revisar(vista + " " + nombre + "(" + e.getTipoEscenario() + ")", invocar(bean, m, e), gestor);
            }
        }
        for (TablaCurricularAsistidaBean.FilaAsistidaDTO f : filas) {
            String fuente = vista + " fila " + f.getClave();
            revisar(fuente + " detalle normativo", bean.getMotivoPrincipalVisible(f), gestor);
            String accion = bean.getAccionSugeridaVisible(f);
            revisar(fuente + " acción", gestor ? bean.adaptarAccionSugeridaGestor(accion) : accion, gestor);
            revisar(fuente + " riesgo", bean.getRiesgoVisible(f), gestor);
            for (TablaCurricularAsistidaBean.MotivoVisualDTO mv : f.getMotivos()) {
                revisar(fuente + " motivo", bean.textoVisible(mv.getMensajeCorto()), gestor);
                revisar(fuente + " motivo", bean.textoVisible(mv.getMensajeDetallado()), gestor);
            }
        }
        // Asistente virtual: respuestas de cada acción (estudiante y gestor), salvo el Mensaje sugerido.
        for (String accion : Arrays.asList("¿Qué debo elegir?", "Validar seriación", "Simular carga", "Confirmar selección",
                "Preparar próximo período", "Resumen técnico", "Regla aplicada", "Paquete de evidencia")) {
            try {
                bean.seleccionarAccionPanel(accion);
                revisar(vista + " Asistente virtual «" + accion + "»", bean.getRespuestaAccionPanel(), gestor);
            } catch (RuntimeException e) {
                hallazgos.add("error al construir «" + accion + "» en " + vista + ": " + e);
            }
        }
        // Mensajes de validación de las reglas reales (RN 6.1.2, RN 7.1) y de carga.
        ResultadoSimulacionDTO resultado = new ResultadoSimulacionDTO();
        resultado.setValida(Boolean.FALSE);
        resultado.setEvaluacionCurricularV2((ResultadoEvaluacionCurricularV2DTO) leer(bean, "resultadoEvaluacionV2"));
        List<Long> ids = new ArrayList<Long>();
        for (UnidadDecisionInscripcionDTO u : contexto.getUnidades()) if (!"DESOCIOL".equals(u.getClave())) ids.add(u.getUdId());
        resultado.setUnidadesSeleccionadas(ids);
        ReglaAvanceCondicionadoRn612.validar(contexto, ids, resultado);
        ReglaOptativasRn711.validar(contexto, contexto.getUnidades(), resultado);
        resultado.getMotivos().add(new MotivoDecisionDTO("RN_4_2", "ALTA", "Carga máxima excedida",
                "Seleccionaste 7 UD; el máximo con situación irregular es 6 (RN 4.2).", null, Boolean.TRUE));
        bean.setResultadoSimulacion(resultado);
        revisar(vista + " validación", bean.getRestriccionesResultadoSimulacion(), gestor);
        revisar(vista + " validación", bean.getRegularizacionesResultadoSimulacion(), gestor);
        revisar(vista + " validación encabezado", bean.getEncabezadoResultadoSimulacion(), gestor);
        bean.setResultadoSimulacion(null);
    }

    private void barrerMapa(String vista, boolean gestor) throws Exception {
        MallaCurricularAlumnoBean mapa = Mockito.mock(MallaCurricularAlumnoBean.class, Mockito.CALLS_REAL_METHODS);
        asignar(MallaCurricularAlumnoBean.class, mapa, "vistaGestor", Boolean.valueOf(gestor));
        asignar(MallaCurricularAlumnoBean.class, mapa, "decisionesV2PorPrograma", new HashMap<Long, DecisionUnidadCurricularV2DTO>());
        Map<Integer, MallaDiagramaNodoDTO> nodos = new HashMap<Integer, MallaDiagramaNodoDTO>();
        nodos.put(Integer.valueOf(563), nodo("No inscrita", false));
        asignar(MallaCurricularAlumnoBean.class, mapa, "nodosProgramaDetalle", nodos);
        Map<Integer, FichaDescProgramaDTO> fichas = new HashMap<Integer, FichaDescProgramaDTO>();
        fichas.put(Integer.valueOf(563), ficha(563, "GISTIT02", "Seminario de titulación 02"));
        asignar(MallaCurricularAlumnoBean.class, mapa, "fichasProgramaDetalle", fichas);
        FichaDescProgramaDTO programa = ficha(565, "GISTIT03", "Seminario de titulación 03");
        FichaDescProgramaDTO soloId = new FichaDescProgramaDTO();
        soloId.setIdPrograma(Integer.valueOf(563));
        programa.setProgramaAntecedente(soloId);
        UnidadDecisionInscripcionDTO ofertada = new UnidadDecisionInscripcionDTO();
        ofertada.setOfertada(Boolean.TRUE);
        for (String estatus : Arrays.asList("No inscrita", "No acreditada", "Aprobada", "En curso", "Baja")) {
            for (boolean bloqueada : new boolean[] { false, true }) {
                MallaDiagramaNodoDTO nodo = nodo(estatus, bloqueada);
                for (String metodo : Arrays.asList("construirSituacionDetalle", "construirRecomendacionDetalle", "construirImpactoDetalle")) {
                    revisar(vista + " Mapa " + metodo + "(" + estatus + ")", invocarPrivado(mapa, metodo, nodo, programa, ofertada), gestor);
                    revisar(vista + " Mapa " + metodo + "(" + estatus + ")", invocarPrivado(mapa, metodo, nodo, programa, null), gestor);
                }
            }
        }
    }

    private void barrerHub(String perfil) throws Exception {
        ExpedienteAlumnoBean hub = Mockito.mock(ExpedienteAlumnoBean.class, Mockito.CALLS_REAL_METHODS);
        asignar(ExpedienteAlumnoBean.class, hub, "resumenOrientacionCurricularV2", resultadoV2(perfil));
        // El Hub es la vista del gestor: siempre en tercera persona.
        revisar(perfil + "/Hub temas", invocar(hub, ExpedienteAlumnoBean.class.getMethod("getTemasOrientacionCurricularV2")), true);
    }

    // ---------------------------------------------------------------- perfiles

    private TablaCurricularAsistidaBean asistente(String perfil, boolean gestor) throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        ResultadoEvaluacionCurricularV2DTO v2 = resultadoV2(perfil);
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        List<UnidadDecisionInscripcionDTO> unidades = new ArrayList<UnidadDecisionInscripcionDTO>();
        Map<Long, DecisionUnidadCurricularV2DTO> decisiones = new HashMap<Long, DecisionUnidadCurricularV2DTO>();
        if ("RN64".equals(perfil)) {
            contexto.setRestriccionCuatroOMasReprobadas(Boolean.TRUE);
            agregar(unidades, decisiones, v2, 156L, "BAIDOCUM", "Optativa", 3, 1, "NO_ACREDITADA", "Regularización (reprobada)", true,
                    CodigoMotivoCurricularV2.REPROBACION_ACUMULADA);
            agregar(unidades, decisiones, v2, 418L, "BAIDOCUM", "Optativa", 3, 2, "NO_INSCRITA", "BAJA", false, null);
            agregar(unidades, decisiones, v2, 131L, "CFPLLPEI", "Obligatoria", 3, 1, "NO_INSCRITA", "Pendiente (nunca inscrita)", true,
                    CodigoMotivoCurricularV2.RUTA_REGULARIZACION_NUNCA_INSCRITA);
            agregar(unidades, decisiones, v2, 132L, "CFSINPDE", "Obligatoria", 3, 1, "NO_INSCRITA", "Pendiente (nunca inscrita)", true,
                    CodigoMotivoCurricularV2.RUTA_REGULARIZACION_NUNCA_INSCRITA);
            agregar(unidades, decisiones, v2, 217L, "CFPRESUP", "Obligatoria", 5, 1, "NO_INSCRITA", "BAJA", false,
                    CodigoMotivoCurricularV2.REZAGO_SEVERO_SOLO_REGULARIZACION);
            decisiones.get(Long.valueOf(156L)).setPrioritaria(Boolean.TRUE);
        } else if ("RN61".equals(perfil)) {
            agregar(unidades, decisiones, v2, 1L, "PRINVEST", "Optativa", 1, 1, "NO_ACREDITADA", "Regularización (reprobada)", true,
                    CodigoMotivoCurricularV2.REPROBACION_ACUMULADA);
            String[] tercero = { "DEDEPFAM", "DESOCIOL", "DEDEFBAN", "DEECONOM" };
            for (int i = 0; i < tercero.length; i++) {
                agregar(unidades, decisiones, v2, 2L + i, tercero[i], "Obligatoria", 3, 1 + i / 2, "NO_INSCRITA", "Semestre de referencia",
                        true, null);
                v2.getEvaluacionCargaAcademica().getObligatoriasPendientesRn611().add(Long.valueOf(2L + i));
            }
            agregar(unidades, decisiones, v2, 8L, "BAICAMPO", "Optativa", 3, 1, "NO_INSCRITA", "BAJA", false, null);
            agregar(unidades, decisiones, v2, 9L, "BAIDOCUM", "Optativa", 3, 1, "NO_INSCRITA", "BAJA", false, null);
            agregar(unidades, decisiones, v2, 50L, "DEDEAUTO", "Obligatoria", 5, 1, "NO_INSCRITA", "BAJA", false, null);
            agregar(unidades, decisiones, v2, 51L, "DEINMPDH", "Obligatoria", 5, 2, "NO_INSCRITA", "BAJA", false, null);
            decisiones.get(Long.valueOf(1L)).setPrioritaria(Boolean.TRUE);
        } else {
            String[] quinto = { "EMALGEBR", "EMARITME", "EMCALCUL", "EMGEOMET" };
            for (int i = 0; i < quinto.length; i++)
                agregar(unidades, decisiones, v2, 20L + i, quinto[i], "Obligatoria", 5, 1 + i / 2, "NO_INSCRITA", "Semestre de referencia",
                        true, null);
            agregar(unidades, decisiones, v2, 30L, "BAICAMPO", "Optativa", 3, 1, "NO_INSCRITA", "BAJA", false, null);
            // Requisito de optativas cubierto (como AV-01-01): el servicio marca BAICAMPO "OPCIONAL".
            unidades.get(unidades.size() - 1).setEstatusPeriodo("OPCIONAL");
        }
        contexto.setUnidades(unidades);
        contexto.setUnidadesMapaPlan(unidades);
        contexto.setCargaMaxima(Integer.valueOf("REGULAR".equals(perfil) ? 8 : 6));
        contexto.setEstadoOperativoSimulador("INSCRIPCION_REINSCRIPCION_OPERATIVA");
        contexto.setPeriodoActivo("2027-1");
        contexto.setSemestreAInscribir(v2.getSemestreReferencia());
        contexto.getReglasActivas().add("RN-4.2 d: semestre de referencia=" + v2.getSemestreReferencia() + " (criterio=REFERENCIA_6_9)");
        EscenarioCargaDTO escenario = new EscenarioCargaDTO();
        escenario.setTipoEscenario("MAXIMO");
        List<Long> ids = new ArrayList<Long>();
        for (UnidadDecisionInscripcionDTO u : unidades) ids.add(u.getUdId());
        escenario.setUnidadesIds(ids);
        contexto.setEscenarios(new ArrayList<EscenarioCargaDTO>(Arrays.asList(escenario)));
        asignar(TablaCurricularAsistidaBean.class, bean, "contexto", contexto);
        asignar(TablaCurricularAsistidaBean.class, bean, "resultadoEvaluacionV2", v2);
        asignar(TablaCurricularAsistidaBean.class, bean, "decisionesV2PorPrograma", decisiones);
        asignar(TablaCurricularAsistidaBean.class, bean, "vistaGestor", Boolean.valueOf(gestor));
        asignar(TablaCurricularAsistidaBean.class, bean, "semestres", new ArrayList<TablaCurricularAsistidaBean.SemestreAsistidoDTO>());
        asignar(TablaCurricularAsistidaBean.class, bean, "condicionesRn61Proyeccion", new HashMap<String, String>());
        invocarPrivado(bean, "construirSemestres");
        invocarPrivado(bean, "aplicarCondicionRn61Simulador");
        invocarPrivado(bean, "ajustarProyeccionRn61");
        return bean;
    }

    private ResultadoEvaluacionCurricularV2DTO resultadoV2(String perfil) {
        ResultadoEvaluacionCurricularV2DTO v2 = new ResultadoEvaluacionCurricularV2DTO();
        boolean rn64 = "RN64".equals(perfil);
        boolean regular = "REGULAR".equals(perfil);
        v2.setAdeudosVigentes(Integer.valueOf(rn64 ? 4 : regular ? 0 : 1));
        v2.setSemestreReferencia(Integer.valueOf(rn64 || regular ? 5 : 3));
        v2.setSituacionAcademicaCalculada(regular ? "REGULAR" : "IRREGULAR");
        v2.setCreditosAcreditados(Integer.valueOf(116));
        v2.setCreditosTotalesPlan(Integer.valueOf(390));
        EvaluacionCargaMaximaCurricularV2DTO maxima = new EvaluacionCargaMaximaCurricularV2DTO();
        maxima.setCargaMaximaNormativa(Integer.valueOf(regular ? 8 : 6));
        v2.setEvaluacionCargaMaxima(maxima);
        EvaluacionCargaAcademicaV2DTO control = new EvaluacionCargaAcademicaV2DTO();
        control.setAplicaCtr01(Boolean.valueOf(!regular));
        control.setAplicaRn64(Boolean.valueOf(rn64));
        control.setAccesoOrdinarioQuinto(Boolean.valueOf(regular));
        if ("RN61".equals(perfil)) {
            control.setRequiereEvaluacionAvanceCondicionado(Boolean.TRUE);
            SupuestoAvanceCondicionadoV2DTO s1 = new SupuestoAvanceCondicionadoV2DTO();
            s1.setCausa("RN_5_1_REUTILIZADO");
            SupuestoAvanceCondicionadoV2DTO s2 = new SupuestoAvanceCondicionadoV2DTO();
            s2.setCausa("PENDIENTE_BASE_RN611");
            control.getSupuestosAvanceTipificados().add(s1);
            control.getSupuestosAvanceTipificados().add(s2);
        }
        v2.setEvaluacionCargaAcademica(control);
        if (rn64) v2.getRestricciones().add(CodigoMotivoCurricularV2.REZAGO_SEVERO_SOLO_REGULARIZACION);
        return v2;
    }

    private void agregar(List<UnidadDecisionInscripcionDTO> unidades, Map<Long, DecisionUnidadCurricularV2DTO> decisiones,
            ResultadoEvaluacionCurricularV2DTO v2, long id, String clave, String tipo, int semestre, int bloque, String estatus,
            String prioridad, boolean preseleccionada, CodigoMotivoCurricularV2 motivo) {
        UnidadDecisionInscripcionDTO u = new UnidadDecisionInscripcionDTO();
        u.setUdId(Long.valueOf(id));
        u.setClave(clave);
        u.setNombre("Unidad " + clave.toLowerCase());
        u.setTipoUd(tipo);
        u.setSemestre(Integer.valueOf(semestre));
        u.setBloque(Integer.valueOf(bloque));
        u.setEstatusHistorico(estatus);
        u.setEstatusPeriodo("RECOMENDADA");
        u.setOfertada(Boolean.TRUE);
        u.setSeleccionable(Boolean.TRUE);
        u.setPrioridad(prioridad);
        u.setPreseleccionada(Boolean.valueOf(preseleccionada));
        u.setOrdenPreseleccion(preseleccionada ? Integer.valueOf((int) id) : null);
        u.setDesmarcable(Boolean.TRUE);
        u.setCreditos(Integer.valueOf(8));
        unidades.add(u);
        DecisionUnidadCurricularV2DTO d = new DecisionUnidadCurricularV2DTO();
        d.setIdPrograma(Long.valueOf(id));
        d.setClave(clave);
        d.setSemestre(Integer.valueOf(semestre));
        d.setHabilitada(Boolean.valueOf(motivo != CodigoMotivoCurricularV2.REZAGO_SEVERO_SOLO_REGULARIZACION));
        if (motivo != null) d.getMotivos().add(motivo);
        if (motivo == CodigoMotivoCurricularV2.REPROBACION_ACUMULADA) d.setReprobaciones(Integer.valueOf(1));
        decisiones.put(Long.valueOf(id), d);
        v2.getDecisiones().add(d);
    }

    // ---------------------------------------------------------------- utilidades

    /** Identificadores usados en expresiones EL de la vista: solo se barren getters enlazados. */
    private Set<String> tokensVista(String ruta) throws Exception {
        Set<String> tokens = new HashSet<String>();
        String xhtml = new String(Files.readAllBytes(new File(ruta).toPath()), StandardCharsets.UTF_8);
        Matcher el = Pattern.compile("#\\{([^}]*)\\}").matcher(xhtml);
        while (el.find()) {
            Matcher t = Pattern.compile("[A-Za-z_]\\w*").matcher(el.group(1));
            while (t.find()) tokens.add(t.group());
        }
        return tokens;
    }

    private boolean enlazado(String metodo, Set<String> tokens) {
        String base = metodo.substring(3);
        return tokens.contains(metodo) || tokens.contains(Character.toLowerCase(base.charAt(0)) + base.substring(1));
    }

    private Object invocar(Object bean, Method m, Object... args) {
        try {
            return m.invoke(bean, args);
        } catch (Exception e) {
            return null;
        }
    }

    private Object invocarPrivado(Object bean, String nombre, Object... args) throws Exception {
        for (Class<?> c = bean.getClass(); c != null; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (m.getName().equals(nombre) && m.getParameterCount() == args.length) {
                    m.setAccessible(true);
                    return m.invoke(bean, args);
                }
            }
        }
        throw new NoSuchMethodException(nombre);
    }

    private Object leer(Object bean, String campo) throws Exception {
        Field field = TablaCurricularAsistidaBean.class.getDeclaredField(campo);
        field.setAccessible(true);
        return field.get(bean);
    }

    private void asignar(Class<?> tipo, Object bean, String campo, Object valor) throws Exception {
        Field field = tipo.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }

    private MallaDiagramaNodoDTO nodo(String estatus, boolean bloqueada) {
        MallaDiagramaNodoDTO nodo = new MallaDiagramaNodoDTO();
        nodo.setEstatus(estatus);
        nodo.setBloqueada(bloqueada);
        return nodo;
    }

    private FichaDescProgramaDTO ficha(int id, String clave, String nombre) {
        FichaDescProgramaDTO ficha = new FichaDescProgramaDTO();
        ficha.setIdPrograma(Integer.valueOf(id));
        ficha.setCvePrograma(clave);
        ficha.setNombreTentativo(nombre);
        return ficha;
    }
}
