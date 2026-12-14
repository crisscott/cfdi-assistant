# Quickstart: terceros, partes y pedimentos

```bash
./mvnw -pl cfdi-core test -Dtest=FixturesTest -Dcfdi.fixtures.write=true
./mvnw verify
java -jar "$(ls -t cfdi-cli/target/cfdi-[0-9]*.jar | head -1)" validate \
  cfdi-core/src/test/resources/dev/crisscott/cfdi/fixtures/cfdi/aduana-003/patente.xml --no-ai
```

Esperado: `INVÁLIDO` con solo `ADUANA-003`; `valid/conceptos-detalle.xml` da `VÁLIDO`.
