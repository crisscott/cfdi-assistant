# Quickstart: colonia y código postal

```bash
./mvnw -pl cfdi-core test -Dtest=FixturesTest -Dcfdi.fixtures.write=true
./mvnw verify
F=cfdi-core/src/test/resources/dev/crisscott/cfdi/fixtures/cfdi
J="$(ls -t cfdi-cli/target/cfdi-[0-9]*.jar | head -1)"
java -jar "$J" validate $F/valid/comercio-exterior.xml --no-ai     # VÁLIDO
java -jar "$J" validate $F/cce-035/codigo-postal.xml --no-ai       # INVÁLIDO con CCE-035
java -jar "$J" validate $F/ccp-061/colonia.xml --no-ai             # INVÁLIDO con CCP-061
```
