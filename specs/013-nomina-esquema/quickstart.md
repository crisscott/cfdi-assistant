# Quickstart: complemento de nómina

```bash
./mvnw -pl cfdi-core test -Dtest=FixturesTest -Dcfdi.fixtures.write=true
./mvnw verify
F=cfdi-core/src/test/resources/dev/crisscott/cfdi/fixtures/cfdi
J="$(ls -t cfdi-cli/target/cfdi-[0-9]*.jar | head -1)"
java -jar "$J" validate $F/valid/nomina.xml --no-ai              # VÁLIDO
java -jar "$J" validate $F/nom-009/valor-unitario.xml --no-ai    # INVÁLIDO con NOM-009
```
