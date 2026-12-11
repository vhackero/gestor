package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;

import org.mockito.Mockito;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.SustitucionOptativaAdicionalDTO;
import mx.gob.sedesol.basegestor.commons.dto.planesyprogramas.FichaDescProgramaDTO;
import mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.ExpedienteAcademicoBean;
import mx.gob.sedesol.gestorweb.commons.dto.MallaDiagramaNodoDTO;
import mx.gob.sedesol.gestorweb.commons.dto.UsuarioSessionDTO;

/** Cobertura de textos y protecciones de la vista gestor del bloque 11-D bis. */
public class VistaGestorBloque11DBisTest {

    @Test
    public void presentaLiteralesAprobadosParaSituacionProyeccionYResumenGestor() throws Exception {
        TablaCurricularAsistidaBean bean = crearBeanGestorRegular();

        assertEquals(bean.getTextoAlertaSituacionAcademica(),
                "El estudiante mantiene una situación académica regular y puede dar continuidad a su trayectoria conforme a las unidades didácticas disponibles.");
        assertEquals(bean.getEncabezadoSituacionAcademica(), "");
        assertEquals(bean.getTituloContinuidadRiesgo(), "Aspectos clave para la continuidad de su trayectoria");
        assertEquals(bean.getFactoresAtencionRiesgo().get(0),
                "Si el estudiante mantiene su condición regular tendrá la oportunidad de inscribir la totalidad de unidades didácticas correspondientes a su semestre en el periodo de inscripción activo.");
        assertEquals(bean.getAspectosContinuidadRiesgo().get(0),
                "Acreditar las unidades didácticas registradas en este periodo le permitirá mantener su trayectoria académica sin restricciones para los siguientes años académicos.");
        assertEquals(bean.getAspectosContinuidadRiesgo().get(1),
                "Concluir satisfactoriamente su carga del periodo activo asegura el cumplimiento en tiempo y forma de los créditos acumulados de su Programa educativo.");
        assertEquals(bean.getSubtituloProyeccion(),
                "Esta vista funciona para comparar las propuestas de carga académica que tiene el estudiante de acuerdo con su trayectoria.");
        // Barrido (e): sin RN 6.4 no se muestra la nota hipotética de 4 o más reprobadas.
        org.testng.Assert.assertNull(bean.getNotaComunProyeccion());
        assertEquals(invocarResumenDiagnostico(bean),
                "El estudiante conserva una situación académica regular sin unidades didácticas pendientes. El objetivo es orientar la selección de la carga del siguiente periodo para dar continuidad a su trayectoria académica.");
    }

    @Test
    public void conservaEstudianteYUsaTerceraPersonaEnSustitucionesGestor() throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        SustitucionOptativaAdicionalDTO sustitucion = new SustitucionOptativaAdicionalDTO();
        sustitucion.setClaveOriginal("OP-01");
        sustitucion.setClaveActual("OP-02");
        contexto.getSustitucionesOptativasAdicionales().add(sustitucion);
        bean.setContexto(contexto);

