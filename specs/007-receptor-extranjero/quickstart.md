# Quickstart: receptor extranjero y comercio exterior

```bash
./mvnw -pl cfdi-core test -Dtest=FixturesTest -Dcfdi.fixtures.write=true
./mvnw verify
java -jar "$(ls -t cfdi-cli/target/cfdi-[0-9]*.jar | head -1)" validate \
  cfdi-core/src/test/resources/dev/crisscott/cfdi/fixtures/cfdi/ext-001/residencia-nacional.xml --no-ai
```

Esperado: `INVÁLIDO` con solo `EXT-001`; `valid/extranjero.xml` da `VÁLIDO`.
