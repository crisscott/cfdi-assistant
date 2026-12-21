# Quickstart: validar el paquete

1. `./mvnw -B verify`.
2. `scripts/build-mcpb.sh cfdi-mcp/target/cfdi-mcp-server-<versión>.jar <versión>`.
3. `scripts/mcpb-smoke.py <paquete.mcpb> <factura.xml> <código|VALID>`: desempaca, arranca con el
   comando del manifiesto y comprueba veredicto y salida limpia, con la key vacía y sin sustituir.
4. Con `CFDI_FOLDER` apuntando a una carpeta de prueba: `list_cfdi_files` enumera sus XML y
   `validate_cfdi` con `name` da el mismo reporte que con `path`; `name: "../x.xml"` falla.
5. A mano, en una Mac y una Windows sin Java: abrir el paquete descargado, instalarlo y validar.
