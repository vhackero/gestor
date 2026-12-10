# Rollback de R102: motor historico

R102 elimina tablas del motor historico. No hay rollback SQL automatico porque restaurar datos sin un respaldo verificado puede ocultar perdida de evidencia.

1. Detener el despliegue de la aplicacion que contiene el retiro.
2. Restaurar exclusivamente las 18 tablas retiradas desde un respaldo consistente tomado antes de R102, conservando sus claves foraneas y catalogos.
3. Restaurar el artefacto de aplicacion anterior a R102.
4. Verificar con `information_schema.tables` que las 18 tablas historicas y las cuatro tablas `tbl_evaluacion_curricular_v2*` existan.
5. Ejecutar la consulta de integridad de claves foraneas y una consulta funcional de lectura del Hub anterior.

La trazabilidad RN 9.5 no se revierte ni se elimina: `tbl_evaluacion_curricular_v2`, `_ud_v2`, `_regla_v2` y `_excepcion_v2` son independientes del motor historico.
