# Quickstart: ubicaciones de Carta Porte

```bash
./mvnw -pl cfdi-core test -Dtest=FixturesTest -Dcfdi.fixtures.write=true
./mvnw verify
F=cfdi-core/src/test/resources/dev/crisscott/cfdi/fixtures/cfdi
J="$(ls -t cfdi-cli/target/cfdi-[0-9]*.jar | head -1)"
java -jar "$J" validate $F/valid/carta-porte.xml --no-ai             # VÁLIDO
java -jar "$J" validate $F/ccp-016/sin-origen.xml --no-ai            # INVÁLIDO con CCP-016
```
