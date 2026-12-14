# Quickstart: descuentos y ValorUnitario

```bash
./mvnw -pl cfdi-core test -Dtest=FixturesTest -Dcfdi.fixtures.write=true
./mvnw verify
java -jar "$(ls -t cfdi-cli/target/cfdi-[0-9]*.jar | head -1)" validate \
  cfdi-core/src/test/resources/dev/crisscott/cfdi/fixtures/cfdi/total-008/descuento-mayor-importe.xml --no-ai
```

Esperado: `INVÁLIDO` con solo `TOTAL-008`.
