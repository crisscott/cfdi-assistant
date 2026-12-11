# Quickstart: validar los límites de los impuestos por concepto

## Requisitos

- Java 25 y el wrapper de Maven del repo.

## Pruebas

```bash
./mvnw -pl cfdi-core test -Dtest='AmountRulesTest,CfdiValidatorTest,MessagesTest,FixturesTest'
./mvnw verify
```

Resultado esperado: todo en verde. `CfdiValidatorTest` comprueba que cada fixture produce
exactamente sus códigos y que todos los `FindingCode` tienen un fixture. `AmountRulesTest` cubre
los bordes (límite inferior, superior y un centavo fuera) y el ejemplo del Anexo 20.

## Regenerar fixtures

```bash
./mvnw -pl cfdi-core test -Dtest=FixturesTest -Dcfdi.fixtures.write=true
```

## Prueba manual con la CLI

```bash
./mvnw -q -pl cfdi-cli -am package -DskipTests
java -jar cfdi-cli/target/cfdi-[0-9]*.jar validate \
  cfdi-core/src/test/resources/dev/crisscott/cfdi/fixtures/cfdi/imp-005/traslado.xml --no-ai
```

Resultado esperado: `INVÁLIDO`, un solo hallazgo `IMP-005` con esperado `159.99 – 160.01`,
encontrado `160.02`, referencia al Anexo 20 y código de salida `1`. Con `imp-006/retencion.xml`
aparece solo `IMP-006` (`99.99 – 100.01`, encontrado `100.02`).

Los fixtures y los valores están en [research.md](research.md) §6 y las condiciones en
[data-model.md](data-model.md).
