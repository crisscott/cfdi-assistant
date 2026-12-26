# Quickstart: Revisión del mes

Requiere Java 25. Los casos usan solo comprobantes ficticios.

1. `./mvnw verify` termina bien, con las pruebas anteriores sin cambios.
2. `java -jar cfdi-cli/target/cfdi-*.jar month <carpeta> --month 2026-11` sobre la carpeta de ejemplo muestra una factura con saldo de 660.00 y sale con 0.
3. Sobre la carpeta con una parcialidad alterada, muestra `MES-002` y sale con 1.
4. Con una carpeta vacía, explica el problema y sale con 2.
5. `review_month` con la misma carpeta entrega los mismos pendientes y hallazgos que `--format json`.
6. Una carpeta generada con 1,000 comprobantes se revisa en menos de 1 minuto.
