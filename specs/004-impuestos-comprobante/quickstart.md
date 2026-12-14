# Quickstart: impuestos del comprobante

```bash
./mvnw -pl cfdi-core test -Dtest='TaxRulesTest,AmountRulesTest,CfdiValidatorTest,MessagesTest'
./mvnw verify
```

Regenerar fixtures:

```bash
./mvnw -pl cfdi-core test -Dtest=FixturesTest -Dcfdi.fixtures.write=true
```

Prueba manual:

```bash
./mvnw -q -pl cfdi-cli -am package -DskipTests
java -jar "$(ls -t cfdi-cli/target/cfdi-[0-9]*.jar | head -1)" validate \
  cfdi-core/src/test/resources/dev/crisscott/cfdi/fixtures/cfdi/imp-021/traslado-repetido.xml --no-ai
```

Resultado esperado: `INVÁLIDO`, solo `IMP-021` con referencia a `CFDI40218`, salida `1`.
