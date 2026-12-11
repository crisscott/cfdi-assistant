# Quickstart: validar las reglas del comprobante global

## Requisitos

- Java 25 y el wrapper de Maven del repo.

## Pruebas

```bash
./mvnw -pl cfdi-core test -Dtest='GlobalRulesTest,CfdiValidatorTest,MessagesTest,FixturesTest'
./mvnw verify
```

Resultado esperado: todo en verde. `CfdiValidatorTest` comprueba que cada fixture produce
exactamente sus códigos y que todos los `FindingCode` tienen un fixture.

## Regenerar fixtures

Si cambia un generador, reescribe los XML:

```bash
./mvnw -pl cfdi-core test -Dtest=FixturesTest -Dcfdi.fixtures.write=true
```

## Prueba manual con la CLI

```bash
./mvnw -q -pl cfdi-cli -am package -DskipTests
java -jar cfdi-cli/target/cfdi-[0-9]*.jar validate \
  cfdi-core/src/test/resources/dev/crisscott/cfdi/fixtures/cfdi/global-001/sin-nodo.xml --no-ai
```

Resultado esperado: `INVÁLIDO`, un hallazgo `GLOBAL-001` con referencia al Anexo 20 y código de
salida `1`. Con `valid/global.xml` el resultado es `VÁLIDO` y código `0`.

Los demás casos están en la tabla de fixtures de [research.md](research.md) §4 y las condiciones
en [data-model.md](data-model.md).