        assertTrue(bean.getMensajeSustitucionesOptativasAdicionalesPrioritarias().startsWith("Tus sustituciones"));
        establecerVistaGestor(bean, true);
        assertTrue(bean.getMensajeSustitucionesOptativasAdicionalesPrioritarias()
                .startsWith("Las sustituciones de optativas adicionales se consultan en el historial del estudiante"));
    }

    @Test
    public void panelMapaGestorCubreEstadosYNoConservaSegundaPersona() throws Exception {
        MallaCurricularAlumnoBean bean = Mockito.mock(MallaCurricularAlumnoBean.class, Mockito.CALLS_REAL_METHODS);
        establecerCampo(bean, "vistaGestor", Boolean.TRUE);

        MallaDiagramaNodoDTO porCursar = nodo("No inscrita");
        MallaDiagramaNodoDTO acreditada = nodo("Aprobada");
        MallaDiagramaNodoDTO recursando = nodo("No acreditada");
        recursando.setEstatusVisual("Recursando");
        MallaDiagramaNodoDTO noAcreditada = nodo("No acreditada");
        MallaDiagramaNodoDTO conAntecedente = nodo("No inscrita");
        conAntecedente.setBloqueada(true);
        conAntecedente.setDependenciaTooltip("Antecedente: OB-01 – Fundamentos");

        for (MallaDiagramaNodoDTO nodo : Arrays.asList(porCursar, acreditada, recursando, noAcreditada, conAntecedente)) {
            String situacion = invocarDetalle(bean, "construirSituacionDetalle", nodo);
            String recomendacion = invocarDetalle(bean, "construirRecomendacionDetalle", nodo);
            String impacto = invocarDetalle(bean, "construirImpactoDetalle", nodo);
            assertFalse(contieneSegundaPersona(situacion));
            assertFalse(contieneSegundaPersona(recomendacion));
            assertFalse(contieneSegundaPersona(impacto));
        }
        assertEquals(bean.getMensajePanelContextual(),
                "Se consulta el detalle contextual de cada unidad didáctica para identificar su situación académica, la recomendación asociada y su impacto en la trayectoria del estudiante.");
        // Barrido de redacción: sin el texto genérico "Revisar a detalle…" cuando se conoce la causa.
        assertTrue(invocarDetalle(bean, "construirRecomendacionDetalle", conAntecedente)
                .startsWith("Puede inscribirse cuando tenga oferta"));
    }

    @Test
    public void panelMapaUsaSoloAntecedenteDirectoYNoDuplicaTextoGenerico() throws Exception {
        MallaCurricularAlumnoBean bean = Mockito.mock(MallaCurricularAlumnoBean.class, Mockito.CALLS_REAL_METHODS);
        MallaDiagramaNodoDTO porCursar = nodo("No inscrita");
        FichaDescProgramaDTO sinAntecedente = ficha(551, "GISTIT01", "Seminario de titulación 01");
        FichaDescProgramaDTO antecedente = ficha(551, "GISTIT01", "Seminario de titulación 01");
        FichaDescProgramaDTO actual = ficha(572, "GISTIT02", "Seminario de titulación 02");
        actual.setProgramaAntecedente(antecedente);

        HashMap<Integer, MallaDiagramaNodoDTO> nodos = new HashMap<Integer, MallaDiagramaNodoDTO>();
        nodos.put(551, nodo("No inscrita"));
        establecerCampo(bean, "nodosProgramaDetalle", nodos);

        String recomendacion = invocarDetalle(bean, "construirRecomendacionDetalle", porCursar, actual);
        assertTrue(recomendacion.contains("GISTIT01 – Seminario de titulación 01"));
        assertFalse(recomendacion.contains("antecedente la unidad didáctica antecedente"));
        assertEquals(invocarDetalle(bean, "construirImpactoDetalle", porCursar, actual),
                "Acreditar esta unidad didáctica en su momento te permitirá continuar avanzando en la secuencia prevista para tu programa educativo.");

        nodos.put(551, nodo("Aprobada"));
        assertTrue(invocarDetalle(bean, "construirRecomendacionDetalle", porCursar, actual)
                .startsWith("Podrás inscribirla cuando tenga oferta"));
        assertTrue(invocarDetalle(bean, "construirRecomendacionDetalle", porCursar, sinAntecedente)
                .startsWith("Podrás inscribirla cuando tenga oferta"));
    }

    @Test
    public void plantillasCorrigenEtiquetasNavegacionYFiltroHistorial() throws Exception {
        String hub = leer("WebContent/views/private/gestionAprendizaje/HubTrayectoriaEstudiante.xhtml");
        String historial = leer("WebContent/views/private/gestionAprendizaje/alumnoView/constancias.xhtml");
        String historialGestor = leer("WebContent/views/private/gestionAprendizaje/alumnoView/constanciasAdmin.xhtml");
        String asistente = leer("WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml");
        String mapa = leer("WebContent/views/private/gestionAprendizaje/alumnoView/mallaCurricularAlumno.xhtml");

        assertTrue(hub.contains("text-transform: none;"));
        assertTrue(historial.contains(".ui-datatable .ui-inputfield.historial-filter-input"));
        assertTrue(historialGestor.contains(".ui-datatable .ui-inputfield.historial-filter-input"));
        assertTrue(historial.contains("Volver a situación del estudiante"));
        assertTrue(historialGestor.contains("Volver a situación del estudiante"));
        assertTrue(asistente.contains("Volver a situación del estudiante"));
        assertTrue(mapa.contains("Volver a situación del estudiante"));
        assertTrue(asistente.contains("<div class=\"hub-return-actions\">"));
        assertTrue(mapa.contains("<div class=\"hub-return-actions\">"));
        assertTrue(asistente.contains("btn btn-default hub-return-button"));
        assertTrue(mapa.contains("btn btn-default hub-return-button"));
    }

    @Test
    public void historialFijaPuntoDecimalYConservaCabeceraGestor() throws Exception {
        String admin = leer("WebContent/views/private/gestionAprendizaje/alumnoView/constanciasAdmin.xhtml");
        String estudiante = leer("WebContent/views/private/gestionAprendizaje/alumnoView/constancias.xhtml");
		assertTrue(admin.contains("<f:convertNumber pattern=\"#0.00\" locale=\"en_US\" />"));
		assertTrue(estudiante.contains("<f:convertNumber pattern=\"#0.00\" locale=\"en_US\" />"));
        assertTrue(admin.contains("Estatus académico"));
        assertTrue(admin.contains("Buscar por clave o nombre de unidad didáctica"));
        assertTrue(admin.contains("Asistente de inscripción y orientación educativa"));

        Locale anterior = Locale.getDefault();
        try {
            Locale.setDefault(new Locale("es", "ES"));
            assertEquals(String.format(Locale.forLanguageTag("es-MX"), "%.2f", 82.69d), "82.69");
        } finally {
            Locale.setDefault(anterior);
        }
    }

    @Test
    public void accesoAEstudiantesExigePerfilAdministradorEnMenuYRutaServidor() {
        ExpedienteAcademicoBean bean = Mockito.mock(ExpedienteAcademicoBean.class, Mockito.CALLS_REAL_METHODS);
        UsuarioSessionDTO gestor = new UsuarioSessionDTO();
        gestor.setRoles(Arrays.asList(new SimpleGrantedAuthority("ROLE_GESTOR")));
        Mockito.doReturn(gestor).when(bean).getUsuarioEnSession();
        assertFalse(bean.puedeConsultarEstudiantes());

        UsuarioSessionDTO administrador = new UsuarioSessionDTO();
        administrador.setListaPermisos(new HashMap<String, String>(Collections.singletonMap("ADMIN", "ADMIN")));
        Mockito.doReturn(administrador).when(bean).getUsuarioEnSession();
        assertTrue(bean.puedeConsultarEstudiantes());
    }

    private TablaCurricularAsistidaBean crearBeanGestorRegular() throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setSituacionAcademicaPeriodo("REGULAR");
        contexto.setPeriodoActivo("2027-1");
        bean.setContexto(contexto);
        establecerVistaGestor(bean, true);
        return bean;
    }

    private String invocarResumenDiagnostico(TablaCurricularAsistidaBean bean) throws Exception {
        Method metodo = TablaCurricularAsistidaBean.class.getDeclaredMethod("getResumenDiagnosticoAsistenteVirtual");
        metodo.setAccessible(true);
        return (String) metodo.invoke(bean);
    }

    private String invocarDetalle(MallaCurricularAlumnoBean bean, String nombre, MallaDiagramaNodoDTO nodo)
            throws Exception {
		return invocarDetalle(bean, nombre, nodo, null);
	}

	private String invocarDetalle(MallaCurricularAlumnoBean bean, String nombre, MallaDiagramaNodoDTO nodo,
			FichaDescProgramaDTO programa) throws Exception {
        Method metodo = MallaCurricularAlumnoBean.class.getDeclaredMethod(nombre, MallaDiagramaNodoDTO.class,
                FichaDescProgramaDTO.class,
                mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO.class);
        metodo.setAccessible(true);
		return (String) metodo.invoke(bean, nodo, programa, null);
    }

	private FichaDescProgramaDTO ficha(int id, String clave, String nombre) {
		FichaDescProgramaDTO ficha = new FichaDescProgramaDTO();
		ficha.setIdPrograma(Integer.valueOf(id));
		ficha.setCvePrograma(clave);
		ficha.setNombreTentativo(nombre);
		return ficha;
	}

    private MallaDiagramaNodoDTO nodo(String estatus) {
        MallaDiagramaNodoDTO nodo = new MallaDiagramaNodoDTO();
        nodo.setEstatus(estatus);
        return nodo;
    }

    private boolean contieneSegundaPersona(String texto) {
        String normalizado = texto == null ? "" : texto.toLowerCase(Locale.ROOT);
        return normalizado.matches(".*\\b(tu|tus|tienes|puedes|te)\\b.*");
    }

    private void establecerVistaGestor(TablaCurricularAsistidaBean bean, boolean valor) throws Exception {
        establecerCampo(bean, "vistaGestor", Boolean.valueOf(valor));
    }

    private void establecerCampo(Object objeto, String campo, Object valor) throws Exception {
        Class<?> tipo = objeto.getClass();
        Field field = null;
        while (tipo != null && field == null) {
            try {
                field = tipo.getDeclaredField(campo);
            } catch (NoSuchFieldException ex) {
                tipo = tipo.getSuperclass();
            }
        }
        if (field == null) {
            throw new NoSuchFieldException(campo);
        }
        field.setAccessible(true);
        field.set(objeto, valor);
    }

    private String leer(String ruta) throws Exception {
        return new String(Files.readAllBytes(Paths.get(ruta)), StandardCharsets.UTF_8);
    }
}
