# Casos runtime Bloque 8

RN: `RN-PE2024-2027-act-20261119`. Cada ejecución es de consulta en sombra. Los alias de cuenta se resuelven únicamente mediante variables de entorno; este archivo no contiene matrículas, nombres ni identificadores internos.

Los valores exactos por UD se declaran para cada alias en `validacion_runtime/valores-esperados-bloque8.json`, fuera del WAR. El script rechaza una ejecución cuyo alias no tenga ese contrato completo.

| Caso | Gemelo | Alias de cuenta | Escenario | Fuente ausente | Pantallas | Valores esperados por UD |
|---|---|---|---|---|---|---|
| B8-C1-P | B8-C1-N | `B8_C1_P` / `B8_C1_N` | C1 excepción | Excepción institucional | Las cuatro | Decisión, motivos, oportunidades, recursamientos y 8.1 en JSON |
| B8-C2-P | B8-C2-N | `B8_C2_P` / `B8_C2_N` | C2 convocatoria | Convocatoria/resolución | Las cuatro | Decisión, motivos y aviso en JSON |
| B8-G3-P | B8-G3-N | `B8_G3_P` / `B8_G3_N` | G3 calendario B2 | Calendario confirmado | Simulador | Avisos y decisión por UD en JSON |
| B8-Q3-P | B8-Q3-N | `B8_Q3_P` / `B8_Q3_N` | Q3 cierre de acta | Cierre de bloque | Las cuatro | Estado 8.1 y oportunidades en JSON |
| B8-Q12-P | B8-Q12-N | `B8_Q12_P` / `B8_Q12_N` | Q12 sustitución formal | Relación de sustitución | Las cuatro | Adeudo, oportunidades y motivos en JSON |
| B8-Q12-TERCERA | B8-Q12-TERCERA-N | `B8_Q12_TERCERA` / `B8_Q12_TERCERA_N` | Q12 tercera sustitución | Relación de sustitución | Las cuatro | `LIMITE_SUSTITUCIONES` y decisión en JSON |
| B8-Q10-P | B8-Q10-N | `B8_Q10_P` / `B8_Q10_N` | Q10 medida administrativa | Vigencia/alcance | Las cuatro | Decisión y motivo en JSON |
| B8-GLPI-P | B8-GLPI-N | `B8_GLPI_P` / `B8_GLPI_N` | 6.1.6 GLPi | Referencia GLPi | Asistente y Virtual | Aviso y trazabilidad en JSON |
| B8-91-P | B8-91-N | `B8_91_P` / `B8_91_N` | 9.1 extemporánea | Registro de Inscripción | Simulador | Decisión y motivo en JSON |
| B8-PE2027-P | B8-PE2027-N | `B8_PE2027_P` / `B8_PE2027_N` | Mapa PE2027 | Mapa/seriación PE2027 | Las cuatro | Decisión y 8.1 por UD en JSON |
| B8-G1-P | B8-G1-N | `B8_G1_P` / `B8_G1_N` | G1 acta abierta | Estado de acta | Las cuatro | `EN_CURSO`, supuestos G1 y 8.1 en JSON |

## Variables requeridas

```text
BASE_URL=https://ambiente-autorizado
CASOS_BLOQUE8=B8-C1-P,B8-C1-N
B8_C1_P_USUARIO=<cuenta autorizada>
B8_C1_P_CONTRASENA=<secreto de sesión>
B8_C1_N_USUARIO=<cuenta autorizada>
B8_C1_N_CONTRASENA=<secreto de sesión>
V2_ESCENARIOS_PRUEBA_HABILITADOS=true
V2_ESCENARIOS_PRUEBA_PERSONAS=<ids internos autorizados, sólo en JVM>
V2_ESCENARIOS_PRUEBA_ARCHIVO=/ruta/externa/escenarios-v2.json
```

No se agregan credenciales, identificadores internos ni el JSON externo al repositorio o al WAR.
