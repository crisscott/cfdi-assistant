# Fixtures

CFDIs ficticios para pruebas. **Ningún dato es real.**

- `csd/`: CSD de prueba que publica el SAT (contribuyente ficticio EKU9003173C9). Origen y SHA-256 en `NOTICE`.
- `cfdi/`: XML generados y firmados por el código de `src/test/java/dev/crisscott/cfdi/fixtures/`:
  - `Cfdis` arma los documentos (emisor EKU9003173C9 y receptor URE180429TM6, RFC de prueba del SAT);
  - `Fixture` lista cada archivo y cómo se genera;
  - `FixturesTest` comprueba que los archivos coinciden con el generador.

Para regenerarlos después de cambiar el generador, corre dos veces (la primera escribe y la segunda comprueba):

```sh
./mvnw -pl cfdi-core test -Dcfdi.fixtures.write=true
```

Cada código de hallazgo nuevo agrega aquí al menos un fixture que lo provoca.
