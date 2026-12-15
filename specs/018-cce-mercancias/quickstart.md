# Quickstart: mercancías del complemento de comercio exterior

```bash
./mvnw -pl cfdi-core test -Dtest=FixturesTest -Dcfdi.fixtures.write=true
./mvnw verify
F=cfdi-core/src/test/resources/dev/crisscott/cfdi/fixtures/cfdi
J="$(ls -t cfdi-cli/target/cfdi-[0-9]*.jar | head -1)"
java -jar "$J" validate $F/valid/comercio-exterior.xml --no-ai             # VÁLIDO
java -jar "$J" validate $F/cce-028/valor-dolares-importe.xml --no-ai       # INVÁLIDO con CCE-028
```
