# Quickstart: tipo de comprobante y moneda

```bash
./mvnw -pl cfdi-core test -Dtest=FixturesTest -Dcfdi.fixtures.write=true
./mvnw verify
java -jar "$(ls -t cfdi-cli/target/cfdi-[0-9]*.jar | head -1)" validate \
  cfdi-core/src/test/resources/dev/crisscott/cfdi/fixtures/cfdi/tipo-001/forma-pago.xml --no-ai
```

Esperado: `INVÁLIDO` con solo `TIPO-001`; `valid/traslado.xml` da `VÁLIDO`.
