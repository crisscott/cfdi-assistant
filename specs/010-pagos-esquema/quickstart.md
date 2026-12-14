# Quickstart: esquema de pagos y comprobante de pago

```bash
./mvnw -pl cfdi-core test -Dtest=FixturesTest -Dcfdi.fixtures.write=true
./mvnw verify
F=cfdi-core/src/test/resources/dev/crisscott/cfdi/fixtures/cfdi
J="$(ls -t cfdi-cli/target/cfdi-[0-9]*.jar | head -1)"
java -jar "$J" validate $F/valid/pago.xml --no-ai            # VÁLIDO (0 errores, 0 avisos)
java -jar "$J" validate $F/xsd-003/pago-sin-fecha.xml --no-ai  # INVÁLIDO con XSD-003
```
