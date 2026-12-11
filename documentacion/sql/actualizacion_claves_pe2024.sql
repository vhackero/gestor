-- Actualizaci?n de claves PE2024 de CAMPUS_2-CLAVES_PE2024_260910_DEF.xlsx.
-- Ejecutar como archivo con el cliente mysql o mariadb sobre el esquema de Gestor.
-- Usar el cliente sin --force. Un error de validaci?n detiene el archivo antes del COMMIT.
-- Requiere los mismos ID de plan y programa verificados en el Excel.
-- Incluye todos los periodos y excluye tmp_claves_programas.
-- Filas omitidas (amarillo en PE2024): 16, 17, 132, 133, 134, 135, 136, 137, 138, 139, 140, 141, 142, 143, 233, 234, 295.

SET NAMES utf8mb4;
-- Favorece la b?squeda por programa en las actualizaciones de inscripciones.
SET @pe2024_optimizer_switch = @@SESSION.optimizer_switch;
SET SESSION optimizer_switch = 'index_merge=off';
CREATE TEMPORARY TABLE pe2024_claves_esperadas (
    fila SMALLINT UNSIGNED NOT NULL PRIMARY KEY,
    id_plan INT NOT NULL,
    id_programa INT NOT NULL UNIQUE,
    nombre VARCHAR(255) NOT NULL,
    anterior VARCHAR(155) NOT NULL,
    movilidad_anterior VARCHAR(100) NULL,
    nueva VARCHAR(155) NOT NULL,
    movilidad VARCHAR(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TEMPORARY TABLE pe2024_validacion (
    etapa VARCHAR(64) NOT NULL PRIMARY KEY
) ENGINE=InnoDB;

START TRANSACTION;
INSERT INTO pe2024_validacion (etapa) VALUES
    ('ERROR: fichas o claves de origen distintas'),
    ('ERROR: claves finales pendientes'),
    ('ERROR: inscripciones con claves pendientes'),
    ('ERROR: eventos con claves pendientes'),
    ('ERROR: alguna tabla no usa InnoDB');

INSERT INTO pe2024_claves_esperadas VALUES
    (10, 3, 32, 'Uso de la tecnología en el aprendizaje', 'CUTA', NULL, 'USTAPREN', 'MEXUnADMSUPDCSyALCFP01USTAPRENOP06'),
    (11, 3, 34, 'Uso de la tecnología en el aprendizaje', 'CUTA', NULL, 'USTAPREN', 'MEXUnADMSUPDCSyALCFP01USTAPRENOP06'),
    (56, 3, 47, 'Redacción en contextos virtuales', 'CRCV', NULL, 'RECVIRTU', 'MEXUnADMSUPDCSyALCFP01RECVIRTUOP06'),
    (57, 3, 49, 'Redacción en contextos virtuales', 'CRCV', NULL, 'RECVIRTU', 'MEXUnADMSUPDCSyALCFP01RECVIRTUOP06'),
    (68, 3, 421, 'La redacción académica', 'CRA', NULL, 'REACADEM', 'MEXUnADMSUPDCSyALCFP03REACADEMOP06'),
    (69, 3, 419, 'La redacción académica', 'CRA', NULL, 'REACADEM', 'MEXUnADMSUPDCSyALCFP03REACADEMOP06'),
    (80, 3, 70, 'Principios de la investigación', 'CPI', NULL, 'PRINVEST', 'MEXUnADMSUPDCSyALCFP01PRINVESTOP06'),
    (81, 3, 71, 'Principios de la investigación', 'CPI', NULL, 'PRINVEST', 'MEXUnADMSUPDCSyALCFP01PRINVESTOP06'),
    (92, 3, 111, 'Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social', 'CPGHRATRS', NULL, 'PGHRATRS', 'MEXUnADMSUPDCSyALCFP02PGHRATRSOP06'),
    (93, 3, 489, 'Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social', 'CPGHRATRS', NULL, 'PGHRATRS', 'MEXUnADMSUPDCSyALCFP02PGHRATRSOP06'),
    (104, 3, 492, 'Pensamiento crítico', 'CPC', NULL, 'PECRITIC', 'MEXUnADMSUPDCSyALCFP04PECRITICOP06'),
    (105, 3, 197, 'Pensamiento crítico', 'CPC', NULL, 'PECRITIC', 'MEXUnADMSUPDCSyALCFP04PECRITICOP06'),
    (116, 3, 196, 'México en el contexto mundial', 'CMCM', NULL, 'MECMUNDI', 'MEXUnADMSUPDCSyALCFP04MECMUNDIOP06'),
    (117, 3, 494, 'México en el contexto mundial', 'CMCM', NULL, 'MECMUNDI', 'MEXUnADMSUPDCSyALCFP04MECMUNDIOP06'),
    (128, 3, 488, 'Interaprendizaje en ambientes virtuales', 'CIAV', NULL, 'INAVIRTU', 'MEXUnADMSUPDCSyALCFP02INAVIRTUOP06'),
    (129, 3, 114, 'Interaprendizaje en ambientes virtuales', 'CIAV', NULL, 'INAVIRTU', 'MEXUnADMSUPDCSyALCFP02INAVIRTUOP06'),
    (152, 3, 491, 'Historia de México', 'CHM', NULL, 'HIMEXICO', 'MEXUnADMSUPDCSyALCFP04HIMEXICOOP06'),
    (153, 3, 493, 'Historia de México', 'CHM', NULL, 'HIMEXICO', 'MEXUnADMSUPDCSyALCFP04HIMEXICOOP06'),
    (263, 3, 535, 'Transparencia y rendición de cuentas', 'CFTRRCUE', 'MEXUnADMSUPDCSyALCFP07CFTRRCUEOB08', 'CFTRRCUE', 'MEXUnADMSUPDCSyALCFP07CFTRRCUEOB08'),
    (264, 3, 12, 'Tipos de organizaciones', 'CTO', NULL, 'CFTIORGA', 'MEXUnADMSUPDCSyALCFP01CFTIORGAOB08'),
    (265, 3, 565, 'Seminario de titulación 03', 'CFSTIT03', 'MEXUnADMSUPDCSyALCFP08CFSTIT03OB10', 'CFSTIT03', 'MEXUnADMSUPDCSyALCFP08CFSTIT03OB10'),
    (266, 3, 563, 'Seminario de titulación 02', 'CFSTIT02', 'MEXUnADMSUPDCSyALCFP08CFSTIT02OB10', 'CFSTIT02', 'MEXUnADMSUPDCSyALCFP08CFSTIT02OB10'),
    (267, 3, 538, 'Seminario de titulación 01', 'CFSTIT01', 'MEXUnADMSUPDCSyALCFP07CFSTIT01OB10', 'CFSTIT01', 'MEXUnADMSUPDCSyALCFP07CFSTIT01OB10'),
    (268, 3, 131, 'Sistema Nacional de Planeación Democrática', 'CSNPD', NULL, 'CFSINPDE', 'MEXUnADMSUPDCSyALCFP03CFSINPDEOB08'),
    (269, 3, 22, 'El servidor público en la administración gubernamental', 'CSPAG', NULL, 'CFSEPAGU', 'MEXUnADMSUPDCSyALCFP01CFSEPAGUOB08'),
    (270, 3, 217, 'Presupuestos', 'CP', NULL, 'CFPRESUP', 'MEXUnADMSUPDCSyALCFP05CFPRESUPOB08'),
    (271, 3, 221, 'Práctica de registros y cierre contable de un ente público', 'CPRCCEP', NULL, 'CFPRCCEP', 'MEXUnADMSUPDCSyALCFP05CFPRCCEPOB08'),
    (272, 3, 219, 'Presupuesto basado en resultados', 'CPBR', NULL, 'CFPRBRES', 'MEXUnADMSUPDCSyALCFP05CFPRBRESOB08'),
    (273, 3, 124, 'Políticas públicas', 'CPP', NULL, 'CFPOPUBL', 'MEXUnADMSUPDCSyALCFP02CFPOPUBLOB08'),
    (274, 3, 220, 'La planificación, el seguimiento y la evaluación de proyectos y programas', 'CPSEPP', NULL, 'CFPLSEPP', 'MEXUnADMSUPDCSyALCFP05CFPLSEPPOB08'),
    (275, 3, 132, 'Planeación de largo plazo con enfoque integral', 'CPLPEI', NULL, 'CFPLLPEI', 'MEXUnADMSUPDCSyALCFP03CFPLLPEIOB08'),
    (276, 3, 106, 'Planeación estratégica', 'CPE', NULL, 'CFPLESTR', 'MEXUnADMSUPDCSyALCFP02CFPLESTROB08'),
    (277, 3, 539, 'Órganos fiscalizadores', 'CFORFISC', 'MEXUnADMSUPDCSyALCFP07CFORFISCOB08', 'CFORFISC', 'MEXUnADMSUPDCSyALCFP07CFORFISCOB08'),
    (278, 3, 540, 'Organización contable en el sector gubernamental', 'CFORCSGU', 'MEXUnADMSUPDCSyALCFP07CFORCSGUOB08', 'CFORCSGU', 'MEXUnADMSUPDCSyALCFP07CFORCSGUOB08'),
    (279, 3, 171, 'Leyes aplicables a la administración de los recursos públicos', 'CLAARP', NULL, 'CFLEAARP', 'MEXUnADMSUPDCSyALCFP04CFLEAARPOB08'),
    (280, 3, 5, 'Integridad en el servicio público', 'CISP', NULL, 'CFINSPUB', 'MEXUnADMSUPDCSyALCFP01CFINSPUBOB08'),
    (281, 3, 457, 'Indicadores de desempeño y evaluación de la gestión gubernamental', 'CIDEGG', NULL, 'CFINDEGG', 'MEXUnADMSUPDCSyALCFP06CFINDEGGOB08'),
    (282, 3, 456, 'Integración de la cuenta anual de hacienda pública', 'CICAHP', NULL, 'CFINCAHP', 'MEXUnADMSUPDCSyALCFP06CFINCAHPOB08'),
    (283, 3, 223, 'Introducción a la auditoría gubernamental', 'CIAG', NULL, 'CFINAGUB', 'MEXUnADMSUPDCSyALCFP05CFINAGUBOB08'),
    (284, 3, 564, 'Gestión de recursos y alternativas de financiamiento', 'CFGERAFI', 'MEXUnADMSUPDCSyALCFP08CFGERAFIOB08', 'CFGERAFI', 'MEXUnADMSUPDCSyALCFP08CFGERAFIOB08'),
    (285, 3, 134, 'La gestión gubernamental', 'CGG', NULL, 'CFGEGUBE', 'MEXUnADMSUPDCSyALCFP03CFGEGUBEOB08'),
    (286, 3, 218, 'Fuentes de financiamiento', 'CFF', NULL, 'CFFUFINA', 'MEXUnADMSUPDCSyALCFP05CFFUFINAOB08'),
    (287, 3, 566, 'Formulación y evaluación de proyectos de inversión gubernamentales', 'CFFOEPIG', 'MEXUnADMSUPDCSyALCFP08CFFOEPIGOB08', 'CFFOEPIG', 'MEXUnADMSUPDCSyALCFP08CFFOEPIGOB08'),
    (288, 3, 133, 'El Estado Mexicano y la participación ciudadana', 'CEMPC', NULL, 'CFESMPCI', 'MEXUnADMSUPDCSyALCFP03CFESMPCIOB08'),
    (289, 3, 224, 'Estudio de las contribuciones municipales', 'CECM', NULL, 'CFESCMUN', 'MEXUnADMSUPDCSyALCFP05CFESCMUNOB08'),
    (290, 3, 536, 'Estudio de las contribuciones federales', 'CFESCFED', 'MEXUnADMSUPDCSyALCFP07CFESCFEDOB08', 'CFESCFED', 'MEXUnADMSUPDCSyALCFP07CFESCFEDOB08'),
    (291, 3, 459, 'Estudio de las contribuciones estatales', 'CECE', NULL, 'CFESCEST', 'MEXUnADMSUPDCSyALCFP06CFESCESTOB08'),
    (292, 3, 173, 'Deuda pública', 'CDP', NULL, 'CFDEPUBL', 'MEXUnADMSUPDCSyALCFP04CFDEPUBLOB08'),
    (293, 3, 123, 'La Cuenta Pública', 'CCP', NULL, 'CFCUPUBL', 'MEXUnADMSUPDCSyALCFP02CFCUPUBLOB08'),
    (294, 3, 172, 'La creación del valor público', 'CCVP', NULL, 'CFCRVPUB', 'MEXUnADMSUPDCSyALCFP04CFCRVPUBOB08'),
    (296, 3, 222, 'Control interno y administración de riesgos', 'CCIAR', NULL, 'CFCOIARI', 'MEXUnADMSUPDCSyALCFP05CFCOIARIOB08'),
    (297, 3, 82, 'Contabilidad gubernamental y los entes públicos', 'CCGEP', NULL, 'CFCOGEPU', 'MEXUnADMSUPDCSyALCFP01CFCOGEPUOB08'),
    (298, 3, 455, 'Contabilidad gubernamental aplicada', 'CCGA', NULL, 'CFCOGAPL', 'MEXUnADMSUPDCSyALCFP06CFCOGAPLOB08'),
    (299, 3, 170, 'La conformación de la Administración Pública', 'CCAP', NULL, 'CFCOAPUB', 'MEXUnADMSUPDCSyALCFP04CFCOAPUBOB08'),
    (300, 3, 537, 'Auditoría gubernamental', 'CFAUGUBE', 'MEXUnADMSUPDCSyALCFP07CFAUGUBEOB08', 'CFAUGUBE', 'MEXUnADMSUPDCSyALCFP07CFAUGUBEOB08'),
    (301, 3, 458, 'Asignación de recursos federales a los estados y municipios', 'CARFEM', NULL, 'CFASRFEM', 'MEXUnADMSUPDCSyALCFP06CFASRFEMOB08'),
    (302, 3, 460, 'Análisis de la información financiera gubernamental ', 'CAIFG', NULL, 'CFANIFGU', 'MEXUnADMSUPDCSyALCFP06CFANIFGUOB08'),
    (303, 3, 567, 'Análisis y desarrollo de políticas públicas', 'CFANDPPU', 'MEXUnADMSUPDCSyALCFP08CFANDPPUOB08', 'CFANDPPU', 'MEXUnADMSUPDCSyALCFP08CFANDPPUOB08'),
    (304, 3, 99, 'Administración estratégica', 'CAE', NULL, 'CFADESTR', 'MEXUnADMSUPDCSyALCFP02CFADESTROB08'),
    (313, 3, 156, 'Bases de la investigación documental', 'CBID', NULL, 'BAIDOCUM', 'MEXUnADMSUPDCSyALCFP03BAIDOCUMOP06'),
    (314, 3, 418, 'Bases de la investigación documental', 'CBID', NULL, 'BAIDOCUM', 'MEXUnADMSUPDCSyALCFP03BAIDOCUMOP06'),
    (325, 3, 420, 'Bases de la investigación en campo', 'CBIC', NULL, 'BAICAMPO', 'MEXUnADMSUPDCSyALCFP03BAICAMPOOP06'),
    (326, 3, 157, 'Bases de la investigación en campo', 'CBIC', NULL, 'BAICAMPO', 'MEXUnADMSUPDCSyALCFP03BAICAMPOOP06'),
    (337, 3, 209, 'Antecedentes de los derechos humanos', 'CADH', NULL, 'ANDHUMAN', 'MEXUnADMSUPDCSyALCFP02ANDHUMANOP06'),
    (338, 3, 490, 'Antecedentes de los derechos humanos', 'CADH', NULL, 'ANDHUMAN', 'MEXUnADMSUPDCSyALCFP02ANDHUMANOP06'),
    (8, 4, 36, 'Uso de la tecnología en el aprendizaje', 'AUTA', NULL, 'USTAPREN', 'MEXUnADMSUPDCSyALAGP01USTAPRENOP06'),
    (9, 4, 37, 'Uso de la tecnología en el aprendizaje', 'AUTA', NULL, 'USTAPREN', 'MEXUnADMSUPDCSyALAGP01USTAPRENOP06'),
    (54, 4, 45, 'Redacción en contextos virtuales', 'ARCV', NULL, 'RECVIRTU', 'MEXUnADMSUPDCSyALAGP01RECVIRTUOP06'),
    (55, 4, 46, 'Redacción en contextos virtuales', 'ARCV', NULL, 'RECVIRTU', 'MEXUnADMSUPDCSyALAGP01RECVIRTUOP06'),
    (66, 4, 425, 'La redacción académica', 'ARA', NULL, 'REACADEM', 'MEXUnADMSUPDCSyALAGP03REACADEMOP06'),
    (67, 4, 423, 'La redacción académica', 'ARA', NULL, 'REACADEM', 'MEXUnADMSUPDCSyALAGP03REACADEMOP06'),
    (78, 4, 72, 'Principios de la investigación', 'API', NULL, 'PRINVEST', 'MEXUnADMSUPDCSyALAGP01PRINVESTOP06'),
    (79, 4, 73, 'Principios de la investigación', 'API', NULL, 'PRINVEST', 'MEXUnADMSUPDCSyALAGP01PRINVESTOP06'),
    (90, 4, 93, 'Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social', 'APGHRATRS', NULL, 'PGHRATRS', 'MEXUnADMSUPDCSyALAGP02PGHRATRSOP06'),
    (91, 4, 496, 'Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social', 'APGHRATRS', NULL, 'PGHRATRS', 'MEXUnADMSUPDCSyALAGP02PGHRATRSOP06'),
    (102, 4, 498, 'Pensamiento crítico', 'APC', NULL, 'PECRITIC', 'MEXUnADMSUPDCSyALAGP04PECRITICOP06'),
    (103, 4, 199, 'Pensamiento crítico', 'APC', NULL, 'PECRITIC', 'MEXUnADMSUPDCSyALAGP04PECRITICOP06'),
    (114, 4, 198, 'México en el contexto mundial', 'AMCM', NULL, 'MECMUNDI', 'MEXUnADMSUPDCSyALAGP04MECMUNDIOP06'),
    (115, 4, 499, 'México en el contexto mundial', 'AMCM', NULL, 'MECMUNDI', 'MEXUnADMSUPDCSyALAGP04MECMUNDIOP06'),
    (126, 4, 495, 'Interaprendizaje en ambientes virtuales', 'AIAV', NULL, 'INAVIRTU', 'MEXUnADMSUPDCSyALAGP02INAVIRTUOP06'),
    (127, 4, 119, 'Interaprendizaje en ambientes virtuales', 'AIAV', NULL, 'INAVIRTU', 'MEXUnADMSUPDCSyALAGP02INAVIRTUOP06'),
    (150, 4, 500, 'Historia de México', 'AHM', NULL, 'HIMEXICO', 'MEXUnADMSUPDCSyALAGP04HIMEXICOOP06'),
    (151, 4, 501, 'Historia de México', 'AHM', NULL, 'HIMEXICO', 'MEXUnADMSUPDCSyALAGP04HIMEXICOOP06'),
    (311, 4, 154, 'Bases de la investigación documental', 'ABID', NULL, 'BAIDOCUM', 'MEXUnADMSUPDCSyALAGP03BAIDOCUMOP06'),
    (312, 4, 422, 'Bases de la investigación documental', 'ABID', NULL, 'BAIDOCUM', 'MEXUnADMSUPDCSyALAGP03BAIDOCUMOP06'),
    (323, 4, 424, 'Bases de la investigación en campo', 'ABIC', NULL, 'BAICAMPO', 'MEXUnADMSUPDCSyALAGP03BAICAMPOOP06'),
    (324, 4, 155, 'Bases de la investigación en campo', 'ABIC', NULL, 'BAICAMPO', 'MEXUnADMSUPDCSyALAGP03BAICAMPOOP06'),
    (335, 4, 210, 'Antecedentes de los derechos humanos', 'AADH', NULL, 'ANDHUMAN', 'MEXUnADMSUPDCSyALAGP02ANDHUMANOP06'),
    (336, 4, 497, 'Antecedentes de los derechos humanos', 'AADH', NULL, 'ANDHUMAN', 'MEXUnADMSUPDCSyALAGP02ANDHUMANOP06'),
    (341, 4, 562, 'Seminario de titulación 03', 'AGSTIT03', 'MEXUnADMSUPDCSyALAGP08AGSTIT03OB10', 'AGSTIT03', 'MEXUnADMSUPDCSyALAGP08AGSTIT03OB10'),
    (342, 4, 561, 'Seminario de titulación 02', 'AGSTIT02', 'MEXUnADMSUPDCSyALAGP08AGSTIT02OB10', 'AGSTIT02', 'MEXUnADMSUPDCSyALAGP08AGSTIT02OB10'),
    (343, 4, 531, 'Seminario de titulación 01', 'AGSTIT01', 'MEXUnADMSUPDCSyALAGP07AGSTIT01OB10', 'AGSTIT01', 'MEXUnADMSUPDCSyALAGP07AGSTIT01OB10'),
    (344, 4, 179, 'Sociología en la Administración Pública', 'ASAP', NULL, 'AGSOAPUB', 'MEXUnADMSUPDCSyALAGP04AGSOAPUBOB08'),
    (345, 4, 231, 'Políticas públicas y programas sociales en México', 'APPPSM', NULL, 'AGPOPPSM', 'MEXUnADMSUPDCSyALAGP05AGPOPPSMOB08'),
    (346, 4, 471, 'Planeación, programación y presupuestación del gasto público', 'APPPGP', NULL, 'AGPLPPGP', 'MEXUnADMSUPDCSyALAGP06AGPLPPGPOB08'),
    (347, 4, 228, 'Marco jurídico, del sector público y derecho administrativo', 'AMJSPDA', NULL, 'AGMJSPDA', 'MEXUnADMSUPDCSyALAGP05AGMJSPDAOB08'),
    (348, 4, 176, 'Microeconomía', 'AM', NULL, 'AGMICROE', 'MEXUnADMSUPDCSyALAGP04AGMICROEOB08'),
    (349, 4, 472, 'Marco jurídico, del sector público', 'AMJSP', NULL, 'AGMAJSPU', 'MEXUnADMSUPDCSyALAGP06AGMAJSPUOB08'),
    (350, 4, 229, 'Macroeconomía', 'AMA', NULL, 'AGMACROE', 'MEXUnADMSUPDCSyALAGP05AGMACROEOB08'),
    (351, 4, 225, 'Legislación laboral', 'ALL', NULL, 'AGLELABO', 'MEXUnADMSUPDCSyALAGP05AGLELABOOB08'),
    (352, 4, 3, 'Integridad en el servicio público', 'AISP', NULL, 'AGINSPUB', 'MEXUnADMSUPDCSyALAGP01AGINSPUBOB08'),
    (353, 4, 467, 'Indicadores y compromisos internacionales en el ámbito de la administración pública', 'AICIAAP', NULL, 'AGICIAAP', 'MEXUnADMSUPDCSyALAGP06AGICIAAPOB08'),
    (354, 4, 113, 'Historia socio política de México', 'AHSPM', NULL, 'AGHISPME', 'MEXUnADMSUPDCSyALAGP02AGHISPMEOB08'),
    (355, 4, 174, 'Gobernanza y gobernabilidad', 'AGG', NULL, 'AGGOGOBE', 'MEXUnADMSUPDCSyALAGP04AGGOGOBEOB08'),
    (356, 4, 469, 'Gestión de recursos humanos', 'AGRH', NULL, 'AGGERHUM', 'MEXUnADMSUPDCSyALAGP06AGGERHUMOB08'),
    (357, 4, 10, 'Gestión pública', 'AGP', NULL, 'AGGEPUBL', 'MEXUnADMSUPDCSyALAGP01AGGEPUBLOB08'),
    (358, 4, 470, 'Gestión financiera en el sector público', 'AGFSP', NULL, 'AGGEFSPU', 'MEXUnADMSUPDCSyALAGP06AGGEFSPUOB08'),
    (359, 4, 532, 'Evaluación de políticas públicas', 'AGEVPPUB', 'MEXUnADMSUPDCSyALAGP07AGEVPPUBOB08', 'AGEVPPUB', 'MEXUnADMSUPDCSyALAGP07AGEVPPUBOB08'),
    (360, 4, 533, 'Evaluación, prospectiva y administración de riesgos', 'AGEVPARI', 'MEXUnADMSUPDCSyALAGP07AGEVPARIOB08', 'AGEVPARI', 'MEXUnADMSUPDCSyALAGP07AGEVPARIOB08'),
    (361, 4, 103, 'Estructura del sector público mexicano', 'AESPM', NULL, 'AGESSPME', 'MEXUnADMSUPDCSyALAGP02AGESSPMEOB08'),
    (362, 4, 127, 'Economía nacional y finanzas públicas', 'AENFP', NULL, 'AGECNFPU', 'MEXUnADMSUPDCSyALAGP03AGECNFPUOB08'),
    (363, 4, 468, 'Diseño de políticas públicas', 'ADPP', NULL, 'AGDIPPUB', 'MEXUnADMSUPDCSyALAGP06AGDIPPUBOB08'),
    (364, 4, 14, 'División de poderes', 'ADP', NULL, 'AGDIPODE', 'MEXUnADMSUPDCSyALAGP01AGDIPODEOB08'),
    (365, 4, 178, 'Desarrollo organizacional', 'ADO', NULL, 'AGDEORGA', 'MEXUnADMSUPDCSyALAGP04AGDEORGAOB08'),
    (366, 4, 226, 'Desarrollo humano', 'ADH', NULL, 'AGDEHUMA', 'MEXUnADMSUPDCSyALAGP05AGDEHUMAOB08'),
    (367, 4, 534, 'Derecho administrativo', 'AGDEADMI', 'MEXUnADMSUPDCSyALAGP07AGDEADMIOB08', 'AGDEADMI', 'MEXUnADMSUPDCSyALAGP07AGDEADMIOB08'),
    (368, 4, 116, 'Contraloría, auditoría, transparencia y rendición de cuentas', 'ACATRC', NULL, 'AGCOATRC', 'MEXUnADMSUPDCSyALAGP02AGCOATRCOB08'),
    (369, 4, 90, 'Administración pública: gestión ciudadana y conciencia pública', 'AAPGCCP', NULL, 'AGAPGCCP', 'MEXUnADMSUPDCSyALAGP02AGAPGCCPOB08'),
    (370, 4, 130, 'Administración de riesgos', 'AAR', NULL, 'AGADRIES', 'MEXUnADMSUPDCSyALAGP03AGADRIESOB08'),
    (371, 4, 128, 'Administración pública y privada', 'AAPP', NULL, 'AGADPPRI', 'MEXUnADMSUPDCSyALAGP03AGADPPRIOB08'),
    (372, 4, 230, 'Administración pública y derechos humanos', 'AAPDH', NULL, 'AGADPDHU', 'MEXUnADMSUPDCSyALAGP05AGADPDHUOB08'),
    (373, 4, 129, 'Administración pública comparada y globalización', 'AAPCG', NULL, 'AGADPCGL', 'MEXUnADMSUPDCSyALAGP03AGADPCGLOB08'),
    (374, 4, 11, 'Administrar y gestionar un proyecto comunitario', 'AAGPC', NULL, 'AGADGPCO', 'MEXUnADMSUPDCSyALAGP01AGADGPCOOB08'),
    (2, 5, 38, 'Uso de la tecnología en el aprendizaje', 'EUTA', NULL, 'USTAPREN', 'MEXUnADMSUPDCEITLEMA01USTAPRENOP06'),
    (3, 5, 39, 'Uso de la tecnología en el aprendizaje', 'EUTA', NULL, 'USTAPREN', 'MEXUnADMSUPDCEITLEMA01USTAPRENOP06'),
    (48, 5, 50, 'Redacción en contextos virtuales', 'ERCV', NULL, 'RECVIRTU', 'MEXUnADMSUPDCEITLEMA01RECVIRTUOP06'),
    (49, 5, 51, 'Redacción en contextos virtuales', 'ERCV', NULL, 'RECVIRTU', 'MEXUnADMSUPDCEITLEMA01RECVIRTUOP06'),
    (60, 5, 429, 'La redacción académica', 'ERA', NULL, 'REACADEM', 'MEXUnADMSUPDCEITLEMA03REACADEMOP06'),
    (61, 5, 427, 'La redacción académica', 'ERA', NULL, 'REACADEM', 'MEXUnADMSUPDCEITLEMA03REACADEMOP06'),
    (72, 5, 76, 'Principios de la investigación', 'EPI', NULL, 'PRINVEST', 'MEXUnADMSUPDCEITLEMA01PRINVESTOP06'),
    (73, 5, 77, 'Principios de la investigación', 'EPI', NULL, 'PRINVEST', 'MEXUnADMSUPDCEITLEMA01PRINVESTOP06'),
    (84, 5, 97, 'Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social', 'EPGHRATRS', NULL, 'PGHRATRS', 'MEXUnADMSUPDCEITLEMA02PGHRATRSOP06'),
    (85, 5, 503, 'Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social', 'EPGHRATRS', NULL, 'PGHRATRS', 'MEXUnADMSUPDCEITLEMA02PGHRATRSOP06'),
    (96, 5, 505, 'Pensamiento crítico', 'EPC', NULL, 'PECRITIC', 'MEXUnADMSUPDCEITLEMA04PECRITICOP06'),
    (97, 5, 201, 'Pensamiento crítico', 'EPC', NULL, 'PECRITIC', 'MEXUnADMSUPDCEITLEMA04PECRITICOP06'),
    (108, 5, 200, 'México en el contexto mundial', 'EMCM', NULL, 'MECMUNDI', 'MEXUnADMSUPDCEITLEMA04MECMUNDIOP06'),
    (109, 5, 507, 'México en el contexto mundial', 'EMCM', NULL, 'MECMUNDI', 'MEXUnADMSUPDCEITLEMA04MECMUNDIOP06'),
    (120, 5, 502, 'Interaprendizaje en ambientes virtuales', 'EIAV', NULL, 'INAVIRTU', 'MEXUnADMSUPDCEITLEMA02INAVIRTUOP06'),
    (121, 5, 109, 'Interaprendizaje en ambientes virtuales', 'EIAV', NULL, 'INAVIRTU', 'MEXUnADMSUPDCEITLEMA02INAVIRTUOP06'),
    (144, 5, 506, 'Historia de México', 'EHMO', NULL, 'HIMEXICO', 'MEXUnADMSUPDCEITLEMA04HIMEXICOOP06'),
    (145, 5, 508, 'Historia de México', 'EHMO', NULL, 'HIMEXICO', 'MEXUnADMSUPDCEITLEMA04HIMEXICOOP06'),
    (194, 5, 545, 'Temas selectos de probabilidad', 'EMTESPRO', 'MEXUnADMSUPDCEITLEMA07EMTESPROOB08', 'EMTESPRO', 'MEXUnADMSUPDCEITLEMA07EMTESPROOB08'),
    (195, 5, 546, 'Temas selectos de geometría', 'EMTESGEO', 'MEXUnADMSUPDCEITLEMA07EMTESGEOOB08', 'EMTESGEO', 'MEXUnADMSUPDCEITLEMA07EMTESGEOOB08'),
    (196, 5, 547, 'Temas selectos de estadística', 'EMTESEST', 'MEXUnADMSUPDCEITLEMA07EMTESESTOB08', 'EMTESEST', 'MEXUnADMSUPDCEITLEMA07EMTESESTOB08'),
    (197, 5, 548, 'Temas selectos de cálculo', 'EMTESCAL', 'MEXUnADMSUPDCEITLEMA07EMTESCALOB08', 'EMTESCAL', 'MEXUnADMSUPDCEITLEMA07EMTESCALOB08'),
    (198, 5, 485, 'Temas selectos de aritmética', 'ETSA', NULL, 'EMTESARI', 'MEXUnADMSUPDCEITLEMA06EMTESARIOB08'),
    (199, 5, 486, 'Temas selectos de algebra', 'ETSAA', NULL, 'EMTESALG', 'MEXUnADMSUPDCEITLEMA06EMTESALGOB08'),
    (200, 5, 28, 'Teorías pedagógicas', 'ETP', NULL, 'EMTEPEDA', 'MEXUnADMSUPDCEITLEMA01EMTEPEDAOB08'),
    (201, 5, 84, 'Teorías psicológicas del aprendizaje', 'ETPA', NULL, 'EMTEPAPR', 'MEXUnADMSUPDCEITLEMA02EMTEPAPROB08'),
    (202, 5, 19, 'Teorías educativas de la enseñanza', 'ETEE', NULL, 'EMTEEENS', 'MEXUnADMSUPDCEITLEMA01EMTEEENSOB08'),
    (203, 5, 571, 'Seminario de titulación 03', 'EMSTIT03', 'MEXUnADMSUPDCEITLEMA08EMSTIT03OB10', 'EMSTIT03', 'MEXUnADMSUPDCEITLEMA08EMSTIT03OB10'),
    (204, 5, 570, 'Seminario de titulación 02', 'EMSTIT02', 'MEXUnADMSUPDCEITLEMA08EMSTIT02OB10', 'EMSTIT02', 'MEXUnADMSUPDCEITLEMA08EMSTIT02OB10'),
    (205, 5, 549, 'Seminario de titulación 01', 'EMSTIT01', 'MEXUnADMSUPDCEITLEMA07EMSTIT01OB10', 'EMSTIT01', 'MEXUnADMSUPDCEITLEMA07EMSTIT01OB10'),
    (206, 5, 452, 'Probabilidad', 'EP', NULL, 'EMPROBAB', 'MEXUnADMSUPDCEITLEMA06EMPROBABOB08'),
    (207, 5, 101, 'Planeación didáctica', 'EPD', NULL, 'EMPLDIDA', 'MEXUnADMSUPDCEITLEMA02EMPLDIDAOB08'),
    (208, 5, 454, 'Normatividad en educación superior', 'ENES', NULL, 'EMNOESUP', 'MEXUnADMSUPDCEITLEMA06EMNOESUPOB06'),
    (209, 5, 251, 'Normatividad en educación media superior', 'ENEMS', NULL, 'EMNOEMSU', 'MEXUnADMSUPDCEITLEMA05EMNOEMSUOB08'),
    (210, 5, 248, 'Normatividad en educación básica', 'ENEB', NULL, 'EMNOEBAS', 'MEXUnADMSUPDCEITLEMA05EMNOEBASOB08'),
    (211, 5, 187, 'Matemática en la vida cotidiana', 'EMVC', NULL, 'EMMAVCOT', 'MEXUnADMSUPDCEITLEMA04EMMAVCOTOB08'),
    (212, 5, 24, 'Historia de la matemática', 'EHM', NULL, 'EMHIMATE', 'MEXUnADMSUPDCEITLEMA01EMHIMATEOB08'),
    (213, 5, 186, 'Heutagogía', 'EHA', NULL, 'EMHEUTAG', 'MEXUnADMSUPDCEITLEMA04EMHEUTAGOB08'),
    (214, 5, 144, 'Hebegogía', 'EH', NULL, 'EMHEBEGO', 'MEXUnADMSUPDCEITLEMA03EMHEBEGOOB08'),
    (215, 5, 249, 'Geometría', 'EG', NULL, 'EMGEOMET', 'MEXUnADMSUPDCEITLEMA05EMGEOMETOB08'),
    (216, 5, 145, 'Fundamentos y didáctica de la probabilidad', 'EFDP', NULL, 'EMFUDPRO', 'MEXUnADMSUPDCEITLEMA03EMFUDPROOB08'),
    (217, 5, 105, 'Fundamentos y didáctica de la geometría', 'EFDG', NULL, 'EMFUDGEO', 'MEXUnADMSUPDCEITLEMA02EMFUDGEOOB08'),
    (218, 5, 185, 'Fundamentos y didáctica de la estadística', 'EFDE', NULL, 'EMFUDEST', 'MEXUnADMSUPDCEITLEMA04EMFUDESTOB08'),
    (219, 5, 143, 'Fundamentos y didáctica del cálculo', 'EFDC', NULL, 'EMFUDCAL', 'MEXUnADMSUPDCEITLEMA03EMFUDCALOB08'),
    (220, 5, 29, 'Fundamentos y didáctica de la aritmética', 'EFDA', NULL, 'EMFUDARI', 'MEXUnADMSUPDCEITLEMA01EMFUDARIOB08'),
    (221, 5, 88, 'Fundamentos y didáctica del algebra', 'EFDAA', NULL, 'EMFUDALG', 'MEXUnADMSUPDCEITLEMA02EMFUDALGOB08'),
    (222, 5, 142, 'Evaluación educativa', 'EEE', NULL, 'EMEVEDUC', 'MEXUnADMSUPDCEITLEMA03EMEVEDUCOB08'),
    (223, 5, 453, 'Estadística', 'EE', NULL, 'EMESTADI', 'MEXUnADMSUPDCEITLEMA06EMESTADIOB08'),
    (224, 5, 487, 'Didáctica general', 'EDG', NULL, 'EMDIGENE', 'MEXUnADMSUPDCEITLEMA06EMDIGENEOB08'),
    (225, 5, 550, 'Didáctica especial', 'EMDIESPE', 'MEXUnADMSUPDCEITLEMA07EMDIESPEOB08', 'EMDIESPE', 'MEXUnADMSUPDCEITLEMA07EMDIESPEOB08'),
    (226, 5, 250, 'Cálculo', 'EC', NULL, 'EMCALCUL', 'MEXUnADMSUPDCEITLEMA05EMCALCULOB08'),
    (227, 5, 244, 'Aritmética', 'EAA', NULL, 'EMARITME', 'MEXUnADMSUPDCEITLEMA05EMARITMEOB08'),
    (228, 5, 184, 'Andragogía', 'EA', NULL, 'EMANDRAG', 'MEXUnADMSUPDCEITLEMA04EMANDRAGOB08'),
    (229, 5, 247, 'Algebra', 'EAAR', NULL, 'EMALGEBR', 'MEXUnADMSUPDCEITLEMA05EMALGEBROB08'),
    (305, 5, 160, 'Bases de la investigación documental', 'EBID', NULL, 'BAIDOCUM', 'MEXUnADMSUPDCEITLEMA03BAIDOCUMOP06'),
    (306, 5, 426, 'Bases de la investigación documental', 'EBID', NULL, 'BAIDOCUM', 'MEXUnADMSUPDCEITLEMA03BAIDOCUMOP06'),
    (317, 5, 428, 'Bases de la investigación en campo', 'EBIC', NULL, 'BAICAMPO', 'MEXUnADMSUPDCEITLEMA03BAICAMPOOP06'),
    (318, 5, 161, 'Bases de la investigación en campo', 'EBIC', NULL, 'BAICAMPO', 'MEXUnADMSUPDCEITLEMA03BAICAMPOOP06'),
    (329, 5, 212, 'Antecedentes de los derechos humanos', 'EADH', NULL, 'ANDHUMAN', 'MEXUnADMSUPDCEITLEMA02ANDHUMANOP06'),
    (330, 5, 504, 'Antecedentes de los derechos humanos', 'EADH', NULL, 'ANDHUMAN', 'MEXUnADMSUPDCEITLEMA02ANDHUMANOP06'),
    (4, 6, 42, 'Uso de la tecnología en el aprendizaje', 'GUTA', NULL, 'USTAPREN', 'MEXUnADMSUPDCEITLGIN01USTAPRENOP06'),
    (5, 6, 44, 'Uso de la tecnología en el aprendizaje', 'GUTA', NULL, 'USTAPREN', 'MEXUnADMSUPDCEITLGIN01USTAPRENOP06'),
    (50, 6, 54, 'Redacción en contextos virtuales', 'GRCV', NULL, 'RECVIRTU', 'MEXUnADMSUPDCEITLGIN01RECVIRTUOP06'),
    (51, 6, 55, 'Redacción en contextos virtuales', 'GRCV', NULL, 'RECVIRTU', 'MEXUnADMSUPDCEITLGIN01RECVIRTUOP06'),
    (62, 6, 431, 'La redacción académica', 'GRA', NULL, 'REACADEM', 'MEXUnADMSUPDCEITLGIN03REACADEMOP06'),
    (63, 6, 433, 'La redacción académica', 'GRA', NULL, 'REACADEM', 'MEXUnADMSUPDCEITLGIN03REACADEMOP06'),
    (74, 6, 80, 'Principios de la investigación', 'GPI', NULL, 'PRINVEST', 'MEXUnADMSUPDCEITLGIN01PRINVESTOP06'),
    (75, 6, 81, 'Principios de la investigación', 'GPI', NULL, 'PRINVEST', 'MEXUnADMSUPDCEITLGIN01PRINVESTOP06'),
    (86, 6, 110, 'Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social', 'GPGHRATRS', NULL, 'PGHRATRS', 'MEXUnADMSUPDCEITLGIN02PGHRATRSOP06'),
    (87, 6, 511, 'Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social', 'GPGHRATRS', NULL, 'PGHRATRS', 'MEXUnADMSUPDCEITLGIN02PGHRATRSOP06'),
    (98, 6, 509, 'Pensamiento crítico', 'GPC', NULL, 'PECRITIC', 'MEXUnADMSUPDCEITLGIN04PECRITICOP06'),
    (99, 6, 203, 'Pensamiento crítico', 'GPC', NULL, 'PECRITIC', 'MEXUnADMSUPDCEITLGIN04PECRITICOP06'),
    (110, 6, 202, 'México en el contexto mundial', 'GMCM', NULL, 'MECMUNDI', 'MEXUnADMSUPDCEITLGIN04MECMUNDIOP06'),
    (111, 6, 514, 'México en el contexto mundial', 'GMCM', NULL, 'MECMUNDI', 'MEXUnADMSUPDCEITLGIN04MECMUNDIOP06'),
    (122, 6, 512, 'Interaprendizaje en ambientes virtuales', 'GIAV', NULL, 'INAVIRTU', 'MEXUnADMSUPDCEITLGIN02INAVIRTUOP06'),
    (123, 6, 120, 'Interaprendizaje en ambientes virtuales', 'GIAV', NULL, 'INAVIRTU', 'MEXUnADMSUPDCEITLGIN02INAVIRTUOP06'),
    (146, 6, 513, 'Historia de México', 'GHM', NULL, 'HIMEXICO', 'MEXUnADMSUPDCEITLGIN04HIMEXICOOP06'),
    (147, 6, 515, 'Historia de México', 'GHM', NULL, 'HIMEXICO', 'MEXUnADMSUPDCEITLGIN04HIMEXICOOP06'),
    (156, 6, 149, 'Tecnología y comportamiento de los materiales', 'GTCM', NULL, 'GITECMAT', 'MEXUnADMSUPDCEITLGIN03GITECMATOB08'),
    (157, 6, 574, 'Seminario de titulación 03', 'GISTIT03', 'MEXUnADMSUPDCEITLGIN08GISTIT03OB10', 'GISTIT03', 'MEXUnADMSUPDCEITLGIN08GISTIT03OB10'),
    (158, 6, 572, 'Seminario de titulación 02', 'GISTIT02', 'MEXUnADMSUPDCEITLGIN08GISTIT02OB10', 'GISTIT02', 'MEXUnADMSUPDCEITLGIN08GISTIT02OB10'),
    (159, 6, 551, 'Seminario de titulación 01', 'GISTIT01', 'MEXUnADMSUPDCEITLGIN07GISTIT01OB10', 'GISTIT01', 'MEXUnADMSUPDCEITLGIN07GISTIT01OB10'),
    (160, 6, 552, 'Sistemas avanzados de manufactura', 'GISIAMAN', 'MEXUnADMSUPDCEITLGIN07GISIAMANOB08', 'GISIAMAN', 'MEXUnADMSUPDCEITLGIN07GISIAMANOB08'),
    (161, 6, 257, 'Seguridad, Salud y Medio Ambiente (SHE)', 'GSSMAS', NULL, 'GISESMAS', 'MEXUnADMSUPDCEITLGIN05GISESMASOB08'),
    (162, 6, 194, 'Procesos de manufacturación', 'GPM', NULL, 'GIPRMANU', 'MEXUnADMSUPDCEITLGIN04GIPRMANUOB08'),
    (163, 6, 482, 'Plantas y procesos industriales', 'GPPI', NULL, 'GIPLPIND', 'MEXUnADMSUPDCEITLGIN06GIPLPINDOB08'),
    (164, 6, 254, 'Planeación estratégica', 'GPE', NULL, 'GIPLESTR', 'MEXUnADMSUPDCEITLGIN05GIPLESTROB08'),
    (165, 6, 555, 'Métodos de optimización', 'GIMEOPTI', 'MEXUnADMSUPDCEITLGIN07GIMEOPTIOB08', 'GIMEOPTI', 'MEXUnADMSUPDCEITLGIN07GIMEOPTIOB08'),
    (166, 6, 252, 'Métodos y medición del trabajo', 'GMMT', NULL, 'GIMEMTRA', 'MEXUnADMSUPDCEITLGIN05GIMEMTRAOB08'),
    (167, 6, 33, 'Lenguaje matemático', 'GLM', NULL, 'GILEMATE', 'MEXUnADMSUPDCEITLGIN01GILEMATEOB08'),
    (168, 6, 484, 'Industria sostenible', 'GIS', NULL, 'GIINSOST', 'MEXUnADMSUPDCEITLGIN06GIINSOSTOB08'),
    (169, 6, 256, 'Ingeniería económica', 'GIE', NULL, 'GIINECON', 'MEXUnADMSUPDCEITLGIN05GIINECONOB08'),
    (170, 6, 479, 'Gestión de sistemas de producción', 'GGSP', NULL, 'GIGESPRO', 'MEXUnADMSUPDCEITLGIN06GIGESPROOB08'),
    (171, 6, 553, 'Gestión de la innovación y la tecnología en la industria', 'GIGEITIN', 'MEXUnADMSUPDCEITLGIN07GIGEITINOB08', 'GIGEITIN', 'MEXUnADMSUPDCEITLGIN07GIGEITINOB08'),
    (172, 6, 480, 'Gestión de cadena de suministros', 'GGCS', NULL, 'GIGECSUM', 'MEXUnADMSUPDCEITLGIN06GIGECSUMOB08'),
    (173, 6, 48, 'Geometría analítica', 'GGA', NULL, 'GIGEANAL', 'MEXUnADMSUPDCEITLGIN01GIGEANALOB08'),
    (174, 6, 31, 'Fundamentos de la gestión industrial', 'GFGI', NULL, 'GIFUGIND', 'MEXUnADMSUPDCEITLGIN01GIFUGINDOB08'),
    (175, 6, 554, 'Formulación y evaluación de proyectos de inversión', 'GIFOEPIN', 'MEXUnADMSUPDCEITLGIN07GIFOEPINOB08', 'GIFOEPIN', 'MEXUnADMSUPDCEITLGIN07GIFOEPINOB08'),
    (176, 6, 147, 'Fisicoquímica', 'GF', NULL, 'GIFISICO', 'MEXUnADMSUPDCEITLGIN03GIFISICOOB08'),
    (177, 6, 115, 'Estadística', 'GEA', NULL, 'GIESTADI', 'MEXUnADMSUPDCEITLGIN02GIESTADIOB08'),
    (178, 6, 481, 'Ergonomía industrial y factores humanos', 'GEIFH', NULL, 'GIERIFHU', 'MEXUnADMSUPDCEITLGIN06GIERIFHUOB08'),
    (179, 6, 148, 'Electricidad y electrónica', 'GEE', NULL, 'GIELELEC', 'MEXUnADMSUPDCEITLGIN03GIELELECOB08'),
    (180, 6, 35, 'Economía', 'GE', NULL, 'GIECONOM', 'MEXUnADMSUPDCEITLGIN01GIECONOMOB08'),
    (181, 6, 573, 'Distribución de planta y manejo de materiales', 'GIDIPMMA', 'MEXUnADMSUPDCEITLGIN08GIDIPMMAOB08', 'GIDIPMMA', 'MEXUnADMSUPDCEITLGIN08GIDIPMMAOB08'),
    (182, 6, 98, 'Dibujo industrial', 'GDI', NULL, 'GIDIINDU', 'MEXUnADMSUPDCEITLGIN02GIDIINDUOB08'),
    (183, 6, 556, 'Desarrollo de productos y servicios', 'GIDEPSER', 'MEXUnADMSUPDCEITLGIN07GIDEPSEROB08', 'GIDEPSER', 'MEXUnADMSUPDCEITLGIN07GIDEPSEROB08'),
    (184, 6, 192, 'Control de calidad y Seis Sigma', 'GCCSS', NULL, 'GICOCSSI', 'MEXUnADMSUPDCEITLGIN04GICOCSSIOB08'),
    (185, 6, 193, 'Contabilidad de costos', 'GCC', NULL, 'GICOCOST', 'MEXUnADMSUPDCEITLGIN04GICOCOSTOB08'),
    (186, 6, 104, 'Cálculo', 'GC', NULL, 'GICALCUL', 'MEXUnADMSUPDCEITLGIN02GICALCULOB08'),
    (187, 6, 483, 'Automatismo industrial', 'GAI', NULL, 'GIAUINDU', 'MEXUnADMSUPDCEITLGIN06GIAUINDUOB08'),
    (188, 6, 146, 'Análisis y diseño de sistemas de información', 'GADSI', NULL, 'GIANDSIN', 'MEXUnADMSUPDCEITLGIN03GIANDSINOB08'),
    (189, 6, 117, 'Álgebra lineal', 'GAL', NULL, 'GIALLINE', 'MEXUnADMSUPDCEITLGIN02GIALLINEOB08'),
    (190, 6, 253, 'Administración de operaciones', 'GAO', NULL, 'GIADOPER', 'MEXUnADMSUPDCEITLGIN05GIADOPEROB08'),
    (191, 6, 255, 'Administración del mantenimiento industrial', 'GAMI', NULL, 'GIADMIND', 'MEXUnADMSUPDCEITLGIN05GIADMINDOB08'),
    (192, 6, 195, 'Administración de calidad total', 'GACT', NULL, 'GIADCTOT', 'MEXUnADMSUPDCEITLGIN04GIADCTOTOB08'),
    (307, 6, 164, 'Bases de la investigación documental', 'GBID', NULL, 'BAIDOCUM', 'MEXUnADMSUPDCEITLGIN03BAIDOCUMOP06'),
    (308, 6, 432, 'Bases de la investigación documental', 'GBID', NULL, 'BAIDOCUM', 'MEXUnADMSUPDCEITLGIN03BAIDOCUMOP06'),
    (319, 6, 430, 'Bases de la investigación en campo', 'GBIC', NULL, 'BAICAMPO', 'MEXUnADMSUPDCEITLGIN03BAICAMPOOP06'),
    (320, 6, 163, 'Bases de la investigación en campo', 'GBIC', NULL, 'BAICAMPO', 'MEXUnADMSUPDCEITLGIN03BAICAMPOOP06'),
    (331, 6, 213, 'Antecedentes de los derechos humanos', 'GADH', NULL, 'ANDHUMAN', 'MEXUnADMSUPDCEITLGIN02ANDHUMANOP06'),
    (332, 6, 510, 'Antecedentes de los derechos humanos', 'GADH', NULL, 'ANDHUMAN', 'MEXUnADMSUPDCEITLGIN02ANDHUMANOP06'),
    (6, 7, 40, 'Uso de la tecnología en el aprendizaje', 'SUTA', NULL, 'USTAPREN', 'MEXUnADMSUPDCSBALSAL01USTAPRENOP06'),
    (7, 7, 41, 'Uso de la tecnología en el aprendizaje', 'SUTA', NULL, 'USTAPREN', 'MEXUnADMSUPDCSBALSAL01USTAPRENOP06'),
    (14, 7, 474, 'Transferencia tecnológica para la seguridad alimentaria', 'STTSA', NULL, 'SATRTSAL', 'MEXUnADMSUPDCSBALSAL06SATRTSALOB08'),
    (15, 7, 26, 'Sustentabilidad y alimentación', 'SSA', NULL, 'SASUALIM', 'MEXUnADMSUPDCSBALSAL01SASUALIMOB08'),
    (18, 7, 557, 'Seminario de titulación 01', 'SASTIT01', 'MEXUnADMSUPDCSBALSAL07SASTIT01OB10', 'SASTIT01', 'MEXUnADMSUPDCSBALSAL07SASTIT01OB10'),
    (19, 7, 473, 'Sociología de los alimentos', 'SSAS', NULL, 'SASOALIM', 'MEXUnADMSUPDCSBALSAL06SASOALIMOB08'),
    (20, 7, 150, 'Sistemas de vigilancia epidemiológica y nutricional', 'SSVEN', NULL, 'SASIVENU', 'MEXUnADMSUPDCSBALSAL03SASIVENUOB08'),
    (21, 7, 86, 'Sistemas de gestión de la inocuidad alimentaria', 'SSGIA', NULL, 'SASIGIAL', 'MEXUnADMSUPDCSBALSAL02SASIGIALOB08'),
    (22, 7, 121, 'Regularización y normalización en materia de alimentos', 'SRNMA', NULL, 'SARENMAL', 'MEXUnADMSUPDCSBALSAL02SARENMALOB08'),
    (23, 7, 478, 'Políticas públicas de seguridad alimentaria', 'SPPSA', NULL, 'SAPOPSAL', 'MEXUnADMSUPDCSBALSAL06SAPOPSALOB08'),
    (24, 7, 108, 'Nutrición y alimentación', 'SNA', NULL, 'SANUALIM', 'MEXUnADMSUPDCSBALSAL02SANUALIMOB08'),
    (25, 7, 151, 'Normas mexicanas de alimentos', 'SNMA', NULL, 'SANOMALI', 'MEXUnADMSUPDCSBALSAL03SANOMALIOB08'),
    (26, 7, 477, 'Modelos matemáticos aplicados a la seguridad alimentaria', 'SMMASA', NULL, 'SAMOMASA', 'MEXUnADMSUPDCSBALSAL06SAMOMASAOB08'),
    (27, 7, 242, 'Medio ambiente y producción de alimentos', 'SMAPA', NULL, 'SAMEAPAL', 'MEXUnADMSUPDCSBALSAL05SAMEAPALOB08'),
    (28, 7, 18, 'Introducción a la seguridad alimentaria', 'SISA', NULL, 'SAINSALI', 'MEXUnADMSUPDCSBALSAL01SAINSALIOB08'),
    (29, 7, 241, 'Intervención alimentaria', 'SIA', NULL, 'SAINALIM', 'MEXUnADMSUPDCSBALSAL05SAINALIMOB08'),
    (30, 7, 243, 'Herramientas de investigación en campo', 'SHIC', NULL, 'SAHEICAM', 'MEXUnADMSUPDCSBALSAL05SAHEICAMOB08'),
    (31, 7, 558, 'Gestión de proyectos alimentarios', 'SAGEPALI', 'MEXUnADMSUPDCSBALSAL07SAGEPALIOB08', 'SAGEPALI', 'MEXUnADMSUPDCSBALSAL07SAGEPALIOB08'),
    (32, 7, 559, 'Evaluación de proyectos alimentarios', 'SAEVPALI', 'MEXUnADMSUPDCSBALSAL07SAEVPALIOB08', 'SAEVPALI', 'MEXUnADMSUPDCSBALSAL07SAEVPALIOB08'),
    (33, 7, 239, 'Ética en la acción alimentaria', 'SEAA', NULL, 'SAETAALI', 'MEXUnADMSUPDCSBALSAL05SAETAALIOB08'),
    (34, 7, 475, 'Emprendimiento y seguridad alimentaria', 'SESA', NULL, 'SAEMSALI', 'MEXUnADMSUPDCSBALSAL06SAEMSALIOB08'),
    (35, 7, 118, 'Economía mexicana actual', 'SEMA', NULL, 'SAECMACT', 'MEXUnADMSUPDCSBALSAL02SAECMACTOB08'),
    (36, 7, 240, 'Economía circular', 'SEC', NULL, 'SAECCIRC', 'MEXUnADMSUPDCSBALSAL05SAECCIRCOB08'),
    (37, 7, 560, 'Diseño de políticas públicas en seguridad alimentaria', 'SADIPPSA', 'MEXUnADMSUPDCSBALSAL07SADIPPSAOB08', 'SADIPPSA', 'MEXUnADMSUPDCSBALSAL07SADIPPSAOB08'),
    (38, 7, 476, 'Distribución y almacenamiento', 'SDA', NULL, 'SADIALMA', 'MEXUnADMSUPDCSBALSAL06SADIALMAOB08'),
    (39, 7, 238, 'Desarrollo humano', 'SDH', NULL, 'SADEHUMA', 'MEXUnADMSUPDCSBALSAL05SADEHUMAOB08'),
    (40, 7, 189, 'Cadena de valor en la industria alimentaria', 'SCVIA', NULL, 'SACAVIAL', 'MEXUnADMSUPDCSBALSAL04SACAVIALOB08'),
    (41, 7, 188, 'Análisis y procesamiento de información en seguridad alimentaria', 'SAPISA', NULL, 'SAANPISA', 'MEXUnADMSUPDCSBALSAL04SAANPISAOB08'),
    (42, 7, 152, 'Análisis económicos', 'SAE', NULL, 'SAANECON', 'MEXUnADMSUPDCSBALSAL03SAANECONOB08'),
    (43, 7, 23, 'Antropología de la alimentación', 'SAA', NULL, 'SAANALIM', 'MEXUnADMSUPDCSBALSAL01SAANALIMOB08'),
    (44, 7, 153, 'Alimentos y educación', 'SAEN', NULL, 'SAALEDUC', 'MEXUnADMSUPDCSBALSAL03SAALEDUCOB08'),
    (45, 7, 21, 'Alimentación y derechos humanos', 'SADH', NULL, 'SAALDHUM', 'MEXUnADMSUPDCSBALSAL01SAALDHUMOB08'),
    (46, 7, 190, 'Administración pública', 'SAP', NULL, 'SAADPUBL', 'MEXUnADMSUPDCSBALSAL04SAADPUBLOB08'),
    (47, 7, 191, 'Administración privada', 'SAPA', NULL, 'SAADPRIV', 'MEXUnADMSUPDCSBALSAL04SAADPRIVOB08'),
    (52, 7, 52, 'Redacción en contextos virtuales', 'SRCV', NULL, 'RECVIRTU', 'MEXUnADMSUPDCSBALSAL01RECVIRTUOP06'),
    (53, 7, 53, 'Redacción en contextos virtuales', 'SRCV', NULL, 'RECVIRTU', 'MEXUnADMSUPDCSBALSAL01RECVIRTUOP06'),
    (64, 7, 435, 'La redacción académica', 'SRA', NULL, 'REACADEM', 'MEXUnADMSUPDCSBALSAL03REACADEMOP06'),
    (65, 7, 437, 'La redacción académica', 'SRA', NULL, 'REACADEM', 'MEXUnADMSUPDCSBALSAL03REACADEMOP06'),
    (76, 7, 78, 'Principios de la investigación', 'SPI', NULL, 'PRINVEST', 'MEXUnADMSUPDCSBALSAL01PRINVESTOP06'),
    (77, 7, 79, 'Principios de la investigación', 'SPI', NULL, 'PRINVEST', 'MEXUnADMSUPDCSBALSAL01PRINVESTOP06'),
    (88, 7, 112, 'Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social', 'SPGHRATRS', NULL, 'PGHRATRS', 'MEXUnADMSUPDCSBALSAL02PGHRATRSOP06'),
    (89, 7, 517, 'Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social', 'SPGHRATRS', NULL, 'PGHRATRS', 'MEXUnADMSUPDCSBALSAL02PGHRATRSOP06'),
    (100, 7, 519, 'Pensamiento crítico', 'SPC', NULL, 'PECRITIC', 'MEXUnADMSUPDCSBALSAL04PECRITICOP06'),
    (101, 7, 207, 'Pensamiento crítico', 'SPC', NULL, 'PECRITIC', 'MEXUnADMSUPDCSBALSAL04PECRITICOP06'),
    (112, 7, 204, 'México en el contexto mundial', 'SMCM', NULL, 'MECMUNDI', 'MEXUnADMSUPDCSBALSAL04MECMUNDIOP06'),
    (113, 7, 521, 'México en el contexto mundial', 'SMCM', NULL, 'MECMUNDI', 'MEXUnADMSUPDCSBALSAL04MECMUNDIOP06'),
    (124, 7, 516, 'Interaprendizaje en ambientes virtuales', 'SIAV', NULL, 'INAVIRTU', 'MEXUnADMSUPDCSBALSAL02INAVIRTUOP06'),
    (125, 7, 122, 'Interaprendizaje en ambientes virtuales', 'SIAV', NULL, 'INAVIRTU', 'MEXUnADMSUPDCSBALSAL02INAVIRTUOP06'),
    (148, 7, 520, 'Historia de México', 'SHM', NULL, 'HIMEXICO', 'MEXUnADMSUPDCSBALSAL04HIMEXICOOP06'),
    (149, 7, 522, 'Historia de México', 'SHM', NULL, 'HIMEXICO', 'MEXUnADMSUPDCSBALSAL04HIMEXICOOP06'),
    (309, 7, 166, 'Bases de la investigación documental', 'SBID', NULL, 'BAIDOCUM', 'MEXUnADMSUPDCSBALSAL03BAIDOCUMOP06'),
    (310, 7, 436, 'Bases de la investigación documental', 'SBID', NULL, 'BAIDOCUM', 'MEXUnADMSUPDCSBALSAL03BAIDOCUMOP06'),
    (321, 7, 434, 'Bases de la investigación en campo', 'SBIC', NULL, 'BAICAMPO', 'MEXUnADMSUPDCSBALSAL03BAICAMPOOP06'),
    (322, 7, 167, 'Bases de la investigación en campo', 'SBIC', NULL, 'BAICAMPO', 'MEXUnADMSUPDCSBALSAL03BAICAMPOOP06'),
    (333, 7, 214, 'Antecedentes de los derechos humanos', 'SADHS', NULL, 'ANDHUMAN', 'MEXUnADMSUPDCSBALSAL02ANDHUMANOP06'),
    (334, 7, 518, 'Antecedentes de los derechos humanos', 'SADHS', NULL, 'ANDHUMAN', 'MEXUnADMSUPDCSBALSAL02ANDHUMANOP06'),
    (12, 11, 65, 'Uso de la tecnología en el aprendizaje', 'DUTA', NULL, 'USTAPREN', 'MEXUnADMSUPDCSyALDER01USTAPRENOP06'),
    (13, 11, 67, 'Uso de la tecnología en el aprendizaje', 'DUTA', NULL, 'USTAPREN', 'MEXUnADMSUPDCSyALDER01USTAPRENOP06'),
    (58, 11, 68, 'Redacción en contextos virtuales', 'DRCV', NULL, 'RECVIRTU', 'MEXUnADMSUPDCSyALDER01RECVIRTUOP06'),
    (59, 11, 69, 'Redacción en contextos virtuales', 'DRCV', NULL, 'RECVIRTU', 'MEXUnADMSUPDCSyALDER01RECVIRTUOP06'),
    (70, 11, 439, 'La redacción académica', 'DRA', NULL, 'REACADEM', 'MEXUnADMSUPDCSyALDER03REACADEMOP06'),
    (71, 11, 441, 'La redacción académica', 'DRA', NULL, 'REACADEM', 'MEXUnADMSUPDCSyALDER03REACADEMOP06'),
    (82, 11, 74, 'Principios de la investigación', 'DPI', NULL, 'PRINVEST', 'MEXUnADMSUPDCSyALDER01PRINVESTOP06'),
    (83, 11, 75, 'Principios de la investigación', 'DPI', NULL, 'PRINVEST', 'MEXUnADMSUPDCSyALDER01PRINVESTOP06'),
    (94, 11, 96, 'Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social', 'DPGHRATRS', NULL, 'PGHRATRS', 'MEXUnADMSUPDCSyALDER02PGHRATRSOP06'),
    (95, 11, 524, 'Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social', 'DPGHRATRS', NULL, 'PGHRATRS', 'MEXUnADMSUPDCSyALDER02PGHRATRSOP06'),
    (106, 11, 526, 'Pensamiento crítico', 'DPC', NULL, 'PECRITIC', 'MEXUnADMSUPDCSyALDER04PECRITICOP06'),
    (107, 11, 205, 'Pensamiento crítico', 'DPC', NULL, 'PECRITIC', 'MEXUnADMSUPDCSyALDER04PECRITICOP06'),
    (118, 11, 206, 'México en el contexto mundial', 'DMCM', NULL, 'MECMUNDI', 'MEXUnADMSUPDCSyALDER04MECMUNDIOP06'),
    (119, 11, 529, 'México en el contexto mundial', 'DMCM', NULL, 'MECMUNDI', 'MEXUnADMSUPDCSyALDER04MECMUNDIOP06'),
    (130, 11, 523, 'Interaprendizaje en ambientes virtuales', 'DIAV', NULL, 'INAVIRTU', 'MEXUnADMSUPDCSyALDER02INAVIRTUOP06'),
    (131, 11, 107, 'Interaprendizaje en ambientes virtuales', 'DIAV', NULL, 'INAVIRTU', 'MEXUnADMSUPDCSyALDER02INAVIRTUOP06'),
    (154, 11, 527, 'Historia de México', 'DHM', NULL, 'HIMEXICO', 'MEXUnADMSUPDCSyALDER04HIMEXICOOP06'),
    (155, 11, 528, 'Historia de México', 'DHM', NULL, 'HIMEXICO', 'MEXUnADMSUPDCSyALDER04HIMEXICOOP06'),
    (193, 11, 139, 'Derechos de la persona y familia', 'DDPF', NULL, 'DEDEPFAM', 'MEXUnADMSUPDCSyALDER03DEDEPFAMOB08'),
    (230, 11, 541, 'Técnica legislativa', 'DETELEGI', 'MEXUnADMSUPDCSyALDER07DETELEGIOB08', 'DETELEGI', 'MEXUnADMSUPDCSyALDER07DETELEGIOB08'),
    (231, 11, 100, 'Teoría del Estado y Constitución', 'DTEC', NULL, 'DETEECON', 'MEXUnADMSUPDCSyALDER02DETEECONOB08'),
    (232, 11, 183, 'Teoría del delito y tipos de responsabilidad social', 'DTDTRS', NULL, 'DETEDTRS', 'MEXUnADMSUPDCSyALDER04DETEDTRSOB08'),
    (235, 11, 544, 'Seminario de titulación 01', 'DESTIT01', 'MEXUnADMSUPDCSyALDER07DESTIT01OB10', 'DESTIT01', 'MEXUnADMSUPDCSyALDER07DESTIT01OB10'),
    (236, 11, 138, 'Sociología', 'DS', NULL, 'DESOCIOL', 'MEXUnADMSUPDCSyALDER03DESOCIOLOB08'),
    (237, 11, 235, 'Sistema penal acusatorio y oral', 'DSPAO', NULL, 'DESIPAOR', 'MEXUnADMSUPDCSyALDER05DESIPAOROB08'),
    (238, 11, 233, 'Propiedad industrial', 'DPIL', NULL, 'DEPRINDU', 'MEXUnADMSUPDCSyALDER05DEPRINDUOB08'),
    (239, 11, 234, 'Mecanismos alternativos de resolución de conflictos', 'DMARC', NULL, 'DEMEARCO', 'MEXUnADMSUPDCSyALDER05DEMEARCOOB08'),
    (240, 11, 56, 'Integridad en el servicio público', 'DISP', NULL, 'DEINSPUB', 'MEXUnADMSUPDCSyALDER01DEINSPUBOB08'),
    (241, 11, 237, 'Instrumentos y mecanismos de protección de los derechos humanos', 'DIMPDH', NULL, 'DEINMPDH', 'MEXUnADMSUPDCSyALDER05DEINMPDHOB08'),
    (242, 11, 57, 'Historia del Derecho en México', 'DHDM', NULL, 'DEHIDMEX', 'MEXUnADMSUPDCSyALDER01DEHIDMEXOB08'),
    (243, 11, 85, 'Garantías constitucionales', 'DGC', NULL, 'DEGACONS', 'MEXUnADMSUPDCSyALDER02DEGACONSOB08'),
    (244, 11, 60, 'Filosofía del Derecho', 'DFD', NULL, 'DEFIDERE', 'MEXUnADMSUPDCSyALDER01DEFIDEREOB08'),
    (245, 11, 236, 'Etapas del proceso y estrategia del litigio', 'DEPEL', NULL, 'DEETPELI', 'MEXUnADMSUPDCSyALDER05DEETPELIOB08'),
    (246, 11, 64, 'Ética y Moral jurídica', 'DEMJ', NULL, 'DEETMJUR', 'MEXUnADMSUPDCSyALDER01DEETMJUROB08'),
    (247, 11, 140, 'Economía', 'DE', NULL, 'DEECONOM', 'MEXUnADMSUPDCSyALDER03DEECONOMOB08'),
    (248, 11, 91, 'Derecho a la seguridad social', 'DDSS', NULL, 'DEDESSOC', 'MEXUnADMSUPDCSyALDER02DEDESSOCOB08'),
    (249, 11, 462, 'Derecho de la responsabilidad civil y daños', 'DDRCD', NULL, 'DEDERCDA', 'MEXUnADMSUPDCSyALDER06DEDERCDAOB08'),
    (250, 11, 542, 'Derecho de la propiedad y registro', 'DEDEPREG', 'MEXUnADMSUPDCSyALDER07DEDEPREGOB08', 'DEDEPREG', 'MEXUnADMSUPDCSyALDER07DEDEPREGOB08'),
    (251, 11, 102, 'Derecho penal especial mexicano', 'DDPEM', NULL, 'DEDEPEME', 'MEXUnADMSUPDCSyALDER02DEDEPEMEOB08'),
    (252, 11, 543, 'Derecho laboral y relaciones laborales', 'DEDELRLA', 'MEXUnADMSUPDCSyALDER07DEDELRLAOB08', 'DEDELRLA', 'MEXUnADMSUPDCSyALDER07DEDELRLAOB08'),
    (253, 11, 463, 'Derecho fiscal y tributario', 'DDFT', NULL, 'DEDEFTRI', 'MEXUnADMSUPDCSyALDER06DEDEFTRIOB08'),
    (254, 11, 141, 'Derecho financiero y bancario', 'DDFB', NULL, 'DEDEFBAN', 'MEXUnADMSUPDCSyALDER03DEDEFBANOB08'),
    (255, 11, 464, 'Derecho de la empresa y emprendimiento', 'DDEE', NULL, 'DEDEEEMP', 'MEXUnADMSUPDCSyALDER06DEDEEEMPOB08'),
    (256, 11, 180, 'Derechos de los contratos y obligaciones', 'DDCO', NULL, 'DEDECOBL', 'MEXUnADMSUPDCSyALDER04DEDECOBLOB08'),
    (257, 11, 465, 'Derechos de contratos mercantiles y títulos valores', 'DDCMTV', NULL, 'DEDECMTV', 'MEXUnADMSUPDCSyALDER06DEDECMTVOB08'),
    (258, 11, 466, 'Derecho de la contratación internacional', 'DDCI', NULL, 'DEDECINT', 'MEXUnADMSUPDCSyALDER06DEDECINTOB08'),
    (259, 11, 232, 'Derechos de autor', 'DDA', NULL, 'DEDEAUTO', 'MEXUnADMSUPDCSyALDER05DEDEAUTOOB08'),
    (260, 11, 461, 'Derecho administrativo y control', 'DDAC', NULL, 'DEDEACON', 'MEXUnADMSUPDCSyALDER06DEDEACONOB08'),
    (261, 11, 181, 'Bases de derecho internacional público', 'DBDIP', NULL, 'DEBADIPU', 'MEXUnADMSUPDCSyALDER04DEBADIPUOB08'),
    (262, 11, 182, 'Antropología de la cultura en México', 'DACM', NULL, 'DEANCMEX', 'MEXUnADMSUPDCSyALDER04DEANCMEXOB08'),
    (315, 11, 158, 'Bases de la investigación documental', 'DBID', NULL, 'BAIDOCUM', 'MEXUnADMSUPDCSyALDER03BAIDOCUMOP06'),
    (316, 11, 440, 'Bases de la investigación documental', 'DBID', NULL, 'BAIDOCUM', 'MEXUnADMSUPDCSyALDER03BAIDOCUMOP06'),
    (327, 11, 438, 'Bases de la investigación en campo', 'DBIC', NULL, 'BAICAMPO', 'MEXUnADMSUPDCSyALDER03BAICAMPOOP06'),
    (328, 11, 159, 'Bases de la investigación en campo', 'DBIC', NULL, 'BAICAMPO', 'MEXUnADMSUPDCSyALDER03BAICAMPOOP06'),
    (339, 11, 211, 'Antecedentes de los derechos humanos', 'DADH', NULL, 'ANDHUMAN', 'MEXUnADMSUPDCSyALDER02ANDHUMANOP06'),
    (340, 11, 525, 'Antecedentes de los derechos humanos', 'DADH', NULL, 'ANDHUMAN', 'MEXUnADMSUPDCSyALDER02ANDHUMANOP06');

-- Un error por clave duplicada en pe2024_validacion indica la validaci?n que fall?.
INSERT INTO pe2024_validacion (etapa)
SELECT 'ERROR: alguna tabla no usa InnoDB'
WHERE (SELECT COUNT(*) FROM information_schema.TABLES
       WHERE TABLE_SCHEMA = DATABASE() AND ENGINE = 'InnoDB'
         AND TABLE_NAME IN ('tbl_ficha_descriptiva_programa', 'cat_nombres_planesyprogramas',
                            'tbl_inscripcion_resumen', 'tbl_inscripciones', 'tbl_eventos')) <> 5;

INSERT INTO pe2024_validacion (etapa)
SELECT 'ERROR: fichas o claves de origen distintas'
WHERE EXISTS (
    SELECT 1 FROM pe2024_claves_esperadas m
    LEFT JOIN tbl_ficha_descriptiva_programa f
      ON f.id_programa = m.id_programa AND f.id_plan = m.id_plan
     AND BINARY f.nombre_tentativo = BINARY m.nombre
    WHERE f.id_programa IS NULL OR NOT (
        (BINARY f.cve_programa <=> BINARY m.anterior
         AND BINARY f.identificador_final <=> BINARY m.anterior
         AND BINARY f.clave_movilidad <=> BINARY m.movilidad_anterior)
        OR (BINARY f.cve_programa <=> BINARY m.nueva
            AND BINARY f.identificador_final <=> BINARY m.nueva
            AND BINARY f.clave_movilidad <=> BINARY m.movilidad)
    )
);

-- Plan 3, ficha 32, fila 10: Uso de la tecnología en el aprendizaje.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'USTAPREN', identificador_final = 'USTAPREN', clave_movilidad = 'MEXUnADMSUPDCSyALCFP01USTAPRENOP06' WHERE id_plan = 3 AND id_programa = 32 AND BINARY cve_programa = 'CUTA' AND BINARY identificador_final = 'CUTA' AND clave_movilidad IS NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'USTAPREN' WHERE id = 16 AND programa_educativo = 'Contaduría y Finanzas Públicas' AND semestre = 1 AND bloque = '1' AND BINARY clave_asig = 'CUTA';
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'USTAPREN' WHERE id = 113 AND id_plan = 3 AND id_programa = 32 AND semestre = 1 AND bloque = '1' AND BINARY clave_asignatura = 'CUTA';
UPDATE tbl_inscripciones SET clave_asig = CASE WHEN BINARY clave_asig IN ('CUTA', 'CUTAB1S1') THEN CONCAT('USTAPREN', SUBSTRING(clave_asig, CHAR_LENGTH('CUTA') + 1)) ELSE clave_asig END, groupbase = CASE WHEN CONVERT(groupbase USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CFP-CUTA(B1S1|BS)?-' THEN CONCAT('CFP-USTAPREN', SUBSTRING(groupbase, CHAR_LENGTH('CFP-CUTA') + 1)) ELSE groupbase END WHERE idplan = 3 AND idprograma = 32 AND (BINARY clave_asig IN ('CUTA', 'CUTAB1S1') OR CONVERT(groupbase USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CFP-CUTA(B1S1|BS)?-');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('USTAPREN', SUBSTRING(cve_evento_cap, CHAR_LENGTH('CUTA') + 1)) WHERE id_programa = 32 AND CONVERT(cve_evento_cap USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CUTA(B1S1)?-';

-- Plan 3, ficha 34, fila 11: Uso de la tecnología en el aprendizaje.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'USTAPREN', identificador_final = 'USTAPREN', clave_movilidad = 'MEXUnADMSUPDCSyALCFP01USTAPRENOP06' WHERE id_plan = 3 AND id_programa = 34 AND BINARY cve_programa = 'CUTA' AND BINARY identificador_final = 'CUTA' AND clave_movilidad IS NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'USTAPREN' WHERE id = 21 AND programa_educativo = 'Contaduría y Finanzas Públicas' AND semestre = 1 AND bloque = '2' AND BINARY clave_asig = 'CUTA';
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'USTAPREN' WHERE id = 115 AND id_plan = 3 AND id_programa = 34 AND semestre = 1 AND bloque = '2' AND BINARY clave_asignatura = 'CUTA';
UPDATE tbl_inscripciones SET clave_asig = CASE WHEN BINARY clave_asig IN ('CUTA', 'CUTAB2S1') THEN CONCAT('USTAPREN', SUBSTRING(clave_asig, CHAR_LENGTH('CUTA') + 1)) ELSE clave_asig END, groupbase = CASE WHEN CONVERT(groupbase USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CFP-CUTA(B2S1|BS)?-' THEN CONCAT('CFP-USTAPREN', SUBSTRING(groupbase, CHAR_LENGTH('CFP-CUTA') + 1)) ELSE groupbase END WHERE idplan = 3 AND idprograma = 34 AND (BINARY clave_asig IN ('CUTA', 'CUTAB2S1') OR CONVERT(groupbase USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CFP-CUTA(B2S1|BS)?-');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('USTAPREN', SUBSTRING(cve_evento_cap, CHAR_LENGTH('CUTA') + 1)) WHERE id_programa = 34 AND CONVERT(cve_evento_cap USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CUTA(B2S1)?-';

-- Plan 3, ficha 47, fila 56: Redacción en contextos virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'RECVIRTU', identificador_final = 'RECVIRTU', clave_movilidad = 'MEXUnADMSUPDCSyALCFP01RECVIRTUOP06' WHERE id_plan = 3 AND id_programa = 47 AND BINARY cve_programa = 'CRCV' AND BINARY identificador_final = 'CRCV' AND clave_movilidad IS NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'RECVIRTU' WHERE id = 17 AND programa_educativo = 'Contaduría y Finanzas Públicas' AND semestre = 1 AND bloque = '1' AND BINARY clave_asig = 'CRCV';
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'RECVIRTU' WHERE id = 127 AND id_plan = 3 AND id_programa = 47 AND semestre = 1 AND bloque = '1' AND BINARY clave_asignatura = 'CRCV';
UPDATE tbl_inscripciones SET clave_asig = CASE WHEN BINARY clave_asig IN ('CRCV', 'CRCVB1S1') THEN CONCAT('RECVIRTU', SUBSTRING(clave_asig, CHAR_LENGTH('CRCV') + 1)) ELSE clave_asig END, groupbase = CASE WHEN CONVERT(groupbase USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CFP-CRCV(B1S1|BS)?-' THEN CONCAT('CFP-RECVIRTU', SUBSTRING(groupbase, CHAR_LENGTH('CFP-CRCV') + 1)) ELSE groupbase END WHERE idplan = 3 AND idprograma = 47 AND (BINARY clave_asig IN ('CRCV', 'CRCVB1S1') OR CONVERT(groupbase USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CFP-CRCV(B1S1|BS)?-');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('RECVIRTU', SUBSTRING(cve_evento_cap, CHAR_LENGTH('CRCV') + 1)) WHERE id_programa = 47 AND CONVERT(cve_evento_cap USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CRCV(B1S1)?-';

-- Plan 3, ficha 49, fila 57: Redacción en contextos virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'RECVIRTU', identificador_final = 'RECVIRTU', clave_movilidad = 'MEXUnADMSUPDCSyALCFP01RECVIRTUOP06' WHERE id_plan = 3 AND id_programa = 49 AND BINARY cve_programa = 'CRCV' AND BINARY identificador_final = 'CRCV' AND clave_movilidad IS NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'RECVIRTU' WHERE id = 22 AND programa_educativo = 'Contaduría y Finanzas Públicas' AND semestre = 1 AND bloque = '2' AND BINARY clave_asig = 'CRCV';
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'RECVIRTU' WHERE id = 129 AND id_plan = 3 AND id_programa = 49 AND semestre = 1 AND bloque = '2' AND BINARY clave_asignatura = 'CRCV';
UPDATE tbl_inscripciones SET clave_asig = CASE WHEN BINARY clave_asig IN ('CRCV', 'CRCVB2S1') THEN CONCAT('RECVIRTU', SUBSTRING(clave_asig, CHAR_LENGTH('CRCV') + 1)) ELSE clave_asig END, groupbase = CASE WHEN CONVERT(groupbase USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CFP-CRCV(B2S1|BS)?-' THEN CONCAT('CFP-RECVIRTU', SUBSTRING(groupbase, CHAR_LENGTH('CFP-CRCV') + 1)) ELSE groupbase END WHERE idplan = 3 AND idprograma = 49 AND (BINARY clave_asig IN ('CRCV', 'CRCVB2S1') OR CONVERT(groupbase USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CFP-CRCV(B2S1|BS)?-');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('RECVIRTU', SUBSTRING(cve_evento_cap, CHAR_LENGTH('CRCV') + 1)) WHERE id_programa = 49 AND CONVERT(cve_evento_cap USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CRCV(B2S1)?-';

-- Plan 3, ficha 421, fila 68: La redacción académica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'REACADEM', identificador_final = 'REACADEM', clave_movilidad = 'MEXUnADMSUPDCSyALCFP03REACADEMOP06' WHERE id_plan = 3 AND id_programa = 421 AND BINARY cve_programa = 'CRA' AND BINARY identificador_final = 'CRA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'REACADEM' WHERE ((id = 114 AND BINARY clave_asig <=> 'CRA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'REACADEM' WHERE ((id = 472 AND BINARY clave_asignatura <=> 'CRA')) AND id_plan = 3 AND id_programa = 421;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('REACADEM', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'REACADEM') WHERE idplan = 3 AND idprograma = 421 AND BINARY clave_asig IN ('CRA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CRABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('REACADEM', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 421 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CRAB1S3');

-- Plan 3, ficha 419, fila 69: La redacción académica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'REACADEM', identificador_final = 'REACADEM', clave_movilidad = 'MEXUnADMSUPDCSyALCFP03REACADEMOP06' WHERE id_plan = 3 AND id_programa = 419 AND BINARY cve_programa = 'CRA' AND BINARY identificador_final = 'CRA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'REACADEM' WHERE ((id = 119 AND BINARY clave_asig <=> 'CRA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'REACADEM' WHERE ((id = 470 AND BINARY clave_asignatura <=> 'CRA')) AND id_plan = 3 AND id_programa = 419;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('REACADEM', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'REACADEM') WHERE idplan = 3 AND idprograma = 419 AND BINARY clave_asig IN ('CRA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CRABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('REACADEM', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 419 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CRAB2S3');

-- Plan 3, ficha 70, fila 80: Principios de la investigación.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PRINVEST', identificador_final = 'PRINVEST', clave_movilidad = 'MEXUnADMSUPDCSyALCFP01PRINVESTOP06' WHERE id_plan = 3 AND id_programa = 70 AND BINARY cve_programa = 'CPI' AND BINARY identificador_final = 'CPI' AND clave_movilidad IS NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PRINVEST' WHERE id = 18 AND programa_educativo = 'Contaduría y Finanzas Públicas' AND semestre = 1 AND bloque = '1' AND BINARY clave_asig = 'CPI';
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PRINVEST' WHERE id = 144 AND id_plan = 3 AND id_programa = 70 AND semestre = 1 AND bloque = '1' AND BINARY clave_asignatura = 'CPI';
UPDATE tbl_inscripciones SET clave_asig = CASE WHEN BINARY clave_asig IN ('CPI', 'CPIB1S1') THEN CONCAT('PRINVEST', SUBSTRING(clave_asig, CHAR_LENGTH('CPI') + 1)) ELSE clave_asig END, groupbase = CASE WHEN CONVERT(groupbase USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CFP-CPI(B1S1|BS)?-' THEN CONCAT('CFP-PRINVEST', SUBSTRING(groupbase, CHAR_LENGTH('CFP-CPI') + 1)) ELSE groupbase END WHERE idplan = 3 AND idprograma = 70 AND (BINARY clave_asig IN ('CPI', 'CPIB1S1') OR CONVERT(groupbase USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CFP-CPI(B1S1|BS)?-');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PRINVEST', SUBSTRING(cve_evento_cap, CHAR_LENGTH('CPI') + 1)) WHERE id_programa = 70 AND CONVERT(cve_evento_cap USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CPI(B1S1)?-';

-- Plan 3, ficha 71, fila 81: Principios de la investigación.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PRINVEST', identificador_final = 'PRINVEST', clave_movilidad = 'MEXUnADMSUPDCSyALCFP01PRINVESTOP06' WHERE id_plan = 3 AND id_programa = 71 AND BINARY cve_programa = 'CPI' AND BINARY identificador_final = 'CPI' AND clave_movilidad IS NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PRINVEST' WHERE id = 23 AND programa_educativo = 'Contaduría y Finanzas Públicas' AND semestre = 1 AND bloque = '2' AND BINARY clave_asig = 'CPI';
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PRINVEST' WHERE id = 145 AND id_plan = 3 AND id_programa = 71 AND semestre = 1 AND bloque = '2' AND BINARY clave_asignatura = 'CPI';
UPDATE tbl_inscripciones SET clave_asig = CASE WHEN BINARY clave_asig IN ('CPI', 'CPIB2S1') THEN CONCAT('PRINVEST', SUBSTRING(clave_asig, CHAR_LENGTH('CPI') + 1)) ELSE clave_asig END, groupbase = CASE WHEN CONVERT(groupbase USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CFP-CPI(B2S1|BS)?-' THEN CONCAT('CFP-PRINVEST', SUBSTRING(groupbase, CHAR_LENGTH('CFP-CPI') + 1)) ELSE groupbase END WHERE idplan = 3 AND idprograma = 71 AND (BINARY clave_asig IN ('CPI', 'CPIB2S1') OR CONVERT(groupbase USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CFP-CPI(B2S1|BS)?-');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PRINVEST', SUBSTRING(cve_evento_cap, CHAR_LENGTH('CPI') + 1)) WHERE id_programa = 71 AND CONVERT(cve_evento_cap USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CPI(B2S1)?-';

-- Plan 3, ficha 111, fila 92: Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PGHRATRS', identificador_final = 'PGHRATRS', clave_movilidad = 'MEXUnADMSUPDCSyALCFP02PGHRATRSOP06' WHERE id_plan = 3 AND id_programa = 111 AND BINARY cve_programa = 'CPGHRATRS' AND BINARY identificador_final = 'CPGHRATRS' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PGHRATRS' WHERE ((id = 72 AND BINARY clave_asig <=> 'CPGHRATRS'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PGHRATRS' WHERE ((id = 179 AND BINARY clave_asignatura <=> 'CPGHRATRS')) AND id_plan = 3 AND id_programa = 111;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PGHRATRS', SUBSTRING(clave_asig, 10)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 9, 'PGHRATRS') WHERE idplan = 3 AND idprograma = 111 AND BINARY clave_asig IN ('CPGHRATRS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CPGHRATRSB1S2', 'CFP-CPGHRATRSBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PGHRATRS', SUBSTRING(cve_evento_cap, 10)) WHERE id_programa = 111 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CPGHRATRSB1S2');

-- Plan 3, ficha 489, fila 93: Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PGHRATRS', identificador_final = 'PGHRATRS', clave_movilidad = 'MEXUnADMSUPDCSyALCFP02PGHRATRSOP06' WHERE id_plan = 3 AND id_programa = 489 AND BINARY cve_programa = 'CPGHRATRS' AND BINARY identificador_final = 'CPGHRATRS' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PGHRATRS', SUBSTRING(clave_asig, 10)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 9, 'PGHRATRS') WHERE idplan = 3 AND idprograma = 489 AND BINARY clave_asig IN ('CPGHRATRS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CPGHRATRSBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PGHRATRS', SUBSTRING(cve_evento_cap, 10)) WHERE id_programa = 489 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CPGHRATRSB2S2');

-- Plan 3, ficha 492, fila 104: Pensamiento crítico.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PECRITIC', identificador_final = 'PECRITIC', clave_movilidad = 'MEXUnADMSUPDCSyALCFP04PECRITICOP06' WHERE id_plan = 3 AND id_programa = 492 AND BINARY cve_programa = 'CPC' AND BINARY identificador_final = 'CPC' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PECRITIC', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PECRITIC') WHERE idplan = 3 AND idprograma = 492 AND BINARY clave_asig IN ('CPC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CPCBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PECRITIC', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 492 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CPCB1S4');

-- Plan 3, ficha 197, fila 105: Pensamiento crítico.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PECRITIC', identificador_final = 'PECRITIC', clave_movilidad = 'MEXUnADMSUPDCSyALCFP04PECRITICOP06' WHERE id_plan = 3 AND id_programa = 197 AND BINARY cve_programa = 'CPC' AND BINARY identificador_final = 'CPC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PECRITIC' WHERE ((id = 207 AND BINARY clave_asig <=> 'CPC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PECRITIC' WHERE ((id = 254 AND BINARY clave_asignatura <=> 'CPC')) AND id_plan = 3 AND id_programa = 197;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PECRITIC', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PECRITIC') WHERE idplan = 3 AND idprograma = 197 AND BINARY clave_asig IN ('CPC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CPCB2S4', 'CFP-CPCBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PECRITIC', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 197 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CPCB2S4');

-- Plan 3, ficha 196, fila 116: México en el contexto mundial.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'MECMUNDI', identificador_final = 'MECMUNDI', clave_movilidad = 'MEXUnADMSUPDCSyALCFP04MECMUNDIOP06' WHERE id_plan = 3 AND id_programa = 196 AND BINARY cve_programa = 'CMCM' AND BINARY identificador_final = 'CMCM' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'MECMUNDI' WHERE ((id = 204 AND BINARY clave_asig <=> 'CMCM'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'MECMUNDI' WHERE ((id = 253 AND BINARY clave_asignatura <=> 'CMCM')) AND id_plan = 3 AND id_programa = 196;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('MECMUNDI', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'MECMUNDI') WHERE idplan = 3 AND idprograma = 196 AND BINARY clave_asig IN ('CMCM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CMCMB1S4', 'CFP-CMCMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('MECMUNDI', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 196 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CMCMB1S4');

-- Plan 3, ficha 494, fila 117: México en el contexto mundial.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'MECMUNDI', identificador_final = 'MECMUNDI', clave_movilidad = 'MEXUnADMSUPDCSyALCFP04MECMUNDIOP06' WHERE id_plan = 3 AND id_programa = 494 AND BINARY cve_programa = 'CMCM' AND BINARY identificador_final = 'CMCM' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('MECMUNDI', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'MECMUNDI') WHERE idplan = 3 AND idprograma = 494 AND BINARY clave_asig IN ('CMCM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CMCMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('MECMUNDI', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 494 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CMCMB2S4');

-- Plan 3, ficha 488, fila 128: Interaprendizaje en ambientes virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'INAVIRTU', identificador_final = 'INAVIRTU', clave_movilidad = 'MEXUnADMSUPDCSyALCFP02INAVIRTUOP06' WHERE id_plan = 3 AND id_programa = 488 AND BINARY cve_programa = 'CIAV' AND BINARY identificador_final = 'CIAV' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('INAVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'INAVIRTU') WHERE idplan = 3 AND idprograma = 488 AND BINARY clave_asig IN ('CIAV') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CIAVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('INAVIRTU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 488 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CIAVB1S2');

-- Plan 3, ficha 114, fila 129: Interaprendizaje en ambientes virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'INAVIRTU', identificador_final = 'INAVIRTU', clave_movilidad = 'MEXUnADMSUPDCSyALCFP02INAVIRTUOP06' WHERE id_plan = 3 AND id_programa = 114 AND BINARY cve_programa = 'CIAV' AND BINARY identificador_final = 'CIAV' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'INAVIRTU' WHERE ((id = 75 AND BINARY clave_asig <=> 'CIAV'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'INAVIRTU' WHERE ((id = 182 AND BINARY clave_asignatura <=> 'CIAV')) AND id_plan = 3 AND id_programa = 114;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('INAVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'INAVIRTU') WHERE idplan = 3 AND idprograma = 114 AND BINARY clave_asig IN ('CIAV') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CIAVB2S2', 'CFP-CIAVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('INAVIRTU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 114 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CIAVB2S2');

-- Plan 3, ficha 491, fila 152: Historia de México.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'HIMEXICO', identificador_final = 'HIMEXICO', clave_movilidad = 'MEXUnADMSUPDCSyALCFP04HIMEXICOOP06' WHERE id_plan = 3 AND id_programa = 491 AND BINARY cve_programa = 'CHM' AND BINARY identificador_final = 'CHM' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('HIMEXICO', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'HIMEXICO') WHERE idplan = 3 AND idprograma = 491 AND BINARY clave_asig IN ('CHM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CHMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('HIMEXICO', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 491 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CHMB1S4');

-- Plan 3, ficha 493, fila 153: Historia de México.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'HIMEXICO', identificador_final = 'HIMEXICO', clave_movilidad = 'MEXUnADMSUPDCSyALCFP04HIMEXICOOP06' WHERE id_plan = 3 AND id_programa = 493 AND BINARY cve_programa = 'CHM' AND BINARY identificador_final = 'CHM' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('HIMEXICO', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'HIMEXICO') WHERE idplan = 3 AND idprograma = 493 AND BINARY clave_asig IN ('CHM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CHMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('HIMEXICO', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 493 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CHMB2S4');

-- Plan 3, ficha 535, fila 263: Transparencia y rendición de cuentas.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFTRRCUE', identificador_final = 'CFTRRCUE', clave_movilidad = 'MEXUnADMSUPDCSyALCFP07CFTRRCUEOB08' WHERE id_plan = 3 AND id_programa = 535 AND BINARY cve_programa = 'CFTRRCUE' AND BINARY identificador_final = 'CFTRRCUE' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSyALCFP07CFTRRCUEOB08';

-- Plan 3, ficha 12, fila 264: Tipos de organizaciones.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFTIORGA', identificador_final = 'CFTIORGA', clave_movilidad = 'MEXUnADMSUPDCSyALCFP01CFTIORGAOB08' WHERE id_plan = 3 AND id_programa = 12 AND BINARY cve_programa = 'CTO' AND BINARY identificador_final = 'CTO' AND clave_movilidad IS NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFTIORGA' WHERE id = 15 AND programa_educativo = 'Contaduría y Finanzas Públicas' AND semestre = 1 AND bloque = '1' AND BINARY clave_asig = 'CTO';
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFTIORGA' WHERE id = 101 AND id_plan = 3 AND id_programa = 12 AND semestre = 1 AND bloque = '1' AND BINARY clave_asignatura = 'CTO';
UPDATE tbl_inscripciones SET clave_asig = CASE WHEN BINARY clave_asig IN ('CTO', 'CTOB1S1') THEN CONCAT('CFTIORGA', SUBSTRING(clave_asig, CHAR_LENGTH('CTO') + 1)) ELSE clave_asig END, groupbase = CASE WHEN CONVERT(groupbase USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CFP-CTO(B1S1|BS)?-' THEN CONCAT('CFP-CFTIORGA', SUBSTRING(groupbase, CHAR_LENGTH('CFP-CTO') + 1)) ELSE groupbase END WHERE idplan = 3 AND idprograma = 12 AND (BINARY clave_asig IN ('CTO', 'CTOB1S1') OR CONVERT(groupbase USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CFP-CTO(B1S1|BS)?-');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFTIORGA', SUBSTRING(cve_evento_cap, CHAR_LENGTH('CTO') + 1)) WHERE id_programa = 12 AND CONVERT(cve_evento_cap USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CTO(B1S1)?-';

-- Plan 3, ficha 565, fila 265: Seminario de titulación 03.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFSTIT03', identificador_final = 'CFSTIT03', clave_movilidad = 'MEXUnADMSUPDCSyALCFP08CFSTIT03OB10' WHERE id_plan = 3 AND id_programa = 565 AND BINARY cve_programa = 'CFSTIT03' AND BINARY identificador_final = 'CFSTIT03' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSyALCFP08CFSTIT03OB10';

-- Plan 3, ficha 563, fila 266: Seminario de titulación 02.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFSTIT02', identificador_final = 'CFSTIT02', clave_movilidad = 'MEXUnADMSUPDCSyALCFP08CFSTIT02OB10' WHERE id_plan = 3 AND id_programa = 563 AND BINARY cve_programa = 'CFSTIT02' AND BINARY identificador_final = 'CFSTIT02' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSyALCFP08CFSTIT02OB10';

-- Plan 3, ficha 538, fila 267: Seminario de titulación 01.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFSTIT01', identificador_final = 'CFSTIT01', clave_movilidad = 'MEXUnADMSUPDCSyALCFP07CFSTIT01OB10' WHERE id_plan = 3 AND id_programa = 538 AND BINARY cve_programa = 'CFSTIT01' AND BINARY identificador_final = 'CFSTIT01' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSyALCFP07CFSTIT01OB10';

-- Plan 3, ficha 131, fila 268: Sistema Nacional de Planeación Democrática.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFSINPDE', identificador_final = 'CFSINPDE', clave_movilidad = 'MEXUnADMSUPDCSyALCFP03CFSINPDEOB08' WHERE id_plan = 3 AND id_programa = 131 AND BINARY cve_programa = 'CSNPD' AND BINARY identificador_final = 'CSNPD' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFSINPDE' WHERE ((id = 110 AND BINARY clave_asig <=> 'CSNPD'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFSINPDE' WHERE ((id = 197 AND BINARY clave_asignatura <=> 'CSNPD')) AND id_plan = 3 AND id_programa = 131;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFSINPDE', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'CFSINPDE') WHERE idplan = 3 AND idprograma = 131 AND BINARY clave_asig IN ('CSNPD') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CSNPDB1S3', 'CFP-CSNPDBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFSINPDE', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 131 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CSNPDB1S3');

-- Plan 3, ficha 22, fila 269: El servidor público en la administración gubernamental.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFSEPAGU', identificador_final = 'CFSEPAGU', clave_movilidad = 'MEXUnADMSUPDCSyALCFP01CFSEPAGUOB08' WHERE id_plan = 3 AND id_programa = 22 AND BINARY cve_programa = 'CSPAG' AND BINARY identificador_final = 'CSPAG' AND clave_movilidad IS NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFSEPAGU' WHERE id = 19 AND programa_educativo = 'Contaduría y Finanzas Públicas' AND semestre = 1 AND bloque = '2' AND BINARY clave_asig = 'CSPAG';
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFSEPAGU' WHERE id = 106 AND id_plan = 3 AND id_programa = 22 AND semestre = 1 AND bloque = '2' AND BINARY clave_asignatura = 'CSPAG';
UPDATE tbl_inscripciones SET clave_asig = CASE WHEN BINARY clave_asig IN ('CSPAG', 'CSPAGB2S1') THEN CONCAT('CFSEPAGU', SUBSTRING(clave_asig, CHAR_LENGTH('CSPAG') + 1)) ELSE clave_asig END, groupbase = CASE WHEN CONVERT(groupbase USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CFP-CSPAG(B2S1|BS)?-' THEN CONCAT('CFP-CFSEPAGU', SUBSTRING(groupbase, CHAR_LENGTH('CFP-CSPAG') + 1)) ELSE groupbase END WHERE idplan = 3 AND idprograma = 22 AND (BINARY clave_asig IN ('CSPAG', 'CSPAGB2S1') OR CONVERT(groupbase USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CFP-CSPAG(B2S1|BS)?-');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFSEPAGU', SUBSTRING(cve_evento_cap, CHAR_LENGTH('CSPAG') + 1)) WHERE id_programa = 22 AND CONVERT(cve_evento_cap USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CSPAG(B2S1)?-';

-- Plan 3, ficha 217, fila 270: Presupuestos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFPRESUP', identificador_final = 'CFPRESUP', clave_movilidad = 'MEXUnADMSUPDCSyALCFP05CFPRESUPOB08' WHERE id_plan = 3 AND id_programa = 217 AND BINARY cve_programa = 'CP' AND BINARY identificador_final = 'CP' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFPRESUP' WHERE ((id = 268 AND BINARY clave_asig <=> 'CP'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFPRESUP' WHERE ((id = 271 AND BINARY clave_asignatura <=> 'CP')) AND id_plan = 3 AND id_programa = 217;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFPRESUP', SUBSTRING(clave_asig, 3)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 2, 'CFPRESUP') WHERE idplan = 3 AND idprograma = 217 AND BINARY clave_asig IN ('CP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFPRESUP', SUBSTRING(cve_evento_cap, 3)) WHERE id_programa = 217 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CPB1S5');

-- Plan 3, ficha 221, fila 271: Práctica de registros y cierre contable de un ente público.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFPRCCEP', identificador_final = 'CFPRCCEP', clave_movilidad = 'MEXUnADMSUPDCSyALCFP05CFPRCCEPOB08' WHERE id_plan = 3 AND id_programa = 221 AND BINARY cve_programa = 'CPRCCEP' AND BINARY identificador_final = 'CPRCCEP' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFPRCCEP' WHERE ((id = 272 AND BINARY clave_asig <=> 'CPRCCEP'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFPRCCEP' WHERE ((id = 275 AND BINARY clave_asignatura <=> 'CPRCCEP')) AND id_plan = 3 AND id_programa = 221;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFPRCCEP', SUBSTRING(clave_asig, 8)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 7, 'CFPRCCEP') WHERE idplan = 3 AND idprograma = 221 AND BINARY clave_asig IN ('CPRCCEP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CPRCCEPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFPRCCEP', SUBSTRING(cve_evento_cap, 8)) WHERE id_programa = 221 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CPRCCEPB2S5');

-- Plan 3, ficha 219, fila 272: Presupuesto basado en resultados.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFPRBRES', identificador_final = 'CFPRBRES', clave_movilidad = 'MEXUnADMSUPDCSyALCFP05CFPRBRESOB08' WHERE id_plan = 3 AND id_programa = 219 AND BINARY cve_programa = 'CPBR' AND BINARY identificador_final = 'CPBR' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFPRBRES' WHERE ((id = 270 AND BINARY clave_asig <=> 'CPBR'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFPRBRES' WHERE ((id = 273 AND BINARY clave_asignatura <=> 'CPBR')) AND id_plan = 3 AND id_programa = 219;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFPRBRES', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'CFPRBRES') WHERE idplan = 3 AND idprograma = 219 AND BINARY clave_asig IN ('CPBR') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CPBRBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFPRBRES', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 219 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CPBRB1S5');

-- Plan 3, ficha 124, fila 273: Políticas públicas.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFPOPUBL', identificador_final = 'CFPOPUBL', clave_movilidad = 'MEXUnADMSUPDCSyALCFP02CFPOPUBLOB08' WHERE id_plan = 3 AND id_programa = 124 AND BINARY cve_programa = 'CPP' AND BINARY identificador_final = 'CPP' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFPOPUBL' WHERE ((id = 71 AND BINARY clave_asig <=> 'CPP'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFPOPUBL' WHERE ((id = 192 AND BINARY clave_asignatura <=> 'CPP')) AND id_plan = 3 AND id_programa = 124;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFPOPUBL', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'CFPOPUBL') WHERE idplan = 3 AND idprograma = 124 AND BINARY clave_asig IN ('CPP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CPPB1S2', 'CFP-CPPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFPOPUBL', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 124 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CPPB1S2');

-- Plan 3, ficha 220, fila 274: La planificación, el seguimiento y la evaluación de proyectos y programas.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFPLSEPP', identificador_final = 'CFPLSEPP', clave_movilidad = 'MEXUnADMSUPDCSyALCFP05CFPLSEPPOB08' WHERE id_plan = 3 AND id_programa = 220 AND BINARY cve_programa = 'CPSEPP' AND BINARY identificador_final = 'CPSEPP' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFPLSEPP' WHERE ((id = 271 AND BINARY clave_asig <=> 'CPSEPP'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFPLSEPP' WHERE ((id = 274 AND BINARY clave_asignatura <=> 'CPSEPP')) AND id_plan = 3 AND id_programa = 220;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFPLSEPP', SUBSTRING(clave_asig, 7)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 6, 'CFPLSEPP') WHERE idplan = 3 AND idprograma = 220 AND BINARY clave_asig IN ('CPSEPP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CPSEPPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFPLSEPP', SUBSTRING(cve_evento_cap, 7)) WHERE id_programa = 220 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CPSEPPB1S5');

-- Plan 3, ficha 132, fila 275: Planeación de largo plazo con enfoque integral.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFPLLPEI', identificador_final = 'CFPLLPEI', clave_movilidad = 'MEXUnADMSUPDCSyALCFP03CFPLLPEIOB08' WHERE id_plan = 3 AND id_programa = 132 AND BINARY cve_programa = 'CPLPEI' AND BINARY identificador_final = 'CPLPEI' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFPLLPEI' WHERE ((id = 111 AND BINARY clave_asig <=> 'CPLPEI'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFPLLPEI' WHERE ((id = 198 AND BINARY clave_asignatura <=> 'CPLPEI')) AND id_plan = 3 AND id_programa = 132;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFPLLPEI', SUBSTRING(clave_asig, 7)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 6, 'CFPLLPEI') WHERE idplan = 3 AND idprograma = 132 AND BINARY clave_asig IN ('CPLPEI') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CPLPEIB1S3', 'CFP-CPLPEIBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFPLLPEI', SUBSTRING(cve_evento_cap, 7)) WHERE id_programa = 132 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CPLPEIB1S3');

-- Plan 3, ficha 106, fila 276: Planeación estratégica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFPLESTR', identificador_final = 'CFPLESTR', clave_movilidad = 'MEXUnADMSUPDCSyALCFP02CFPLESTROB08' WHERE id_plan = 3 AND id_programa = 106 AND BINARY cve_programa = 'CPE' AND BINARY identificador_final = 'CPE' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFPLESTR' WHERE ((id = 74 AND BINARY clave_asig <=> 'CPE'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFPLESTR' WHERE ((id = 174 AND BINARY clave_asignatura <=> 'CPE')) AND id_plan = 3 AND id_programa = 106;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFPLESTR', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'CFPLESTR') WHERE idplan = 3 AND idprograma = 106 AND BINARY clave_asig IN ('CPE') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CPEB2S2', 'CFP-CPEBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFPLESTR', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 106 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CPEB2S2');

-- Plan 3, ficha 539, fila 277: Órganos fiscalizadores.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFORFISC', identificador_final = 'CFORFISC', clave_movilidad = 'MEXUnADMSUPDCSyALCFP07CFORFISCOB08' WHERE id_plan = 3 AND id_programa = 539 AND BINARY cve_programa = 'CFORFISC' AND BINARY identificador_final = 'CFORFISC' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSyALCFP07CFORFISCOB08';

-- Plan 3, ficha 540, fila 278: Organización contable en el sector gubernamental.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFORCSGU', identificador_final = 'CFORCSGU', clave_movilidad = 'MEXUnADMSUPDCSyALCFP07CFORCSGUOB08' WHERE id_plan = 3 AND id_programa = 540 AND BINARY cve_programa = 'CFORCSGU' AND BINARY identificador_final = 'CFORCSGU' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSyALCFP07CFORCSGUOB08';

-- Plan 3, ficha 171, fila 279: Leyes aplicables a la administración de los recursos públicos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFLEAARP', identificador_final = 'CFLEAARP', clave_movilidad = 'MEXUnADMSUPDCSyALCFP04CFLEAARPOB08' WHERE id_plan = 3 AND id_programa = 171 AND BINARY cve_programa = 'CLAARP' AND BINARY identificador_final = 'CLAARP' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFLEAARP' WHERE ((id = 201 AND BINARY clave_asig <=> 'CLAARP'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFLEAARP' WHERE ((id = 230 AND BINARY clave_asignatura <=> 'CLAARP')) AND id_plan = 3 AND id_programa = 171;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFLEAARP', SUBSTRING(clave_asig, 7)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 6, 'CFLEAARP') WHERE idplan = 3 AND idprograma = 171 AND BINARY clave_asig IN ('CLAARP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CLAARPB1S4', 'CFP-CLAARPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFLEAARP', SUBSTRING(cve_evento_cap, 7)) WHERE id_programa = 171 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CLAARPB1S4');

-- Plan 3, ficha 5, fila 280: Integridad en el servicio público.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFINSPUB', identificador_final = 'CFINSPUB', clave_movilidad = 'MEXUnADMSUPDCSyALCFP01CFINSPUBOB08' WHERE id_plan = 3 AND id_programa = 5 AND BINARY cve_programa = 'CISP' AND BINARY identificador_final = 'CISP' AND clave_movilidad IS NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFINSPUB' WHERE id = 14 AND programa_educativo = 'Contaduría y Finanzas Públicas' AND semestre = 1 AND bloque = '1' AND BINARY clave_asig = 'CISP';
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFINSPUB' WHERE id = 98 AND id_plan = 3 AND id_programa = 5 AND semestre = 1 AND bloque = '1' AND BINARY clave_asignatura = 'CISP';
UPDATE tbl_inscripciones SET clave_asig = CASE WHEN BINARY clave_asig IN ('CISP', 'CISPB1S1') THEN CONCAT('CFINSPUB', SUBSTRING(clave_asig, CHAR_LENGTH('CISP') + 1)) ELSE clave_asig END, groupbase = CASE WHEN CONVERT(groupbase USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CFP-CISP(B1S1|BS)?-' THEN CONCAT('CFP-CFINSPUB', SUBSTRING(groupbase, CHAR_LENGTH('CFP-CISP') + 1)) ELSE groupbase END WHERE idplan = 3 AND idprograma = 5 AND (BINARY clave_asig IN ('CISP', 'CISPB1S1') OR CONVERT(groupbase USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CFP-CISP(B1S1|BS)?-');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFINSPUB', SUBSTRING(cve_evento_cap, CHAR_LENGTH('CISP') + 1)) WHERE id_programa = 5 AND CONVERT(cve_evento_cap USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CISP(B1S1)?-';

-- Plan 3, ficha 457, fila 281: Indicadores de desempeño y evaluación de la gestión gubernamental.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFINDEGG', identificador_final = 'CFINDEGG', clave_movilidad = 'MEXUnADMSUPDCSyALCFP06CFINDEGGOB08' WHERE id_plan = 3 AND id_programa = 457 AND BINARY cve_programa = 'CIDEGG' AND BINARY identificador_final = 'CIDEGG' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFINDEGG', SUBSTRING(clave_asig, 7)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 6, 'CFINDEGG') WHERE idplan = 3 AND idprograma = 457 AND BINARY clave_asig IN ('CIDEGG') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CIDEGGBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFINDEGG', SUBSTRING(cve_evento_cap, 7)) WHERE id_programa = 457 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CIDEGGB1S6');

-- Plan 3, ficha 456, fila 282: Integración de la cuenta anual de hacienda pública.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFINCAHP', identificador_final = 'CFINCAHP', clave_movilidad = 'MEXUnADMSUPDCSyALCFP06CFINCAHPOB08' WHERE id_plan = 3 AND id_programa = 456 AND BINARY cve_programa = 'CICAHP' AND BINARY identificador_final = 'CICAHP' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFINCAHP', SUBSTRING(clave_asig, 7)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 6, 'CFINCAHP') WHERE idplan = 3 AND idprograma = 456 AND BINARY clave_asig IN ('CICAHP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CICAHPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFINCAHP', SUBSTRING(cve_evento_cap, 7)) WHERE id_programa = 456 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CICAHPB1S6');

-- Plan 3, ficha 223, fila 283: Introducción a la auditoría gubernamental.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFINAGUB', identificador_final = 'CFINAGUB', clave_movilidad = 'MEXUnADMSUPDCSyALCFP05CFINAGUBOB08' WHERE id_plan = 3 AND id_programa = 223 AND BINARY cve_programa = 'CIAG' AND BINARY identificador_final = 'CIAG' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFINAGUB' WHERE ((id = 274 AND BINARY clave_asig <=> 'CIAG'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFINAGUB' WHERE ((id = 277 AND BINARY clave_asignatura <=> 'CIAG')) AND id_plan = 3 AND id_programa = 223;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFINAGUB', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'CFINAGUB') WHERE idplan = 3 AND idprograma = 223 AND BINARY clave_asig IN ('CIAG') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CIAGBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFINAGUB', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 223 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CIAGB2S5');

-- Plan 3, ficha 564, fila 284: Gestión de recursos y alternativas de financiamiento.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFGERAFI', identificador_final = 'CFGERAFI', clave_movilidad = 'MEXUnADMSUPDCSyALCFP08CFGERAFIOB08' WHERE id_plan = 3 AND id_programa = 564 AND BINARY cve_programa = 'CFGERAFI' AND BINARY identificador_final = 'CFGERAFI' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSyALCFP08CFGERAFIOB08';

-- Plan 3, ficha 134, fila 285: La gestión gubernamental.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFGEGUBE', identificador_final = 'CFGEGUBE', clave_movilidad = 'MEXUnADMSUPDCSyALCFP03CFGEGUBEOB08' WHERE id_plan = 3 AND id_programa = 134 AND BINARY cve_programa = 'CGG' AND BINARY identificador_final = 'CGG' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFGEGUBE' WHERE ((id = 116 AND BINARY clave_asig <=> 'CGG'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFGEGUBE' WHERE ((id = 200 AND BINARY clave_asignatura <=> 'CGG')) AND id_plan = 3 AND id_programa = 134;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFGEGUBE', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'CFGEGUBE') WHERE idplan = 3 AND idprograma = 134 AND BINARY clave_asig IN ('CGG') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CGGB2S3', 'CFP-CGGBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFGEGUBE', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 134 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CGGB2S3');

-- Plan 3, ficha 218, fila 286: Fuentes de financiamiento.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFFUFINA', identificador_final = 'CFFUFINA', clave_movilidad = 'MEXUnADMSUPDCSyALCFP05CFFUFINAOB08' WHERE id_plan = 3 AND id_programa = 218 AND BINARY cve_programa = 'CFF' AND BINARY identificador_final = 'CFF' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFFUFINA' WHERE ((id = 269 AND BINARY clave_asig <=> 'CFF'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFFUFINA' WHERE ((id = 272 AND BINARY clave_asignatura <=> 'CFF')) AND id_plan = 3 AND id_programa = 218;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFFUFINA', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'CFFUFINA') WHERE idplan = 3 AND idprograma = 218 AND BINARY clave_asig IN ('CFF') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CFFBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFFUFINA', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 218 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CFFB1S5');

-- Plan 3, ficha 566, fila 287: Formulación y evaluación de proyectos de inversión gubernamentales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFFOEPIG', identificador_final = 'CFFOEPIG', clave_movilidad = 'MEXUnADMSUPDCSyALCFP08CFFOEPIGOB08' WHERE id_plan = 3 AND id_programa = 566 AND BINARY cve_programa = 'CFFOEPIG' AND BINARY identificador_final = 'CFFOEPIG' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSyALCFP08CFFOEPIGOB08';

-- Plan 3, ficha 133, fila 288: El Estado Mexicano y la participación ciudadana.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFESMPCI', identificador_final = 'CFESMPCI', clave_movilidad = 'MEXUnADMSUPDCSyALCFP03CFESMPCIOB08' WHERE id_plan = 3 AND id_programa = 133 AND BINARY cve_programa = 'CEMPC' AND BINARY identificador_final = 'CEMPC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFESMPCI' WHERE ((id = 115 AND BINARY clave_asig <=> 'CEMPC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFESMPCI' WHERE ((id = 199 AND BINARY clave_asignatura <=> 'CEMPC')) AND id_plan = 3 AND id_programa = 133;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFESMPCI', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'CFESMPCI') WHERE idplan = 3 AND idprograma = 133 AND BINARY clave_asig IN ('CEMPC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CEMPCB2S3', 'CFP-CEMPCBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFESMPCI', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 133 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CEMPCB2S3');

-- Plan 3, ficha 224, fila 289: Estudio de las contribuciones municipales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFESCMUN', identificador_final = 'CFESCMUN', clave_movilidad = 'MEXUnADMSUPDCSyALCFP05CFESCMUNOB08' WHERE id_plan = 3 AND id_programa = 224 AND BINARY cve_programa = 'CECM' AND BINARY identificador_final = 'CECM' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFESCMUN' WHERE ((id = 275 AND BINARY clave_asig <=> 'CECM'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFESCMUN' WHERE ((id = 278 AND BINARY clave_asignatura <=> 'CECM')) AND id_plan = 3 AND id_programa = 224;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFESCMUN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'CFESCMUN') WHERE idplan = 3 AND idprograma = 224 AND BINARY clave_asig IN ('CECM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CECMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFESCMUN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 224 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CECMB2S5');

-- Plan 3, ficha 536, fila 290: Estudio de las contribuciones federales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFESCFED', identificador_final = 'CFESCFED', clave_movilidad = 'MEXUnADMSUPDCSyALCFP07CFESCFEDOB08' WHERE id_plan = 3 AND id_programa = 536 AND BINARY cve_programa = 'CFESCFED' AND BINARY identificador_final = 'CFESCFED' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSyALCFP07CFESCFEDOB08';

-- Plan 3, ficha 459, fila 291: Estudio de las contribuciones estatales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFESCEST', identificador_final = 'CFESCEST', clave_movilidad = 'MEXUnADMSUPDCSyALCFP06CFESCESTOB08' WHERE id_plan = 3 AND id_programa = 459 AND BINARY cve_programa = 'CECE' AND BINARY identificador_final = 'CECE' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFESCEST', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'CFESCEST') WHERE idplan = 3 AND idprograma = 459 AND BINARY clave_asig IN ('CECE') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CECEBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFESCEST', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 459 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CECEB2S6');

-- Plan 3, ficha 173, fila 292: Deuda pública.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFDEPUBL', identificador_final = 'CFDEPUBL', clave_movilidad = 'MEXUnADMSUPDCSyALCFP04CFDEPUBLOB08' WHERE id_plan = 3 AND id_programa = 173 AND BINARY cve_programa = 'CDP' AND BINARY identificador_final = 'CDP' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFDEPUBL' WHERE ((id = 206 AND BINARY clave_asig <=> 'CDP'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFDEPUBL' WHERE ((id = 232 AND BINARY clave_asignatura <=> 'CDP')) AND id_plan = 3 AND id_programa = 173;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFDEPUBL', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'CFDEPUBL') WHERE idplan = 3 AND idprograma = 173 AND BINARY clave_asig IN ('CDP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CDPB2S4', 'CFP-CDPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFDEPUBL', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 173 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CDPB2S4');

-- Plan 3, ficha 123, fila 293: La Cuenta Pública.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFCUPUBL', identificador_final = 'CFCUPUBL', clave_movilidad = 'MEXUnADMSUPDCSyALCFP02CFCUPUBLOB08' WHERE id_plan = 3 AND id_programa = 123 AND BINARY cve_programa = 'CCP' AND BINARY identificador_final = 'CCP' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFCUPUBL' WHERE ((id = 70 AND BINARY clave_asig <=> 'CCP'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFCUPUBL' WHERE ((id = 191 AND BINARY clave_asignatura <=> 'CCP')) AND id_plan = 3 AND id_programa = 123;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFCUPUBL', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'CFCUPUBL') WHERE idplan = 3 AND idprograma = 123 AND BINARY clave_asig IN ('CCP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CCPB1S2', 'CFP-CCPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFCUPUBL', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 123 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CCPB1S2');

-- Plan 3, ficha 172, fila 294: La creación del valor público.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFCRVPUB', identificador_final = 'CFCRVPUB', clave_movilidad = 'MEXUnADMSUPDCSyALCFP04CFCRVPUBOB08' WHERE id_plan = 3 AND id_programa = 172 AND BINARY cve_programa = 'CCVP' AND BINARY identificador_final = 'CCVP' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFCRVPUB' WHERE ((id = 205 AND BINARY clave_asig <=> 'CCVP'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFCRVPUB' WHERE ((id = 231 AND BINARY clave_asignatura <=> 'CCVP')) AND id_plan = 3 AND id_programa = 172;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFCRVPUB', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'CFCRVPUB') WHERE idplan = 3 AND idprograma = 172 AND BINARY clave_asig IN ('CCVP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CCVPB2S4', 'CFP-CCVPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFCRVPUB', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 172 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CCVPB2S4');

-- Plan 3, ficha 222, fila 296: Control interno y administración de riesgos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFCOIARI', identificador_final = 'CFCOIARI', clave_movilidad = 'MEXUnADMSUPDCSyALCFP05CFCOIARIOB08' WHERE id_plan = 3 AND id_programa = 222 AND BINARY cve_programa = 'CCIAR' AND BINARY identificador_final = 'CCIAR' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFCOIARI' WHERE ((id = 273 AND BINARY clave_asig <=> 'CCIAR'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFCOIARI' WHERE ((id = 276 AND BINARY clave_asignatura <=> 'CCIAR')) AND id_plan = 3 AND id_programa = 222;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFCOIARI', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'CFCOIARI') WHERE idplan = 3 AND idprograma = 222 AND BINARY clave_asig IN ('CCIAR') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CCIARBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFCOIARI', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 222 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CCIARB2S5');

-- Plan 3, ficha 82, fila 297: Contabilidad gubernamental y los entes públicos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFCOGEPU', identificador_final = 'CFCOGEPU', clave_movilidad = 'MEXUnADMSUPDCSyALCFP01CFCOGEPUOB08' WHERE id_plan = 3 AND id_programa = 82 AND BINARY cve_programa = 'CCGEP' AND BINARY identificador_final = 'CCGEP' AND clave_movilidad IS NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFCOGEPU' WHERE id = 20 AND programa_educativo = 'Contaduría y Finanzas Públicas' AND semestre = 1 AND bloque = '2' AND BINARY clave_asig = 'CCGEP';
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFCOGEPU' WHERE id = 156 AND id_plan = 3 AND id_programa = 82 AND semestre = 1 AND bloque = '2' AND BINARY clave_asignatura = 'CCGEP';
UPDATE tbl_inscripciones SET clave_asig = CASE WHEN BINARY clave_asig IN ('CCGEP', 'CCGEPB2S1') THEN CONCAT('CFCOGEPU', SUBSTRING(clave_asig, CHAR_LENGTH('CCGEP') + 1)) ELSE clave_asig END, groupbase = CASE WHEN CONVERT(groupbase USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CFP-CCGEP(B2S1|BS)?-' THEN CONCAT('CFP-CFCOGEPU', SUBSTRING(groupbase, CHAR_LENGTH('CFP-CCGEP') + 1)) ELSE groupbase END WHERE idplan = 3 AND idprograma = 82 AND (BINARY clave_asig IN ('CCGEP', 'CCGEPB2S1') OR CONVERT(groupbase USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CFP-CCGEP(B2S1|BS)?-');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFCOGEPU', SUBSTRING(cve_evento_cap, CHAR_LENGTH('CCGEP') + 1)) WHERE id_programa = 82 AND CONVERT(cve_evento_cap USING utf8mb4) COLLATE utf8mb4_bin REGEXP '^CCGEP(B2S1)?-';

-- Plan 3, ficha 455, fila 298: Contabilidad gubernamental aplicada.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFCOGAPL', identificador_final = 'CFCOGAPL', clave_movilidad = 'MEXUnADMSUPDCSyALCFP06CFCOGAPLOB08' WHERE id_plan = 3 AND id_programa = 455 AND BINARY cve_programa = 'CCGA' AND BINARY identificador_final = 'CCGA' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFCOGAPL', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'CFCOGAPL') WHERE idplan = 3 AND idprograma = 455 AND BINARY clave_asig IN ('CCGA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CCGABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFCOGAPL', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 455 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CCGAB1S6');

-- Plan 3, ficha 170, fila 299: La conformación de la Administración Pública.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFCOAPUB', identificador_final = 'CFCOAPUB', clave_movilidad = 'MEXUnADMSUPDCSyALCFP04CFCOAPUBOB08' WHERE id_plan = 3 AND id_programa = 170 AND BINARY cve_programa = 'CCAP' AND BINARY identificador_final = 'CCAP' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFCOAPUB' WHERE ((id = 200 AND BINARY clave_asig <=> 'CCAP'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFCOAPUB' WHERE ((id = 229 AND BINARY clave_asignatura <=> 'CCAP')) AND id_plan = 3 AND id_programa = 170;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFCOAPUB', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'CFCOAPUB') WHERE idplan = 3 AND idprograma = 170 AND BINARY clave_asig IN ('CCAP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CCAPB1S4', 'CFP-CCAPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFCOAPUB', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 170 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CCAPB1S4');

-- Plan 3, ficha 537, fila 300: Auditoría gubernamental.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFAUGUBE', identificador_final = 'CFAUGUBE', clave_movilidad = 'MEXUnADMSUPDCSyALCFP07CFAUGUBEOB08' WHERE id_plan = 3 AND id_programa = 537 AND BINARY cve_programa = 'CFAUGUBE' AND BINARY identificador_final = 'CFAUGUBE' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSyALCFP07CFAUGUBEOB08';

-- Plan 3, ficha 458, fila 301: Asignación de recursos federales a los estados y municipios.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFASRFEM', identificador_final = 'CFASRFEM', clave_movilidad = 'MEXUnADMSUPDCSyALCFP06CFASRFEMOB08' WHERE id_plan = 3 AND id_programa = 458 AND BINARY cve_programa = 'CARFEM' AND BINARY identificador_final = 'CARFEM' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFASRFEM', SUBSTRING(clave_asig, 7)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 6, 'CFASRFEM') WHERE idplan = 3 AND idprograma = 458 AND BINARY clave_asig IN ('CARFEM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CARFEMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFASRFEM', SUBSTRING(cve_evento_cap, 7)) WHERE id_programa = 458 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CARFEMB2S6');

-- Plan 3, ficha 460, fila 302: Análisis de la información financiera gubernamental.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFANIFGU', identificador_final = 'CFANIFGU', clave_movilidad = 'MEXUnADMSUPDCSyALCFP06CFANIFGUOB08' WHERE id_plan = 3 AND id_programa = 460 AND BINARY cve_programa = 'CAIFG' AND BINARY identificador_final = 'CAIFG' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFANIFGU', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'CFANIFGU') WHERE idplan = 3 AND idprograma = 460 AND BINARY clave_asig IN ('CAIFG') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CAIFGBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFANIFGU', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 460 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CAIFGB2S6');

-- Plan 3, ficha 567, fila 303: Análisis y desarrollo de políticas públicas.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFANDPPU', identificador_final = 'CFANDPPU', clave_movilidad = 'MEXUnADMSUPDCSyALCFP08CFANDPPUOB08' WHERE id_plan = 3 AND id_programa = 567 AND BINARY cve_programa = 'CFANDPPU' AND BINARY identificador_final = 'CFANDPPU' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSyALCFP08CFANDPPUOB08';

-- Plan 3, ficha 99, fila 304: Administración estratégica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'CFADESTR', identificador_final = 'CFADESTR', clave_movilidad = 'MEXUnADMSUPDCSyALCFP02CFADESTROB08' WHERE id_plan = 3 AND id_programa = 99 AND BINARY cve_programa = 'CAE' AND BINARY identificador_final = 'CAE' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'CFADESTR' WHERE ((id = 73 AND BINARY clave_asig <=> 'CAE'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'CFADESTR' WHERE ((id = 167 AND BINARY clave_asignatura <=> 'CAE')) AND id_plan = 3 AND id_programa = 99;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('CFADESTR', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'CFADESTR') WHERE idplan = 3 AND idprograma = 99 AND BINARY clave_asig IN ('CAE') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CAEB2S2', 'CFP-CAEBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('CFADESTR', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 99 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CAEB2S2');

-- Plan 3, ficha 156, fila 313: Bases de la investigación documental.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAIDOCUM', identificador_final = 'BAIDOCUM', clave_movilidad = 'MEXUnADMSUPDCSyALCFP03BAIDOCUMOP06' WHERE id_plan = 3 AND id_programa = 156 AND BINARY cve_programa = 'CBID' AND BINARY identificador_final = 'CBID' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAIDOCUM' WHERE ((id = 112 AND BINARY clave_asig <=> 'CBID'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAIDOCUM' WHERE ((id = 219 AND BINARY clave_asignatura <=> 'CBID')) AND id_plan = 3 AND id_programa = 156;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAIDOCUM', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAIDOCUM') WHERE idplan = 3 AND idprograma = 156 AND BINARY clave_asig IN ('CBID') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CBIDB1S3', 'CFP-CBIDBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('BAIDOCUM', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 156 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CBIDB1S3');

-- Plan 3, ficha 418, fila 314: Bases de la investigación documental.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAIDOCUM', identificador_final = 'BAIDOCUM', clave_movilidad = 'MEXUnADMSUPDCSyALCFP03BAIDOCUMOP06' WHERE id_plan = 3 AND id_programa = 418 AND BINARY cve_programa = 'CBID' AND BINARY identificador_final = 'CBID' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAIDOCUM' WHERE ((id = 117 AND BINARY clave_asig <=> 'CBID'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAIDOCUM' WHERE ((id = 469 AND BINARY clave_asignatura <=> 'CBID')) AND id_plan = 3 AND id_programa = 418;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAIDOCUM', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAIDOCUM') WHERE idplan = 3 AND idprograma = 418 AND BINARY clave_asig IN ('CBID') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CBIDBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('BAIDOCUM', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 418 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CBIDB2S3');

-- Plan 3, ficha 420, fila 325: Bases de la investigación en campo.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAICAMPO', identificador_final = 'BAICAMPO', clave_movilidad = 'MEXUnADMSUPDCSyALCFP03BAICAMPOOP06' WHERE id_plan = 3 AND id_programa = 420 AND BINARY cve_programa = 'CBIC' AND BINARY identificador_final = 'CBIC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAICAMPO' WHERE ((id = 113 AND BINARY clave_asig <=> 'CBIC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAICAMPO' WHERE ((id = 471 AND BINARY clave_asignatura <=> 'CBIC')) AND id_plan = 3 AND id_programa = 420;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAICAMPO', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAICAMPO') WHERE idplan = 3 AND idprograma = 420 AND BINARY clave_asig IN ('CBIC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CBICBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('BAICAMPO', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 420 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CBICB1S3');

-- Plan 3, ficha 157, fila 326: Bases de la investigación en campo.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAICAMPO', identificador_final = 'BAICAMPO', clave_movilidad = 'MEXUnADMSUPDCSyALCFP03BAICAMPOOP06' WHERE id_plan = 3 AND id_programa = 157 AND BINARY cve_programa = 'CBIC' AND BINARY identificador_final = 'CBIC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAICAMPO' WHERE ((id = 118 AND BINARY clave_asig <=> 'CBIC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAICAMPO' WHERE ((id = 220 AND BINARY clave_asignatura <=> 'CBIC')) AND id_plan = 3 AND id_programa = 157;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAICAMPO', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAICAMPO') WHERE idplan = 3 AND idprograma = 157 AND BINARY clave_asig IN ('CBIC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CBICB2S3', 'CFP-CBICBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('BAICAMPO', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 157 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CBICB2S3');

-- Plan 3, ficha 209, fila 337: Antecedentes de los derechos humanos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'ANDHUMAN', identificador_final = 'ANDHUMAN', clave_movilidad = 'MEXUnADMSUPDCSyALCFP02ANDHUMANOP06' WHERE id_plan = 3 AND id_programa = 209 AND BINARY cve_programa = 'CADH' AND BINARY identificador_final = 'CADH' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'ANDHUMAN' WHERE ((id = 265 AND BINARY clave_asignatura <=> 'CADH')) AND id_plan = 3 AND id_programa = 209;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('ANDHUMAN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'ANDHUMAN') WHERE idplan = 3 AND idprograma = 209 AND BINARY clave_asig IN ('CADH') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CADHBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('ANDHUMAN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 209 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CADHB1S2');

-- Plan 3, ficha 490, fila 338: Antecedentes de los derechos humanos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'ANDHUMAN', identificador_final = 'ANDHUMAN', clave_movilidad = 'MEXUnADMSUPDCSyALCFP02ANDHUMANOP06' WHERE id_plan = 3 AND id_programa = 490 AND BINARY cve_programa = 'CADH' AND BINARY identificador_final = 'CADH' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('ANDHUMAN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'ANDHUMAN') WHERE idplan = 3 AND idprograma = 490 AND BINARY clave_asig IN ('CADH') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('CFP-CADHBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('ANDHUMAN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 490 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('CADHB2S2');

-- Plan 4, ficha 36, fila 8: Uso de la tecnología en el aprendizaje.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'USTAPREN', identificador_final = 'USTAPREN', clave_movilidad = 'MEXUnADMSUPDCSyALAGP01USTAPRENOP06' WHERE id_plan = 4 AND id_programa = 36 AND BINARY cve_programa = 'AUTA' AND BINARY identificador_final = 'AUTA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'USTAPREN' WHERE ((id = 6 AND BINARY clave_asig <=> 'AUTA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'USTAPREN' WHERE ((id = 117 AND BINARY clave_asignatura <=> 'AUTA')) AND id_plan = 4 AND id_programa = 36;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('USTAPREN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'USTAPREN') WHERE idplan = 4 AND idprograma = 36 AND BINARY clave_asig IN ('AUTA', 'AUTAB1S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AUTAB1S1', 'AGP-AUTABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('USTAPREN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 36 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AUTAB1S1');

-- Plan 4, ficha 37, fila 9: Uso de la tecnología en el aprendizaje.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'USTAPREN', identificador_final = 'USTAPREN', clave_movilidad = 'MEXUnADMSUPDCSyALAGP01USTAPRENOP06' WHERE id_plan = 4 AND id_programa = 37 AND BINARY cve_programa = 'AUTA' AND BINARY identificador_final = 'AUTA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'USTAPREN' WHERE ((id = 11 AND BINARY clave_asig <=> 'AUTA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'USTAPREN' WHERE ((id = 118 AND BINARY clave_asignatura <=> 'AUTA')) AND id_plan = 4 AND id_programa = 37;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('USTAPREN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'USTAPREN') WHERE idplan = 4 AND idprograma = 37 AND BINARY clave_asig IN ('AUTA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AUTABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('USTAPREN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 37 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AUTAB2S1');

-- Plan 4, ficha 45, fila 54: Redacción en contextos virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'RECVIRTU', identificador_final = 'RECVIRTU', clave_movilidad = 'MEXUnADMSUPDCSyALAGP01RECVIRTUOP06' WHERE id_plan = 4 AND id_programa = 45 AND BINARY cve_programa = 'ARCV' AND BINARY identificador_final = 'ARCV' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'RECVIRTU' WHERE ((id = 7 AND BINARY clave_asig <=> 'ARCV'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'RECVIRTU' WHERE ((id = 125 AND BINARY clave_asignatura <=> 'ARCV')) AND id_plan = 4 AND id_programa = 45;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('RECVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'RECVIRTU') WHERE idplan = 4 AND idprograma = 45 AND BINARY clave_asig IN ('ARCV') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-ARCVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('RECVIRTU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 45 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ARCVB1S1');

-- Plan 4, ficha 46, fila 55: Redacción en contextos virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'RECVIRTU', identificador_final = 'RECVIRTU', clave_movilidad = 'MEXUnADMSUPDCSyALAGP01RECVIRTUOP06' WHERE id_plan = 4 AND id_programa = 46 AND BINARY cve_programa = 'ARCV' AND BINARY identificador_final = 'ARCV' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'RECVIRTU' WHERE ((id = 12 AND BINARY clave_asig <=> 'ARCV'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'RECVIRTU' WHERE ((id = 126 AND BINARY clave_asignatura <=> 'ARCV')) AND id_plan = 4 AND id_programa = 46;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('RECVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'RECVIRTU') WHERE idplan = 4 AND idprograma = 46 AND BINARY clave_asig IN ('ARCV', 'ARCVB2S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-ARCVB2S1', 'AGP-ARCVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('RECVIRTU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 46 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ARCVB2S1');

-- Plan 4, ficha 425, fila 66: La redacción académica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'REACADEM', identificador_final = 'REACADEM', clave_movilidad = 'MEXUnADMSUPDCSyALAGP03REACADEMOP06' WHERE id_plan = 4 AND id_programa = 425 AND BINARY cve_programa = 'ARA' AND BINARY identificador_final = 'ARA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'REACADEM' WHERE ((id = 104 AND BINARY clave_asig <=> 'ARA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'REACADEM' WHERE ((id = 476 AND BINARY clave_asignatura <=> 'ARA')) AND id_plan = 4 AND id_programa = 425;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('REACADEM', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'REACADEM') WHERE idplan = 4 AND idprograma = 425 AND BINARY clave_asig IN ('ARA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-ARABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('REACADEM', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 425 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ARAB1S3');

-- Plan 4, ficha 423, fila 67: La redacción académica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'REACADEM', identificador_final = 'REACADEM', clave_movilidad = 'MEXUnADMSUPDCSyALAGP03REACADEMOP06' WHERE id_plan = 4 AND id_programa = 423 AND BINARY cve_programa = 'ARA' AND BINARY identificador_final = 'ARA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'REACADEM' WHERE ((id = 109 AND BINARY clave_asig <=> 'ARA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'REACADEM' WHERE ((id = 474 AND BINARY clave_asignatura <=> 'ARA')) AND id_plan = 4 AND id_programa = 423;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('REACADEM', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'REACADEM') WHERE idplan = 4 AND idprograma = 423 AND BINARY clave_asig IN ('ARA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-ARABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('REACADEM', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 423 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ARAB2S3');

-- Plan 4, ficha 72, fila 78: Principios de la investigación.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PRINVEST', identificador_final = 'PRINVEST', clave_movilidad = 'MEXUnADMSUPDCSyALAGP01PRINVESTOP06' WHERE id_plan = 4 AND id_programa = 72 AND BINARY cve_programa = 'API' AND BINARY identificador_final = 'API' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PRINVEST' WHERE ((id = 8 AND BINARY clave_asig <=> 'API'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PRINVEST' WHERE ((id = 146 AND BINARY clave_asignatura <=> 'API')) AND id_plan = 4 AND id_programa = 72;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PRINVEST', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PRINVEST') WHERE idplan = 4 AND idprograma = 72 AND BINARY clave_asig IN ('API') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-APIBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PRINVEST', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 72 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('APIB1S1');

-- Plan 4, ficha 73, fila 79: Principios de la investigación.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PRINVEST', identificador_final = 'PRINVEST', clave_movilidad = 'MEXUnADMSUPDCSyALAGP01PRINVESTOP06' WHERE id_plan = 4 AND id_programa = 73 AND BINARY cve_programa = 'API' AND BINARY identificador_final = 'API' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PRINVEST' WHERE ((id = 13 AND BINARY clave_asig <=> 'API'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PRINVEST' WHERE ((id = 147 AND BINARY clave_asignatura <=> 'API')) AND id_plan = 4 AND id_programa = 73;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PRINVEST', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PRINVEST') WHERE idplan = 4 AND idprograma = 73 AND BINARY clave_asig IN ('API') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-APIBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PRINVEST', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 73 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('APIB2S1');

-- Plan 4, ficha 93, fila 90: Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PGHRATRS', identificador_final = 'PGHRATRS', clave_movilidad = 'MEXUnADMSUPDCSyALAGP02PGHRATRSOP06' WHERE id_plan = 4 AND id_programa = 93 AND BINARY cve_programa = 'APGHRATRS' AND BINARY identificador_final = 'APGHRATRS' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PGHRATRS' WHERE ((id = 66 AND BINARY clave_asig <=> 'APGHRATRS'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PGHRATRS' WHERE ((id = 163 AND BINARY clave_asignatura <=> 'APGHRATRS')) AND id_plan = 4 AND id_programa = 93;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PGHRATRS', SUBSTRING(clave_asig, 10)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 9, 'PGHRATRS') WHERE idplan = 4 AND idprograma = 93 AND BINARY clave_asig IN ('APGHRATRS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-APGHRATRSB1S2', 'AGP-APGHRATRSBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PGHRATRS', SUBSTRING(cve_evento_cap, 10)) WHERE id_programa = 93 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('APGHRATRSB1S2');

-- Plan 4, ficha 496, fila 91: Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PGHRATRS', identificador_final = 'PGHRATRS', clave_movilidad = 'MEXUnADMSUPDCSyALAGP02PGHRATRSOP06' WHERE id_plan = 4 AND id_programa = 496 AND BINARY cve_programa = 'APGHRATRS' AND BINARY identificador_final = 'APGHRATRS' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PGHRATRS', SUBSTRING(clave_asig, 10)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 9, 'PGHRATRS') WHERE idplan = 4 AND idprograma = 496 AND BINARY clave_asig IN ('APGHRATRS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-APGHRATRSBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PGHRATRS', SUBSTRING(cve_evento_cap, 10)) WHERE id_programa = 496 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('APGHRATRSB2S2');

-- Plan 4, ficha 498, fila 102: Pensamiento crítico.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PECRITIC', identificador_final = 'PECRITIC', clave_movilidad = 'MEXUnADMSUPDCSyALAGP04PECRITICOP06' WHERE id_plan = 4 AND id_programa = 498 AND BINARY cve_programa = 'APC' AND BINARY identificador_final = 'APC' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PECRITIC', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PECRITIC') WHERE idplan = 4 AND idprograma = 498 AND BINARY clave_asig IN ('APC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-APCBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PECRITIC', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 498 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('APCB1S4');

-- Plan 4, ficha 199, fila 103: Pensamiento crítico.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PECRITIC', identificador_final = 'PECRITIC', clave_movilidad = 'MEXUnADMSUPDCSyALAGP04PECRITICOP06' WHERE id_plan = 4 AND id_programa = 199 AND BINARY cve_programa = 'APC' AND BINARY identificador_final = 'APC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PECRITIC' WHERE ((id = 197 AND BINARY clave_asig <=> 'APC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PECRITIC' WHERE ((id = 256 AND BINARY clave_asignatura <=> 'APC')) AND id_plan = 4 AND id_programa = 199;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PECRITIC', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PECRITIC') WHERE idplan = 4 AND idprograma = 199 AND BINARY clave_asig IN ('APC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-APCB2S4', 'AGP-APCBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PECRITIC', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 199 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('APCB2S4');

-- Plan 4, ficha 198, fila 114: México en el contexto mundial.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'MECMUNDI', identificador_final = 'MECMUNDI', clave_movilidad = 'MEXUnADMSUPDCSyALAGP04MECMUNDIOP06' WHERE id_plan = 4 AND id_programa = 198 AND BINARY cve_programa = 'AMCM' AND BINARY identificador_final = 'AMCM' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'MECMUNDI' WHERE ((id = 194 AND BINARY clave_asig <=> 'AMCM'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'MECMUNDI' WHERE ((id = 255 AND BINARY clave_asignatura <=> 'AMCM')) AND id_plan = 4 AND id_programa = 198;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('MECMUNDI', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'MECMUNDI') WHERE idplan = 4 AND idprograma = 198 AND BINARY clave_asig IN ('AMCM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AMCMB1S4', 'AGP-AMCMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('MECMUNDI', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 198 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AMCMB1S4');

-- Plan 4, ficha 499, fila 115: México en el contexto mundial.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'MECMUNDI', identificador_final = 'MECMUNDI', clave_movilidad = 'MEXUnADMSUPDCSyALAGP04MECMUNDIOP06' WHERE id_plan = 4 AND id_programa = 499 AND BINARY cve_programa = 'AMCM' AND BINARY identificador_final = 'AMCM' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('MECMUNDI', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'MECMUNDI') WHERE idplan = 4 AND idprograma = 499 AND BINARY clave_asig IN ('AMCM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AMCMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('MECMUNDI', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 499 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AMCMB2S4');

-- Plan 4, ficha 495, fila 126: Interaprendizaje en ambientes virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'INAVIRTU', identificador_final = 'INAVIRTU', clave_movilidad = 'MEXUnADMSUPDCSyALAGP02INAVIRTUOP06' WHERE id_plan = 4 AND id_programa = 495 AND BINARY cve_programa = 'AIAV' AND BINARY identificador_final = 'AIAV' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('INAVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'INAVIRTU') WHERE idplan = 4 AND idprograma = 495 AND BINARY clave_asig IN ('AIAV') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AIAVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('INAVIRTU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 495 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AIAVB1S2');

-- Plan 4, ficha 119, fila 127: Interaprendizaje en ambientes virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'INAVIRTU', identificador_final = 'INAVIRTU', clave_movilidad = 'MEXUnADMSUPDCSyALAGP02INAVIRTUOP06' WHERE id_plan = 4 AND id_programa = 119 AND BINARY cve_programa = 'AIAV' AND BINARY identificador_final = 'AIAV' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'INAVIRTU' WHERE ((id = 69 AND BINARY clave_asig <=> 'AIAV'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'INAVIRTU' WHERE ((id = 187 AND BINARY clave_asignatura <=> 'AIAV')) AND id_plan = 4 AND id_programa = 119;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('INAVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'INAVIRTU') WHERE idplan = 4 AND idprograma = 119 AND BINARY clave_asig IN ('AIAV') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AIAVB2S2', 'AGP-AIAVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('INAVIRTU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 119 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AIAVB2S2');

-- Plan 4, ficha 500, fila 150: Historia de México.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'HIMEXICO', identificador_final = 'HIMEXICO', clave_movilidad = 'MEXUnADMSUPDCSyALAGP04HIMEXICOOP06' WHERE id_plan = 4 AND id_programa = 500 AND BINARY cve_programa = 'AHM' AND BINARY identificador_final = 'AHM' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('HIMEXICO', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'HIMEXICO') WHERE idplan = 4 AND idprograma = 500 AND BINARY clave_asig IN ('AHM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AHMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('HIMEXICO', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 500 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AHMB1S4');

-- Plan 4, ficha 501, fila 151: Historia de México.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'HIMEXICO', identificador_final = 'HIMEXICO', clave_movilidad = 'MEXUnADMSUPDCSyALAGP04HIMEXICOOP06' WHERE id_plan = 4 AND id_programa = 501 AND BINARY cve_programa = 'AHM' AND BINARY identificador_final = 'AHM' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('HIMEXICO', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'HIMEXICO') WHERE idplan = 4 AND idprograma = 501 AND BINARY clave_asig IN ('AHM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AHMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('HIMEXICO', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 501 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AHMB2S4');

-- Plan 4, ficha 154, fila 311: Bases de la investigación documental.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAIDOCUM', identificador_final = 'BAIDOCUM', clave_movilidad = 'MEXUnADMSUPDCSyALAGP03BAIDOCUMOP06' WHERE id_plan = 4 AND id_programa = 154 AND BINARY cve_programa = 'ABID' AND BINARY identificador_final = 'ABID' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAIDOCUM' WHERE ((id = 102 AND BINARY clave_asig <=> 'ABID'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAIDOCUM' WHERE ((id = 217 AND BINARY clave_asignatura <=> 'ABID')) AND id_plan = 4 AND id_programa = 154;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAIDOCUM', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAIDOCUM') WHERE idplan = 4 AND idprograma = 154 AND BINARY clave_asig IN ('ABID') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-ABIDB1S3', 'AGP-ABIDBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('BAIDOCUM', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 154 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ABIDB1S3');

-- Plan 4, ficha 422, fila 312: Bases de la investigación documental.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAIDOCUM', identificador_final = 'BAIDOCUM', clave_movilidad = 'MEXUnADMSUPDCSyALAGP03BAIDOCUMOP06' WHERE id_plan = 4 AND id_programa = 422 AND BINARY cve_programa = 'ABID' AND BINARY identificador_final = 'ABID' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAIDOCUM' WHERE ((id = 107 AND BINARY clave_asig <=> 'ABID'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAIDOCUM' WHERE ((id = 473 AND BINARY clave_asignatura <=> 'ABID')) AND id_plan = 4 AND id_programa = 422;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAIDOCUM', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAIDOCUM') WHERE idplan = 4 AND idprograma = 422 AND BINARY clave_asig IN ('ABID') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-ABIDBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('BAIDOCUM', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 422 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ABIDB2S3');

-- Plan 4, ficha 424, fila 323: Bases de la investigación en campo.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAICAMPO', identificador_final = 'BAICAMPO', clave_movilidad = 'MEXUnADMSUPDCSyALAGP03BAICAMPOOP06' WHERE id_plan = 4 AND id_programa = 424 AND BINARY cve_programa = 'ABIC' AND BINARY identificador_final = 'ABIC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAICAMPO' WHERE ((id = 103 AND BINARY clave_asig <=> 'ABIC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAICAMPO' WHERE ((id = 475 AND BINARY clave_asignatura <=> 'ABIC')) AND id_plan = 4 AND id_programa = 424;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAICAMPO', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAICAMPO') WHERE idplan = 4 AND idprograma = 424 AND BINARY clave_asig IN ('ABIC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-ABICBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('BAICAMPO', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 424 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ABICB1S3');

-- Plan 4, ficha 155, fila 324: Bases de la investigación en campo.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAICAMPO', identificador_final = 'BAICAMPO', clave_movilidad = 'MEXUnADMSUPDCSyALAGP03BAICAMPOOP06' WHERE id_plan = 4 AND id_programa = 155 AND BINARY cve_programa = 'ABIC' AND BINARY identificador_final = 'ABIC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAICAMPO' WHERE ((id = 108 AND BINARY clave_asig <=> 'ABIC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAICAMPO' WHERE ((id = 218 AND BINARY clave_asignatura <=> 'ABIC')) AND id_plan = 4 AND id_programa = 155;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAICAMPO', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAICAMPO') WHERE idplan = 4 AND idprograma = 155 AND BINARY clave_asig IN ('ABIC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-ABICB2S3', 'AGP-ABICBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('BAICAMPO', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 155 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ABICB2S3');

-- Plan 4, ficha 210, fila 335: Antecedentes de los derechos humanos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'ANDHUMAN', identificador_final = 'ANDHUMAN', clave_movilidad = 'MEXUnADMSUPDCSyALAGP02ANDHUMANOP06' WHERE id_plan = 4 AND id_programa = 210 AND BINARY cve_programa = 'AADH' AND BINARY identificador_final = 'AADH' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'ANDHUMAN' WHERE ((id = 266 AND BINARY clave_asignatura <=> 'AADH')) AND id_plan = 4 AND id_programa = 210;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('ANDHUMAN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'ANDHUMAN') WHERE idplan = 4 AND idprograma = 210 AND BINARY clave_asig IN ('AADH') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AADHBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('ANDHUMAN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 210 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AADHB1S2');

-- Plan 4, ficha 497, fila 336: Antecedentes de los derechos humanos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'ANDHUMAN', identificador_final = 'ANDHUMAN', clave_movilidad = 'MEXUnADMSUPDCSyALAGP02ANDHUMANOP06' WHERE id_plan = 4 AND id_programa = 497 AND BINARY cve_programa = 'AADH' AND BINARY identificador_final = 'AADH' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('ANDHUMAN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'ANDHUMAN') WHERE idplan = 4 AND idprograma = 497 AND BINARY clave_asig IN ('AADH') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AADHBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('ANDHUMAN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 497 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AADHB2S2');

-- Plan 4, ficha 562, fila 341: Seminario de titulación 03.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGSTIT03', identificador_final = 'AGSTIT03', clave_movilidad = 'MEXUnADMSUPDCSyALAGP08AGSTIT03OB10' WHERE id_plan = 4 AND id_programa = 562 AND BINARY cve_programa = 'AGSTIT03' AND BINARY identificador_final = 'AGSTIT03' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSyALAGP08AGSTIT03OB10';

-- Plan 4, ficha 561, fila 342: Seminario de titulación 02.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGSTIT02', identificador_final = 'AGSTIT02', clave_movilidad = 'MEXUnADMSUPDCSyALAGP08AGSTIT02OB10' WHERE id_plan = 4 AND id_programa = 561 AND BINARY cve_programa = 'AGSTIT02' AND BINARY identificador_final = 'AGSTIT02' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSyALAGP08AGSTIT02OB10';

-- Plan 4, ficha 531, fila 343: Seminario de titulación 01.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGSTIT01', identificador_final = 'AGSTIT01', clave_movilidad = 'MEXUnADMSUPDCSyALAGP07AGSTIT01OB10' WHERE id_plan = 4 AND id_programa = 531 AND BINARY cve_programa = 'AGSTIT01' AND BINARY identificador_final = 'AGSTIT01' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSyALAGP07AGSTIT01OB10';

-- Plan 4, ficha 179, fila 344: Sociología en la Administración Pública.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGSOAPUB', identificador_final = 'AGSOAPUB', clave_movilidad = 'MEXUnADMSUPDCSyALAGP04AGSOAPUBOB08' WHERE id_plan = 4 AND id_programa = 179 AND BINARY cve_programa = 'ASAP' AND BINARY identificador_final = 'ASAP' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGSOAPUB' WHERE ((id = 196 AND BINARY clave_asig <=> 'ASAP'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGSOAPUB' WHERE ((id = 236 AND BINARY clave_asignatura <=> 'ASAP')) AND id_plan = 4 AND id_programa = 179;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGSOAPUB', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'AGSOAPUB') WHERE idplan = 4 AND idprograma = 179 AND BINARY clave_asig IN ('ASAP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-ASAPB2S4', 'AGP-ASAPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGSOAPUB', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 179 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ASAPB2S4');

-- Plan 4, ficha 231, fila 345: Políticas públicas y programas sociales en México.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGPOPPSM', identificador_final = 'AGPOPPSM', clave_movilidad = 'MEXUnADMSUPDCSyALAGP05AGPOPPSMOB08' WHERE id_plan = 4 AND id_programa = 231 AND BINARY cve_programa = 'APPPSM' AND BINARY identificador_final = 'APPPSM' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGPOPPSM' WHERE ((id = 267 AND BINARY clave_asig <=> 'APPPSM'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGPOPPSM' WHERE ((id = 284 AND BINARY clave_asignatura <=> 'APPPSM')) AND id_plan = 4 AND id_programa = 231;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGPOPPSM', SUBSTRING(clave_asig, 7)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 6, 'AGPOPPSM') WHERE idplan = 4 AND idprograma = 231 AND BINARY clave_asig IN ('APPPSM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-APPPSMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGPOPPSM', SUBSTRING(cve_evento_cap, 7)) WHERE id_programa = 231 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('APPPSMB2S5');

-- Plan 4, ficha 471, fila 346: Planeación, programación y presupuestación del gasto público.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGPLPPGP', identificador_final = 'AGPLPPGP', clave_movilidad = 'MEXUnADMSUPDCSyALAGP06AGPLPPGPOB08' WHERE id_plan = 4 AND id_programa = 471 AND BINARY cve_programa = 'APPPGP' AND BINARY identificador_final = 'APPPGP' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGPLPPGP', SUBSTRING(clave_asig, 7)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 6, 'AGPLPPGP') WHERE idplan = 4 AND idprograma = 471 AND BINARY clave_asig IN ('APPPGP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-APPPGPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGPLPPGP', SUBSTRING(cve_evento_cap, 7)) WHERE id_programa = 471 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('APPPGPB2S6');

-- Plan 4, ficha 228, fila 347: Marco jurídico, del sector público y derecho administrativo.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGMJSPDA', identificador_final = 'AGMJSPDA', clave_movilidad = 'MEXUnADMSUPDCSyALAGP05AGMJSPDAOB08' WHERE id_plan = 4 AND id_programa = 228 AND BINARY cve_programa = 'AMJSPDA' AND BINARY identificador_final = 'AMJSPDA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGMJSPDA' WHERE ((id = 264 AND BINARY clave_asig <=> 'AMJSPDA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGMJSPDA' WHERE ((id = 281 AND BINARY clave_asignatura <=> 'AMJSPDA')) AND id_plan = 4 AND id_programa = 228;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGMJSPDA', SUBSTRING(clave_asig, 8)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 7, 'AGMJSPDA') WHERE idplan = 4 AND idprograma = 228 AND BINARY clave_asig IN ('AMJSPDA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AMJSPDABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGMJSPDA', SUBSTRING(cve_evento_cap, 8)) WHERE id_programa = 228 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AMJSPDAB1S5');

-- Plan 4, ficha 176, fila 348: Microeconomía.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGMICROE', identificador_final = 'AGMICROE', clave_movilidad = 'MEXUnADMSUPDCSyALAGP04AGMICROEOB08' WHERE id_plan = 4 AND id_programa = 176 AND BINARY cve_programa = 'AM' AND BINARY identificador_final = 'AM' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGMICROE' WHERE ((id = 191 AND BINARY clave_asig <=> 'AM'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGMICROE' WHERE ((id = 234 AND BINARY clave_asignatura <=> 'AM')) AND id_plan = 4 AND id_programa = 176;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGMICROE', SUBSTRING(clave_asig, 3)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 2, 'AGMICROE') WHERE idplan = 4 AND idprograma = 176 AND BINARY clave_asig IN ('AM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AMB1S4', 'AGP-AMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGMICROE', SUBSTRING(cve_evento_cap, 3)) WHERE id_programa = 176 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AMB1S4');

-- Plan 4, ficha 472, fila 349: Marco jurídico, del sector público.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGMAJSPU', identificador_final = 'AGMAJSPU', clave_movilidad = 'MEXUnADMSUPDCSyALAGP06AGMAJSPUOB08' WHERE id_plan = 4 AND id_programa = 472 AND BINARY cve_programa = 'AMJSP' AND BINARY identificador_final = 'AMJSP' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGMAJSPU', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'AGMAJSPU') WHERE idplan = 4 AND idprograma = 472 AND BINARY clave_asig IN ('AMJSP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AMJSPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGMAJSPU', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 472 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AMJSPB2S6');

-- Plan 4, ficha 229, fila 350: Macroeconomía.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGMACROE', identificador_final = 'AGMACROE', clave_movilidad = 'MEXUnADMSUPDCSyALAGP05AGMACROEOB08' WHERE id_plan = 4 AND id_programa = 229 AND BINARY cve_programa = 'AMA' AND BINARY identificador_final = 'AMA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGMACROE' WHERE ((id = 265 AND BINARY clave_asig <=> 'AMA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGMACROE' WHERE ((id = 282 AND BINARY clave_asignatura <=> 'AMA')) AND id_plan = 4 AND id_programa = 229;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGMACROE', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'AGMACROE') WHERE idplan = 4 AND idprograma = 229 AND BINARY clave_asig IN ('AMA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AMABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGMACROE', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 229 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AMAB2S5');

-- Plan 4, ficha 225, fila 351: Legislación laboral.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGLELABO', identificador_final = 'AGLELABO', clave_movilidad = 'MEXUnADMSUPDCSyALAGP05AGLELABOOB08' WHERE id_plan = 4 AND id_programa = 225 AND BINARY cve_programa = 'ALL' AND BINARY identificador_final = 'ALL' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGLELABO' WHERE ((id = 262 AND BINARY clave_asig <=> 'ALL'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGLELABO' WHERE ((id = 279 AND BINARY clave_asignatura <=> 'ALL')) AND id_plan = 4 AND id_programa = 225;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGLELABO', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'AGLELABO') WHERE idplan = 4 AND idprograma = 225 AND BINARY clave_asig IN ('ALL') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-ALLBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGLELABO', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 225 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ALLB1S5');

-- Plan 4, ficha 3, fila 352: Integridad en el servicio público.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGINSPUB', identificador_final = 'AGINSPUB', clave_movilidad = 'MEXUnADMSUPDCSyALAGP01AGINSPUBOB08' WHERE id_plan = 4 AND id_programa = 3 AND BINARY cve_programa = 'AISP' AND BINARY identificador_final = 'AISP' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGINSPUB' WHERE ((id = 4 AND BINARY clave_asig <=> 'AISP'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGINSPUB' WHERE ((id = 97 AND BINARY clave_asignatura <=> 'AISP')) AND id_plan = 4 AND id_programa = 3;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGINSPUB', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'AGINSPUB') WHERE idplan = 4 AND idprograma = 3 AND BINARY clave_asig IN ('AISP', 'AISPB1S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AISPB1S1', 'AGP-AISPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGINSPUB', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 3 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AISPB1S1');

-- Plan 4, ficha 467, fila 353: Indicadores y compromisos internacionales en el ámbito de la administración pública.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGICIAAP', identificador_final = 'AGICIAAP', clave_movilidad = 'MEXUnADMSUPDCSyALAGP06AGICIAAPOB08' WHERE id_plan = 4 AND id_programa = 467 AND BINARY cve_programa = 'AICIAAP' AND BINARY identificador_final = 'AICIAAP' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGICIAAP', SUBSTRING(clave_asig, 8)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 7, 'AGICIAAP') WHERE idplan = 4 AND idprograma = 467 AND BINARY clave_asig IN ('AICIAAP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AICIAAPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGICIAAP', SUBSTRING(cve_evento_cap, 8)) WHERE id_programa = 467 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AICIAAPB1S6');

-- Plan 4, ficha 113, fila 354: Historia socio política de México.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGHISPME', identificador_final = 'AGHISPME', clave_movilidad = 'MEXUnADMSUPDCSyALAGP02AGHISPMEOB08' WHERE id_plan = 4 AND id_programa = 113 AND BINARY cve_programa = 'AHSPM' AND BINARY identificador_final = 'AHSPM' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGHISPME' WHERE ((id = 67 AND BINARY clave_asig <=> 'AHSPM'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGHISPME' WHERE ((id = 181 AND BINARY clave_asignatura <=> 'AHSPM')) AND id_plan = 4 AND id_programa = 113;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGHISPME', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'AGHISPME') WHERE idplan = 4 AND idprograma = 113 AND BINARY clave_asig IN ('AHSPM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AHSPMB2S2', 'AGP-AHSPMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGHISPME', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 113 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AHSPMB2S2');

-- Plan 4, ficha 174, fila 355: Gobernanza y gobernabilidad.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGGOGOBE', identificador_final = 'AGGOGOBE', clave_movilidad = 'MEXUnADMSUPDCSyALAGP04AGGOGOBEOB08' WHERE id_plan = 4 AND id_programa = 174 AND BINARY cve_programa = 'AGG' AND BINARY identificador_final = 'AGG' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGGOGOBE' WHERE ((id = 190 AND BINARY clave_asig <=> 'AGG'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGGOGOBE' WHERE ((id = 233 AND BINARY clave_asignatura <=> 'AGG')) AND id_plan = 4 AND id_programa = 174;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGGOGOBE', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'AGGOGOBE') WHERE idplan = 4 AND idprograma = 174 AND BINARY clave_asig IN ('AGG') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AGGB1S4', 'AGP-AGGBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGGOGOBE', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 174 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AGGB1S4');

-- Plan 4, ficha 469, fila 356: Gestión de recursos humanos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGGERHUM', identificador_final = 'AGGERHUM', clave_movilidad = 'MEXUnADMSUPDCSyALAGP06AGGERHUMOB08' WHERE id_plan = 4 AND id_programa = 469 AND BINARY cve_programa = 'AGRH' AND BINARY identificador_final = 'AGRH' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGGERHUM', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'AGGERHUM') WHERE idplan = 4 AND idprograma = 469 AND BINARY clave_asig IN ('AGRH') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AGRHBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGGERHUM', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 469 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AGRHB1S6');

-- Plan 4, ficha 10, fila 357: Gestión pública.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGGEPUBL', identificador_final = 'AGGEPUBL', clave_movilidad = 'MEXUnADMSUPDCSyALAGP01AGGEPUBLOB08' WHERE id_plan = 4 AND id_programa = 10 AND BINARY cve_programa = 'AGP' AND BINARY identificador_final = 'AGP' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGGEPUBL' WHERE ((id = 5 AND BINARY clave_asig <=> 'AGP'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGGEPUBL' WHERE ((id = 99 AND BINARY clave_asignatura <=> 'AGP')) AND id_plan = 4 AND id_programa = 10;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGGEPUBL', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'AGGEPUBL') WHERE idplan = 4 AND idprograma = 10 AND BINARY clave_asig IN ('AGP', 'AGPB1S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AGPB1S1', 'AGP-AGPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGGEPUBL', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 10 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AGPB1S1');

-- Plan 4, ficha 470, fila 358: Gestión financiera en el sector público.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGGEFSPU', identificador_final = 'AGGEFSPU', clave_movilidad = 'MEXUnADMSUPDCSyALAGP06AGGEFSPUOB08' WHERE id_plan = 4 AND id_programa = 470 AND BINARY cve_programa = 'AGFSP' AND BINARY identificador_final = 'AGFSP' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGGEFSPU', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'AGGEFSPU') WHERE idplan = 4 AND idprograma = 470 AND BINARY clave_asig IN ('AGFSP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AGFSPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGGEFSPU', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 470 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AGFSPB2S6');

-- Plan 4, ficha 532, fila 359: Evaluación de políticas públicas.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGEVPPUB', identificador_final = 'AGEVPPUB', clave_movilidad = 'MEXUnADMSUPDCSyALAGP07AGEVPPUBOB08' WHERE id_plan = 4 AND id_programa = 532 AND BINARY cve_programa = 'AGEVPPUB' AND BINARY identificador_final = 'AGEVPPUB' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSyALAGP07AGEVPPUBOB08';

-- Plan 4, ficha 533, fila 360: Evaluación, prospectiva y administración de riesgos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGEVPARI', identificador_final = 'AGEVPARI', clave_movilidad = 'MEXUnADMSUPDCSyALAGP07AGEVPARIOB08' WHERE id_plan = 4 AND id_programa = 533 AND BINARY cve_programa = 'AGEVPARI' AND BINARY identificador_final = 'AGEVPARI' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSyALAGP07AGEVPARIOB08';

-- Plan 4, ficha 103, fila 361: Estructura del sector público mexicano.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGESSPME', identificador_final = 'AGESSPME', clave_movilidad = 'MEXUnADMSUPDCSyALAGP02AGESSPMEOB08' WHERE id_plan = 4 AND id_programa = 103 AND BINARY cve_programa = 'AESPM' AND BINARY identificador_final = 'AESPM' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGESSPME' WHERE ((id = 65 AND BINARY clave_asig <=> 'AESPM'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGESSPME' WHERE ((id = 171 AND BINARY clave_asignatura <=> 'AESPM')) AND id_plan = 4 AND id_programa = 103;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGESSPME', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'AGESSPME') WHERE idplan = 4 AND idprograma = 103 AND BINARY clave_asig IN ('AESPM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AESPMB1S2', 'AGP-AESPMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGESSPME', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 103 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AESPMB1S2');

-- Plan 4, ficha 127, fila 362: Economía nacional y finanzas públicas.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGECNFPU', identificador_final = 'AGECNFPU', clave_movilidad = 'MEXUnADMSUPDCSyALAGP03AGECNFPUOB08' WHERE id_plan = 4 AND id_programa = 127 AND BINARY cve_programa = 'AENFP' AND BINARY identificador_final = 'AENFP' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGECNFPU' WHERE ((id = 100 AND BINARY clave_asig <=> 'AENFP'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGECNFPU' WHERE ((id = 193 AND BINARY clave_asignatura <=> 'AENFP')) AND id_plan = 4 AND id_programa = 127;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGECNFPU', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'AGECNFPU') WHERE idplan = 4 AND idprograma = 127 AND BINARY clave_asig IN ('AENFP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AENFPB1S3', 'AGP-AENFPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGECNFPU', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 127 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AENFPB1S3');

-- Plan 4, ficha 468, fila 363: Diseño de políticas públicas.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGDIPPUB', identificador_final = 'AGDIPPUB', clave_movilidad = 'MEXUnADMSUPDCSyALAGP06AGDIPPUBOB08' WHERE id_plan = 4 AND id_programa = 468 AND BINARY cve_programa = 'ADPP' AND BINARY identificador_final = 'ADPP' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGDIPPUB', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'AGDIPPUB') WHERE idplan = 4 AND idprograma = 468 AND BINARY clave_asig IN ('ADPP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-ADPPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGDIPPUB', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 468 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ADPPB1S6');

-- Plan 4, ficha 14, fila 364: División de poderes.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGDIPODE', identificador_final = 'AGDIPODE', clave_movilidad = 'MEXUnADMSUPDCSyALAGP01AGDIPODEOB08' WHERE id_plan = 4 AND id_programa = 14 AND BINARY cve_programa = 'ADP' AND BINARY identificador_final = 'ADP' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGDIPODE' WHERE ((id = 10 AND BINARY clave_asig <=> 'ADP'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGDIPODE' WHERE ((id = 102 AND BINARY clave_asignatura <=> 'ADP')) AND id_plan = 4 AND id_programa = 14;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGDIPODE', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'AGDIPODE') WHERE idplan = 4 AND idprograma = 14 AND BINARY clave_asig IN ('ADP', 'ADPB2S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-ADPB2S1', 'AGP-ADPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGDIPODE', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 14 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ADPB2S1');

-- Plan 4, ficha 178, fila 365: Desarrollo organizacional.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGDEORGA', identificador_final = 'AGDEORGA', clave_movilidad = 'MEXUnADMSUPDCSyALAGP04AGDEORGAOB08' WHERE id_plan = 4 AND id_programa = 178 AND BINARY cve_programa = 'ADO' AND BINARY identificador_final = 'ADO' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGDEORGA' WHERE ((id = 195 AND BINARY clave_asig <=> 'ADO'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGDEORGA' WHERE ((id = 235 AND BINARY clave_asignatura <=> 'ADO')) AND id_plan = 4 AND id_programa = 178;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGDEORGA', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'AGDEORGA') WHERE idplan = 4 AND idprograma = 178 AND BINARY clave_asig IN ('ADO') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-ADOB2S4', 'AGP-ADOBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGDEORGA', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 178 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ADOB2S4');

-- Plan 4, ficha 226, fila 366: Desarrollo humano.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGDEHUMA', identificador_final = 'AGDEHUMA', clave_movilidad = 'MEXUnADMSUPDCSyALAGP05AGDEHUMAOB08' WHERE id_plan = 4 AND id_programa = 226 AND BINARY cve_programa = 'ADH' AND BINARY identificador_final = 'ADH' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGDEHUMA' WHERE ((id = 263 AND BINARY clave_asig <=> 'ADH'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGDEHUMA' WHERE ((id = 280 AND BINARY clave_asignatura <=> 'ADH')) AND id_plan = 4 AND id_programa = 226;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGDEHUMA', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'AGDEHUMA') WHERE idplan = 4 AND idprograma = 226 AND BINARY clave_asig IN ('ADH') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-ADHBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGDEHUMA', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 226 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ADHB1S5');

-- Plan 4, ficha 534, fila 367: Derecho administrativo.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGDEADMI', identificador_final = 'AGDEADMI', clave_movilidad = 'MEXUnADMSUPDCSyALAGP07AGDEADMIOB08' WHERE id_plan = 4 AND id_programa = 534 AND BINARY cve_programa = 'AGDEADMI' AND BINARY identificador_final = 'AGDEADMI' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSyALAGP07AGDEADMIOB08';

-- Plan 4, ficha 116, fila 368: Contraloría, auditoría, transparencia y rendición de cuentas.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGCOATRC', identificador_final = 'AGCOATRC', clave_movilidad = 'MEXUnADMSUPDCSyALAGP02AGCOATRCOB08' WHERE id_plan = 4 AND id_programa = 116 AND BINARY cve_programa = 'ACATRC' AND BINARY identificador_final = 'ACATRC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGCOATRC' WHERE ((id = 68 AND BINARY clave_asig <=> 'ACATRC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGCOATRC' WHERE ((id = 184 AND BINARY clave_asignatura <=> 'ACATRC')) AND id_plan = 4 AND id_programa = 116;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGCOATRC', SUBSTRING(clave_asig, 7)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 6, 'AGCOATRC') WHERE idplan = 4 AND idprograma = 116 AND BINARY clave_asig IN ('ACATRC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-ACATRCB2S2', 'AGP-ACATRCBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGCOATRC', SUBSTRING(cve_evento_cap, 7)) WHERE id_programa = 116 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ACATRCB2S2');

-- Plan 4, ficha 90, fila 369: Administración pública: gestión ciudadana y conciencia pública.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGAPGCCP', identificador_final = 'AGAPGCCP', clave_movilidad = 'MEXUnADMSUPDCSyALAGP02AGAPGCCPOB08' WHERE id_plan = 4 AND id_programa = 90 AND BINARY cve_programa = 'AAPGCCP' AND BINARY identificador_final = 'AAPGCCP' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGAPGCCP' WHERE ((id = 64 AND BINARY clave_asig <=> 'AAPGCCP'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGAPGCCP' WHERE ((id = 161 AND BINARY clave_asignatura <=> 'AAPGCCP')) AND id_plan = 4 AND id_programa = 90;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGAPGCCP', SUBSTRING(clave_asig, 8)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 7, 'AGAPGCCP') WHERE idplan = 4 AND idprograma = 90 AND BINARY clave_asig IN ('AAPGCCP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AAPGCCPB1S2', 'AGP-AAPGCCPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGAPGCCP', SUBSTRING(cve_evento_cap, 8)) WHERE id_programa = 90 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AAPGCCPB1S2');

-- Plan 4, ficha 130, fila 370: Administración de riesgos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGADRIES', identificador_final = 'AGADRIES', clave_movilidad = 'MEXUnADMSUPDCSyALAGP03AGADRIESOB08' WHERE id_plan = 4 AND id_programa = 130 AND BINARY cve_programa = 'AAR' AND BINARY identificador_final = 'AAR' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGADRIES' WHERE ((id = 106 AND BINARY clave_asig <=> 'AAR'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGADRIES' WHERE ((id = 196 AND BINARY clave_asignatura <=> 'AAR')) AND id_plan = 4 AND id_programa = 130;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGADRIES', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'AGADRIES') WHERE idplan = 4 AND idprograma = 130 AND BINARY clave_asig IN ('AAR') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AARB2S3', 'AGP-AARBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGADRIES', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 130 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AARB2S3');

-- Plan 4, ficha 128, fila 371: Administración pública y privada.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGADPPRI', identificador_final = 'AGADPPRI', clave_movilidad = 'MEXUnADMSUPDCSyALAGP03AGADPPRIOB08' WHERE id_plan = 4 AND id_programa = 128 AND BINARY cve_programa = 'AAPP' AND BINARY identificador_final = 'AAPP' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGADPPRI' WHERE ((id = 101 AND BINARY clave_asig <=> 'AAPP'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGADPPRI' WHERE ((id = 194 AND BINARY clave_asignatura <=> 'AAPP')) AND id_plan = 4 AND id_programa = 128;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGADPPRI', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'AGADPPRI') WHERE idplan = 4 AND idprograma = 128 AND BINARY clave_asig IN ('AAPP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AAPPB1S3', 'AGP-AAPPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGADPPRI', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 128 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AAPPB1S3');

-- Plan 4, ficha 230, fila 372: Administración pública y derechos humanos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGADPDHU', identificador_final = 'AGADPDHU', clave_movilidad = 'MEXUnADMSUPDCSyALAGP05AGADPDHUOB08' WHERE id_plan = 4 AND id_programa = 230 AND BINARY cve_programa = 'AAPDH' AND BINARY identificador_final = 'AAPDH' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGADPDHU' WHERE ((id = 266 AND BINARY clave_asig <=> 'AAPDH'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGADPDHU' WHERE ((id = 283 AND BINARY clave_asignatura <=> 'AAPDH')) AND id_plan = 4 AND id_programa = 230;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGADPDHU', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'AGADPDHU') WHERE idplan = 4 AND idprograma = 230 AND BINARY clave_asig IN ('AAPDH') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AAPDHBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGADPDHU', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 230 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AAPDHB2S5');

-- Plan 4, ficha 129, fila 373: Administración pública comparada y globalización.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGADPCGL', identificador_final = 'AGADPCGL', clave_movilidad = 'MEXUnADMSUPDCSyALAGP03AGADPCGLOB08' WHERE id_plan = 4 AND id_programa = 129 AND BINARY cve_programa = 'AAPCG' AND BINARY identificador_final = 'AAPCG' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGADPCGL' WHERE ((id = 105 AND BINARY clave_asig <=> 'AAPCG'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGADPCGL' WHERE ((id = 195 AND BINARY clave_asignatura <=> 'AAPCG')) AND id_plan = 4 AND id_programa = 129;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGADPCGL', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'AGADPCGL') WHERE idplan = 4 AND idprograma = 129 AND BINARY clave_asig IN ('AAPCG') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AAPCGB2S3', 'AGP-AAPCGBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGADPCGL', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 129 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AAPCGB2S3');

-- Plan 4, ficha 11, fila 374: Administrar y gestionar un proyecto comunitario.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'AGADGPCO', identificador_final = 'AGADGPCO', clave_movilidad = 'MEXUnADMSUPDCSyALAGP01AGADGPCOOB08' WHERE id_plan = 4 AND id_programa = 11 AND BINARY cve_programa = 'AAGPC' AND BINARY identificador_final = 'AAGPC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'AGADGPCO' WHERE ((id = 9 AND BINARY clave_asig <=> 'AAGPC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'AGADGPCO' WHERE ((id = 100 AND BINARY clave_asignatura <=> 'AAGPC')) AND id_plan = 4 AND id_programa = 11;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('AGADGPCO', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'AGADGPCO') WHERE idplan = 4 AND idprograma = 11 AND BINARY clave_asig IN ('AAGPC', 'AAGPCB2S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('AGP-AAGPCB2S1', 'AGP-AAGPCBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('AGADGPCO', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 11 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('AAGPCB2S1');

-- Plan 5, ficha 38, fila 2: Uso de la tecnología en el aprendizaje.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'USTAPREN', identificador_final = 'USTAPREN', clave_movilidad = 'MEXUnADMSUPDCEITLEMA01USTAPRENOP06' WHERE id_plan = 5 AND id_programa = 38 AND BINARY cve_programa = 'EUTA' AND BINARY identificador_final = 'EUTA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'USTAPREN' WHERE ((id = 56 AND BINARY clave_asig <=> 'EUTA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'USTAPREN' WHERE ((id = 119 AND BINARY clave_asignatura <=> 'EUTA')) AND id_plan = 5 AND id_programa = 38;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('USTAPREN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'USTAPREN') WHERE idplan = 5 AND idprograma = 38 AND BINARY clave_asig IN ('EUTA', 'EUTAB1S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EUTAB1S1', 'EM-EUTABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('USTAPREN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 38 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EUTAB1S1');

-- Plan 5, ficha 39, fila 3: Uso de la tecnología en el aprendizaje.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'USTAPREN', identificador_final = 'USTAPREN', clave_movilidad = 'MEXUnADMSUPDCEITLEMA01USTAPRENOP06' WHERE id_plan = 5 AND id_programa = 39 AND BINARY cve_programa = 'EUTA' AND BINARY identificador_final = 'EUTA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'USTAPREN' WHERE ((id = 61 AND BINARY clave_asig <=> 'EUTA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'USTAPREN' WHERE ((id = 120 AND BINARY clave_asignatura <=> 'EUTA')) AND id_plan = 5 AND id_programa = 39;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('USTAPREN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'USTAPREN') WHERE idplan = 5 AND idprograma = 39 AND BINARY clave_asig IN ('EUTA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EUTABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('USTAPREN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 39 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EUTAB2S1');

-- Plan 5, ficha 50, fila 48: Redacción en contextos virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'RECVIRTU', identificador_final = 'RECVIRTU', clave_movilidad = 'MEXUnADMSUPDCEITLEMA01RECVIRTUOP06' WHERE id_plan = 5 AND id_programa = 50 AND BINARY cve_programa = 'ERCV' AND BINARY identificador_final = 'ERCV' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'RECVIRTU' WHERE ((id = 57 AND BINARY clave_asig <=> 'ERCV'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'RECVIRTU' WHERE ((id = 130 AND BINARY clave_asignatura <=> 'ERCV')) AND id_plan = 5 AND id_programa = 50;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('RECVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'RECVIRTU') WHERE idplan = 5 AND idprograma = 50 AND BINARY clave_asig IN ('ERCV') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-ERCVBS');

-- Plan 5, ficha 51, fila 49: Redacción en contextos virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'RECVIRTU', identificador_final = 'RECVIRTU', clave_movilidad = 'MEXUnADMSUPDCEITLEMA01RECVIRTUOP06' WHERE id_plan = 5 AND id_programa = 51 AND BINARY cve_programa = 'ERCV' AND BINARY identificador_final = 'ERCV' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'RECVIRTU' WHERE ((id = 62 AND BINARY clave_asig <=> 'ERCV'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'RECVIRTU' WHERE ((id = 131 AND BINARY clave_asignatura <=> 'ERCV')) AND id_plan = 5 AND id_programa = 51;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('RECVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'RECVIRTU') WHERE idplan = 5 AND idprograma = 51 AND BINARY clave_asig IN ('ERCV', 'ERCVB2T1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-ERCVB2S1', 'EM-ERCVB2T1', 'EM-ERCVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('RECVIRTU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 51 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ERCVB2S1');

-- Plan 5, ficha 429, fila 60: La redacción académica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'REACADEM', identificador_final = 'REACADEM', clave_movilidad = 'MEXUnADMSUPDCEITLEMA03REACADEMOP06' WHERE id_plan = 5 AND id_programa = 429 AND BINARY cve_programa = 'ERA' AND BINARY identificador_final = 'ERA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'REACADEM' WHERE ((id = 154 AND BINARY clave_asig <=> 'ERA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'REACADEM' WHERE ((id = 480 AND BINARY clave_asignatura <=> 'ERA')) AND id_plan = 5 AND id_programa = 429;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('REACADEM', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'REACADEM') WHERE idplan = 5 AND idprograma = 429 AND BINARY clave_asig IN ('ERA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-ERABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('REACADEM', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 429 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ERAB1S3');

-- Plan 5, ficha 427, fila 61: La redacción académica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'REACADEM', identificador_final = 'REACADEM', clave_movilidad = 'MEXUnADMSUPDCEITLEMA03REACADEMOP06' WHERE id_plan = 5 AND id_programa = 427 AND BINARY cve_programa = 'ERA' AND BINARY identificador_final = 'ERA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'REACADEM' WHERE ((id = 159 AND BINARY clave_asig <=> 'ERA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'REACADEM' WHERE ((id = 478 AND BINARY clave_asignatura <=> 'ERA')) AND id_plan = 5 AND id_programa = 427;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('REACADEM', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'REACADEM') WHERE idplan = 5 AND idprograma = 427 AND BINARY clave_asig IN ('ERA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-ERABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('REACADEM', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 427 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ERAB2S3');

-- Plan 5, ficha 76, fila 72: Principios de la investigación.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PRINVEST', identificador_final = 'PRINVEST', clave_movilidad = 'MEXUnADMSUPDCEITLEMA01PRINVESTOP06' WHERE id_plan = 5 AND id_programa = 76 AND BINARY cve_programa = 'EPI' AND BINARY identificador_final = 'EPI' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PRINVEST' WHERE ((id = 58 AND BINARY clave_asig <=> 'EPI'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PRINVEST' WHERE ((id = 150 AND BINARY clave_asignatura <=> 'EPI')) AND id_plan = 5 AND id_programa = 76;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PRINVEST', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PRINVEST') WHERE idplan = 5 AND idprograma = 76 AND BINARY clave_asig IN ('EPI') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EPIBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PRINVEST', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 76 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EPIB1S1');

-- Plan 5, ficha 77, fila 73: Principios de la investigación.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PRINVEST', identificador_final = 'PRINVEST', clave_movilidad = 'MEXUnADMSUPDCEITLEMA01PRINVESTOP06' WHERE id_plan = 5 AND id_programa = 77 AND BINARY cve_programa = 'EPI' AND BINARY identificador_final = 'EPI' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PRINVEST' WHERE ((id = 63 AND BINARY clave_asig <=> 'EPI'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PRINVEST' WHERE ((id = 151 AND BINARY clave_asignatura <=> 'EPI')) AND id_plan = 5 AND id_programa = 77;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PRINVEST', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PRINVEST') WHERE idplan = 5 AND idprograma = 77 AND BINARY clave_asig IN ('EPI') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EPIBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PRINVEST', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 77 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EPIB2S1');

-- Plan 5, ficha 97, fila 84: Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PGHRATRS', identificador_final = 'PGHRATRS', clave_movilidad = 'MEXUnADMSUPDCEITLEMA02PGHRATRSOP06' WHERE id_plan = 5 AND id_programa = 97 AND BINARY cve_programa = 'EPGHRATRS' AND BINARY identificador_final = 'EPGHRATRS' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PGHRATRS' WHERE ((id = 84 AND BINARY clave_asig <=> 'EPGHRATRS'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PGHRATRS' WHERE ((id = 165 AND BINARY clave_asignatura <=> 'EPGHRATRS')) AND id_plan = 5 AND id_programa = 97;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PGHRATRS', SUBSTRING(clave_asig, 10)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 9, 'PGHRATRS') WHERE idplan = 5 AND idprograma = 97 AND BINARY clave_asig IN ('EPGHRATRS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EPGHRATRSB1S2', 'EM-EPGHRATRSBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PGHRATRS', SUBSTRING(cve_evento_cap, 10)) WHERE id_programa = 97 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EPGHRATRSB1S2');

-- Plan 5, ficha 503, fila 85: Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PGHRATRS', identificador_final = 'PGHRATRS', clave_movilidad = 'MEXUnADMSUPDCEITLEMA02PGHRATRSOP06' WHERE id_plan = 5 AND id_programa = 503 AND BINARY cve_programa = 'EPGHRATRS' AND BINARY identificador_final = 'EPGHRATRS' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PGHRATRS', SUBSTRING(clave_asig, 10)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 9, 'PGHRATRS') WHERE idplan = 5 AND idprograma = 503 AND BINARY clave_asig IN ('EPGHRATRS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EPGHRATRSBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PGHRATRS', SUBSTRING(cve_evento_cap, 10)) WHERE id_programa = 503 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EPGHRATRSB2S2');

-- Plan 5, ficha 505, fila 96: Pensamiento crítico.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PECRITIC', identificador_final = 'PECRITIC', clave_movilidad = 'MEXUnADMSUPDCEITLEMA04PECRITICOP06' WHERE id_plan = 5 AND id_programa = 505 AND BINARY cve_programa = 'EPC' AND BINARY identificador_final = 'EPC' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PECRITIC', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PECRITIC') WHERE idplan = 5 AND idprograma = 505 AND BINARY clave_asig IN ('EPC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EPCBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PECRITIC', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 505 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EPCB1S4');

-- Plan 5, ficha 201, fila 97: Pensamiento crítico.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PECRITIC', identificador_final = 'PECRITIC', clave_movilidad = 'MEXUnADMSUPDCEITLEMA04PECRITICOP06' WHERE id_plan = 5 AND id_programa = 201 AND BINARY cve_programa = 'EPC' AND BINARY identificador_final = 'EPC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PECRITIC' WHERE ((id = 167 AND BINARY clave_asig <=> 'EPC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PECRITIC' WHERE ((id = 258 AND BINARY clave_asignatura <=> 'EPC')) AND id_plan = 5 AND id_programa = 201;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PECRITIC', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PECRITIC') WHERE idplan = 5 AND idprograma = 201 AND BINARY clave_asig IN ('EPC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EPCB2S4', 'EM-EPCBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PECRITIC', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 201 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EPCB2S4');

-- Plan 5, ficha 200, fila 108: México en el contexto mundial.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'MECMUNDI', identificador_final = 'MECMUNDI', clave_movilidad = 'MEXUnADMSUPDCEITLEMA04MECMUNDIOP06' WHERE id_plan = 5 AND id_programa = 200 AND BINARY cve_programa = 'EMCM' AND BINARY identificador_final = 'EMCM' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'MECMUNDI' WHERE ((id = 164 AND BINARY clave_asig <=> 'EMCM'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'MECMUNDI' WHERE ((id = 257 AND BINARY clave_asignatura <=> 'EMCM')) AND id_plan = 5 AND id_programa = 200;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('MECMUNDI', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'MECMUNDI') WHERE idplan = 5 AND idprograma = 200 AND BINARY clave_asig IN ('EMCM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EMCMB1S4', 'EM-EMCMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('MECMUNDI', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 200 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EMCMB1S4');

-- Plan 5, ficha 507, fila 109: México en el contexto mundial.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'MECMUNDI', identificador_final = 'MECMUNDI', clave_movilidad = 'MEXUnADMSUPDCEITLEMA04MECMUNDIOP06' WHERE id_plan = 5 AND id_programa = 507 AND BINARY cve_programa = 'EMCM' AND BINARY identificador_final = 'EMCM' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('MECMUNDI', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'MECMUNDI') WHERE idplan = 5 AND idprograma = 507 AND BINARY clave_asig IN ('EMCM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EMCMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('MECMUNDI', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 507 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EMCMB2S4');

-- Plan 5, ficha 502, fila 120: Interaprendizaje en ambientes virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'INAVIRTU', identificador_final = 'INAVIRTU', clave_movilidad = 'MEXUnADMSUPDCEITLEMA02INAVIRTUOP06' WHERE id_plan = 5 AND id_programa = 502 AND BINARY cve_programa = 'EIAV' AND BINARY identificador_final = 'EIAV' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('INAVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'INAVIRTU') WHERE idplan = 5 AND idprograma = 502 AND BINARY clave_asig IN ('EIAV') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EIAVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('INAVIRTU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 502 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EIAVB1S2');

-- Plan 5, ficha 109, fila 121: Interaprendizaje en ambientes virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'INAVIRTU', identificador_final = 'INAVIRTU', clave_movilidad = 'MEXUnADMSUPDCEITLEMA02INAVIRTUOP06' WHERE id_plan = 5 AND id_programa = 109 AND BINARY cve_programa = 'EIAV' AND BINARY identificador_final = 'EIAV' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'INAVIRTU' WHERE ((id = 87 AND BINARY clave_asig <=> 'EIAV'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'INAVIRTU' WHERE ((id = 177 AND BINARY clave_asignatura <=> 'EIAV')) AND id_plan = 5 AND id_programa = 109;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('INAVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'INAVIRTU') WHERE idplan = 5 AND idprograma = 109 AND BINARY clave_asig IN ('EIAV') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EIAVB2S2', 'EM-EIAVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('INAVIRTU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 109 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EIAVB2S2');

-- Plan 5, ficha 506, fila 144: Historia de México.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'HIMEXICO', identificador_final = 'HIMEXICO', clave_movilidad = 'MEXUnADMSUPDCEITLEMA04HIMEXICOOP06' WHERE id_plan = 5 AND id_programa = 506 AND BINARY cve_programa = 'EHMO' AND BINARY identificador_final = 'EHMO' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('HIMEXICO', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'HIMEXICO') WHERE idplan = 5 AND idprograma = 506 AND BINARY clave_asig IN ('EHMO') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EHMOBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('HIMEXICO', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 506 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EHMOB1S4');

-- Plan 5, ficha 508, fila 145: Historia de México.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'HIMEXICO', identificador_final = 'HIMEXICO', clave_movilidad = 'MEXUnADMSUPDCEITLEMA04HIMEXICOOP06' WHERE id_plan = 5 AND id_programa = 508 AND BINARY cve_programa = 'EHMO' AND BINARY identificador_final = 'EHMO' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('HIMEXICO', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'HIMEXICO') WHERE idplan = 5 AND idprograma = 508 AND BINARY clave_asig IN ('EHMO') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EHMOBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('HIMEXICO', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 508 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EHMOB2S4');

-- Plan 5, ficha 545, fila 194: Temas selectos de probabilidad.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMTESPRO', identificador_final = 'EMTESPRO', clave_movilidad = 'MEXUnADMSUPDCEITLEMA07EMTESPROOB08' WHERE id_plan = 5 AND id_programa = 545 AND BINARY cve_programa = 'EMTESPRO' AND BINARY identificador_final = 'EMTESPRO' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCEITLEMA07EMTESPROOB08';

-- Plan 5, ficha 546, fila 195: Temas selectos de geometría.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMTESGEO', identificador_final = 'EMTESGEO', clave_movilidad = 'MEXUnADMSUPDCEITLEMA07EMTESGEOOB08' WHERE id_plan = 5 AND id_programa = 546 AND BINARY cve_programa = 'EMTESGEO' AND BINARY identificador_final = 'EMTESGEO' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCEITLEMA07EMTESGEOOB08';

-- Plan 5, ficha 547, fila 196: Temas selectos de estadística.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMTESEST', identificador_final = 'EMTESEST', clave_movilidad = 'MEXUnADMSUPDCEITLEMA07EMTESESTOB08' WHERE id_plan = 5 AND id_programa = 547 AND BINARY cve_programa = 'EMTESEST' AND BINARY identificador_final = 'EMTESEST' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCEITLEMA07EMTESESTOB08';

-- Plan 5, ficha 548, fila 197: Temas selectos de cálculo.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMTESCAL', identificador_final = 'EMTESCAL', clave_movilidad = 'MEXUnADMSUPDCEITLEMA07EMTESCALOB08' WHERE id_plan = 5 AND id_programa = 548 AND BINARY cve_programa = 'EMTESCAL' AND BINARY identificador_final = 'EMTESCAL' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCEITLEMA07EMTESCALOB08';

-- Plan 5, ficha 485, fila 198: Temas selectos de aritmética.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMTESARI', identificador_final = 'EMTESARI', clave_movilidad = 'MEXUnADMSUPDCEITLEMA06EMTESARIOB08' WHERE id_plan = 5 AND id_programa = 485 AND BINARY cve_programa = 'ETSA' AND BINARY identificador_final = 'ETSA' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMTESARI', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'EMTESARI') WHERE idplan = 5 AND idprograma = 485 AND BINARY clave_asig IN ('ETSA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-ETSABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMTESARI', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 485 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ETSAB2S6');

-- Plan 5, ficha 486, fila 199: Temas selectos de algebra.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMTESALG', identificador_final = 'EMTESALG', clave_movilidad = 'MEXUnADMSUPDCEITLEMA06EMTESALGOB08' WHERE id_plan = 5 AND id_programa = 486 AND BINARY cve_programa = 'ETSAA' AND BINARY identificador_final = 'ETSAA' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMTESALG', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'EMTESALG') WHERE idplan = 5 AND idprograma = 486 AND BINARY clave_asig IN ('ETSAA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-ETSAABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMTESALG', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 486 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ETSAAB2S6');

-- Plan 5, ficha 28, fila 200: Teorías pedagógicas.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMTEPEDA', identificador_final = 'EMTEPEDA', clave_movilidad = 'MEXUnADMSUPDCEITLEMA01EMTEPEDAOB08' WHERE id_plan = 5 AND id_programa = 28 AND BINARY cve_programa = 'ETP' AND BINARY identificador_final = 'ETP' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMTEPEDA' WHERE ((id = 59 AND BINARY clave_asig <=> 'ETP'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMTEPEDA' WHERE ((id = 110 AND BINARY clave_asignatura <=> 'ETP')) AND id_plan = 5 AND id_programa = 28;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMTEPEDA', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'EMTEPEDA') WHERE idplan = 5 AND idprograma = 28 AND BINARY clave_asig IN ('ETP', 'ETPB2S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-ETPB2S1', 'EM-ETPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMTEPEDA', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 28 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ETPB2S1');

-- Plan 5, ficha 84, fila 201: Teorías psicológicas del aprendizaje.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMTEPAPR', identificador_final = 'EMTEPAPR', clave_movilidad = 'MEXUnADMSUPDCEITLEMA02EMTEPAPROB08' WHERE id_plan = 5 AND id_programa = 84 AND BINARY cve_programa = 'ETPA' AND BINARY identificador_final = 'ETPA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMTEPAPR' WHERE ((id = 82 AND BINARY clave_asig <=> 'ETPA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMTEPAPR' WHERE ((id = 157 AND BINARY clave_asignatura <=> 'ETPA')) AND id_plan = 5 AND id_programa = 84;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMTEPAPR', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'EMTEPAPR') WHERE idplan = 5 AND idprograma = 84 AND BINARY clave_asig IN ('ETPA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-ETPAB1S2', 'EM-ETPABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMTEPAPR', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 84 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ETPAB1S2');

-- Plan 5, ficha 19, fila 202: Teorías educativas de la enseñanza.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMTEEENS', identificador_final = 'EMTEEENS', clave_movilidad = 'MEXUnADMSUPDCEITLEMA01EMTEEENSOB08' WHERE id_plan = 5 AND id_programa = 19 AND BINARY cve_programa = 'ETEE' AND BINARY identificador_final = 'ETEE' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMTEEENS' WHERE ((id = 54 AND BINARY clave_asig <=> 'ETEE'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMTEEENS' WHERE ((id = 104 AND BINARY clave_asignatura <=> '')) AND id_plan = 5 AND id_programa = 19;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMTEEENS', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'EMTEEENS') WHERE idplan = 5 AND idprograma = 19 AND BINARY clave_asig IN ('ETEE', 'ETEEB1S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-ETEEB1S1', 'EM-ETEEBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMTEEENS', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 19 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ETEEB1S1');

-- Plan 5, ficha 571, fila 203: Seminario de titulación 03.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMSTIT03', identificador_final = 'EMSTIT03', clave_movilidad = 'MEXUnADMSUPDCEITLEMA08EMSTIT03OB10' WHERE id_plan = 5 AND id_programa = 571 AND BINARY cve_programa = 'EMSTIT03' AND BINARY identificador_final = 'EMSTIT03' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCEITLEMA08EMSTIT03OB10';

-- Plan 5, ficha 570, fila 204: Seminario de titulación 02.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMSTIT02', identificador_final = 'EMSTIT02', clave_movilidad = 'MEXUnADMSUPDCEITLEMA08EMSTIT02OB10' WHERE id_plan = 5 AND id_programa = 570 AND BINARY cve_programa = 'EMSTIT02' AND BINARY identificador_final = 'EMSTIT02' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCEITLEMA08EMSTIT02OB10';

-- Plan 5, ficha 549, fila 205: Seminario de titulación 01.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMSTIT01', identificador_final = 'EMSTIT01', clave_movilidad = 'MEXUnADMSUPDCEITLEMA07EMSTIT01OB10' WHERE id_plan = 5 AND id_programa = 549 AND BINARY cve_programa = 'EMSTIT01' AND BINARY identificador_final = 'EMSTIT01' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCEITLEMA07EMSTIT01OB10';

-- Plan 5, ficha 452, fila 206: Probabilidad.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMPROBAB', identificador_final = 'EMPROBAB', clave_movilidad = 'MEXUnADMSUPDCEITLEMA06EMPROBABOB08' WHERE id_plan = 5 AND id_programa = 452 AND BINARY cve_programa = 'EP' AND BINARY identificador_final = 'EP' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMPROBAB', SUBSTRING(clave_asig, 3)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 2, 'EMPROBAB') WHERE idplan = 5 AND idprograma = 452 AND BINARY clave_asig IN ('EP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMPROBAB', SUBSTRING(cve_evento_cap, 3)) WHERE id_programa = 452 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EPB1S6');

-- Plan 5, ficha 101, fila 207: Planeación didáctica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMPLDIDA', identificador_final = 'EMPLDIDA', clave_movilidad = 'MEXUnADMSUPDCEITLEMA02EMPLDIDAOB08' WHERE id_plan = 5 AND id_programa = 101 AND BINARY cve_programa = 'EPD' AND BINARY identificador_final = 'EPD' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMPLDIDA' WHERE ((id = 85 AND BINARY clave_asig <=> 'EPD'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMPLDIDA' WHERE ((id = 169 AND BINARY clave_asignatura <=> 'EPD')) AND id_plan = 5 AND id_programa = 101;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMPLDIDA', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'EMPLDIDA') WHERE idplan = 5 AND idprograma = 101 AND BINARY clave_asig IN ('EPD') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EPDB2S2', 'EM-EPDBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMPLDIDA', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 101 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EPDB2S2');

-- Plan 5, ficha 454, fila 208: Normatividad en educación superior.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMNOESUP', identificador_final = 'EMNOESUP', clave_movilidad = 'MEXUnADMSUPDCEITLEMA06EMNOESUPOB06' WHERE id_plan = 5 AND id_programa = 454 AND BINARY cve_programa = 'ENES' AND BINARY identificador_final = 'ENES' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMNOESUP', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'EMNOESUP') WHERE idplan = 5 AND idprograma = 454 AND BINARY clave_asig IN ('ENES') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-ENESBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMNOESUP', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 454 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ENESB1S6');

-- Plan 5, ficha 251, fila 209: Normatividad en educación media superior.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMNOEMSU', identificador_final = 'EMNOEMSU', clave_movilidad = 'MEXUnADMSUPDCEITLEMA05EMNOEMSUOB08' WHERE id_plan = 5 AND id_programa = 251 AND BINARY cve_programa = 'ENEMS' AND BINARY identificador_final = 'ENEMS' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMNOEMSU' WHERE ((id = 249 AND BINARY clave_asig <=> 'ENEMS'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMNOEMSU' WHERE ((id = 302 AND BINARY clave_asignatura <=> 'ENEMS')) AND id_plan = 5 AND id_programa = 251;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMNOEMSU', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'EMNOEMSU') WHERE idplan = 5 AND idprograma = 251 AND BINARY clave_asig IN ('ENEMS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-ENEMSBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMNOEMSU', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 251 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ENEMSB2S5');

-- Plan 5, ficha 248, fila 210: Normatividad en educación básica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMNOEBAS', identificador_final = 'EMNOEBAS', clave_movilidad = 'MEXUnADMSUPDCEITLEMA05EMNOEBASOB08' WHERE id_plan = 5 AND id_programa = 248 AND BINARY cve_programa = 'ENEB' AND BINARY identificador_final = 'ENEB' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMNOEBAS' WHERE ((id = 246 AND BINARY clave_asig <=> 'ENEB'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMNOEBAS' WHERE ((id = 299 AND BINARY clave_asignatura <=> 'ENEB')) AND id_plan = 5 AND id_programa = 248;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMNOEBAS', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'EMNOEBAS') WHERE idplan = 5 AND idprograma = 248 AND BINARY clave_asig IN ('ENEB') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-ENEBBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMNOEBAS', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 248 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ENEBB1S5');

-- Plan 5, ficha 187, fila 211: Matemática en la vida cotidiana.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMMAVCOT', identificador_final = 'EMMAVCOT', clave_movilidad = 'MEXUnADMSUPDCEITLEMA04EMMAVCOTOB08' WHERE id_plan = 5 AND id_programa = 187 AND BINARY cve_programa = 'EMVC' AND BINARY identificador_final = 'EMVC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMMAVCOT' WHERE ((id = 166 AND BINARY clave_asig <=> 'EMVC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMMAVCOT' WHERE ((id = 244 AND BINARY clave_asignatura <=> 'EMVC')) AND id_plan = 5 AND id_programa = 187;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMMAVCOT', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'EMMAVCOT') WHERE idplan = 5 AND idprograma = 187 AND BINARY clave_asig IN ('EMVC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EMVCB2S4', 'EM-EMVCBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMMAVCOT', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 187 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EMVCB2S4');

-- Plan 5, ficha 24, fila 212: Historia de la matemática.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMHIMATE', identificador_final = 'EMHIMATE', clave_movilidad = 'MEXUnADMSUPDCEITLEMA01EMHIMATEOB08' WHERE id_plan = 5 AND id_programa = 24 AND BINARY cve_programa = 'EHM' AND BINARY identificador_final = 'EHM' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMHIMATE' WHERE ((id = 55 AND BINARY clave_asig <=> 'EHM'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMHIMATE' WHERE ((id = 108 AND BINARY clave_asignatura <=> 'EHM')) AND id_plan = 5 AND id_programa = 24;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMHIMATE', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'EMHIMATE') WHERE idplan = 5 AND idprograma = 24 AND BINARY clave_asig IN ('EHM', 'EHMB1S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EHMB1S1', 'EM-EHMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMHIMATE', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 24 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EHMB1S1');

-- Plan 5, ficha 186, fila 213: Heutagogía.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMHEUTAG', identificador_final = 'EMHEUTAG', clave_movilidad = 'MEXUnADMSUPDCEITLEMA04EMHEUTAGOB08' WHERE id_plan = 5 AND id_programa = 186 AND BINARY cve_programa = 'EHA' AND BINARY identificador_final = 'EHA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMHEUTAG' WHERE ((id = 165 AND BINARY clave_asig <=> 'EHA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMHEUTAG' WHERE ((id = 243 AND BINARY clave_asignatura <=> 'EHA')) AND id_plan = 5 AND id_programa = 186;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMHEUTAG', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'EMHEUTAG') WHERE idplan = 5 AND idprograma = 186 AND BINARY clave_asig IN ('EHA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EHAB2S4', 'EM-EHABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMHEUTAG', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 186 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EHAB2S4');

-- Plan 5, ficha 144, fila 214: Hebegogía.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMHEBEGO', identificador_final = 'EMHEBEGO', clave_movilidad = 'MEXUnADMSUPDCEITLEMA03EMHEBEGOOB08' WHERE id_plan = 5 AND id_programa = 144 AND BINARY cve_programa = 'EH' AND BINARY identificador_final = 'EH' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMHEBEGO' WHERE ((id = 155 AND BINARY clave_asig <=> 'EH'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMHEBEGO' WHERE ((id = 207 AND BINARY clave_asignatura <=> 'EH')) AND id_plan = 5 AND id_programa = 144;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMHEBEGO', SUBSTRING(clave_asig, 3)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 2, 'EMHEBEGO') WHERE idplan = 5 AND idprograma = 144 AND BINARY clave_asig IN ('EH') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EHB2S3', 'EM-EHBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMHEBEGO', SUBSTRING(cve_evento_cap, 3)) WHERE id_programa = 144 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EHB2S3');

-- Plan 5, ficha 249, fila 215: Geometría.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMGEOMET', identificador_final = 'EMGEOMET', clave_movilidad = 'MEXUnADMSUPDCEITLEMA05EMGEOMETOB08' WHERE id_plan = 5 AND id_programa = 249 AND BINARY cve_programa = 'EG' AND BINARY identificador_final = 'EG' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMGEOMET' WHERE ((id = 247 AND BINARY clave_asig <=> 'EG'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMGEOMET' WHERE ((id = 300 AND BINARY clave_asignatura <=> 'EG')) AND id_plan = 5 AND id_programa = 249;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMGEOMET', SUBSTRING(clave_asig, 3)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 2, 'EMGEOMET') WHERE idplan = 5 AND idprograma = 249 AND BINARY clave_asig IN ('EG') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EGBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMGEOMET', SUBSTRING(cve_evento_cap, 3)) WHERE id_programa = 249 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EGB2S5');

-- Plan 5, ficha 145, fila 216: Fundamentos y didáctica de la probabilidad.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMFUDPRO', identificador_final = 'EMFUDPRO', clave_movilidad = 'MEXUnADMSUPDCEITLEMA03EMFUDPROOB08' WHERE id_plan = 5 AND id_programa = 145 AND BINARY cve_programa = 'EFDP' AND BINARY identificador_final = 'EFDP' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMFUDPRO' WHERE ((id = 156 AND BINARY clave_asig <=> 'EFDP'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMFUDPRO' WHERE ((id = 208 AND BINARY clave_asignatura <=> 'EFDP')) AND id_plan = 5 AND id_programa = 145;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMFUDPRO', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'EMFUDPRO') WHERE idplan = 5 AND idprograma = 145 AND BINARY clave_asig IN ('EFDP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EFDPB2S3', 'EM-EFDPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMFUDPRO', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 145 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EFDPB2S3');

-- Plan 5, ficha 105, fila 217: Fundamentos y didáctica de la geometría.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMFUDGEO', identificador_final = 'EMFUDGEO', clave_movilidad = 'MEXUnADMSUPDCEITLEMA02EMFUDGEOOB08' WHERE id_plan = 5 AND id_programa = 105 AND BINARY cve_programa = 'EFDG' AND BINARY identificador_final = 'EFDG' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMFUDGEO' WHERE ((id = 86 AND BINARY clave_asig <=> 'EFDG'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMFUDGEO' WHERE ((id = 173 AND BINARY clave_asignatura <=> 'EFDG')) AND id_plan = 5 AND id_programa = 105;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMFUDGEO', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'EMFUDGEO') WHERE idplan = 5 AND idprograma = 105 AND BINARY clave_asig IN ('EFDG') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EFDGB2S2', 'EM-EFDGBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMFUDGEO', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 105 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EFDGB2S2');

-- Plan 5, ficha 185, fila 218: Fundamentos y didáctica de la estadística.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMFUDEST', identificador_final = 'EMFUDEST', clave_movilidad = 'MEXUnADMSUPDCEITLEMA04EMFUDESTOB08' WHERE id_plan = 5 AND id_programa = 185 AND BINARY cve_programa = 'EFDE' AND BINARY identificador_final = 'EFDE' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMFUDEST' WHERE ((id = 161 AND BINARY clave_asig <=> 'EFDE'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMFUDEST' WHERE ((id = 242 AND BINARY clave_asignatura <=> 'EFDE')) AND id_plan = 5 AND id_programa = 185;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMFUDEST', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'EMFUDEST') WHERE idplan = 5 AND idprograma = 185 AND BINARY clave_asig IN ('EFDE') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EFDEB1S4', 'EM-EFDEBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMFUDEST', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 185 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EFDEB1S4');

-- Plan 5, ficha 143, fila 219: Fundamentos y didáctica del cálculo.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMFUDCAL', identificador_final = 'EMFUDCAL', clave_movilidad = 'MEXUnADMSUPDCEITLEMA03EMFUDCALOB08' WHERE id_plan = 5 AND id_programa = 143 AND BINARY cve_programa = 'EFDC' AND BINARY identificador_final = 'EFDC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMFUDCAL' WHERE ((id = 151 AND BINARY clave_asig <=> 'EFDC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMFUDCAL' WHERE ((id = 206 AND BINARY clave_asignatura <=> 'EFDC')) AND id_plan = 5 AND id_programa = 143;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMFUDCAL', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'EMFUDCAL') WHERE idplan = 5 AND idprograma = 143 AND BINARY clave_asig IN ('EFDC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EFDCB1S3', 'EM-EFDCBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMFUDCAL', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 143 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EFDCB1S3');

-- Plan 5, ficha 29, fila 220: Fundamentos y didáctica de la aritmética.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMFUDARI', identificador_final = 'EMFUDARI', clave_movilidad = 'MEXUnADMSUPDCEITLEMA01EMFUDARIOB08' WHERE id_plan = 5 AND id_programa = 29 AND BINARY cve_programa = 'EFDA' AND BINARY identificador_final = 'EFDA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMFUDARI' WHERE ((id = 60 AND BINARY clave_asig <=> 'EFDA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMFUDARI' WHERE ((id = 111 AND BINARY clave_asignatura <=> 'EFDA')) AND id_plan = 5 AND id_programa = 29;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMFUDARI', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'EMFUDARI') WHERE idplan = 5 AND idprograma = 29 AND BINARY clave_asig IN ('EFDA', 'EFDAB2S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EFDAB2S1', 'EM-EFDABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMFUDARI', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 29 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EFDAB2S1');

-- Plan 5, ficha 88, fila 221: Fundamentos y didáctica del algebra.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMFUDALG', identificador_final = 'EMFUDALG', clave_movilidad = 'MEXUnADMSUPDCEITLEMA02EMFUDALGOB08' WHERE id_plan = 5 AND id_programa = 88 AND BINARY cve_programa = 'EFDAA' AND BINARY identificador_final = 'EFDAA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMFUDALG' WHERE ((id = 83 AND BINARY clave_asig <=> 'EFDAA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMFUDALG' WHERE ((id = 160 AND BINARY clave_asignatura <=> 'EFDAA')) AND id_plan = 5 AND id_programa = 88;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMFUDALG', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'EMFUDALG') WHERE idplan = 5 AND idprograma = 88 AND BINARY clave_asig IN ('EFDAA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EFDAAB1S2', 'EM-EFDAABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMFUDALG', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 88 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EFDAAB1S2');

-- Plan 5, ficha 142, fila 222: Evaluación educativa.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMEVEDUC', identificador_final = 'EMEVEDUC', clave_movilidad = 'MEXUnADMSUPDCEITLEMA03EMEVEDUCOB08' WHERE id_plan = 5 AND id_programa = 142 AND BINARY cve_programa = 'EEE' AND BINARY identificador_final = 'EEE' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMEVEDUC' WHERE ((id = 150 AND BINARY clave_asig <=> 'EEE'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMEVEDUC' WHERE ((id = 205 AND BINARY clave_asignatura <=> 'EEE')) AND id_plan = 5 AND id_programa = 142;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMEVEDUC', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'EMEVEDUC') WHERE idplan = 5 AND idprograma = 142 AND BINARY clave_asig IN ('EEE') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EEEB1S3', 'EM-EEEBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMEVEDUC', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 142 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EEEB1S3');

-- Plan 5, ficha 453, fila 223: Estadística.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMESTADI', identificador_final = 'EMESTADI', clave_movilidad = 'MEXUnADMSUPDCEITLEMA06EMESTADIOB08' WHERE id_plan = 5 AND id_programa = 453 AND BINARY cve_programa = 'EE' AND BINARY identificador_final = 'EE' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMESTADI', SUBSTRING(clave_asig, 3)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 2, 'EMESTADI') WHERE idplan = 5 AND idprograma = 453 AND BINARY clave_asig IN ('EE') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EEBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMESTADI', SUBSTRING(cve_evento_cap, 3)) WHERE id_programa = 453 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EEB1S6');

-- Plan 5, ficha 487, fila 224: Didáctica general.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMDIGENE', identificador_final = 'EMDIGENE', clave_movilidad = 'MEXUnADMSUPDCEITLEMA06EMDIGENEOB08' WHERE id_plan = 5 AND id_programa = 487 AND BINARY cve_programa = 'EDG' AND BINARY identificador_final = 'EDG' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMDIGENE', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'EMDIGENE') WHERE idplan = 5 AND idprograma = 487 AND BINARY clave_asig IN ('EDG') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EDGBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMDIGENE', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 487 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EDGB2S6');

-- Plan 5, ficha 550, fila 225: Didáctica especial.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMDIESPE', identificador_final = 'EMDIESPE', clave_movilidad = 'MEXUnADMSUPDCEITLEMA07EMDIESPEOB08' WHERE id_plan = 5 AND id_programa = 550 AND BINARY cve_programa = 'EMDIESPE' AND BINARY identificador_final = 'EMDIESPE' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCEITLEMA07EMDIESPEOB08';

-- Plan 5, ficha 250, fila 226: Cálculo.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMCALCUL', identificador_final = 'EMCALCUL', clave_movilidad = 'MEXUnADMSUPDCEITLEMA05EMCALCULOB08' WHERE id_plan = 5 AND id_programa = 250 AND BINARY cve_programa = 'EC' AND BINARY identificador_final = 'EC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMCALCUL' WHERE ((id = 248 AND BINARY clave_asig <=> 'EC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMCALCUL' WHERE ((id = 301 AND BINARY clave_asignatura <=> 'EC')) AND id_plan = 5 AND id_programa = 250;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMCALCUL', SUBSTRING(clave_asig, 3)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 2, 'EMCALCUL') WHERE idplan = 5 AND idprograma = 250 AND BINARY clave_asig IN ('EC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-ECBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMCALCUL', SUBSTRING(cve_evento_cap, 3)) WHERE id_programa = 250 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('ECB2S5');

-- Plan 5, ficha 244, fila 227: Aritmética.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMARITME', identificador_final = 'EMARITME', clave_movilidad = 'MEXUnADMSUPDCEITLEMA05EMARITMEOB08' WHERE id_plan = 5 AND id_programa = 244 AND BINARY cve_programa = 'EAA' AND BINARY identificador_final = 'EAA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMARITME' WHERE ((id = 244 AND BINARY clave_asig <=> 'EAA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMARITME' WHERE ((id = 297 AND BINARY clave_asignatura <=> 'EAA')) AND id_plan = 5 AND id_programa = 244;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMARITME', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'EMARITME') WHERE idplan = 5 AND idprograma = 244 AND BINARY clave_asig IN ('EAA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EAABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMARITME', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 244 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EAAB1S5');

-- Plan 5, ficha 184, fila 228: Andragogía.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMANDRAG', identificador_final = 'EMANDRAG', clave_movilidad = 'MEXUnADMSUPDCEITLEMA04EMANDRAGOB08' WHERE id_plan = 5 AND id_programa = 184 AND BINARY cve_programa = 'EA' AND BINARY identificador_final = 'EA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMANDRAG' WHERE ((id = 160 AND BINARY clave_asig <=> 'EA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMANDRAG' WHERE ((id = 241 AND BINARY clave_asignatura <=> 'EA')) AND id_plan = 5 AND id_programa = 184;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMANDRAG', SUBSTRING(clave_asig, 3)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 2, 'EMANDRAG') WHERE idplan = 5 AND idprograma = 184 AND BINARY clave_asig IN ('EA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EAB1S4', 'EM-EABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMANDRAG', SUBSTRING(cve_evento_cap, 3)) WHERE id_programa = 184 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EAB1S4');

-- Plan 5, ficha 247, fila 229: Algebra.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'EMALGEBR', identificador_final = 'EMALGEBR', clave_movilidad = 'MEXUnADMSUPDCEITLEMA05EMALGEBROB08' WHERE id_plan = 5 AND id_programa = 247 AND BINARY cve_programa = 'EAAR' AND BINARY identificador_final = 'EAAR' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'EMALGEBR' WHERE ((id = 245 AND BINARY clave_asig <=> 'EAAR'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'EMALGEBR' WHERE ((id = 298 AND BINARY clave_asignatura <=> 'EAAR')) AND id_plan = 5 AND id_programa = 247;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('EMALGEBR', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'EMALGEBR') WHERE idplan = 5 AND idprograma = 247 AND BINARY clave_asig IN ('EAAR') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EAARBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('EMALGEBR', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 247 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EAARB1S5');

-- Plan 5, ficha 160, fila 305: Bases de la investigación documental.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAIDOCUM', identificador_final = 'BAIDOCUM', clave_movilidad = 'MEXUnADMSUPDCEITLEMA03BAIDOCUMOP06' WHERE id_plan = 5 AND id_programa = 160 AND BINARY cve_programa = 'EBID' AND BINARY identificador_final = 'EBID' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAIDOCUM' WHERE ((id = 152 AND BINARY clave_asig <=> 'EBID'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAIDOCUM' WHERE ((id = 223 AND BINARY clave_asignatura <=> 'EBID')) AND id_plan = 5 AND id_programa = 160;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAIDOCUM', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAIDOCUM') WHERE idplan = 5 AND idprograma = 160 AND BINARY clave_asig IN ('EBID') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EBIDB1S3', 'EM-EBIDBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('BAIDOCUM', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 160 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EBIDB1S3');

-- Plan 5, ficha 426, fila 306: Bases de la investigación documental.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAIDOCUM', identificador_final = 'BAIDOCUM', clave_movilidad = 'MEXUnADMSUPDCEITLEMA03BAIDOCUMOP06' WHERE id_plan = 5 AND id_programa = 426 AND BINARY cve_programa = 'EBID' AND BINARY identificador_final = 'EBID' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAIDOCUM' WHERE ((id = 157 AND BINARY clave_asig <=> 'EBID'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAIDOCUM' WHERE ((id = 477 AND BINARY clave_asignatura <=> 'EBID')) AND id_plan = 5 AND id_programa = 426;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAIDOCUM', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAIDOCUM') WHERE idplan = 5 AND idprograma = 426 AND BINARY clave_asig IN ('EBID') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EBIDBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('BAIDOCUM', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 426 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EBIDB2S3');

-- Plan 5, ficha 428, fila 317: Bases de la investigación en campo.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAICAMPO', identificador_final = 'BAICAMPO', clave_movilidad = 'MEXUnADMSUPDCEITLEMA03BAICAMPOOP06' WHERE id_plan = 5 AND id_programa = 428 AND BINARY cve_programa = 'EBIC' AND BINARY identificador_final = 'EBIC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAICAMPO' WHERE ((id = 153 AND BINARY clave_asig <=> 'EBIC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAICAMPO' WHERE ((id = 479 AND BINARY clave_asignatura <=> 'EBIC')) AND id_plan = 5 AND id_programa = 428;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAICAMPO', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAICAMPO') WHERE idplan = 5 AND idprograma = 428 AND BINARY clave_asig IN ('EBIC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EBICBS');

-- Plan 5, ficha 161, fila 318: Bases de la investigación en campo.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAICAMPO', identificador_final = 'BAICAMPO', clave_movilidad = 'MEXUnADMSUPDCEITLEMA03BAICAMPOOP06' WHERE id_plan = 5 AND id_programa = 161 AND BINARY cve_programa = 'EBIC' AND BINARY identificador_final = 'EBIC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAICAMPO' WHERE ((id = 158 AND BINARY clave_asig <=> 'EBIC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAICAMPO' WHERE ((id = 224 AND BINARY clave_asignatura <=> 'EBIC')) AND id_plan = 5 AND id_programa = 161;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAICAMPO', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAICAMPO') WHERE idplan = 5 AND idprograma = 161 AND BINARY clave_asig IN ('EBIC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EBICB2S3', 'EM-EBICBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('BAICAMPO', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 161 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EBICB2S3');

-- Plan 5, ficha 212, fila 329: Antecedentes de los derechos humanos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'ANDHUMAN', identificador_final = 'ANDHUMAN', clave_movilidad = 'MEXUnADMSUPDCEITLEMA02ANDHUMANOP06' WHERE id_plan = 5 AND id_programa = 212 AND BINARY cve_programa = 'EADH' AND BINARY identificador_final = 'EADH' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'ANDHUMAN' WHERE ((id = 268 AND BINARY clave_asignatura <=> 'EADH')) AND id_plan = 5 AND id_programa = 212;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('ANDHUMAN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'ANDHUMAN') WHERE idplan = 5 AND idprograma = 212 AND BINARY clave_asig IN ('EADH') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EADHBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('ANDHUMAN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 212 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EADHB1S2');

-- Plan 5, ficha 504, fila 330: Antecedentes de los derechos humanos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'ANDHUMAN', identificador_final = 'ANDHUMAN', clave_movilidad = 'MEXUnADMSUPDCEITLEMA02ANDHUMANOP06' WHERE id_plan = 5 AND id_programa = 504 AND BINARY cve_programa = 'EADH' AND BINARY identificador_final = 'EADH' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('ANDHUMAN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'ANDHUMAN') WHERE idplan = 5 AND idprograma = 504 AND BINARY clave_asig IN ('EADH') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('EM-EADHBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('ANDHUMAN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 504 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('EADHB2S2');

-- Plan 6, ficha 42, fila 4: Uso de la tecnología en el aprendizaje.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'USTAPREN', identificador_final = 'USTAPREN', clave_movilidad = 'MEXUnADMSUPDCEITLGIN01USTAPRENOP06' WHERE id_plan = 6 AND id_programa = 42 AND BINARY cve_programa = 'GUTA' AND BINARY identificador_final = 'GUTA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'USTAPREN' WHERE ((id = 46 AND BINARY clave_asig <=> 'GUTA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'USTAPREN' WHERE ((id = 123 AND BINARY clave_asignatura <=> 'GUTA')) AND id_plan = 6 AND id_programa = 42;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('USTAPREN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'USTAPREN') WHERE idplan = 6 AND idprograma = 42 AND BINARY clave_asig IN ('GUTA', 'GUTAB1S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GUTAB1S1', 'GI-GUTABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('USTAPREN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 42 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GUTAB1S1');

-- Plan 6, ficha 44, fila 5: Uso de la tecnología en el aprendizaje.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'USTAPREN', identificador_final = 'USTAPREN', clave_movilidad = 'MEXUnADMSUPDCEITLGIN01USTAPRENOP06' WHERE id_plan = 6 AND id_programa = 44 AND BINARY cve_programa = 'GUTA' AND BINARY identificador_final = 'GUTA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'USTAPREN' WHERE ((id = 51 AND BINARY clave_asig <=> 'GUTA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'USTAPREN' WHERE ((id = 124 AND BINARY clave_asignatura <=> 'GUTA')) AND id_plan = 6 AND id_programa = 44;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('USTAPREN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'USTAPREN') WHERE idplan = 6 AND idprograma = 44 AND BINARY clave_asig IN ('GUTA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GUTABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('USTAPREN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 44 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GUTAB2S1');

-- Plan 6, ficha 54, fila 50: Redacción en contextos virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'RECVIRTU', identificador_final = 'RECVIRTU', clave_movilidad = 'MEXUnADMSUPDCEITLGIN01RECVIRTUOP06' WHERE id_plan = 6 AND id_programa = 54 AND BINARY cve_programa = 'GRCV' AND BINARY identificador_final = 'GRCV' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'RECVIRTU' WHERE ((id = 47 AND BINARY clave_asig <=> 'GRCV'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'RECVIRTU' WHERE ((id = 134 AND BINARY clave_asignatura <=> 'GRCV')) AND id_plan = 6 AND id_programa = 54;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('RECVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'RECVIRTU') WHERE idplan = 6 AND idprograma = 54 AND BINARY clave_asig IN ('GRCV') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GRCVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('RECVIRTU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 54 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GRCVB1S1');

-- Plan 6, ficha 55, fila 51: Redacción en contextos virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'RECVIRTU', identificador_final = 'RECVIRTU', clave_movilidad = 'MEXUnADMSUPDCEITLGIN01RECVIRTUOP06' WHERE id_plan = 6 AND id_programa = 55 AND BINARY cve_programa = 'GRCV' AND BINARY identificador_final = 'GRCV' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'RECVIRTU' WHERE ((id = 52 AND BINARY clave_asig <=> 'GRCV'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'RECVIRTU' WHERE ((id = 135 AND BINARY clave_asignatura <=> 'GRCV')) AND id_plan = 6 AND id_programa = 55;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('RECVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'RECVIRTU') WHERE idplan = 6 AND idprograma = 55 AND BINARY clave_asig IN ('GRCV', 'GRCVB2S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GRCVB2S1', 'GI-GRCVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('RECVIRTU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 55 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GRCVB2S1');

-- Plan 6, ficha 431, fila 62: La redacción académica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'REACADEM', identificador_final = 'REACADEM', clave_movilidad = 'MEXUnADMSUPDCEITLGIN03REACADEMOP06' WHERE id_plan = 6 AND id_programa = 431 AND BINARY cve_programa = 'GRA' AND BINARY identificador_final = 'GRA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'REACADEM' WHERE ((id = 144 AND BINARY clave_asig <=> 'GRA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'REACADEM' WHERE ((id = 482 AND BINARY clave_asignatura <=> 'GRA')) AND id_plan = 6 AND id_programa = 431;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('REACADEM', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'REACADEM') WHERE idplan = 6 AND idprograma = 431 AND BINARY clave_asig IN ('GRA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GRABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('REACADEM', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 431 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GRAB1S3');

-- Plan 6, ficha 433, fila 63: La redacción académica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'REACADEM', identificador_final = 'REACADEM', clave_movilidad = 'MEXUnADMSUPDCEITLGIN03REACADEMOP06' WHERE id_plan = 6 AND id_programa = 433 AND BINARY cve_programa = 'GRA' AND BINARY identificador_final = 'GRA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'REACADEM' WHERE ((id = 149 AND BINARY clave_asig <=> 'GRA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'REACADEM' WHERE ((id = 484 AND BINARY clave_asignatura <=> 'GRA')) AND id_plan = 6 AND id_programa = 433;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('REACADEM', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'REACADEM') WHERE idplan = 6 AND idprograma = 433 AND BINARY clave_asig IN ('GRA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GRABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('REACADEM', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 433 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GRAB2S3');

-- Plan 6, ficha 80, fila 74: Principios de la investigación.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PRINVEST', identificador_final = 'PRINVEST', clave_movilidad = 'MEXUnADMSUPDCEITLGIN01PRINVESTOP06' WHERE id_plan = 6 AND id_programa = 80 AND BINARY cve_programa = 'GPI' AND BINARY identificador_final = 'GPI' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PRINVEST' WHERE ((id = 48 AND BINARY clave_asig <=> 'GPI'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PRINVEST' WHERE ((id = 154 AND BINARY clave_asignatura <=> 'GPI')) AND id_plan = 6 AND id_programa = 80;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PRINVEST', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PRINVEST') WHERE idplan = 6 AND idprograma = 80 AND BINARY clave_asig IN ('GPI') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GPIBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PRINVEST', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 80 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GPIB1S1');

-- Plan 6, ficha 81, fila 75: Principios de la investigación.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PRINVEST', identificador_final = 'PRINVEST', clave_movilidad = 'MEXUnADMSUPDCEITLGIN01PRINVESTOP06' WHERE id_plan = 6 AND id_programa = 81 AND BINARY cve_programa = 'GPI' AND BINARY identificador_final = 'GPI' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PRINVEST' WHERE ((id = 53 AND BINARY clave_asig <=> 'GPI'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PRINVEST' WHERE ((id = 155 AND BINARY clave_asignatura <=> 'GPI')) AND id_plan = 6 AND id_programa = 81;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PRINVEST', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PRINVEST') WHERE idplan = 6 AND idprograma = 81 AND BINARY clave_asig IN ('GPI') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GPIBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PRINVEST', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 81 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GPIB2S1');

-- Plan 6, ficha 110, fila 86: Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PGHRATRS', identificador_final = 'PGHRATRS', clave_movilidad = 'MEXUnADMSUPDCEITLGIN02PGHRATRSOP06' WHERE id_plan = 6 AND id_programa = 110 AND BINARY cve_programa = 'GPGHRATRS' AND BINARY identificador_final = 'GPGHRATRS' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PGHRATRS' WHERE ((id = 90 AND BINARY clave_asig <=> 'GPGHRATRS'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PGHRATRS' WHERE ((id = 178 AND BINARY clave_asignatura <=> 'GPGHRATRS')) AND id_plan = 6 AND id_programa = 110;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PGHRATRS', SUBSTRING(clave_asig, 10)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 9, 'PGHRATRS') WHERE idplan = 6 AND idprograma = 110 AND BINARY clave_asig IN ('GPGHRATRS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GPGHRATRSB1S2', 'GI-GPGHRATRSBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PGHRATRS', SUBSTRING(cve_evento_cap, 10)) WHERE id_programa = 110 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GPGHRATRSB1S2');

-- Plan 6, ficha 511, fila 87: Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PGHRATRS', identificador_final = 'PGHRATRS', clave_movilidad = 'MEXUnADMSUPDCEITLGIN02PGHRATRSOP06' WHERE id_plan = 6 AND id_programa = 511 AND BINARY cve_programa = 'GPGHRATRS' AND BINARY identificador_final = 'GPGHRATRS' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PGHRATRS', SUBSTRING(clave_asig, 10)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 9, 'PGHRATRS') WHERE idplan = 6 AND idprograma = 511 AND BINARY clave_asig IN ('GPGHRATRS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GPGHRATRSBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PGHRATRS', SUBSTRING(cve_evento_cap, 10)) WHERE id_programa = 511 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GPGHRATRSB2S2');

-- Plan 6, ficha 509, fila 98: Pensamiento crítico.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PECRITIC', identificador_final = 'PECRITIC', clave_movilidad = 'MEXUnADMSUPDCEITLGIN04PECRITICOP06' WHERE id_plan = 6 AND id_programa = 509 AND BINARY cve_programa = 'GPC' AND BINARY identificador_final = 'GPC' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PECRITIC', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PECRITIC') WHERE idplan = 6 AND idprograma = 509 AND BINARY clave_asig IN ('GPC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GPCBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PECRITIC', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 509 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GPCB1S4');

-- Plan 6, ficha 203, fila 99: Pensamiento crítico.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PECRITIC', identificador_final = 'PECRITIC', clave_movilidad = 'MEXUnADMSUPDCEITLGIN04PECRITICOP06' WHERE id_plan = 6 AND id_programa = 203 AND BINARY cve_programa = 'GPC' AND BINARY identificador_final = 'GPC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PECRITIC' WHERE ((id = 177 AND BINARY clave_asig <=> 'GPC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PECRITIC' WHERE ((id = 260 AND BINARY clave_asignatura <=> 'GPC')) AND id_plan = 6 AND id_programa = 203;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PECRITIC', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PECRITIC') WHERE idplan = 6 AND idprograma = 203 AND BINARY clave_asig IN ('GPC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GPCB2S4', 'GI-GPCBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PECRITIC', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 203 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GPCB2S4');

-- Plan 6, ficha 202, fila 110: México en el contexto mundial.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'MECMUNDI', identificador_final = 'MECMUNDI', clave_movilidad = 'MEXUnADMSUPDCEITLGIN04MECMUNDIOP06' WHERE id_plan = 6 AND id_programa = 202 AND BINARY cve_programa = 'GMCM' AND BINARY identificador_final = 'GMCM' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'MECMUNDI' WHERE ((id = 174 AND BINARY clave_asig <=> 'GMCM'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'MECMUNDI' WHERE ((id = 259 AND BINARY clave_asignatura <=> 'GMCM')) AND id_plan = 6 AND id_programa = 202;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('MECMUNDI', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'MECMUNDI') WHERE idplan = 6 AND idprograma = 202 AND BINARY clave_asig IN ('GMCM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GMCMB1S4', 'GI-GMCMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('MECMUNDI', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 202 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GMCMB1S4');

-- Plan 6, ficha 514, fila 111: México en el contexto mundial.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'MECMUNDI', identificador_final = 'MECMUNDI', clave_movilidad = 'MEXUnADMSUPDCEITLGIN04MECMUNDIOP06' WHERE id_plan = 6 AND id_programa = 514 AND BINARY cve_programa = 'GMCM' AND BINARY identificador_final = 'GMCM' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('MECMUNDI', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'MECMUNDI') WHERE idplan = 6 AND idprograma = 514 AND BINARY clave_asig IN ('GMCM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GMCMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('MECMUNDI', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 514 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GMCMB2S4');

-- Plan 6, ficha 512, fila 122: Interaprendizaje en ambientes virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'INAVIRTU', identificador_final = 'INAVIRTU', clave_movilidad = 'MEXUnADMSUPDCEITLGIN02INAVIRTUOP06' WHERE id_plan = 6 AND id_programa = 512 AND BINARY cve_programa = 'GIAV' AND BINARY identificador_final = 'GIAV' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('INAVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'INAVIRTU') WHERE idplan = 6 AND idprograma = 512 AND BINARY clave_asig IN ('GIAV') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GIAVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('INAVIRTU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 512 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GIAVB1S2');

-- Plan 6, ficha 120, fila 123: Interaprendizaje en ambientes virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'INAVIRTU', identificador_final = 'INAVIRTU', clave_movilidad = 'MEXUnADMSUPDCEITLGIN02INAVIRTUOP06' WHERE id_plan = 6 AND id_programa = 120 AND BINARY cve_programa = 'GIAV' AND BINARY identificador_final = 'GIAV' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'INAVIRTU' WHERE ((id = 93 AND BINARY clave_asig <=> 'GIAV'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'INAVIRTU' WHERE ((id = 188 AND BINARY clave_asignatura <=> 'GIAV')) AND id_plan = 6 AND id_programa = 120;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('INAVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'INAVIRTU') WHERE idplan = 6 AND idprograma = 120 AND BINARY clave_asig IN ('GIAV') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GIAVB2S2', 'GI-GIAVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('INAVIRTU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 120 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GIAVB2S2');

-- Plan 6, ficha 513, fila 146: Historia de México.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'HIMEXICO', identificador_final = 'HIMEXICO', clave_movilidad = 'MEXUnADMSUPDCEITLGIN04HIMEXICOOP06' WHERE id_plan = 6 AND id_programa = 513 AND BINARY cve_programa = 'GHM' AND BINARY identificador_final = 'GHM' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('HIMEXICO', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'HIMEXICO') WHERE idplan = 6 AND idprograma = 513 AND BINARY clave_asig IN ('GHM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GHMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('HIMEXICO', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 513 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GHMB1S4');

-- Plan 6, ficha 515, fila 147: Historia de México.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'HIMEXICO', identificador_final = 'HIMEXICO', clave_movilidad = 'MEXUnADMSUPDCEITLGIN04HIMEXICOOP06' WHERE id_plan = 6 AND id_programa = 515 AND BINARY cve_programa = 'GHM' AND BINARY identificador_final = 'GHM' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('HIMEXICO', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'HIMEXICO') WHERE idplan = 6 AND idprograma = 515 AND BINARY clave_asig IN ('GHM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GHMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('HIMEXICO', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 515 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GHMB2S4');

-- Plan 6, ficha 149, fila 156: Tecnología y comportamiento de los materiales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GITECMAT', identificador_final = 'GITECMAT', clave_movilidad = 'MEXUnADMSUPDCEITLGIN03GITECMATOB08' WHERE id_plan = 6 AND id_programa = 149 AND BINARY cve_programa = 'GTCM' AND BINARY identificador_final = 'GTCM' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GITECMAT' WHERE ((id = 146 AND BINARY clave_asig <=> 'GTCM'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GITECMAT' WHERE ((id = 212 AND BINARY clave_asignatura <=> 'GTCM')) AND id_plan = 6 AND id_programa = 149;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GITECMAT', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'GITECMAT') WHERE idplan = 6 AND idprograma = 149 AND BINARY clave_asig IN ('GTCM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GTCMB2S3', 'GI-GTCMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GITECMAT', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 149 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GTCMB2S3');

-- Plan 6, ficha 574, fila 157: Seminario de titulación 03.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GISTIT03', identificador_final = 'GISTIT03', clave_movilidad = 'MEXUnADMSUPDCEITLGIN08GISTIT03OB10' WHERE id_plan = 6 AND id_programa = 574 AND BINARY cve_programa = 'GISTIT03' AND BINARY identificador_final = 'GISTIT03' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCEITLGIN08GISTIT03OB10';

-- Plan 6, ficha 572, fila 158: Seminario de titulación 02.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GISTIT02', identificador_final = 'GISTIT02', clave_movilidad = 'MEXUnADMSUPDCEITLGIN08GISTIT02OB10' WHERE id_plan = 6 AND id_programa = 572 AND BINARY cve_programa = 'GISTIT02' AND BINARY identificador_final = 'GISTIT02' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCEITLGIN08GISTIT02OB10';

-- Plan 6, ficha 551, fila 159: Seminario de titulación 01.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GISTIT01', identificador_final = 'GISTIT01', clave_movilidad = 'MEXUnADMSUPDCEITLGIN07GISTIT01OB10' WHERE id_plan = 6 AND id_programa = 551 AND BINARY cve_programa = 'GISTIT01' AND BINARY identificador_final = 'GISTIT01' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCEITLGIN07GISTIT01OB10';

-- Plan 6, ficha 552, fila 160: Sistemas avanzados de manufactura.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GISIAMAN', identificador_final = 'GISIAMAN', clave_movilidad = 'MEXUnADMSUPDCEITLGIN07GISIAMANOB08' WHERE id_plan = 6 AND id_programa = 552 AND BINARY cve_programa = 'GISIAMAN' AND BINARY identificador_final = 'GISIAMAN' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCEITLGIN07GISIAMANOB08';

-- Plan 6, ficha 257, fila 161: Seguridad, Salud y Medio Ambiente (SHE).
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GISESMAS', identificador_final = 'GISESMAS', clave_movilidad = 'MEXUnADMSUPDCEITLGIN05GISESMASOB08' WHERE id_plan = 6 AND id_programa = 257 AND BINARY cve_programa = 'GSSMAS' AND BINARY identificador_final = 'GSSMAS' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GISESMAS' WHERE ((id = 255 AND BINARY clave_asig <=> 'GSSMAS'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GISESMAS' WHERE ((id = 308 AND BINARY clave_asignatura <=> 'GSSMAS')) AND id_plan = 6 AND id_programa = 257;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GISESMAS', SUBSTRING(clave_asig, 7)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 6, 'GISESMAS') WHERE idplan = 6 AND idprograma = 257 AND BINARY clave_asig IN ('GSSMAS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GSSMASBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GISESMAS', SUBSTRING(cve_evento_cap, 7)) WHERE id_programa = 257 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GSSMASB2S5');

-- Plan 6, ficha 194, fila 162: Procesos de manufacturación.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIPRMANU', identificador_final = 'GIPRMANU', clave_movilidad = 'MEXUnADMSUPDCEITLGIN04GIPRMANUOB08' WHERE id_plan = 6 AND id_programa = 194 AND BINARY cve_programa = 'GPM' AND BINARY identificador_final = 'GPM' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GIPRMANU' WHERE ((id = 175 AND BINARY clave_asig <=> 'GPM'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GIPRMANU' WHERE ((id = 251 AND BINARY clave_asignatura <=> 'GPM')) AND id_plan = 6 AND id_programa = 194;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIPRMANU', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'GIPRMANU') WHERE idplan = 6 AND idprograma = 194 AND BINARY clave_asig IN ('GPM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GPMB2S4', 'GI-GPMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIPRMANU', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 194 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GPMB2S4');

-- Plan 6, ficha 482, fila 163: Plantas y procesos industriales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIPLPIND', identificador_final = 'GIPLPIND', clave_movilidad = 'MEXUnADMSUPDCEITLGIN06GIPLPINDOB08' WHERE id_plan = 6 AND id_programa = 482 AND BINARY cve_programa = 'GPPI' AND BINARY identificador_final = 'GPPI' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIPLPIND', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'GIPLPIND') WHERE idplan = 6 AND idprograma = 482 AND BINARY clave_asig IN ('GPPI') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GPPIBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIPLPIND', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 482 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GPPIB2S6');

-- Plan 6, ficha 254, fila 164: Planeación estratégica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIPLESTR', identificador_final = 'GIPLESTR', clave_movilidad = 'MEXUnADMSUPDCEITLGIN05GIPLESTROB08' WHERE id_plan = 6 AND id_programa = 254 AND BINARY cve_programa = 'GPE' AND BINARY identificador_final = 'GPE' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GIPLESTR' WHERE ((id = 252 AND BINARY clave_asig <=> 'GPE'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GIPLESTR' WHERE ((id = 305 AND BINARY clave_asignatura <=> 'GPE')) AND id_plan = 6 AND id_programa = 254;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIPLESTR', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'GIPLESTR') WHERE idplan = 6 AND idprograma = 254 AND BINARY clave_asig IN ('GPE') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GPEBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIPLESTR', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 254 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GPEB1S5');

-- Plan 6, ficha 555, fila 165: Métodos de optimización.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIMEOPTI', identificador_final = 'GIMEOPTI', clave_movilidad = 'MEXUnADMSUPDCEITLGIN07GIMEOPTIOB08' WHERE id_plan = 6 AND id_programa = 555 AND BINARY cve_programa = 'GIMEOPTI' AND BINARY identificador_final = 'GIMEOPTI' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCEITLGIN07GIMEOPTIOB08';

-- Plan 6, ficha 252, fila 166: Métodos y medición del trabajo.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIMEMTRA', identificador_final = 'GIMEMTRA', clave_movilidad = 'MEXUnADMSUPDCEITLGIN05GIMEMTRAOB08' WHERE id_plan = 6 AND id_programa = 252 AND BINARY cve_programa = 'GMMT' AND BINARY identificador_final = 'GMMT' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GIMEMTRA' WHERE ((id = 250 AND BINARY clave_asig <=> 'GMMT'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GIMEMTRA' WHERE ((id = 303 AND BINARY clave_asignatura <=> 'GMMT')) AND id_plan = 6 AND id_programa = 252;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIMEMTRA', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'GIMEMTRA') WHERE idplan = 6 AND idprograma = 252 AND BINARY clave_asig IN ('GMMT') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GMMTBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIMEMTRA', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 252 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GMMTB1S5');

-- Plan 6, ficha 33, fila 167: Lenguaje matemático.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GILEMATE', identificador_final = 'GILEMATE', clave_movilidad = 'MEXUnADMSUPDCEITLGIN01GILEMATEOB08' WHERE id_plan = 6 AND id_programa = 33 AND BINARY cve_programa = 'GLM' AND BINARY identificador_final = 'GLM' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GILEMATE' WHERE ((id = 44 AND BINARY clave_asig <=> 'GLM'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GILEMATE' WHERE ((id = 114 AND BINARY clave_asignatura <=> 'GLM')) AND id_plan = 6 AND id_programa = 33;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GILEMATE', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'GILEMATE') WHERE idplan = 6 AND idprograma = 33 AND BINARY clave_asig IN ('GLM', 'GLMB1S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GLMB1S1', 'GI-GLMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GILEMATE', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 33 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GLMB1S1');

-- Plan 6, ficha 484, fila 168: Industria sostenible.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIINSOST', identificador_final = 'GIINSOST', clave_movilidad = 'MEXUnADMSUPDCEITLGIN06GIINSOSTOB08' WHERE id_plan = 6 AND id_programa = 484 AND BINARY cve_programa = 'GIS' AND BINARY identificador_final = 'GIS' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIINSOST', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'GIINSOST') WHERE idplan = 6 AND idprograma = 484 AND BINARY clave_asig IN ('GIS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GISBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIINSOST', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 484 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GISB2S6');

-- Plan 6, ficha 256, fila 169: Ingeniería económica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIINECON', identificador_final = 'GIINECON', clave_movilidad = 'MEXUnADMSUPDCEITLGIN05GIINECONOB08' WHERE id_plan = 6 AND id_programa = 256 AND BINARY cve_programa = 'GIE' AND BINARY identificador_final = 'GIE' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GIINECON' WHERE ((id = 254 AND BINARY clave_asig <=> 'GIE'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GIINECON' WHERE ((id = 307 AND BINARY clave_asignatura <=> 'GIE')) AND id_plan = 6 AND id_programa = 256;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIINECON', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'GIINECON') WHERE idplan = 6 AND idprograma = 256 AND BINARY clave_asig IN ('GIE') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GIEBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIINECON', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 256 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GIEB2S5');

-- Plan 6, ficha 479, fila 170: Gestión de sistemas de producción.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIGESPRO', identificador_final = 'GIGESPRO', clave_movilidad = 'MEXUnADMSUPDCEITLGIN06GIGESPROOB08' WHERE id_plan = 6 AND id_programa = 479 AND BINARY cve_programa = 'GGSP' AND BINARY identificador_final = 'GGSP' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIGESPRO', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'GIGESPRO') WHERE idplan = 6 AND idprograma = 479 AND BINARY clave_asig IN ('GGSP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GGSPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIGESPRO', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 479 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GGSPB1S6');

-- Plan 6, ficha 553, fila 171: Gestión de la innovación y la tecnología en la industria.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIGEITIN', identificador_final = 'GIGEITIN', clave_movilidad = 'MEXUnADMSUPDCEITLGIN07GIGEITINOB08' WHERE id_plan = 6 AND id_programa = 553 AND BINARY cve_programa = 'GIGEITIN' AND BINARY identificador_final = 'GIGEITIN' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCEITLGIN07GIGEITINOB08';

-- Plan 6, ficha 480, fila 172: Gestión de cadena de suministros.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIGECSUM', identificador_final = 'GIGECSUM', clave_movilidad = 'MEXUnADMSUPDCEITLGIN06GIGECSUMOB08' WHERE id_plan = 6 AND id_programa = 480 AND BINARY cve_programa = 'GGCS' AND BINARY identificador_final = 'GGCS' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIGECSUM', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'GIGECSUM') WHERE idplan = 6 AND idprograma = 480 AND BINARY clave_asig IN ('GGCS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GGCSBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIGECSUM', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 480 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GGCSB1S6');

-- Plan 6, ficha 48, fila 173: Geometría analítica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIGEANAL', identificador_final = 'GIGEANAL', clave_movilidad = 'MEXUnADMSUPDCEITLGIN01GIGEANALOB08' WHERE id_plan = 6 AND id_programa = 48 AND BINARY cve_programa = 'GGA' AND BINARY identificador_final = 'GGA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GIGEANAL' WHERE ((id = 50 AND BINARY clave_asig <=> 'GGA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GIGEANAL' WHERE ((id = 128 AND BINARY clave_asignatura <=> 'GGA')) AND id_plan = 6 AND id_programa = 48;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIGEANAL', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'GIGEANAL') WHERE idplan = 6 AND idprograma = 48 AND BINARY clave_asig IN ('GGA', 'GGAB2S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GGAB2S1', 'GI-GGABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIGEANAL', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 48 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GGAB2S1');

-- Plan 6, ficha 31, fila 174: Fundamentos de la gestión industrial.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIFUGIND', identificador_final = 'GIFUGIND', clave_movilidad = 'MEXUnADMSUPDCEITLGIN01GIFUGINDOB08' WHERE id_plan = 6 AND id_programa = 31 AND BINARY cve_programa = 'GFGI' AND BINARY identificador_final = 'GFGI' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GIFUGIND' WHERE ((id = 45 AND BINARY clave_asig <=> 'GFGI'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GIFUGIND' WHERE ((id = 112 AND BINARY clave_asignatura <=> 'GFGI')) AND id_plan = 6 AND id_programa = 31;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIFUGIND', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'GIFUGIND') WHERE idplan = 6 AND idprograma = 31 AND BINARY clave_asig IN ('GFGI', 'GFGIB1S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GFGIB1S1', 'GI-GFGIBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIFUGIND', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 31 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GFGIB1S1');

-- Plan 6, ficha 554, fila 175: Formulación y evaluación de proyectos de inversión.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIFOEPIN', identificador_final = 'GIFOEPIN', clave_movilidad = 'MEXUnADMSUPDCEITLGIN07GIFOEPINOB08' WHERE id_plan = 6 AND id_programa = 554 AND BINARY cve_programa = 'GIFOEPIN' AND BINARY identificador_final = 'GIFOEPIN' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCEITLGIN07GIFOEPINOB08';

-- Plan 6, ficha 147, fila 176: Fisicoquímica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIFISICO', identificador_final = 'GIFISICO', clave_movilidad = 'MEXUnADMSUPDCEITLGIN03GIFISICOOB08' WHERE id_plan = 6 AND id_programa = 147 AND BINARY cve_programa = 'GF' AND BINARY identificador_final = 'GF' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GIFISICO' WHERE ((id = 141 AND BINARY clave_asig <=> 'GF'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GIFISICO' WHERE ((id = 210 AND BINARY clave_asignatura <=> 'GF')) AND id_plan = 6 AND id_programa = 147;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIFISICO', SUBSTRING(clave_asig, 3)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 2, 'GIFISICO') WHERE idplan = 6 AND idprograma = 147 AND BINARY clave_asig IN ('GF') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GFB1S3', 'GI-GFBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIFISICO', SUBSTRING(cve_evento_cap, 3)) WHERE id_programa = 147 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GFB1S3');

-- Plan 6, ficha 115, fila 177: Estadística.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIESTADI', identificador_final = 'GIESTADI', clave_movilidad = 'MEXUnADMSUPDCEITLGIN02GIESTADIOB08' WHERE id_plan = 6 AND id_programa = 115 AND BINARY cve_programa = 'GEA' AND BINARY identificador_final = 'GEA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GIESTADI' WHERE ((id = 91 AND BINARY clave_asig <=> 'GEA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GIESTADI' WHERE ((id = 183 AND BINARY clave_asignatura <=> 'GEA')) AND id_plan = 6 AND id_programa = 115;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIESTADI', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'GIESTADI') WHERE idplan = 6 AND idprograma = 115 AND BINARY clave_asig IN ('GEA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GEAB2S2', 'GI-GEABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIESTADI', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 115 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GEAB2S2');

-- Plan 6, ficha 481, fila 178: Ergonomía industrial y factores humanos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIERIFHU', identificador_final = 'GIERIFHU', clave_movilidad = 'MEXUnADMSUPDCEITLGIN06GIERIFHUOB08' WHERE id_plan = 6 AND id_programa = 481 AND BINARY cve_programa = 'GEIFH' AND BINARY identificador_final = 'GEIFH' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIERIFHU', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'GIERIFHU') WHERE idplan = 6 AND idprograma = 481 AND BINARY clave_asig IN ('GEIFH') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GEIFHBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIERIFHU', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 481 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GEIFHB1S6');

-- Plan 6, ficha 148, fila 179: Electricidad y electrónica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIELELEC', identificador_final = 'GIELELEC', clave_movilidad = 'MEXUnADMSUPDCEITLGIN03GIELELECOB08' WHERE id_plan = 6 AND id_programa = 148 AND BINARY cve_programa = 'GEE' AND BINARY identificador_final = 'GEE' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GIELELEC' WHERE ((id = 145 AND BINARY clave_asig <=> 'GEE'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GIELELEC' WHERE ((id = 211 AND BINARY clave_asignatura <=> 'GEE')) AND id_plan = 6 AND id_programa = 148;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIELELEC', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'GIELELEC') WHERE idplan = 6 AND idprograma = 148 AND BINARY clave_asig IN ('GEE') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GEEB2S3', 'GI-GEEBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIELELEC', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 148 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GEEB2S3');

-- Plan 6, ficha 35, fila 180: Economía.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIECONOM', identificador_final = 'GIECONOM', clave_movilidad = 'MEXUnADMSUPDCEITLGIN01GIECONOMOB08' WHERE id_plan = 6 AND id_programa = 35 AND BINARY cve_programa = 'GE' AND BINARY identificador_final = 'GE' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GIECONOM' WHERE ((id = 49 AND BINARY clave_asig <=> 'GE'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GIECONOM' WHERE ((id = 116 AND BINARY clave_asignatura <=> 'GE')) AND id_plan = 6 AND id_programa = 35;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIECONOM', SUBSTRING(clave_asig, 3)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 2, 'GIECONOM') WHERE idplan = 6 AND idprograma = 35 AND BINARY clave_asig IN ('GE', 'GEB2S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GEB2S1', 'GI-GEBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIECONOM', SUBSTRING(cve_evento_cap, 3)) WHERE id_programa = 35 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GEB2S1');

-- Plan 6, ficha 573, fila 181: Distribución de planta y manejo de materiales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIDIPMMA', identificador_final = 'GIDIPMMA', clave_movilidad = 'MEXUnADMSUPDCEITLGIN08GIDIPMMAOB08' WHERE id_plan = 6 AND id_programa = 573 AND BINARY cve_programa = 'GIDIPMMA' AND BINARY identificador_final = 'GIDIPMMA' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCEITLGIN08GIDIPMMAOB08';

-- Plan 6, ficha 98, fila 182: Dibujo industrial.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIDIINDU', identificador_final = 'GIDIINDU', clave_movilidad = 'MEXUnADMSUPDCEITLGIN02GIDIINDUOB08' WHERE id_plan = 6 AND id_programa = 98 AND BINARY cve_programa = 'GDI' AND BINARY identificador_final = 'GDI' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GIDIINDU' WHERE ((id = 88 AND BINARY clave_asig <=> 'GDI'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GIDIINDU' WHERE ((id = 166 AND BINARY clave_asignatura <=> 'GDI')) AND id_plan = 6 AND id_programa = 98;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIDIINDU', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'GIDIINDU') WHERE idplan = 6 AND idprograma = 98 AND BINARY clave_asig IN ('GDI') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GDIB1S2', 'GI-GDIBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIDIINDU', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 98 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GDIB1S2');

-- Plan 6, ficha 556, fila 183: Desarrollo de productos y servicios.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIDEPSER', identificador_final = 'GIDEPSER', clave_movilidad = 'MEXUnADMSUPDCEITLGIN07GIDEPSEROB08' WHERE id_plan = 6 AND id_programa = 556 AND BINARY cve_programa = 'GIDEPSER' AND BINARY identificador_final = 'GIDEPSER' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCEITLGIN07GIDEPSEROB08';

-- Plan 6, ficha 192, fila 184: Control de calidad y Seis Sigma.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GICOCSSI', identificador_final = 'GICOCSSI', clave_movilidad = 'MEXUnADMSUPDCEITLGIN04GICOCSSIOB08' WHERE id_plan = 6 AND id_programa = 192 AND BINARY cve_programa = 'GCCSS' AND BINARY identificador_final = 'GCCSS' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GICOCSSI' WHERE ((id = 170 AND BINARY clave_asig <=> 'GCCSS'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GICOCSSI' WHERE ((id = 249 AND BINARY clave_asignatura <=> 'GCCSS')) AND id_plan = 6 AND id_programa = 192;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GICOCSSI', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'GICOCSSI') WHERE idplan = 6 AND idprograma = 192 AND BINARY clave_asig IN ('GCCSS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GCCSSB1S4', 'GI-GCCSSBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GICOCSSI', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 192 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GCCSSB1S4');

-- Plan 6, ficha 193, fila 185: Contabilidad de costos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GICOCOST', identificador_final = 'GICOCOST', clave_movilidad = 'MEXUnADMSUPDCEITLGIN04GICOCOSTOB08' WHERE id_plan = 6 AND id_programa = 193 AND BINARY cve_programa = 'GCC' AND BINARY identificador_final = 'GCC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GICOCOST' WHERE ((id = 171 AND BINARY clave_asig <=> 'GCC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GICOCOST' WHERE ((id = 250 AND BINARY clave_asignatura <=> 'GCC')) AND id_plan = 6 AND id_programa = 193;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GICOCOST', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'GICOCOST') WHERE idplan = 6 AND idprograma = 193 AND BINARY clave_asig IN ('GCC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GCCB1S4', 'GI-GCCBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GICOCOST', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 193 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GCCB1S4');

-- Plan 6, ficha 104, fila 186: Cálculo.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GICALCUL', identificador_final = 'GICALCUL', clave_movilidad = 'MEXUnADMSUPDCEITLGIN02GICALCULOB08' WHERE id_plan = 6 AND id_programa = 104 AND BINARY cve_programa = 'GC' AND BINARY identificador_final = 'GC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GICALCUL' WHERE ((id = 89 AND BINARY clave_asig <=> 'GC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GICALCUL' WHERE ((id = 172 AND BINARY clave_asignatura <=> 'GC')) AND id_plan = 6 AND id_programa = 104;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GICALCUL', SUBSTRING(clave_asig, 3)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 2, 'GICALCUL') WHERE idplan = 6 AND idprograma = 104 AND BINARY clave_asig IN ('GC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GCB1S2', 'GI-GCBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GICALCUL', SUBSTRING(cve_evento_cap, 3)) WHERE id_programa = 104 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GCB1S2');

-- Plan 6, ficha 483, fila 187: Automatismo industrial.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIAUINDU', identificador_final = 'GIAUINDU', clave_movilidad = 'MEXUnADMSUPDCEITLGIN06GIAUINDUOB08' WHERE id_plan = 6 AND id_programa = 483 AND BINARY cve_programa = 'GAI' AND BINARY identificador_final = 'GAI' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIAUINDU', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'GIAUINDU') WHERE idplan = 6 AND idprograma = 483 AND BINARY clave_asig IN ('GAI') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GAIBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIAUINDU', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 483 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GAIB2S6');

-- Plan 6, ficha 146, fila 188: Análisis y diseño de sistemas de información.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIANDSIN', identificador_final = 'GIANDSIN', clave_movilidad = 'MEXUnADMSUPDCEITLGIN03GIANDSINOB08' WHERE id_plan = 6 AND id_programa = 146 AND BINARY cve_programa = 'GADSI' AND BINARY identificador_final = 'GADSI' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GIANDSIN' WHERE ((id = 140 AND BINARY clave_asig <=> 'GADSI'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GIANDSIN' WHERE ((id = 209 AND BINARY clave_asignatura <=> 'GADSI')) AND id_plan = 6 AND id_programa = 146;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIANDSIN', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'GIANDSIN') WHERE idplan = 6 AND idprograma = 146 AND BINARY clave_asig IN ('GADSI') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GADSIB1S3', 'GI-GADSIBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIANDSIN', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 146 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GADSIB1S3');

-- Plan 6, ficha 117, fila 189: Algebra lineal.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIALLINE', identificador_final = 'GIALLINE', clave_movilidad = 'MEXUnADMSUPDCEITLGIN02GIALLINEOB08' WHERE id_plan = 6 AND id_programa = 117 AND BINARY cve_programa = 'GAL' AND BINARY identificador_final = 'GAL' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GIALLINE' WHERE ((id = 92 AND BINARY clave_asig <=> 'GAL'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GIALLINE' WHERE ((id = 185 AND BINARY clave_asignatura <=> 'GAL')) AND id_plan = 6 AND id_programa = 117;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIALLINE', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'GIALLINE') WHERE idplan = 6 AND idprograma = 117 AND BINARY clave_asig IN ('GAL') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GALB2S2', 'GI-GALBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIALLINE', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 117 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GALB2S2');

-- Plan 6, ficha 253, fila 190: Administración de operaciones.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIADOPER', identificador_final = 'GIADOPER', clave_movilidad = 'MEXUnADMSUPDCEITLGIN05GIADOPEROB08' WHERE id_plan = 6 AND id_programa = 253 AND BINARY cve_programa = 'GAO' AND BINARY identificador_final = 'GAO' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GIADOPER' WHERE ((id = 251 AND BINARY clave_asig <=> 'GAO'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GIADOPER' WHERE ((id = 304 AND BINARY clave_asignatura <=> 'GAO')) AND id_plan = 6 AND id_programa = 253;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIADOPER', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'GIADOPER') WHERE idplan = 6 AND idprograma = 253 AND BINARY clave_asig IN ('GAO') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GAOBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIADOPER', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 253 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GAOB1S5');

-- Plan 6, ficha 255, fila 191: Administración del mantenimiento industrial.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIADMIND', identificador_final = 'GIADMIND', clave_movilidad = 'MEXUnADMSUPDCEITLGIN05GIADMINDOB08' WHERE id_plan = 6 AND id_programa = 255 AND BINARY cve_programa = 'GAMI' AND BINARY identificador_final = 'GAMI' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GIADMIND' WHERE ((id = 253 AND BINARY clave_asig <=> 'GAMI'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GIADMIND' WHERE ((id = 306 AND BINARY clave_asignatura <=> 'GAMI')) AND id_plan = 6 AND id_programa = 255;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIADMIND', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'GIADMIND') WHERE idplan = 6 AND idprograma = 255 AND BINARY clave_asig IN ('GAMI') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GAMIBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIADMIND', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 255 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GAMIB2S5');

-- Plan 6, ficha 195, fila 192: Administración de calidad total.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'GIADCTOT', identificador_final = 'GIADCTOT', clave_movilidad = 'MEXUnADMSUPDCEITLGIN04GIADCTOTOB08' WHERE id_plan = 6 AND id_programa = 195 AND BINARY cve_programa = 'GACT' AND BINARY identificador_final = 'GACT' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'GIADCTOT' WHERE ((id = 176 AND BINARY clave_asig <=> 'GACT'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'GIADCTOT' WHERE ((id = 252 AND BINARY clave_asignatura <=> 'GACT')) AND id_plan = 6 AND id_programa = 195;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('GIADCTOT', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'GIADCTOT') WHERE idplan = 6 AND idprograma = 195 AND BINARY clave_asig IN ('GACT') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GACTB2S4', 'GI-GACTBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('GIADCTOT', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 195 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GACTB2S4');

-- Plan 6, ficha 164, fila 307: Bases de la investigación documental.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAIDOCUM', identificador_final = 'BAIDOCUM', clave_movilidad = 'MEXUnADMSUPDCEITLGIN03BAIDOCUMOP06' WHERE id_plan = 6 AND id_programa = 164 AND BINARY cve_programa = 'GBID' AND BINARY identificador_final = 'GBID' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAIDOCUM' WHERE ((id = 142 AND BINARY clave_asig <=> 'GBID'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAIDOCUM' WHERE ((id = 226 AND BINARY clave_asignatura <=> 'GBID')) AND id_plan = 6 AND id_programa = 164;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAIDOCUM', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAIDOCUM') WHERE idplan = 6 AND idprograma = 164 AND BINARY clave_asig IN ('GBID') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GBIDB1S3', 'GI-GBIDBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('BAIDOCUM', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 164 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GBIDB1S3');

-- Plan 6, ficha 432, fila 308: Bases de la investigación documental.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAIDOCUM', identificador_final = 'BAIDOCUM', clave_movilidad = 'MEXUnADMSUPDCEITLGIN03BAIDOCUMOP06' WHERE id_plan = 6 AND id_programa = 432 AND BINARY cve_programa = 'GBID' AND BINARY identificador_final = 'GBID' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAIDOCUM' WHERE ((id = 147 AND BINARY clave_asig <=> 'GBID'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAIDOCUM' WHERE ((id = 483 AND BINARY clave_asignatura <=> 'GBID')) AND id_plan = 6 AND id_programa = 432;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAIDOCUM', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAIDOCUM') WHERE idplan = 6 AND idprograma = 432 AND BINARY clave_asig IN ('GBID') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GBIDBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('BAIDOCUM', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 432 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GBIDB2S3');

-- Plan 6, ficha 430, fila 319: Bases de la investigación en campo.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAICAMPO', identificador_final = 'BAICAMPO', clave_movilidad = 'MEXUnADMSUPDCEITLGIN03BAICAMPOOP06' WHERE id_plan = 6 AND id_programa = 430 AND BINARY cve_programa = 'GBIC' AND BINARY identificador_final = 'GBIC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAICAMPO' WHERE ((id = 143 AND BINARY clave_asig <=> 'GBIC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAICAMPO' WHERE ((id = 481 AND BINARY clave_asignatura <=> 'GBIC')) AND id_plan = 6 AND id_programa = 430;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAICAMPO', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAICAMPO') WHERE idplan = 6 AND idprograma = 430 AND BINARY clave_asig IN ('GBIC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GBICBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('BAICAMPO', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 430 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GBICB1S3');

-- Plan 6, ficha 163, fila 320: Bases de la investigación en campo.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAICAMPO', identificador_final = 'BAICAMPO', clave_movilidad = 'MEXUnADMSUPDCEITLGIN03BAICAMPOOP06' WHERE id_plan = 6 AND id_programa = 163 AND BINARY cve_programa = 'GBIC' AND BINARY identificador_final = 'GBIC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAICAMPO' WHERE ((id = 148 AND BINARY clave_asig <=> 'GBIC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAICAMPO' WHERE ((id = 225 AND BINARY clave_asignatura <=> 'GBIC')) AND id_plan = 6 AND id_programa = 163;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAICAMPO', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAICAMPO') WHERE idplan = 6 AND idprograma = 163 AND BINARY clave_asig IN ('GBIC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GBICB2S3', 'GI-GBICBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('BAICAMPO', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 163 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GBICB2S3');

-- Plan 6, ficha 213, fila 331: Antecedentes de los derechos humanos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'ANDHUMAN', identificador_final = 'ANDHUMAN', clave_movilidad = 'MEXUnADMSUPDCEITLGIN02ANDHUMANOP06' WHERE id_plan = 6 AND id_programa = 213 AND BINARY cve_programa = 'GADH' AND BINARY identificador_final = 'GADH' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'ANDHUMAN' WHERE ((id = 269 AND BINARY clave_asignatura <=> 'GADH')) AND id_plan = 6 AND id_programa = 213;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('ANDHUMAN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'ANDHUMAN') WHERE idplan = 6 AND idprograma = 213 AND BINARY clave_asig IN ('GADH') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GADHBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('ANDHUMAN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 213 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GADHB1S2');

-- Plan 6, ficha 510, fila 332: Antecedentes de los derechos humanos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'ANDHUMAN', identificador_final = 'ANDHUMAN', clave_movilidad = 'MEXUnADMSUPDCEITLGIN02ANDHUMANOP06' WHERE id_plan = 6 AND id_programa = 510 AND BINARY cve_programa = 'GADH' AND BINARY identificador_final = 'GADH' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('ANDHUMAN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'ANDHUMAN') WHERE idplan = 6 AND idprograma = 510 AND BINARY clave_asig IN ('GADH') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('GI-GADHBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('ANDHUMAN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 510 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('GADHB2S2');

-- Plan 7, ficha 40, fila 6: Uso de la tecnología en el aprendizaje.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'USTAPREN', identificador_final = 'USTAPREN', clave_movilidad = 'MEXUnADMSUPDCSBALSAL01USTAPRENOP06' WHERE id_plan = 7 AND id_programa = 40 AND BINARY cve_programa = 'SUTA' AND BINARY identificador_final = 'SUTA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'USTAPREN' WHERE ((id = 36 AND BINARY clave_asig <=> 'SUTA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'USTAPREN' WHERE ((id = 121 AND BINARY clave_asignatura <=> 'SUTA')) AND id_plan = 7 AND id_programa = 40;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('USTAPREN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'USTAPREN') WHERE idplan = 7 AND idprograma = 40 AND BINARY clave_asig IN ('SUTA', 'SUTAB1S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SUTAB1S1', 'SA-SUTABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('USTAPREN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 40 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SUTAB1S1');

-- Plan 7, ficha 41, fila 7: Uso de la tecnología en el aprendizaje.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'USTAPREN', identificador_final = 'USTAPREN', clave_movilidad = 'MEXUnADMSUPDCSBALSAL01USTAPRENOP06' WHERE id_plan = 7 AND id_programa = 41 AND BINARY cve_programa = 'SUTA' AND BINARY identificador_final = 'SUTA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'USTAPREN' WHERE ((id = 41 AND BINARY clave_asig <=> 'SUTA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'USTAPREN' WHERE ((id = 122 AND BINARY clave_asignatura <=> 'SUTA')) AND id_plan = 7 AND id_programa = 41;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('USTAPREN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'USTAPREN') WHERE idplan = 7 AND idprograma = 41 AND BINARY clave_asig IN ('SUTA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SUTABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('USTAPREN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 41 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SUTAB2S1');

-- Plan 7, ficha 474, fila 14: Transferencia tecnológica para la seguridad alimentaria.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SATRTSAL', identificador_final = 'SATRTSAL', clave_movilidad = 'MEXUnADMSUPDCSBALSAL06SATRTSALOB08' WHERE id_plan = 7 AND id_programa = 474 AND BINARY cve_programa = 'STTSA' AND BINARY identificador_final = 'STTSA' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SATRTSAL', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'SATRTSAL') WHERE idplan = 7 AND idprograma = 474 AND BINARY clave_asig IN ('STTSA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-STTSABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SATRTSAL', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 474 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('STTSAB1S6');

-- Plan 7, ficha 26, fila 15: Sustentabilidad y alimentación.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SASUALIM', identificador_final = 'SASUALIM', clave_movilidad = 'MEXUnADMSUPDCSBALSAL01SASUALIMOB08' WHERE id_plan = 7 AND id_programa = 26 AND BINARY cve_programa = 'SSA' AND BINARY identificador_final = 'SSA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SASUALIM' WHERE ((id = 40 AND BINARY clave_asig <=> 'SSA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SASUALIM' WHERE ((id = 109 AND BINARY clave_asignatura <=> 'SSA')) AND id_plan = 7 AND id_programa = 26;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SASUALIM', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'SASUALIM') WHERE idplan = 7 AND idprograma = 26 AND BINARY clave_asig IN ('SSA', 'SSAB2S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SSAB2S1', 'SA-SSABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SASUALIM', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 26 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SSAB2S1');

-- Plan 7, ficha 557, fila 18: Seminario de titulación 01.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SASTIT01', identificador_final = 'SASTIT01', clave_movilidad = 'MEXUnADMSUPDCSBALSAL07SASTIT01OB10' WHERE id_plan = 7 AND id_programa = 557 AND BINARY cve_programa = 'SASTIT01' AND BINARY identificador_final = 'SASTIT01' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSBALSAL07SASTIT01OB10';

-- Plan 7, ficha 473, fila 19: Sociología de los alimentos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SASOALIM', identificador_final = 'SASOALIM', clave_movilidad = 'MEXUnADMSUPDCSBALSAL06SASOALIMOB08' WHERE id_plan = 7 AND id_programa = 473 AND BINARY cve_programa = 'SSAS' AND BINARY identificador_final = 'SSAS' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SASOALIM', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'SASOALIM') WHERE idplan = 7 AND idprograma = 473 AND BINARY clave_asig IN ('SSAS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SSASBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SASOALIM', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 473 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SSASB1S6');

-- Plan 7, ficha 150, fila 20: Sistemas de vigilancia epidemiológica y nutricional.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SASIVENU', identificador_final = 'SASIVENU', clave_movilidad = 'MEXUnADMSUPDCSBALSAL03SASIVENUOB08' WHERE id_plan = 7 AND id_programa = 150 AND BINARY cve_programa = 'SSVEN' AND BINARY identificador_final = 'SSVEN' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SASIVENU' WHERE ((id = 130 AND BINARY clave_asig <=> 'SSVEN'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SASIVENU' WHERE ((id = 213 AND BINARY clave_asignatura <=> 'SSVEN')) AND id_plan = 7 AND id_programa = 150;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SASIVENU', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'SASIVENU') WHERE idplan = 7 AND idprograma = 150 AND BINARY clave_asig IN ('SSVEN') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SSVENB1S3', 'SA-SSVENBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SASIVENU', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 150 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SSVENB1S3');

-- Plan 7, ficha 86, fila 21: Sistemas de gestión de la inocuidad alimentaria.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SASIGIAL', identificador_final = 'SASIGIAL', clave_movilidad = 'MEXUnADMSUPDCSBALSAL02SASIGIALOB08' WHERE id_plan = 7 AND id_programa = 86 AND BINARY cve_programa = 'SSGIA' AND BINARY identificador_final = 'SSGIA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SASIGIAL' WHERE ((id = 94 AND BINARY clave_asig <=> 'SSGIA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SASIGIAL' WHERE ((id = 159 AND BINARY clave_asignatura <=> 'SSGIA')) AND id_plan = 7 AND id_programa = 86;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SASIGIAL', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'SASIGIAL') WHERE idplan = 7 AND idprograma = 86 AND BINARY clave_asig IN ('SSGIA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SSGIAB1S2', 'SA-SSGIABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SASIGIAL', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 86 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SSGIAB1S2');

-- Plan 7, ficha 121, fila 22: Regularización y normalización en materia de alimentos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SARENMAL', identificador_final = 'SARENMAL', clave_movilidad = 'MEXUnADMSUPDCSBALSAL02SARENMALOB08' WHERE id_plan = 7 AND id_programa = 121 AND BINARY cve_programa = 'SRNMA' AND BINARY identificador_final = 'SRNMA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SARENMAL' WHERE ((id = 98 AND BINARY clave_asig <=> 'SRNMA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SARENMAL' WHERE ((id = 189 AND BINARY clave_asignatura <=> 'SRNMA')) AND id_plan = 7 AND id_programa = 121;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SARENMAL', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'SARENMAL') WHERE idplan = 7 AND idprograma = 121 AND BINARY clave_asig IN ('SRNMA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SRNMAB2S2', 'SA-SRNMABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SARENMAL', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 121 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SRNMAB2S2');

-- Plan 7, ficha 478, fila 23: Políticas públicas de seguridad alimentaria.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SAPOPSAL', identificador_final = 'SAPOPSAL', clave_movilidad = 'MEXUnADMSUPDCSBALSAL06SAPOPSALOB08' WHERE id_plan = 7 AND id_programa = 478 AND BINARY cve_programa = 'SPPSA' AND BINARY identificador_final = 'SPPSA' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SAPOPSAL', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'SAPOPSAL') WHERE idplan = 7 AND idprograma = 478 AND BINARY clave_asig IN ('SPPSA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SPPSABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SAPOPSAL', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 478 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SPPSAB2S6');

-- Plan 7, ficha 108, fila 24: Nutrición y alimentación.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SANUALIM', identificador_final = 'SANUALIM', clave_movilidad = 'MEXUnADMSUPDCSBALSAL02SANUALIMOB08' WHERE id_plan = 7 AND id_programa = 108 AND BINARY cve_programa = 'SNA' AND BINARY identificador_final = 'SNA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SANUALIM' WHERE ((id = 95 AND BINARY clave_asig <=> 'SNA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SANUALIM' WHERE ((id = 176 AND BINARY clave_asignatura <=> 'SNA')) AND id_plan = 7 AND id_programa = 108;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SANUALIM', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'SANUALIM') WHERE idplan = 7 AND idprograma = 108 AND BINARY clave_asig IN ('SNA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SNAB1S2', 'SA-SNABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SANUALIM', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 108 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SNAB1S2');

-- Plan 7, ficha 151, fila 25: Normas mexicanas de alimentos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SANOMALI', identificador_final = 'SANOMALI', clave_movilidad = 'MEXUnADMSUPDCSBALSAL03SANOMALIOB08' WHERE id_plan = 7 AND id_programa = 151 AND BINARY cve_programa = 'SNMA' AND BINARY identificador_final = 'SNMA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SANOMALI' WHERE ((id = 131 AND BINARY clave_asig <=> 'SNMA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SANOMALI' WHERE ((id = 214 AND BINARY clave_asignatura <=> 'SNMA')) AND id_plan = 7 AND id_programa = 151;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SANOMALI', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'SANOMALI') WHERE idplan = 7 AND idprograma = 151 AND BINARY clave_asig IN ('SNMA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SNMAB1S3', 'SA-SNMABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SANOMALI', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 151 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SNMAB1S3');

-- Plan 7, ficha 477, fila 26: Modelos matemáticos aplicados a la seguridad alimentaria.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SAMOMASA', identificador_final = 'SAMOMASA', clave_movilidad = 'MEXUnADMSUPDCSBALSAL06SAMOMASAOB08' WHERE id_plan = 7 AND id_programa = 477 AND BINARY cve_programa = 'SMMASA' AND BINARY identificador_final = 'SMMASA' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SAMOMASA', SUBSTRING(clave_asig, 7)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 6, 'SAMOMASA') WHERE idplan = 7 AND idprograma = 477 AND BINARY clave_asig IN ('SMMASA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SMMASABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SAMOMASA', SUBSTRING(cve_evento_cap, 7)) WHERE id_programa = 477 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SMMASAB2S6');

-- Plan 7, ficha 242, fila 27: Medio ambiente y producción de alimentos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SAMEAPAL', identificador_final = 'SAMEAPAL', clave_movilidad = 'MEXUnADMSUPDCSBALSAL05SAMEAPALOB08' WHERE id_plan = 7 AND id_programa = 242 AND BINARY cve_programa = 'SMAPA' AND BINARY identificador_final = 'SMAPA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SAMEAPAL' WHERE ((id = 260 AND BINARY clave_asig <=> 'SMAPA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SAMEAPAL' WHERE ((id = 295 AND BINARY clave_asignatura <=> 'SMAPA')) AND id_plan = 7 AND id_programa = 242;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SAMEAPAL', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'SAMEAPAL') WHERE idplan = 7 AND idprograma = 242 AND BINARY clave_asig IN ('SMAPA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SMAPABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SAMEAPAL', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 242 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SMAPAB2S5');

-- Plan 7, ficha 18, fila 28: Introducción a la seguridad alimentaria.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SAINSALI', identificador_final = 'SAINSALI', clave_movilidad = 'MEXUnADMSUPDCSBALSAL01SAINSALIOB08' WHERE id_plan = 7 AND id_programa = 18 AND BINARY cve_programa = 'SISA' AND BINARY identificador_final = 'SISA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SAINSALI' WHERE ((id = 34 AND BINARY clave_asig <=> 'SISA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SAINSALI' WHERE ((id = 103 AND BINARY clave_asignatura <=> 'SISA')) AND id_plan = 7 AND id_programa = 18;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SAINSALI', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'SAINSALI') WHERE idplan = 7 AND idprograma = 18 AND BINARY clave_asig IN ('SISA', 'SISAB1S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SISAB1S1', 'SA-SISABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SAINSALI', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 18 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SISAB1S1');

-- Plan 7, ficha 241, fila 29: Intervención alimentaria.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SAINALIM', identificador_final = 'SAINALIM', clave_movilidad = 'MEXUnADMSUPDCSBALSAL05SAINALIMOB08' WHERE id_plan = 7 AND id_programa = 241 AND BINARY cve_programa = 'SIA' AND BINARY identificador_final = 'SIA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SAINALIM' WHERE ((id = 259 AND BINARY clave_asig <=> 'SIA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SAINALIM' WHERE ((id = 294 AND BINARY clave_asignatura <=> 'SIA')) AND id_plan = 7 AND id_programa = 241;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SAINALIM', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'SAINALIM') WHERE idplan = 7 AND idprograma = 241 AND BINARY clave_asig IN ('SIA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SIABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SAINALIM', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 241 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SIAB2S5');

-- Plan 7, ficha 243, fila 30: Herramientas de investigación en campo.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SAHEICAM', identificador_final = 'SAHEICAM', clave_movilidad = 'MEXUnADMSUPDCSBALSAL05SAHEICAMOB08' WHERE id_plan = 7 AND id_programa = 243 AND BINARY cve_programa = 'SHIC' AND BINARY identificador_final = 'SHIC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SAHEICAM' WHERE ((id = 261 AND BINARY clave_asig <=> 'SHIC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SAHEICAM' WHERE ((id = 296 AND BINARY clave_asignatura <=> 'SHIC')) AND id_plan = 7 AND id_programa = 243;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SAHEICAM', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'SAHEICAM') WHERE idplan = 7 AND idprograma = 243 AND BINARY clave_asig IN ('SHIC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SHICBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SAHEICAM', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 243 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SHICB2S5');

-- Plan 7, ficha 558, fila 31: Gestión de proyectos alimentarios.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SAGEPALI', identificador_final = 'SAGEPALI', clave_movilidad = 'MEXUnADMSUPDCSBALSAL07SAGEPALIOB08' WHERE id_plan = 7 AND id_programa = 558 AND BINARY cve_programa = 'SAGEPALI' AND BINARY identificador_final = 'SAGEPALI' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSBALSAL07SAGEPALIOB08';

-- Plan 7, ficha 559, fila 32: Evaluación de proyectos alimentarios.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SAEVPALI', identificador_final = 'SAEVPALI', clave_movilidad = 'MEXUnADMSUPDCSBALSAL07SAEVPALIOB08' WHERE id_plan = 7 AND id_programa = 559 AND BINARY cve_programa = 'SAEVPALI' AND BINARY identificador_final = 'SAEVPALI' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSBALSAL07SAEVPALIOB08';

-- Plan 7, ficha 239, fila 33: Ética en la acción alimentaria.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SAETAALI', identificador_final = 'SAETAALI', clave_movilidad = 'MEXUnADMSUPDCSBALSAL05SAETAALIOB08' WHERE id_plan = 7 AND id_programa = 239 AND BINARY cve_programa = 'SEAA' AND BINARY identificador_final = 'SEAA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SAETAALI' WHERE ((id = 257 AND BINARY clave_asig <=> 'SEAA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SAETAALI' WHERE ((id = 292 AND BINARY clave_asignatura <=> 'SEAA')) AND id_plan = 7 AND id_programa = 239;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SAETAALI', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'SAETAALI') WHERE idplan = 7 AND idprograma = 239 AND BINARY clave_asig IN ('SEAA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SEAABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SAETAALI', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 239 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SEAAB1S5');

-- Plan 7, ficha 475, fila 34: Emprendimiento y seguridad alimentaria.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SAEMSALI', identificador_final = 'SAEMSALI', clave_movilidad = 'MEXUnADMSUPDCSBALSAL06SAEMSALIOB08' WHERE id_plan = 7 AND id_programa = 475 AND BINARY cve_programa = 'SESA' AND BINARY identificador_final = 'SESA' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SAEMSALI', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'SAEMSALI') WHERE idplan = 7 AND idprograma = 475 AND BINARY clave_asig IN ('SESA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SESABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SAEMSALI', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 475 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SESAB1S6');

-- Plan 7, ficha 118, fila 35: Economía mexicana actual.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SAECMACT', identificador_final = 'SAECMACT', clave_movilidad = 'MEXUnADMSUPDCSBALSAL02SAECMACTOB08' WHERE id_plan = 7 AND id_programa = 118 AND BINARY cve_programa = 'SEMA' AND BINARY identificador_final = 'SEMA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SAECMACT' WHERE ((id = 97 AND BINARY clave_asig <=> 'SEMA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SAECMACT' WHERE ((id = 186 AND BINARY clave_asignatura <=> 'SEMA')) AND id_plan = 7 AND id_programa = 118;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SAECMACT', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'SAECMACT') WHERE idplan = 7 AND idprograma = 118 AND BINARY clave_asig IN ('SEMA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SEMAB2S2', 'SA-SEMABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SAECMACT', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 118 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SEMAB2S2');

-- Plan 7, ficha 240, fila 36: Economía circular.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SAECCIRC', identificador_final = 'SAECCIRC', clave_movilidad = 'MEXUnADMSUPDCSBALSAL05SAECCIRCOB08' WHERE id_plan = 7 AND id_programa = 240 AND BINARY cve_programa = 'SEC' AND BINARY identificador_final = 'SEC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SAECCIRC' WHERE ((id = 258 AND BINARY clave_asig <=> 'SEC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SAECCIRC' WHERE ((id = 293 AND BINARY clave_asignatura <=> 'SEC')) AND id_plan = 7 AND id_programa = 240;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SAECCIRC', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'SAECCIRC') WHERE idplan = 7 AND idprograma = 240 AND BINARY clave_asig IN ('SEC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SECBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SAECCIRC', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 240 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SECB1S5');

-- Plan 7, ficha 560, fila 37: Diseño de políticas públicas en seguridad alimentaria.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SADIPPSA', identificador_final = 'SADIPPSA', clave_movilidad = 'MEXUnADMSUPDCSBALSAL07SADIPPSAOB08' WHERE id_plan = 7 AND id_programa = 560 AND BINARY cve_programa = 'SADIPPSA' AND BINARY identificador_final = 'SADIPPSA' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSBALSAL07SADIPPSAOB08';

-- Plan 7, ficha 476, fila 38: Distribución y almacenamiento.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SADIALMA', identificador_final = 'SADIALMA', clave_movilidad = 'MEXUnADMSUPDCSBALSAL06SADIALMAOB08' WHERE id_plan = 7 AND id_programa = 476 AND BINARY cve_programa = 'SDA' AND BINARY identificador_final = 'SDA' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SADIALMA', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'SADIALMA') WHERE idplan = 7 AND idprograma = 476 AND BINARY clave_asig IN ('SDA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SDABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SADIALMA', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 476 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SDAB2S6');

-- Plan 7, ficha 238, fila 39: Desarrollo humano.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SADEHUMA', identificador_final = 'SADEHUMA', clave_movilidad = 'MEXUnADMSUPDCSBALSAL05SADEHUMAOB08' WHERE id_plan = 7 AND id_programa = 238 AND BINARY cve_programa = 'SDH' AND BINARY identificador_final = 'SDH' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SADEHUMA' WHERE ((id = 256 AND BINARY clave_asig <=> 'SDH'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SADEHUMA' WHERE ((id = 291 AND BINARY clave_asignatura <=> 'SDH')) AND id_plan = 7 AND id_programa = 238;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SADEHUMA', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'SADEHUMA') WHERE idplan = 7 AND idprograma = 238 AND BINARY clave_asig IN ('SDH') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SDHBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SADEHUMA', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 238 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SDHB1S5');

-- Plan 7, ficha 189, fila 40: Cadena de valor en la industria alimentaria.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SACAVIAL', identificador_final = 'SACAVIAL', clave_movilidad = 'MEXUnADMSUPDCSBALSAL04SACAVIALOB08' WHERE id_plan = 7 AND id_programa = 189 AND BINARY cve_programa = 'SCVIA' AND BINARY identificador_final = 'SCVIA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SACAVIAL' WHERE ((id = 181 AND BINARY clave_asig <=> 'SCVIA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SACAVIAL' WHERE ((id = 246 AND BINARY clave_asignatura <=> 'SCVIA')) AND id_plan = 7 AND id_programa = 189;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SACAVIAL', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'SACAVIAL') WHERE idplan = 7 AND idprograma = 189 AND BINARY clave_asig IN ('SCVIA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SCVIAB1S4', 'SA-SCVIABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SACAVIAL', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 189 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SCVIAB1S4');

-- Plan 7, ficha 188, fila 41: Análisis y procesamiento de información en seguridad alimentaria.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SAANPISA', identificador_final = 'SAANPISA', clave_movilidad = 'MEXUnADMSUPDCSBALSAL04SAANPISAOB08' WHERE id_plan = 7 AND id_programa = 188 AND BINARY cve_programa = 'SAPISA' AND BINARY identificador_final = 'SAPISA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SAANPISA' WHERE ((id = 180 AND BINARY clave_asig <=> 'SAPISA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SAANPISA' WHERE ((id = 245 AND BINARY clave_asignatura <=> 'SAPISA')) AND id_plan = 7 AND id_programa = 188;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SAANPISA', SUBSTRING(clave_asig, 7)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 6, 'SAANPISA') WHERE idplan = 7 AND idprograma = 188 AND BINARY clave_asig IN ('SAPISA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SAPISAB1S4', 'SA-SAPISABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SAANPISA', SUBSTRING(cve_evento_cap, 7)) WHERE id_programa = 188 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SAPISAB1S4');

-- Plan 7, ficha 152, fila 42: Análisis económicos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SAANECON', identificador_final = 'SAANECON', clave_movilidad = 'MEXUnADMSUPDCSBALSAL03SAANECONOB08' WHERE id_plan = 7 AND id_programa = 152 AND BINARY cve_programa = 'SAE' AND BINARY identificador_final = 'SAE' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SAANECON' WHERE ((id = 135 AND BINARY clave_asig <=> 'SAE'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SAANECON' WHERE ((id = 215 AND BINARY clave_asignatura <=> 'SAE')) AND id_plan = 7 AND id_programa = 152;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SAANECON', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'SAANECON') WHERE idplan = 7 AND idprograma = 152 AND BINARY clave_asig IN ('SAE') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SAEB2S3', 'SA-SAEBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SAANECON', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 152 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SAEB2S3');

-- Plan 7, ficha 23, fila 43: Antropología de la alimentación.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SAANALIM', identificador_final = 'SAANALIM', clave_movilidad = 'MEXUnADMSUPDCSBALSAL01SAANALIMOB08' WHERE id_plan = 7 AND id_programa = 23 AND BINARY cve_programa = 'SAA' AND BINARY identificador_final = 'SAA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SAANALIM' WHERE ((id = 39 AND BINARY clave_asig <=> 'SAA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SAANALIM' WHERE ((id = 107 AND BINARY clave_asignatura <=> 'SAA')) AND id_plan = 7 AND id_programa = 23;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SAANALIM', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'SAANALIM') WHERE idplan = 7 AND idprograma = 23 AND BINARY clave_asig IN ('SAA', 'SAAB2S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SAAB2S1', 'SA-SAABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SAANALIM', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 23 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SAAB2S1');

-- Plan 7, ficha 153, fila 44: Alimentos y educación.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SAALEDUC', identificador_final = 'SAALEDUC', clave_movilidad = 'MEXUnADMSUPDCSBALSAL03SAALEDUCOB08' WHERE id_plan = 7 AND id_programa = 153 AND BINARY cve_programa = 'SAEN' AND BINARY identificador_final = 'SAEN' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SAALEDUC' WHERE ((id = 136 AND BINARY clave_asig <=> 'SAEN'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SAALEDUC' WHERE ((id = 216 AND BINARY clave_asignatura <=> 'SAEN')) AND id_plan = 7 AND id_programa = 153;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SAALEDUC', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'SAALEDUC') WHERE idplan = 7 AND idprograma = 153 AND BINARY clave_asig IN ('SAEN') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SAENB2S3', 'SA-SAENBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SAALEDUC', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 153 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SAENB2S3');

-- Plan 7, ficha 21, fila 45: Alimentación y derechos humanos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SAALDHUM', identificador_final = 'SAALDHUM', clave_movilidad = 'MEXUnADMSUPDCSBALSAL01SAALDHUMOB08' WHERE id_plan = 7 AND id_programa = 21 AND BINARY cve_programa = 'SADH' AND BINARY identificador_final = 'SADH' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SAALDHUM' WHERE ((id = 35 AND BINARY clave_asig <=> 'SADH'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SAALDHUM' WHERE ((id = 105 AND BINARY clave_asignatura <=> 'SADH')) AND id_plan = 7 AND id_programa = 21;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SAALDHUM', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'SAALDHUM') WHERE idplan = 7 AND idprograma = 21 AND BINARY clave_asig IN ('SADH', 'SADHB1S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SADHB1S1', 'SA-SADHBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SAALDHUM', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 21 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SADHB1S1');

-- Plan 7, ficha 190, fila 46: Administración pública.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SAADPUBL', identificador_final = 'SAADPUBL', clave_movilidad = 'MEXUnADMSUPDCSBALSAL04SAADPUBLOB08' WHERE id_plan = 7 AND id_programa = 190 AND BINARY cve_programa = 'SAP' AND BINARY identificador_final = 'SAP' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SAADPUBL' WHERE ((id = 185 AND BINARY clave_asig <=> 'SAP'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SAADPUBL' WHERE ((id = 247 AND BINARY clave_asignatura <=> 'SAP')) AND id_plan = 7 AND id_programa = 190;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SAADPUBL', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'SAADPUBL') WHERE idplan = 7 AND idprograma = 190 AND BINARY clave_asig IN ('SAP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SAPB2S4', 'SA-SAPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SAADPUBL', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 190 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SAPB2S4');

-- Plan 7, ficha 191, fila 47: Administración privada.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'SAADPRIV', identificador_final = 'SAADPRIV', clave_movilidad = 'MEXUnADMSUPDCSBALSAL04SAADPRIVOB08' WHERE id_plan = 7 AND id_programa = 191 AND BINARY cve_programa = 'SAPA' AND BINARY identificador_final = 'SAPA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'SAADPRIV' WHERE ((id = 186 AND BINARY clave_asig <=> 'SAPA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'SAADPRIV' WHERE ((id = 248 AND BINARY clave_asignatura <=> 'SAPA')) AND id_plan = 7 AND id_programa = 191;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('SAADPRIV', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'SAADPRIV') WHERE idplan = 7 AND idprograma = 191 AND BINARY clave_asig IN ('SAPA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SAPAB2S4', 'SA-SAPABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('SAADPRIV', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 191 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SAPAB2S4');

-- Plan 7, ficha 52, fila 52: Redacción en contextos virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'RECVIRTU', identificador_final = 'RECVIRTU', clave_movilidad = 'MEXUnADMSUPDCSBALSAL01RECVIRTUOP06' WHERE id_plan = 7 AND id_programa = 52 AND BINARY cve_programa = 'SRCV' AND BINARY identificador_final = 'SRCV' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'RECVIRTU' WHERE ((id = 37 AND BINARY clave_asig <=> 'SRCV'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'RECVIRTU' WHERE ((id = 132 AND BINARY clave_asignatura <=> 'SRCV')) AND id_plan = 7 AND id_programa = 52;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('RECVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'RECVIRTU') WHERE idplan = 7 AND idprograma = 52 AND BINARY clave_asig IN ('SRCV') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SRCVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('RECVIRTU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 52 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SRCVB1S1');

-- Plan 7, ficha 53, fila 53: Redacción en contextos virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'RECVIRTU', identificador_final = 'RECVIRTU', clave_movilidad = 'MEXUnADMSUPDCSBALSAL01RECVIRTUOP06' WHERE id_plan = 7 AND id_programa = 53 AND BINARY cve_programa = 'SRCV' AND BINARY identificador_final = 'SRCV' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'RECVIRTU' WHERE ((id = 42 AND BINARY clave_asig <=> 'SRCV'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'RECVIRTU' WHERE ((id = 133 AND BINARY clave_asignatura <=> 'SRCV')) AND id_plan = 7 AND id_programa = 53;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('RECVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'RECVIRTU') WHERE idplan = 7 AND idprograma = 53 AND BINARY clave_asig IN ('SRCV', 'SRCVB2S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SRCVB2S1', 'SA-SRCVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('RECVIRTU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 53 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SRCVB2S1');

-- Plan 7, ficha 435, fila 64: La redacción académica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'REACADEM', identificador_final = 'REACADEM', clave_movilidad = 'MEXUnADMSUPDCSBALSAL03REACADEMOP06' WHERE id_plan = 7 AND id_programa = 435 AND BINARY cve_programa = 'SRA' AND BINARY identificador_final = 'SRA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'REACADEM' WHERE ((id = 134 AND BINARY clave_asig <=> 'SRA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'REACADEM' WHERE ((id = 486 AND BINARY clave_asignatura <=> 'SRA')) AND id_plan = 7 AND id_programa = 435;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('REACADEM', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'REACADEM') WHERE idplan = 7 AND idprograma = 435 AND BINARY clave_asig IN ('SRA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SRABS');

-- Plan 7, ficha 437, fila 65: La redacción académica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'REACADEM', identificador_final = 'REACADEM', clave_movilidad = 'MEXUnADMSUPDCSBALSAL03REACADEMOP06' WHERE id_plan = 7 AND id_programa = 437 AND BINARY cve_programa = 'SRA' AND BINARY identificador_final = 'SRA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'REACADEM' WHERE ((id = 139 AND BINARY clave_asig <=> 'SRA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'REACADEM' WHERE ((id = 488 AND BINARY clave_asignatura <=> 'SRA')) AND id_plan = 7 AND id_programa = 437;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('REACADEM', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'REACADEM') WHERE idplan = 7 AND idprograma = 437 AND BINARY clave_asig IN ('SRA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SRABS');

-- Plan 7, ficha 78, fila 76: Principios de la investigación.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PRINVEST', identificador_final = 'PRINVEST', clave_movilidad = 'MEXUnADMSUPDCSBALSAL01PRINVESTOP06' WHERE id_plan = 7 AND id_programa = 78 AND BINARY cve_programa = 'SPI' AND BINARY identificador_final = 'SPI' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PRINVEST' WHERE ((id = 38 AND BINARY clave_asig <=> 'SPI'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PRINVEST' WHERE ((id = 152 AND BINARY clave_asignatura <=> 'SPI')) AND id_plan = 7 AND id_programa = 78;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PRINVEST', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PRINVEST') WHERE idplan = 7 AND idprograma = 78 AND BINARY clave_asig IN ('SPI') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SPIBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PRINVEST', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 78 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SPIB1S1');

-- Plan 7, ficha 79, fila 77: Principios de la investigación.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PRINVEST', identificador_final = 'PRINVEST', clave_movilidad = 'MEXUnADMSUPDCSBALSAL01PRINVESTOP06' WHERE id_plan = 7 AND id_programa = 79 AND BINARY cve_programa = 'SPI' AND BINARY identificador_final = 'SPI' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PRINVEST' WHERE ((id = 43 AND BINARY clave_asig <=> 'SPI'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PRINVEST' WHERE ((id = 153 AND BINARY clave_asignatura <=> 'SPI')) AND id_plan = 7 AND id_programa = 79;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PRINVEST', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PRINVEST') WHERE idplan = 7 AND idprograma = 79 AND BINARY clave_asig IN ('SPI') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SPIBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PRINVEST', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 79 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SPIB2S1');

-- Plan 7, ficha 112, fila 88: Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PGHRATRS', identificador_final = 'PGHRATRS', clave_movilidad = 'MEXUnADMSUPDCSBALSAL02PGHRATRSOP06' WHERE id_plan = 7 AND id_programa = 112 AND BINARY cve_programa = 'SPGHRATRS' AND BINARY identificador_final = 'SPGHRATRS' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PGHRATRS' WHERE ((id = 96 AND BINARY clave_asig <=> 'SPGHRATRS'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PGHRATRS' WHERE ((id = 180 AND BINARY clave_asignatura <=> 'SPGHRATRS')) AND id_plan = 7 AND id_programa = 112;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PGHRATRS', SUBSTRING(clave_asig, 10)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 9, 'PGHRATRS') WHERE idplan = 7 AND idprograma = 112 AND BINARY clave_asig IN ('SPGHRATRS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SPGHRATRSB1S2', 'SA-SPGHRATRSBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PGHRATRS', SUBSTRING(cve_evento_cap, 10)) WHERE id_programa = 112 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SPGHRATRSB1S2');

-- Plan 7, ficha 517, fila 89: Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PGHRATRS', identificador_final = 'PGHRATRS', clave_movilidad = 'MEXUnADMSUPDCSBALSAL02PGHRATRSOP06' WHERE id_plan = 7 AND id_programa = 517 AND BINARY cve_programa = 'SPGHRATRS' AND BINARY identificador_final = 'SPGHRATRS' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PGHRATRS', SUBSTRING(clave_asig, 10)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 9, 'PGHRATRS') WHERE idplan = 7 AND idprograma = 517 AND BINARY clave_asig IN ('SPGHRATRS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SPGHRATRSBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PGHRATRS', SUBSTRING(cve_evento_cap, 10)) WHERE id_programa = 517 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SPGHRATRSB2S2');

-- Plan 7, ficha 519, fila 100: Pensamiento crítico.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PECRITIC', identificador_final = 'PECRITIC', clave_movilidad = 'MEXUnADMSUPDCSBALSAL04PECRITICOP06' WHERE id_plan = 7 AND id_programa = 519 AND BINARY cve_programa = 'SPC' AND BINARY identificador_final = 'SPC' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PECRITIC', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PECRITIC') WHERE idplan = 7 AND idprograma = 519 AND BINARY clave_asig IN ('SPC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SPCBS');

-- Plan 7, ficha 207, fila 101: Pensamiento crítico.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PECRITIC', identificador_final = 'PECRITIC', clave_movilidad = 'MEXUnADMSUPDCSBALSAL04PECRITICOP06' WHERE id_plan = 7 AND id_programa = 207 AND BINARY cve_programa = 'SPC' AND BINARY identificador_final = 'SPC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PECRITIC' WHERE ((id = 187 AND BINARY clave_asig <=> 'SPC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PECRITIC' WHERE ((id = 264 AND BINARY clave_asignatura <=> 'SPC')) AND id_plan = 7 AND id_programa = 207;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PECRITIC', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PECRITIC') WHERE idplan = 7 AND idprograma = 207 AND BINARY clave_asig IN ('SPC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SPCB2S4', 'SA-SPCBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PECRITIC', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 207 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SPCB2S4');

-- Plan 7, ficha 204, fila 112: México en el contexto mundial.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'MECMUNDI', identificador_final = 'MECMUNDI', clave_movilidad = 'MEXUnADMSUPDCSBALSAL04MECMUNDIOP06' WHERE id_plan = 7 AND id_programa = 204 AND BINARY cve_programa = 'SMCM' AND BINARY identificador_final = 'SMCM' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'MECMUNDI' WHERE ((id = 184 AND BINARY clave_asig <=> 'SMCM'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'MECMUNDI' WHERE ((id = 261 AND BINARY clave_asignatura <=> 'SMCM')) AND id_plan = 7 AND id_programa = 204;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('MECMUNDI', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'MECMUNDI') WHERE idplan = 7 AND idprograma = 204 AND BINARY clave_asig IN ('SMCM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SMCMB1S4', 'SA-SMCMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('MECMUNDI', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 204 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SMCMB1S4');

-- Plan 7, ficha 521, fila 113: México en el contexto mundial.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'MECMUNDI', identificador_final = 'MECMUNDI', clave_movilidad = 'MEXUnADMSUPDCSBALSAL04MECMUNDIOP06' WHERE id_plan = 7 AND id_programa = 521 AND BINARY cve_programa = 'SMCM' AND BINARY identificador_final = 'SMCM' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('MECMUNDI', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'MECMUNDI') WHERE idplan = 7 AND idprograma = 521 AND BINARY clave_asig IN ('SMCM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SMCMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('MECMUNDI', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 521 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SMCMB2S4');

-- Plan 7, ficha 516, fila 124: Interaprendizaje en ambientes virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'INAVIRTU', identificador_final = 'INAVIRTU', clave_movilidad = 'MEXUnADMSUPDCSBALSAL02INAVIRTUOP06' WHERE id_plan = 7 AND id_programa = 516 AND BINARY cve_programa = 'SIAV' AND BINARY identificador_final = 'SIAV' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('INAVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'INAVIRTU') WHERE idplan = 7 AND idprograma = 516 AND BINARY clave_asig IN ('SIAV') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SIAVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('INAVIRTU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 516 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SIAVB1S2');

-- Plan 7, ficha 122, fila 125: Interaprendizaje en ambientes virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'INAVIRTU', identificador_final = 'INAVIRTU', clave_movilidad = 'MEXUnADMSUPDCSBALSAL02INAVIRTUOP06' WHERE id_plan = 7 AND id_programa = 122 AND BINARY cve_programa = 'SIAV' AND BINARY identificador_final = 'SIAV' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'INAVIRTU' WHERE ((id = 99 AND BINARY clave_asig <=> 'SIAV'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'INAVIRTU' WHERE ((id = 190 AND BINARY clave_asignatura <=> 'SIAV')) AND id_plan = 7 AND id_programa = 122;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('INAVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'INAVIRTU') WHERE idplan = 7 AND idprograma = 122 AND BINARY clave_asig IN ('SIAV') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SIAVB2S2', 'SA-SIAVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('INAVIRTU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 122 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SIAVB2S2');

-- Plan 7, ficha 520, fila 148: Historia de México.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'HIMEXICO', identificador_final = 'HIMEXICO', clave_movilidad = 'MEXUnADMSUPDCSBALSAL04HIMEXICOOP06' WHERE id_plan = 7 AND id_programa = 520 AND BINARY cve_programa = 'SHM' AND BINARY identificador_final = 'SHM' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('HIMEXICO', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'HIMEXICO') WHERE idplan = 7 AND idprograma = 520 AND BINARY clave_asig IN ('SHM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SHMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('HIMEXICO', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 520 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SHMB1S4');

-- Plan 7, ficha 522, fila 149: Historia de México.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'HIMEXICO', identificador_final = 'HIMEXICO', clave_movilidad = 'MEXUnADMSUPDCSBALSAL04HIMEXICOOP06' WHERE id_plan = 7 AND id_programa = 522 AND BINARY cve_programa = 'SHM' AND BINARY identificador_final = 'SHM' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('HIMEXICO', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'HIMEXICO') WHERE idplan = 7 AND idprograma = 522 AND BINARY clave_asig IN ('SHM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SHMBS');

-- Plan 7, ficha 166, fila 309: Bases de la investigación documental.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAIDOCUM', identificador_final = 'BAIDOCUM', clave_movilidad = 'MEXUnADMSUPDCSBALSAL03BAIDOCUMOP06' WHERE id_plan = 7 AND id_programa = 166 AND BINARY cve_programa = 'SBID' AND BINARY identificador_final = 'SBID' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAIDOCUM' WHERE ((id = 132 AND BINARY clave_asig <=> 'SBID'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAIDOCUM' WHERE ((id = 227 AND BINARY clave_asignatura <=> 'SBID')) AND id_plan = 7 AND id_programa = 166;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAIDOCUM', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAIDOCUM') WHERE idplan = 7 AND idprograma = 166 AND BINARY clave_asig IN ('SBID') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SBIDB1S3', 'SA-SBIDBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('BAIDOCUM', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 166 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SBIDB1S3');

-- Plan 7, ficha 436, fila 310: Bases de la investigación documental.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAIDOCUM', identificador_final = 'BAIDOCUM', clave_movilidad = 'MEXUnADMSUPDCSBALSAL03BAIDOCUMOP06' WHERE id_plan = 7 AND id_programa = 436 AND BINARY cve_programa = 'SBID' AND BINARY identificador_final = 'SBID' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAIDOCUM' WHERE ((id = 137 AND BINARY clave_asig <=> 'SBID'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAIDOCUM' WHERE ((id = 487 AND BINARY clave_asignatura <=> 'SBID')) AND id_plan = 7 AND id_programa = 436;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAIDOCUM', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAIDOCUM') WHERE idplan = 7 AND idprograma = 436 AND BINARY clave_asig IN ('SBID') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SBIDBS');

-- Plan 7, ficha 434, fila 321: Bases de la investigación en campo.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAICAMPO', identificador_final = 'BAICAMPO', clave_movilidad = 'MEXUnADMSUPDCSBALSAL03BAICAMPOOP06' WHERE id_plan = 7 AND id_programa = 434 AND BINARY cve_programa = 'SBIC' AND BINARY identificador_final = 'SBIC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAICAMPO' WHERE ((id = 133 AND BINARY clave_asig <=> 'SBIC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAICAMPO' WHERE ((id = 485 AND BINARY clave_asignatura <=> 'SBIC')) AND id_plan = 7 AND id_programa = 434;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAICAMPO', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAICAMPO') WHERE idplan = 7 AND idprograma = 434 AND BINARY clave_asig IN ('SBIC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SBICBS');

-- Plan 7, ficha 167, fila 322: Bases de la investigación en campo.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAICAMPO', identificador_final = 'BAICAMPO', clave_movilidad = 'MEXUnADMSUPDCSBALSAL03BAICAMPOOP06' WHERE id_plan = 7 AND id_programa = 167 AND BINARY cve_programa = 'SBIC' AND BINARY identificador_final = 'SBIC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAICAMPO' WHERE ((id = 138 AND BINARY clave_asig <=> 'SBIC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAICAMPO' WHERE ((id = 228 AND BINARY clave_asignatura <=> 'SBIC')) AND id_plan = 7 AND id_programa = 167;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAICAMPO', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAICAMPO') WHERE idplan = 7 AND idprograma = 167 AND BINARY clave_asig IN ('SBIC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SBICB2S3', 'SA-SBICBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('BAICAMPO', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 167 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SBICB2S3');

-- Plan 7, ficha 214, fila 333: Antecedentes de los derechos humanos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'ANDHUMAN', identificador_final = 'ANDHUMAN', clave_movilidad = 'MEXUnADMSUPDCSBALSAL02ANDHUMANOP06' WHERE id_plan = 7 AND id_programa = 214 AND BINARY cve_programa = 'SADHS' AND BINARY identificador_final = 'SADHS' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'ANDHUMAN' WHERE ((id = 270 AND BINARY clave_asignatura <=> 'SADHS')) AND id_plan = 7 AND id_programa = 214;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('ANDHUMAN', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'ANDHUMAN') WHERE idplan = 7 AND idprograma = 214 AND BINARY clave_asig IN ('SADHS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SADHSBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('ANDHUMAN', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 214 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SADHSB1S2');

-- Plan 7, ficha 518, fila 334: Antecedentes de los derechos humanos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'ANDHUMAN', identificador_final = 'ANDHUMAN', clave_movilidad = 'MEXUnADMSUPDCSBALSAL02ANDHUMANOP06' WHERE id_plan = 7 AND id_programa = 518 AND BINARY cve_programa = 'SADHS' AND BINARY identificador_final = 'SADHS' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('ANDHUMAN', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'ANDHUMAN') WHERE idplan = 7 AND idprograma = 518 AND BINARY clave_asig IN ('SADHS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('SA-SADHSBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('ANDHUMAN', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 518 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('SADHSB2S2');

-- Plan 11, ficha 65, fila 12: Uso de la tecnología en el aprendizaje.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'USTAPREN', identificador_final = 'USTAPREN', clave_movilidad = 'MEXUnADMSUPDCSyALDER01USTAPRENOP06' WHERE id_plan = 11 AND id_programa = 65 AND BINARY cve_programa = 'DUTA' AND BINARY identificador_final = 'DUTA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'USTAPREN' WHERE ((id = 26 AND BINARY clave_asig <=> 'DUTA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'USTAPREN' WHERE ((id = 140 AND BINARY clave_asignatura <=> 'DUTA')) AND id_plan = 11 AND id_programa = 65;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('USTAPREN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'USTAPREN') WHERE idplan = 11 AND idprograma = 65 AND BINARY clave_asig IN ('DUTA', 'DUTAB1S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DUTAB1S1', 'D-DUTABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('USTAPREN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 65 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DUTAB1S1');

-- Plan 11, ficha 67, fila 13: Uso de la tecnología en el aprendizaje.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'USTAPREN', identificador_final = 'USTAPREN', clave_movilidad = 'MEXUnADMSUPDCSyALDER01USTAPRENOP06' WHERE id_plan = 11 AND id_programa = 67 AND BINARY cve_programa = 'DUTA' AND BINARY identificador_final = 'DUTA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'USTAPREN' WHERE ((id = 31 AND BINARY clave_asig <=> 'DUTA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'USTAPREN' WHERE ((id = 141 AND BINARY clave_asignatura <=> 'DUTA')) AND id_plan = 11 AND id_programa = 67;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('USTAPREN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'USTAPREN') WHERE idplan = 11 AND idprograma = 67 AND BINARY clave_asig IN ('DUTA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DUTABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('USTAPREN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 67 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DUTAB2S1');

-- Plan 11, ficha 68, fila 58: Redacción en contextos virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'RECVIRTU', identificador_final = 'RECVIRTU', clave_movilidad = 'MEXUnADMSUPDCSyALDER01RECVIRTUOP06' WHERE id_plan = 11 AND id_programa = 68 AND BINARY cve_programa = 'DRCV' AND BINARY identificador_final = 'DRCV' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'RECVIRTU' WHERE ((id = 27 AND BINARY clave_asig <=> 'DRCV'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'RECVIRTU' WHERE ((id = 142 AND BINARY clave_asignatura <=> 'DRCV')) AND id_plan = 11 AND id_programa = 68;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('RECVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'RECVIRTU') WHERE idplan = 11 AND idprograma = 68 AND BINARY clave_asig IN ('DRCV') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DRCVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('RECVIRTU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 68 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DRCVB1S1');

-- Plan 11, ficha 69, fila 59: Redacción en contextos virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'RECVIRTU', identificador_final = 'RECVIRTU', clave_movilidad = 'MEXUnADMSUPDCSyALDER01RECVIRTUOP06' WHERE id_plan = 11 AND id_programa = 69 AND BINARY cve_programa = 'DRCV' AND BINARY identificador_final = 'DRCV' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'RECVIRTU' WHERE ((id = 32 AND BINARY clave_asig <=> 'DRCV'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'RECVIRTU' WHERE ((id = 143 AND BINARY clave_asignatura <=> 'DRCV')) AND id_plan = 11 AND id_programa = 69;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('RECVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'RECVIRTU') WHERE idplan = 11 AND idprograma = 69 AND BINARY clave_asig IN ('DRCV', 'DRCVB2S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DRCVB2S1', 'D-DRCVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('RECVIRTU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 69 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DRCVB2S1');

-- Plan 11, ficha 439, fila 70: La redacción académica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'REACADEM', identificador_final = 'REACADEM', clave_movilidad = 'MEXUnADMSUPDCSyALDER03REACADEMOP06' WHERE id_plan = 11 AND id_programa = 439 AND BINARY cve_programa = 'DRA' AND BINARY identificador_final = 'DRA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'REACADEM' WHERE ((id = 124 AND BINARY clave_asig <=> 'DRA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'REACADEM' WHERE ((id = 490 AND BINARY clave_asignatura <=> 'DRA')) AND id_plan = 11 AND id_programa = 439;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('REACADEM', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'REACADEM') WHERE idplan = 11 AND idprograma = 439 AND BINARY clave_asig IN ('DRA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DRABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('REACADEM', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 439 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DRAB1S3');

-- Plan 11, ficha 441, fila 71: La redacción académica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'REACADEM', identificador_final = 'REACADEM', clave_movilidad = 'MEXUnADMSUPDCSyALDER03REACADEMOP06' WHERE id_plan = 11 AND id_programa = 441 AND BINARY cve_programa = 'DRA' AND BINARY identificador_final = 'DRA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'REACADEM' WHERE ((id = 129 AND BINARY clave_asig <=> 'DRA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'REACADEM' WHERE ((id = 492 AND BINARY clave_asignatura <=> 'DRA')) AND id_plan = 11 AND id_programa = 441;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('REACADEM', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'REACADEM') WHERE idplan = 11 AND idprograma = 441 AND BINARY clave_asig IN ('DRA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DRABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('REACADEM', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 441 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DRAB2S3');

-- Plan 11, ficha 74, fila 82: Principios de la investigación.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PRINVEST', identificador_final = 'PRINVEST', clave_movilidad = 'MEXUnADMSUPDCSyALDER01PRINVESTOP06' WHERE id_plan = 11 AND id_programa = 74 AND BINARY cve_programa = 'DPI' AND BINARY identificador_final = 'DPI' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PRINVEST' WHERE ((id = 28 AND BINARY clave_asig <=> 'DPI'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PRINVEST' WHERE ((id = 148 AND BINARY clave_asignatura <=> 'DPI')) AND id_plan = 11 AND id_programa = 74;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PRINVEST', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PRINVEST') WHERE idplan = 11 AND idprograma = 74 AND BINARY clave_asig IN ('DPI') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DPIBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PRINVEST', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 74 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DPIB1S1');

-- Plan 11, ficha 75, fila 83: Principios de la investigación.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PRINVEST', identificador_final = 'PRINVEST', clave_movilidad = 'MEXUnADMSUPDCSyALDER01PRINVESTOP06' WHERE id_plan = 11 AND id_programa = 75 AND BINARY cve_programa = 'DPI' AND BINARY identificador_final = 'DPI' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PRINVEST' WHERE ((id = 33 AND BINARY clave_asig <=> 'DPI'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PRINVEST' WHERE ((id = 149 AND BINARY clave_asignatura <=> 'DPI')) AND id_plan = 11 AND id_programa = 75;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PRINVEST', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PRINVEST') WHERE idplan = 11 AND idprograma = 75 AND BINARY clave_asig IN ('DPI') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DPIBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PRINVEST', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 75 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DPIB2S1');

-- Plan 11, ficha 96, fila 94: Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PGHRATRS', identificador_final = 'PGHRATRS', clave_movilidad = 'MEXUnADMSUPDCSyALDER02PGHRATRSOP06' WHERE id_plan = 11 AND id_programa = 96 AND BINARY cve_programa = 'DPGHRATRS' AND BINARY identificador_final = 'DPGHRATRS' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PGHRATRS' WHERE ((id = 78 AND BINARY clave_asig <=> 'DPGHRATRS'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PGHRATRS' WHERE ((id = 164 AND BINARY clave_asignatura <=> 'DPGHRATRS')) AND id_plan = 11 AND id_programa = 96;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PGHRATRS', SUBSTRING(clave_asig, 10)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 9, 'PGHRATRS') WHERE idplan = 11 AND idprograma = 96 AND BINARY clave_asig IN ('DPGHRATRS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DPGHRATRSB1S2', 'D-DPGHRATRSBS', 'DE-DPGHRATRSB1S2');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PGHRATRS', SUBSTRING(cve_evento_cap, 10)) WHERE id_programa = 96 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DPGHRATRSB1S2');

-- Plan 11, ficha 524, fila 95: Perspectiva de Género, herramienta de reflexión y análisis en la transformación de la realidad social.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PGHRATRS', identificador_final = 'PGHRATRS', clave_movilidad = 'MEXUnADMSUPDCSyALDER02PGHRATRSOP06' WHERE id_plan = 11 AND id_programa = 524 AND BINARY cve_programa = 'DPGHRATRS' AND BINARY identificador_final = 'DPGHRATRS' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PGHRATRS', SUBSTRING(clave_asig, 10)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 9, 'PGHRATRS') WHERE idplan = 11 AND idprograma = 524 AND BINARY clave_asig IN ('DPGHRATRS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DPGHRATRSBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PGHRATRS', SUBSTRING(cve_evento_cap, 10)) WHERE id_programa = 524 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DPGHRATRSB2S2');

-- Plan 11, ficha 526, fila 106: Pensamiento crítico.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PECRITIC', identificador_final = 'PECRITIC', clave_movilidad = 'MEXUnADMSUPDCSyALDER04PECRITICOP06' WHERE id_plan = 11 AND id_programa = 526 AND BINARY cve_programa = 'DPC' AND BINARY identificador_final = 'DPC' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PECRITIC', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PECRITIC') WHERE idplan = 11 AND idprograma = 526 AND BINARY clave_asig IN ('DPC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DPCBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PECRITIC', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 526 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DPCB1S4');

-- Plan 11, ficha 205, fila 107: Pensamiento crítico.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'PECRITIC', identificador_final = 'PECRITIC', clave_movilidad = 'MEXUnADMSUPDCSyALDER04PECRITICOP06' WHERE id_plan = 11 AND id_programa = 205 AND BINARY cve_programa = 'DPC' AND BINARY identificador_final = 'DPC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'PECRITIC' WHERE ((id = 217 AND BINARY clave_asig <=> 'DPC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'PECRITIC' WHERE ((id = 262 AND BINARY clave_asignatura <=> 'DPC')) AND id_plan = 11 AND id_programa = 205;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('PECRITIC', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'PECRITIC') WHERE idplan = 11 AND idprograma = 205 AND BINARY clave_asig IN ('DPC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DPCB2S4', 'D-DPCBS', 'DE-DPCB2S4');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('PECRITIC', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 205 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DPCB2S4');

-- Plan 11, ficha 206, fila 118: México en el contexto mundial.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'MECMUNDI', identificador_final = 'MECMUNDI', clave_movilidad = 'MEXUnADMSUPDCSyALDER04MECMUNDIOP06' WHERE id_plan = 11 AND id_programa = 206 AND BINARY cve_programa = 'DMCM' AND BINARY identificador_final = 'DMCM' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'MECMUNDI' WHERE ((id = 214 AND BINARY clave_asig <=> 'DMCM'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'MECMUNDI' WHERE ((id = 263 AND BINARY clave_asignatura <=> 'DMCM')) AND id_plan = 11 AND id_programa = 206;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('MECMUNDI', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'MECMUNDI') WHERE idplan = 11 AND idprograma = 206 AND BINARY clave_asig IN ('DMCM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DMCMB1S4', 'D-DMCMBS', 'DE-DMCMB1S4');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('MECMUNDI', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 206 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DMCMB1S4');

-- Plan 11, ficha 529, fila 119: México en el contexto mundial.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'MECMUNDI', identificador_final = 'MECMUNDI', clave_movilidad = 'MEXUnADMSUPDCSyALDER04MECMUNDIOP06' WHERE id_plan = 11 AND id_programa = 529 AND BINARY cve_programa = 'DMCM' AND BINARY identificador_final = 'DMCM' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('MECMUNDI', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'MECMUNDI') WHERE idplan = 11 AND idprograma = 529 AND BINARY clave_asig IN ('DMCM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DMCMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('MECMUNDI', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 529 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DMCMB2S4');

-- Plan 11, ficha 523, fila 130: Interaprendizaje en ambientes virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'INAVIRTU', identificador_final = 'INAVIRTU', clave_movilidad = 'MEXUnADMSUPDCSyALDER02INAVIRTUOP06' WHERE id_plan = 11 AND id_programa = 523 AND BINARY cve_programa = 'DIAV' AND BINARY identificador_final = 'DIAV' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('INAVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'INAVIRTU') WHERE idplan = 11 AND idprograma = 523 AND BINARY clave_asig IN ('DIAV') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DIAVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('INAVIRTU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 523 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DIAVB1S2');

-- Plan 11, ficha 107, fila 131: Interaprendizaje en ambientes virtuales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'INAVIRTU', identificador_final = 'INAVIRTU', clave_movilidad = 'MEXUnADMSUPDCSyALDER02INAVIRTUOP06' WHERE id_plan = 11 AND id_programa = 107 AND BINARY cve_programa = 'DIAV' AND BINARY identificador_final = 'DIAV' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'INAVIRTU' WHERE ((id = 81 AND BINARY clave_asig <=> 'DIAV'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'INAVIRTU' WHERE ((id = 175 AND BINARY clave_asignatura <=> 'DIAV')) AND id_plan = 11 AND id_programa = 107;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('INAVIRTU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'INAVIRTU') WHERE idplan = 11 AND idprograma = 107 AND BINARY clave_asig IN ('DIAV') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DIAVB2S2', 'D-DIAVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('INAVIRTU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 107 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DIAVB2S2');

-- Plan 11, ficha 527, fila 154: Historia de México.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'HIMEXICO', identificador_final = 'HIMEXICO', clave_movilidad = 'MEXUnADMSUPDCSyALDER04HIMEXICOOP06' WHERE id_plan = 11 AND id_programa = 527 AND BINARY cve_programa = 'DHM' AND BINARY identificador_final = 'DHM' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('HIMEXICO', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'HIMEXICO') WHERE idplan = 11 AND idprograma = 527 AND BINARY clave_asig IN ('DHM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DHMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('HIMEXICO', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 527 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DHMB1S4');

-- Plan 11, ficha 528, fila 155: Historia de México.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'HIMEXICO', identificador_final = 'HIMEXICO', clave_movilidad = 'MEXUnADMSUPDCSyALDER04HIMEXICOOP06' WHERE id_plan = 11 AND id_programa = 528 AND BINARY cve_programa = 'DHM' AND BINARY identificador_final = 'DHM' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('HIMEXICO', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'HIMEXICO') WHERE idplan = 11 AND idprograma = 528 AND BINARY clave_asig IN ('DHM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DHMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('HIMEXICO', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 528 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DHMB2S4');

-- Plan 11, ficha 139, fila 193: Derechos de la persona y familia.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEDEPFAM', identificador_final = 'DEDEPFAM', clave_movilidad = 'MEXUnADMSUPDCSyALDER03DEDEPFAMOB08' WHERE id_plan = 11 AND id_programa = 139 AND BINARY cve_programa = 'DDPF' AND BINARY identificador_final = 'DDPF' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DEDEPFAM' WHERE ((id = 121 AND BINARY clave_asig <=> 'DDPF'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DEDEPFAM' WHERE ((id = 202 AND BINARY clave_asignatura <=> 'DDPF')) AND id_plan = 11 AND id_programa = 139;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEDEPFAM', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'DEDEPFAM') WHERE idplan = 11 AND idprograma = 139 AND BINARY clave_asig IN ('DDPF') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DDPFB1S3', 'D-DDPFBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEDEPFAM', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 139 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DDPFB1S3');

-- Plan 11, ficha 541, fila 230: Técnica legislativa.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DETELEGI', identificador_final = 'DETELEGI', clave_movilidad = 'MEXUnADMSUPDCSyALDER07DETELEGIOB08' WHERE id_plan = 11 AND id_programa = 541 AND BINARY cve_programa = 'DETELEGI' AND BINARY identificador_final = 'DETELEGI' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSyALDER07DETELEGIOB08';

-- Plan 11, ficha 100, fila 231: Teoría del Estado y Constitución.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DETEECON', identificador_final = 'DETEECON', clave_movilidad = 'MEXUnADMSUPDCSyALDER02DETEECONOB08' WHERE id_plan = 11 AND id_programa = 100 AND BINARY cve_programa = 'DTEC' AND BINARY identificador_final = 'DTEC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DETEECON' WHERE ((id = 79 AND BINARY clave_asig <=> 'DTEC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DETEECON' WHERE ((id = 168 AND BINARY clave_asignatura <=> 'DTEC')) AND id_plan = 11 AND id_programa = 100;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DETEECON', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'DETEECON') WHERE idplan = 11 AND idprograma = 100 AND BINARY clave_asig IN ('DTEC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DTECB2S2', 'D-DTECBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DETEECON', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 100 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DTECB2S2');

-- Plan 11, ficha 183, fila 232: Teoría del delito y tipos de responsabilidad social.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DETEDTRS', identificador_final = 'DETEDTRS', clave_movilidad = 'MEXUnADMSUPDCSyALDER04DETEDTRSOB08' WHERE id_plan = 11 AND id_programa = 183 AND BINARY cve_programa = 'DTDTRS' AND BINARY identificador_final = 'DTDTRS' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DETEDTRS' WHERE ((id = 216 AND BINARY clave_asig <=> 'DTDTRS'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DETEDTRS' WHERE ((id = 240 AND BINARY clave_asignatura <=> 'DTDTRS')) AND id_plan = 11 AND id_programa = 183;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DETEDTRS', SUBSTRING(clave_asig, 7)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 6, 'DETEDTRS') WHERE idplan = 11 AND idprograma = 183 AND BINARY clave_asig IN ('DTDTRS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DTDTRSB2S4', 'D-DTDTRSBS', 'DE-DTDTRSB2S4');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DETEDTRS', SUBSTRING(cve_evento_cap, 7)) WHERE id_programa = 183 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DTDTRSB2S4');

-- Plan 11, ficha 544, fila 235: Seminario de titulación 01.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DESTIT01', identificador_final = 'DESTIT01', clave_movilidad = 'MEXUnADMSUPDCSyALDER07DESTIT01OB10' WHERE id_plan = 11 AND id_programa = 544 AND BINARY cve_programa = 'DESTIT01' AND BINARY identificador_final = 'DESTIT01' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSyALDER07DESTIT01OB10';

-- Plan 11, ficha 138, fila 236: Sociología.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DESOCIOL', identificador_final = 'DESOCIOL', clave_movilidad = 'MEXUnADMSUPDCSyALDER03DESOCIOLOB08' WHERE id_plan = 11 AND id_programa = 138 AND BINARY cve_programa = 'DS' AND BINARY identificador_final = 'DS' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DESOCIOL' WHERE ((id = 120 AND BINARY clave_asig <=> 'DS'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DESOCIOL' WHERE ((id = 201 AND BINARY clave_asignatura <=> 'DS')) AND id_plan = 11 AND id_programa = 138;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DESOCIOL', SUBSTRING(clave_asig, 3)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 2, 'DESOCIOL') WHERE idplan = 11 AND idprograma = 138 AND BINARY clave_asig IN ('DS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DSB1S3', 'D-DSBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DESOCIOL', SUBSTRING(cve_evento_cap, 3)) WHERE id_programa = 138 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DSB1S3');

-- Plan 11, ficha 235, fila 237: Sistema penal acusatorio y oral.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DESIPAOR', identificador_final = 'DESIPAOR', clave_movilidad = 'MEXUnADMSUPDCSyALDER05DESIPAOROB08' WHERE id_plan = 11 AND id_programa = 235 AND BINARY cve_programa = 'DSPAO' AND BINARY identificador_final = 'DSPAO' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DESIPAOR' WHERE ((id = 279 AND BINARY clave_asig <=> 'DSPAO'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DESIPAOR' WHERE ((id = 288 AND BINARY clave_asignatura <=> 'DSPAO')) AND id_plan = 11 AND id_programa = 235;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DESIPAOR', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'DESIPAOR') WHERE idplan = 11 AND idprograma = 235 AND BINARY clave_asig IN ('DSPAO') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DSPAOBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DESIPAOR', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 235 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DSPAOB2S5');

-- Plan 11, ficha 233, fila 238: Propiedad industrial.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEPRINDU', identificador_final = 'DEPRINDU', clave_movilidad = 'MEXUnADMSUPDCSyALDER05DEPRINDUOB08' WHERE id_plan = 11 AND id_programa = 233 AND BINARY cve_programa = 'DPIL' AND BINARY identificador_final = 'DPIL' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DEPRINDU' WHERE ((id = 277 AND BINARY clave_asig <=> 'DPIL'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DEPRINDU' WHERE ((id = 286 AND BINARY clave_asignatura <=> 'DPIL')) AND id_plan = 11 AND id_programa = 233;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEPRINDU', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'DEPRINDU') WHERE idplan = 11 AND idprograma = 233 AND BINARY clave_asig IN ('DPIL') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DPILBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEPRINDU', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 233 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DPILB1S5');

-- Plan 11, ficha 234, fila 239: Mecanismos alternativos de resolución de conflictos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEMEARCO', identificador_final = 'DEMEARCO', clave_movilidad = 'MEXUnADMSUPDCSyALDER05DEMEARCOOB08' WHERE id_plan = 11 AND id_programa = 234 AND BINARY cve_programa = 'DMARC' AND BINARY identificador_final = 'DMARC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DEMEARCO' WHERE ((id = 278 AND BINARY clave_asig <=> 'DMARC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DEMEARCO' WHERE ((id = 287 AND BINARY clave_asignatura <=> 'DMARC')) AND id_plan = 11 AND id_programa = 234;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEMEARCO', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'DEMEARCO') WHERE idplan = 11 AND idprograma = 234 AND BINARY clave_asig IN ('DMARC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DMARCBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEMEARCO', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 234 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DMARCB1S5');

-- Plan 11, ficha 56, fila 240: Integridad en el servicio público.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEINSPUB', identificador_final = 'DEINSPUB', clave_movilidad = 'MEXUnADMSUPDCSyALDER01DEINSPUBOB08' WHERE id_plan = 11 AND id_programa = 56 AND BINARY cve_programa = 'DISP' AND BINARY identificador_final = 'DISP' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DEINSPUB' WHERE ((id = 24 AND BINARY clave_asig <=> 'DISP'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DEINSPUB' WHERE ((id = 136 AND BINARY clave_asignatura <=> 'DISP')) AND id_plan = 11 AND id_programa = 56;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEINSPUB', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'DEINSPUB') WHERE idplan = 11 AND idprograma = 56 AND BINARY clave_asig IN ('DISP', 'DISPB1S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DISPB1S1', 'D-DISPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEINSPUB', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 56 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DISPB1S1');

-- Plan 11, ficha 237, fila 241: Instrumentos y mecanismos de protección de los derechos humanos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEINMPDH', identificador_final = 'DEINMPDH', clave_movilidad = 'MEXUnADMSUPDCSyALDER05DEINMPDHOB08' WHERE id_plan = 11 AND id_programa = 237 AND BINARY cve_programa = 'DIMPDH' AND BINARY identificador_final = 'DIMPDH' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DEINMPDH' WHERE ((id = 281 AND BINARY clave_asig <=> 'DIMPDH'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DEINMPDH' WHERE ((id = 290 AND BINARY clave_asignatura <=> 'DIMPDH')) AND id_plan = 11 AND id_programa = 237;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEINMPDH', SUBSTRING(clave_asig, 7)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 6, 'DEINMPDH') WHERE idplan = 11 AND idprograma = 237 AND BINARY clave_asig IN ('DIMPDH') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DIMPDHBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEINMPDH', SUBSTRING(cve_evento_cap, 7)) WHERE id_programa = 237 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DIMPDHB2S5');

-- Plan 11, ficha 57, fila 242: Historia del Derecho en México.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEHIDMEX', identificador_final = 'DEHIDMEX', clave_movilidad = 'MEXUnADMSUPDCSyALDER01DEHIDMEXOB08' WHERE id_plan = 11 AND id_programa = 57 AND BINARY cve_programa = 'DHDM' AND BINARY identificador_final = 'DHDM' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DEHIDMEX' WHERE ((id = 25 AND BINARY clave_asig <=> 'DHDM'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DEHIDMEX' WHERE ((id = 137 AND BINARY clave_asignatura <=> 'DHDM')) AND id_plan = 11 AND id_programa = 57;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEHIDMEX', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'DEHIDMEX') WHERE idplan = 11 AND idprograma = 57 AND BINARY clave_asig IN ('DHDM', 'DHDMB1S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DHDMB1S1', 'D-DHDMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEHIDMEX', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 57 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DHDMB1S1');

-- Plan 11, ficha 85, fila 243: Garantías constitucionales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEGACONS', identificador_final = 'DEGACONS', clave_movilidad = 'MEXUnADMSUPDCSyALDER02DEGACONSOB08' WHERE id_plan = 11 AND id_programa = 85 AND BINARY cve_programa = 'DGC' AND BINARY identificador_final = 'DGC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DEGACONS' WHERE ((id = 76 AND BINARY clave_asig <=> 'DGC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DEGACONS' WHERE ((id = 158 AND BINARY clave_asignatura <=> 'DGC')) AND id_plan = 11 AND id_programa = 85;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEGACONS', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'DEGACONS') WHERE idplan = 11 AND idprograma = 85 AND BINARY clave_asig IN ('DGC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DGCB1S2', 'D-DGCBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEGACONS', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 85 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DGCB1S2');

-- Plan 11, ficha 60, fila 244: Filosofía del Derecho.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEFIDERE', identificador_final = 'DEFIDERE', clave_movilidad = 'MEXUnADMSUPDCSyALDER01DEFIDEREOB08' WHERE id_plan = 11 AND id_programa = 60 AND BINARY cve_programa = 'DFD' AND BINARY identificador_final = 'DFD' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DEFIDERE' WHERE ((id = 29 AND BINARY clave_asig <=> 'DFD'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DEFIDERE' WHERE ((id = 138 AND BINARY clave_asignatura <=> 'DFD')) AND id_plan = 11 AND id_programa = 60;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEFIDERE', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'DEFIDERE') WHERE idplan = 11 AND idprograma = 60 AND BINARY clave_asig IN ('DFD', 'DFDB2S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DFDB2S1', 'D-DFDBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEFIDERE', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 60 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DFDB2S1');

-- Plan 11, ficha 236, fila 245: Etapas del proceso y estrategia del litigio.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEETPELI', identificador_final = 'DEETPELI', clave_movilidad = 'MEXUnADMSUPDCSyALDER05DEETPELIOB08' WHERE id_plan = 11 AND id_programa = 236 AND BINARY cve_programa = 'DEPEL' AND BINARY identificador_final = 'DEPEL' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DEETPELI' WHERE ((id = 280 AND BINARY clave_asig <=> 'DEPEL'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DEETPELI' WHERE ((id = 289 AND BINARY clave_asignatura <=> 'DEPEL')) AND id_plan = 11 AND id_programa = 236;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEETPELI', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'DEETPELI') WHERE idplan = 11 AND idprograma = 236 AND BINARY clave_asig IN ('DEPEL') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DEPELBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEETPELI', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 236 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DEPELB2S5');

-- Plan 11, ficha 64, fila 246: Ética y Moral jurídica.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEETMJUR', identificador_final = 'DEETMJUR', clave_movilidad = 'MEXUnADMSUPDCSyALDER01DEETMJUROB08' WHERE id_plan = 11 AND id_programa = 64 AND BINARY cve_programa = 'DEMJ' AND BINARY identificador_final = 'DEMJ' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DEETMJUR' WHERE ((id = 30 AND BINARY clave_asig <=> 'DEMJ'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DEETMJUR' WHERE ((id = 139 AND BINARY clave_asignatura <=> 'DEMJ')) AND id_plan = 11 AND id_programa = 64;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEETMJUR', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'DEETMJUR') WHERE idplan = 11 AND idprograma = 64 AND BINARY clave_asig IN ('DEMJ', 'DEMJB2S1') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DEMJB2S1', 'D-DEMJBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEETMJUR', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 64 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DEMJB2S1');

-- Plan 11, ficha 140, fila 247: Economía.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEECONOM', identificador_final = 'DEECONOM', clave_movilidad = 'MEXUnADMSUPDCSyALDER03DEECONOMOB08' WHERE id_plan = 11 AND id_programa = 140 AND BINARY cve_programa = 'DE' AND BINARY identificador_final = 'DE' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DEECONOM' WHERE ((id = 125 AND BINARY clave_asig <=> 'DE'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DEECONOM' WHERE ((id = 203 AND BINARY clave_asignatura <=> 'DE')) AND id_plan = 11 AND id_programa = 140;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEECONOM', SUBSTRING(clave_asig, 3)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 2, 'DEECONOM') WHERE idplan = 11 AND idprograma = 140 AND BINARY clave_asig IN ('DE') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DEB2S3', 'D-DEBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEECONOM', SUBSTRING(cve_evento_cap, 3)) WHERE id_programa = 140 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DEB2S3');

-- Plan 11, ficha 91, fila 248: Derecho a la seguridad social.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEDESSOC', identificador_final = 'DEDESSOC', clave_movilidad = 'MEXUnADMSUPDCSyALDER02DEDESSOCOB08' WHERE id_plan = 11 AND id_programa = 91 AND BINARY cve_programa = 'DDSS' AND BINARY identificador_final = 'DDSS' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DEDESSOC' WHERE ((id = 77 AND BINARY clave_asig <=> 'DDSS'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DEDESSOC' WHERE ((id = 162 AND BINARY clave_asignatura <=> 'DDSS')) AND id_plan = 11 AND id_programa = 91;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEDESSOC', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'DEDESSOC') WHERE idplan = 11 AND idprograma = 91 AND BINARY clave_asig IN ('DDSS') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DDSSB1S2', 'D-DDSSBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEDESSOC', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 91 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DDSSB1S2');

-- Plan 11, ficha 462, fila 249: Derecho de la responsabilidad civil y daños.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEDERCDA', identificador_final = 'DEDERCDA', clave_movilidad = 'MEXUnADMSUPDCSyALDER06DEDERCDAOB08' WHERE id_plan = 11 AND id_programa = 462 AND BINARY cve_programa = 'DDRCD' AND BINARY identificador_final = 'DDRCD' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEDERCDA', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'DEDERCDA') WHERE idplan = 11 AND idprograma = 462 AND BINARY clave_asig IN ('DDRCD') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DDRCDBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEDERCDA', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 462 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DDRCDB1S6');

-- Plan 11, ficha 542, fila 250: Derecho de la propiedad y registro.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEDEPREG', identificador_final = 'DEDEPREG', clave_movilidad = 'MEXUnADMSUPDCSyALDER07DEDEPREGOB08' WHERE id_plan = 11 AND id_programa = 542 AND BINARY cve_programa = 'DEDEPREG' AND BINARY identificador_final = 'DEDEPREG' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSyALDER07DEDEPREGOB08';

-- Plan 11, ficha 102, fila 251: Derecho penal especial mexicano.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEDEPEME', identificador_final = 'DEDEPEME', clave_movilidad = 'MEXUnADMSUPDCSyALDER02DEDEPEMEOB08' WHERE id_plan = 11 AND id_programa = 102 AND BINARY cve_programa = 'DDPEM' AND BINARY identificador_final = 'DDPEM' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DEDEPEME' WHERE ((id = 80 AND BINARY clave_asig <=> 'DDPEM'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DEDEPEME' WHERE ((id = 170 AND BINARY clave_asignatura <=> 'DDPEM')) AND id_plan = 11 AND id_programa = 102;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEDEPEME', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'DEDEPEME') WHERE idplan = 11 AND idprograma = 102 AND BINARY clave_asig IN ('DDPEM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DDPEMB2S2', 'D-DDPEMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEDEPEME', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 102 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DDPEMB2S2');

-- Plan 11, ficha 543, fila 252: Derecho laboral y relaciones laborales.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEDELRLA', identificador_final = 'DEDELRLA', clave_movilidad = 'MEXUnADMSUPDCSyALDER07DEDELRLAOB08' WHERE id_plan = 11 AND id_programa = 543 AND BINARY cve_programa = 'DEDELRLA' AND BINARY identificador_final = 'DEDELRLA' AND BINARY clave_movilidad <=> 'MEXUnADMSUPDCSyALDER07DEDELRLAOB08';

-- Plan 11, ficha 463, fila 253: Derecho fiscal y tributario.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEDEFTRI', identificador_final = 'DEDEFTRI', clave_movilidad = 'MEXUnADMSUPDCSyALDER06DEDEFTRIOB08' WHERE id_plan = 11 AND id_programa = 463 AND BINARY cve_programa = 'DDFT' AND BINARY identificador_final = 'DDFT' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEDEFTRI', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'DEDEFTRI') WHERE idplan = 11 AND idprograma = 463 AND BINARY clave_asig IN ('DDFT') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DDFTBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEDEFTRI', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 463 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DDFTB1S6');

-- Plan 11, ficha 141, fila 254: Derecho financiero y bancario.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEDEFBAN', identificador_final = 'DEDEFBAN', clave_movilidad = 'MEXUnADMSUPDCSyALDER03DEDEFBANOB08' WHERE id_plan = 11 AND id_programa = 141 AND BINARY cve_programa = 'DDFB' AND BINARY identificador_final = 'DDFB' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DEDEFBAN' WHERE ((id = 126 AND BINARY clave_asig <=> 'DDFB'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DEDEFBAN' WHERE ((id = 204 AND BINARY clave_asignatura <=> 'DDFB')) AND id_plan = 11 AND id_programa = 141;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEDEFBAN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'DEDEFBAN') WHERE idplan = 11 AND idprograma = 141 AND BINARY clave_asig IN ('DDFB') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DDFBB2S3', 'D-DDFBBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEDEFBAN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 141 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DDFBB2S3');

-- Plan 11, ficha 464, fila 255: Derecho de la empresa y emprendimiento.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEDEEEMP', identificador_final = 'DEDEEEMP', clave_movilidad = 'MEXUnADMSUPDCSyALDER06DEDEEEMPOB08' WHERE id_plan = 11 AND id_programa = 464 AND BINARY cve_programa = 'DDEE' AND BINARY identificador_final = 'DDEE' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEDEEEMP', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'DEDEEEMP') WHERE idplan = 11 AND idprograma = 464 AND BINARY clave_asig IN ('DDEE') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DDEEBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEDEEEMP', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 464 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DDEEB2S6');

-- Plan 11, ficha 180, fila 256: Derechos de los contratos y obligaciones.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEDECOBL', identificador_final = 'DEDECOBL', clave_movilidad = 'MEXUnADMSUPDCSyALDER04DEDECOBLOB08' WHERE id_plan = 11 AND id_programa = 180 AND BINARY cve_programa = 'DDCO' AND BINARY identificador_final = 'DDCO' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DEDECOBL' WHERE ((id = 210 AND BINARY clave_asig <=> 'DDCO'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DEDECOBL' WHERE ((id = 237 AND BINARY clave_asignatura <=> 'DDCO')) AND id_plan = 11 AND id_programa = 180;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEDECOBL', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'DEDECOBL') WHERE idplan = 11 AND idprograma = 180 AND BINARY clave_asig IN ('DDCO') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DDCOB1S4', 'D-DDCOBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEDECOBL', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 180 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DDCOB1S4');

-- Plan 11, ficha 465, fila 257: Derechos de contratos mercantiles y títulos valores.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEDECMTV', identificador_final = 'DEDECMTV', clave_movilidad = 'MEXUnADMSUPDCSyALDER06DEDECMTVOB08' WHERE id_plan = 11 AND id_programa = 465 AND BINARY cve_programa = 'DDCMTV' AND BINARY identificador_final = 'DDCMTV' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEDECMTV', SUBSTRING(clave_asig, 7)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 6, 'DEDECMTV') WHERE idplan = 11 AND idprograma = 465 AND BINARY clave_asig IN ('DDCMTV') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DDCMTVBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEDECMTV', SUBSTRING(cve_evento_cap, 7)) WHERE id_programa = 465 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DDCMTVB2S6');

-- Plan 11, ficha 466, fila 258: Derecho de la contratación internacional.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEDECINT', identificador_final = 'DEDECINT', clave_movilidad = 'MEXUnADMSUPDCSyALDER06DEDECINTOB08' WHERE id_plan = 11 AND id_programa = 466 AND BINARY cve_programa = 'DDCI' AND BINARY identificador_final = 'DDCI' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEDECINT', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'DEDECINT') WHERE idplan = 11 AND idprograma = 466 AND BINARY clave_asig IN ('DDCI') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DDCIBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEDECINT', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 466 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DDCIB2S6');

-- Plan 11, ficha 232, fila 259: Derechos de autor.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEDEAUTO', identificador_final = 'DEDEAUTO', clave_movilidad = 'MEXUnADMSUPDCSyALDER05DEDEAUTOOB08' WHERE id_plan = 11 AND id_programa = 232 AND BINARY cve_programa = 'DDA' AND BINARY identificador_final = 'DDA' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DEDEAUTO' WHERE ((id = 276 AND BINARY clave_asig <=> 'DDA'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DEDEAUTO' WHERE ((id = 285 AND BINARY clave_asignatura <=> 'DDA')) AND id_plan = 11 AND id_programa = 232;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEDEAUTO', SUBSTRING(clave_asig, 4)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 3, 'DEDEAUTO') WHERE idplan = 11 AND idprograma = 232 AND BINARY clave_asig IN ('DDA') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DDABS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEDEAUTO', SUBSTRING(cve_evento_cap, 4)) WHERE id_programa = 232 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DDAB1S5');

-- Plan 11, ficha 461, fila 260: Derecho administrativo y control.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEDEACON', identificador_final = 'DEDEACON', clave_movilidad = 'MEXUnADMSUPDCSyALDER06DEDEACONOB08' WHERE id_plan = 11 AND id_programa = 461 AND BINARY cve_programa = 'DDAC' AND BINARY identificador_final = 'DDAC' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEDEACON', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'DEDEACON') WHERE idplan = 11 AND idprograma = 461 AND BINARY clave_asig IN ('DDAC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DDACBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEDEACON', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 461 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DDACB1S6');

-- Plan 11, ficha 181, fila 261: Bases de derecho internacional público.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEBADIPU', identificador_final = 'DEBADIPU', clave_movilidad = 'MEXUnADMSUPDCSyALDER04DEBADIPUOB08' WHERE id_plan = 11 AND id_programa = 181 AND BINARY cve_programa = 'DBDIP' AND BINARY identificador_final = 'DBDIP' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DEBADIPU' WHERE ((id = 211 AND BINARY clave_asig <=> 'DBDIP'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DEBADIPU' WHERE ((id = 238 AND BINARY clave_asignatura <=> 'DBDIP')) AND id_plan = 11 AND id_programa = 181;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEBADIPU', SUBSTRING(clave_asig, 6)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 5, 'DEBADIPU') WHERE idplan = 11 AND idprograma = 181 AND BINARY clave_asig IN ('DBDIP') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DBDIPB1S4', 'D-DBDIPBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEBADIPU', SUBSTRING(cve_evento_cap, 6)) WHERE id_programa = 181 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DBDIPB1S4');

-- Plan 11, ficha 182, fila 262: Antropología de la cultura en México.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'DEANCMEX', identificador_final = 'DEANCMEX', clave_movilidad = 'MEXUnADMSUPDCSyALDER04DEANCMEXOB08' WHERE id_plan = 11 AND id_programa = 182 AND BINARY cve_programa = 'DACM' AND BINARY identificador_final = 'DACM' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'DEANCMEX' WHERE ((id = 215 AND BINARY clave_asig <=> 'DACM'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'DEANCMEX' WHERE ((id = 239 AND BINARY clave_asignatura <=> 'DACM')) AND id_plan = 11 AND id_programa = 182;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('DEANCMEX', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'DEANCMEX') WHERE idplan = 11 AND idprograma = 182 AND BINARY clave_asig IN ('DACM') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DACMB2S4', 'D-DACMBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('DEANCMEX', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 182 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DACMB2S4');

-- Plan 11, ficha 158, fila 315: Bases de la investigación documental.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAIDOCUM', identificador_final = 'BAIDOCUM', clave_movilidad = 'MEXUnADMSUPDCSyALDER03BAIDOCUMOP06' WHERE id_plan = 11 AND id_programa = 158 AND BINARY cve_programa = 'DBID' AND BINARY identificador_final = 'DBID' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAIDOCUM' WHERE ((id = 122 AND BINARY clave_asig <=> 'DBID'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAIDOCUM' WHERE ((id = 221 AND BINARY clave_asignatura <=> 'DBID')) AND id_plan = 11 AND id_programa = 158;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAIDOCUM', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAIDOCUM') WHERE idplan = 11 AND idprograma = 158 AND BINARY clave_asig IN ('DBID') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DBIDB1S3', 'D-DBIDBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('BAIDOCUM', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 158 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DBIDB1S3');

-- Plan 11, ficha 440, fila 316: Bases de la investigación documental.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAIDOCUM', identificador_final = 'BAIDOCUM', clave_movilidad = 'MEXUnADMSUPDCSyALDER03BAIDOCUMOP06' WHERE id_plan = 11 AND id_programa = 440 AND BINARY cve_programa = 'DBID' AND BINARY identificador_final = 'DBID' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAIDOCUM' WHERE ((id = 127 AND BINARY clave_asig <=> 'DBID'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAIDOCUM' WHERE ((id = 491 AND BINARY clave_asignatura <=> 'DBID')) AND id_plan = 11 AND id_programa = 440;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAIDOCUM', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAIDOCUM') WHERE idplan = 11 AND idprograma = 440 AND BINARY clave_asig IN ('DBID') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DBIDBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('BAIDOCUM', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 440 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DBIDB2S3');

-- Plan 11, ficha 438, fila 327: Bases de la investigación en campo.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAICAMPO', identificador_final = 'BAICAMPO', clave_movilidad = 'MEXUnADMSUPDCSyALDER03BAICAMPOOP06' WHERE id_plan = 11 AND id_programa = 438 AND BINARY cve_programa = 'DBIC' AND BINARY identificador_final = 'DBIC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAICAMPO' WHERE ((id = 123 AND BINARY clave_asig <=> 'DBIC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAICAMPO' WHERE ((id = 489 AND BINARY clave_asignatura <=> 'DBIC')) AND id_plan = 11 AND id_programa = 438;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAICAMPO', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAICAMPO') WHERE idplan = 11 AND idprograma = 438 AND BINARY clave_asig IN ('DBIC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DBICBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('BAICAMPO', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 438 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DBICB1S3');

-- Plan 11, ficha 159, fila 328: Bases de la investigación en campo.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'BAICAMPO', identificador_final = 'BAICAMPO', clave_movilidad = 'MEXUnADMSUPDCSyALDER03BAICAMPOOP06' WHERE id_plan = 11 AND id_programa = 159 AND BINARY cve_programa = 'DBIC' AND BINARY identificador_final = 'DBIC' AND BINARY clave_movilidad <=> NULL;
UPDATE cat_nombres_planesyprogramas SET clave_asig = 'BAICAMPO' WHERE ((id = 128 AND BINARY clave_asig <=> 'DBIC'));
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'BAICAMPO' WHERE ((id = 222 AND BINARY clave_asignatura <=> 'DBIC')) AND id_plan = 11 AND id_programa = 159;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('BAICAMPO', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'BAICAMPO') WHERE idplan = 11 AND idprograma = 159 AND BINARY clave_asig IN ('DBIC') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DBICB2S3', 'D-DBICBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('BAICAMPO', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 159 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DBICB2S3');

-- Plan 11, ficha 211, fila 339: Antecedentes de los derechos humanos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'ANDHUMAN', identificador_final = 'ANDHUMAN', clave_movilidad = 'MEXUnADMSUPDCSyALDER02ANDHUMANOP06' WHERE id_plan = 11 AND id_programa = 211 AND BINARY cve_programa = 'DADH' AND BINARY identificador_final = 'DADH' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripcion_resumen SET clave_asignatura = 'ANDHUMAN' WHERE ((id = 267 AND BINARY clave_asignatura <=> 'DADH')) AND id_plan = 11 AND id_programa = 211;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('ANDHUMAN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'ANDHUMAN') WHERE idplan = 11 AND idprograma = 211 AND BINARY clave_asig IN ('DADH') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DADHBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('ANDHUMAN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 211 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DADHB1S2');

-- Plan 11, ficha 525, fila 340: Antecedentes de los derechos humanos.
UPDATE tbl_ficha_descriptiva_programa SET cve_programa = 'ANDHUMAN', identificador_final = 'ANDHUMAN', clave_movilidad = 'MEXUnADMSUPDCSyALDER02ANDHUMANOP06' WHERE id_plan = 11 AND id_programa = 525 AND BINARY cve_programa = 'DADH' AND BINARY identificador_final = 'DADH' AND BINARY clave_movilidad <=> NULL;
UPDATE tbl_inscripciones SET clave_asig = CONCAT('ANDHUMAN', SUBSTRING(clave_asig, 5)), groupbase = INSERT(groupbase, LOCATE('-', groupbase) + 1, 4, 'ANDHUMAN') WHERE idplan = 11 AND idprograma = 525 AND BINARY clave_asig IN ('DADH') AND BINARY SUBSTRING_INDEX(groupbase, '-', 2) IN ('D-DADHBS');
UPDATE tbl_eventos SET cve_evento_cap = CONCAT('ANDHUMAN', SUBSTRING(cve_evento_cap, 5)) WHERE id_programa = 525 AND BINARY SUBSTRING_INDEX(cve_evento_cap, '-', 1) IN ('DADHB2S2');

INSERT INTO pe2024_validacion (etapa)
SELECT 'ERROR: claves finales pendientes'
WHERE EXISTS (
    SELECT 1 FROM pe2024_claves_esperadas m
    JOIN tbl_ficha_descriptiva_programa f
      ON f.id_programa = m.id_programa AND f.id_plan = m.id_plan
    WHERE NOT (BINARY f.cve_programa <=> BINARY m.nueva)
       OR NOT (BINARY f.identificador_final <=> BINARY m.nueva)
       OR NOT (BINARY f.clave_movilidad <=> BINARY m.movilidad)
);

INSERT INTO pe2024_validacion (etapa)
SELECT 'ERROR: inscripciones con claves pendientes'
WHERE EXISTS (
    SELECT 1 FROM pe2024_claves_esperadas m
    JOIN tbl_inscripciones i ON i.idplan = m.id_plan AND i.idprograma = m.id_programa
    WHERE CONVERT(i.clave_asig USING utf8mb4) COLLATE utf8mb4_bin NOT REGEXP CONCAT('^', m.nueva, '(B[12][ST][1-8])?$')
       OR CONVERT(i.groupbase USING utf8mb4) COLLATE utf8mb4_bin NOT REGEXP CONCAT('^[A-Z]+-', m.nueva, '(B[12][ST][1-8]|BS)?-')
);

INSERT INTO pe2024_validacion (etapa)
SELECT 'ERROR: eventos con claves pendientes'
WHERE EXISTS (
    SELECT 1 FROM pe2024_claves_esperadas m
    JOIN tbl_eventos e ON e.id_programa = m.id_programa
    WHERE e.cve_evento_cap IS NULL OR CONVERT(e.cve_evento_cap USING utf8mb4) COLLATE utf8mb4_bin NOT REGEXP CONCAT('^', m.nueva, '(B[12]S[1-8])?-')
);

COMMIT;
SELECT COUNT(*) AS fichas_verificadas FROM pe2024_claves_esperadas;
DROP TEMPORARY TABLE pe2024_validacion, pe2024_claves_esperadas;
SET SESSION optimizer_switch = @pe2024_optimizer_switch;
