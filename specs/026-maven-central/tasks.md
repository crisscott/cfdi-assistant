# Tasks: cfdi-core en Maven Central

**Input**: [spec.md](spec.md), [plan.md](plan.md)

## Preparación

- [x] T001 Datos del proyecto (`developers`, `scm`) y perfil `maven-central` en `pom.xml`
- [x] T002 Fuentes, documentación, `LICENSE` y `NOTICE` en `cfdi-core/pom.xml`, sin el `test-jar`

## US1 - Usar el validador en otro proyecto

- [x] T003 `scripts/check-central-bundle.py`: archivos, firmas, sumas, POM y contenido del jar
- [x] T004 `scripts/central-consumer/`: valida una factura correcta y una con error
- [x] T005 `scripts/test-central-bundle.sh` y su job en `ci.yml`

## US2 - Publicar sin arriesgar una versión equivocada

- [x] T006 Job `maven-central` en `release.yml`: sin `rc`, sin publicar y con aviso si faltan secretos
- [x] T007 `docs/maven-central.md` con los pasos del dueño

## Cierre

- [x] T008 `./mvnw verify` y revisión del diff
- [x] T009 CI en verde en el PR (`paquete-macos` se canceló por falta de runner)
- [x] T010 (dueño) Cuenta, dominio, llave y secretos
- [x] T011 (dueño) Publicar la primera versión desde el portal, con la release v0.11.0
- [x] T012 Después de T011: "Usar como librería" en el README, en español e inglés
