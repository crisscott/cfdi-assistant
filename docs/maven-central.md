# Publicar cfdi-core en Maven Central

`cfdi-core` se publica como `dev.crisscott.cfdi:cfdi-core`, junto con su POM padre (`cfdi-assistant`). La CLI y el servidor MCP se siguen descargando de las releases de GitHub.

**Una versión publicada en Maven Central [no se puede borrar ni cambiar](https://central.sonatype.org/publish/requirements/immutability/).** Por eso el flujo sube el paquete y se detiene: solo se publica cuando el dueño del proyecto presiona **Publish**.

## Configuración, una sola vez

### 1. Cuenta y dominio

1. Entra a [central.sonatype.com](https://central.sonatype.com) y crea la cuenta (se puede con GitHub).
2. En **View Namespaces**, agrega `dev.crisscott`. El portal da una clave de verificación.
3. En el DNS de `crisscott.dev`, agrega un registro **TXT** en la raíz del dominio con esa clave.
4. Comprueba que ya se ve con `dig +short TXT crisscott.dev` y hasta entonces presiona **Verify Namespace** y **Confirm**. Si lo haces antes, la respuesta vacía [queda en caché](https://central.sonatype.org/register/namespace/) y la verificación tarda más.

Verificar `dev.crisscott` cubre también `dev.crisscott.cfdi`.

### 2. Llave de firma

El nombre y el correo de la llave quedan públicos. Usa el correo `noreply` de GitHub (en [Settings → Emails](https://github.com/settings/emails)), no el personal.

```sh
gpg --quick-generate-key "Cristopher Scott <tu-correo-noreply-de-github>" rsa4096 sign 2y
gpg --list-keys                                              # copia el identificador largo
gpg --keyserver keyserver.ubuntu.com --send-keys <ID>        # publica la llave pública
```

Guarda una copia de la llave privada y su contraseña en tu gestor de contraseñas. La llave vence en dos años; se puede [extender](https://central.sonatype.org/publish/requirements/gpg/).

### 3. Secretos del repo

Genera un *user token* en tu cuenta de central.sonatype.com. Da un usuario y una contraseña distintos de los de tu cuenta. Los comandos sin tubería piden el valor sin mostrarlo:

```sh
gpg --armor --export-secret-keys <ID> | gh secret set MAVEN_GPG_KEY --repo crisscott/cfdi-assistant
gh secret set MAVEN_GPG_PASSPHRASE --repo crisscott/cfdi-assistant
gh secret set CENTRAL_USERNAME --repo crisscott/cfdi-assistant
gh secret set CENTRAL_PASSWORD --repo crisscott/cfdi-assistant
```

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
