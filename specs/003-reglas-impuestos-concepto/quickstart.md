# Quickstart: validar las reglas de los impuestos por concepto

## Requisitos

- Java 25 y el wrapper de Maven del repo.

## Pruebas

```bash
./mvnw -pl cfdi-core test -Dtest='TaxRulesTest,CfdiValidatorTest,MessagesTest,FixturesTest'
./mvnw verify
```

Resultado esperado: todo en verde. `CfdiValidatorTest` comprueba que cada fixture produce
exactamente sus códigos y que todos los `FindingCode` tienen un fixture. `TaxRulesTest` cubre
cada fila de [data-model.md](data-model.md) y las condiciones de omisión.

## Regenerar fixtures

```bash
./mvnw -pl cfdi-core test -Dtest=FixturesTest -Dcfdi.fixtures.write=true
```

## Prueba manual con la CLI

```bash
./mvnw -q -pl cfdi-cli -am package -DskipTests
java -jar "$(ls -t cfdi-cli/target/cfdi-[0-9]*.jar | head -1)" validate \
  cfdi-core/src/test/resources/dev/crisscott/cfdi/fixtures/cfdi/imp-008/objeto-imp.xml --no-ai
```

Resultado esperado: `INVÁLIDO`, un solo hallazgo `IMP-008` con referencia a la Matriz de errores
(`CFDI40172`) y código de salida `1`. Con `imp-015/tasa.xml` aparece solo `IMP-015` con los
valores admitidos de IVA.

## Revisar el catálogo

Las 19 filas de `Catalogs` deben coincidir con la hoja `c_TasaOCuota` de
`docs/anexo20/original/catCFDI_V_4_20261204.xls` (ver `docs/anexo20/README.md` para leerla con
`xlrd`).
