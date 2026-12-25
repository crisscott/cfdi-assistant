# Publicar cfdi-core en Maven Central

`cfdi-core` se publica como `dev.crisscott.cfdi:cfdi-core`, junto con su POM padre (`cfdi-assistant`). La CLI y el servidor MCP se siguen descargando de las releases de GitHub.

**Una versión publicada en Maven Central [no se puede borrar ni cambiar](https://central.sonatype.org/publish/requirements/immutability/).** Por eso el flujo sube el paquete y se detiene: solo se publica cuando el dueño del proyecto presiona **Publish**.

## Configuración, una sola vez

### 1. Cuenta y dominio

1. Entra a [central.sonatype.com](https://central.sonatype.com) y crea la cuenta (se puede con GitHub).
2. En **View Namespaces**, agrega `dev.crisscott`. El portal da una clave de verificación.
3. En el DNS de `crisscott.dev`, agrega un registro **TXT** en la raíz del dominio con esa clave.
4. Comprueba que ya se ve con `nslookup -type=TXT crisscott.dev` y hasta entonces presiona **Verify Namespace** y **Confirm**. Si lo haces antes, la respuesta vacía [queda en caché](https://central.sonatype.org/register/namespace/) y la verificación tarda más.

Verificar `dev.crisscott` cubre también `dev.crisscott.cfdi`.

### 2. Llave de firma

El nombre y el correo de la llave quedan públicos. Usa el correo `noreply` de GitHub (en [Settings → Emails](https://github.com/settings/emails)), no el personal.

En Windows, corre estos comandos en **Git Bash**, que ya trae `gpg`:

```sh
gpg --quick-generate-key "Cristopher Scott <tu-correo-noreply-de-github>" rsa4096 sign 2y
gpg --list-keys                      # copia el identificador de 40 caracteres
gpg --armor --export <ID>            # la llave pública
```

Copia la llave pública completa, con las líneas `BEGIN` y `END`, y pégala en **Submit Key** de [keyserver.ubuntu.com](https://keyserver.ubuntu.com). Equivale a `gpg --keyserver keyserver.ubuntu.com --send-keys <ID>`.

Guarda una copia de la llave privada y su contraseña en tu gestor de contraseñas. La llave vence en dos años; se puede [extender](https://central.sonatype.org/publish/requirements/gpg/).

### 3. Secretos del repo

1. Entra a [central.sonatype.com/usertoken](https://central.sonatype.com/usertoken) y presiona **Generate User Token**. Da un usuario y una contraseña distintos de los de tu cuenta, y [solo se muestran una vez](https://central.sonatype.org/publish/generate-portal-token/). El token vence en la fecha que elijas: hay que renovarlo antes.
2. Copia la llave privada sin mostrarla: `gpg --armor --export-secret-keys <ID> | clip` en Windows, o `| pbcopy` en Mac.
3. Crea cada secreto en [Settings → Secrets and variables → Actions](https://github.com/crisscott/cfdi-assistant/settings/secrets/actions):

| Secreto | Valor |
|---|---|
| `MAVEN_GPG_KEY` | La llave privada completa, con las líneas `BEGIN` y `END` |
| `MAVEN_GPG_PASSPHRASE` | La contraseña de la llave |
| `CENTRAL_USERNAME` | El usuario del token |
| `CENTRAL_PASSWORD` | La contraseña del token |

Mientras falte alguno, la release sale igual que siempre y el job `maven-central` solo avisa.

## En cada release

1. Crea el tag `vX.Y.Z` como siempre. Los `rc` no se suben a Maven Central.
2. El job `maven-central` arma el paquete, lo firma, lo sube y espera la revisión automática del portal. Si algo falta, el job falla y no se publica nada.
3. Entra a [Deployments](https://central.sonatype.com/publishing/deployments). **Publish** lo publica para siempre; **Drop** lo descarta.

## Probar sin publicar

```sh
scripts/test-central-bundle.sh
```

Arma el mismo paquete con una llave desechable, revisa archivos, firmas, sumas y datos del POM, y lo usa desde un proyecto aparte (`scripts/central-consumer/`). Corre en cada PR y no necesita cuenta.
