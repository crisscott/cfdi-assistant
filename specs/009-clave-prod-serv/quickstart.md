# Quickstart: reglas por ClaveProdServ

```bash
./mvnw -pl cfdi-core test -Dtest=FixturesTest -Dcfdi.fixtures.write=true
./mvnw verify
java -jar "$(ls -t cfdi-cli/target/cfdi-[0-9]*.jar | head -1)" validate \
  cfdi-core/src/test/resources/dev/crisscott/cfdi/fixtures/cfdi/prod-002/sin-hidrocarburos.xml --no-ai
```

Esperado: `INVÁLIDO` con solo `PROD-002`.
