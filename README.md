# Echo Overlay

Un puntito flotante con menú de apps para el **Amazon Echo Show 5 (2ª generación, `cronos`)** desbloqueado con Fire OS original. No sustituye el inicio de Amazon ni compite con Alexa: el punto vive encima de la pantalla ambient y al tocarlo abre un menú para lanzar apps instaladas por sideload (Downloader, Silk, Spotify web, YouTube, Ajustes…) que Fire OS no deja abrir de ninguna otra forma.

Probado en un Echo Show 5 2ª gen (modelo C76N8S, Fire OS 6 / Android 7.1, 960×480, 1 GB RAM) desbloqueado con [amonet-cronos](https://xdaforums.com/t/unlock-root-twrp-unbrick-amazon-echo-show-5-2nd-gen-2021-cronos.4772596) + `boot-root.zip`, conservando Alexa. El punto sobrevive al reinicio.

## Por qué existe

En Fire OS original no hay cajón de apps: lo que instalas por ADB (Downloader, por ejemplo) queda instalado pero imposible de abrir desde pantalla. Los launchers de terceros o crashean (KISS al buscar / bajar notificaciones, con caída de SystemUI) o dejan la pantalla en negro al pelear con el home de Amazon (Paladin). Echo Overlay sortea eso: es un overlay (`SYSTEM_ALERT_WINDOW`), no un launcher.

## Funciones (v1.7)

- **Puntito flotante arrastrable** que guarda su posición y se desvanece a casi transparente tras unos segundos de inactividad; un toque lo despierta.
- **Menú de apps**: favoritos arriba + «Todas las apps» con todo lo lanzable. Las apps nuevas instaladas aparecen solas (el menú se reconstruye al abrirlo y escucha `PACKAGE_ADDED/REMOVED/REPLACED`).
- **Favoritos elegibles**: pulsación larga en una app la añade a favoritos ★; pulsación larga en un favorito lo quita. Persistente.
- **Reordenar**: botones ↑ / ↓ en favoritos y en «Todas las apps», con orden guardado.
- **Ajustes persistentes** en la app: tamaño del punto (24–96 px, defecto 32), transparencia en reposo (0–100 % visible, defecto 15 %), tiempo para desvanecer (1–15 s, defecto 3 s) y color (cian, verde, ámbar, rosa, blanco, violeta).
- **Lanzamiento especial** para paquetes sin actividad LAUNCHER en Fire OS:
  - *Alexa inicio* → `com.amazon.paladin/.app.MMLauncherActivity` (respaldo: intent HOME).
  - *Ajustes* → `com.android.settings/.Settings`.
  - *YouTube* → intent VIEW a `com.amazon.alexa.youtube.app`, respaldo Silk web.
  - *Spotify* → si la app no está instalada (en cronos solo existe el servicio de Alexa sin pantalla), abre `open.spotify.com` en Silk por su actividad explícita; si instalas Spotify/Lite, lo abre directo.
- **Arranque al reiniciar** (`BOOT_COMPLETED`) + servicio sticky + servicio de accesibilidad opcional de keep-alive.
- Sin permiso de internet. APK de ~21 KB.

## Requisitos

- Echo Show 5 2ª gen (`cronos`) desbloqueado, con Fire OS original rooteado (ruta A: amonet-cronos + `boot-root.zip`) y OTA desactivada. En teoría funciona en cualquier Android 5.0+ (minSdk 21, targetSdk 25), pero solo está probado en cronos.
- Recomendado: desactivar el app-killer de Amazon para que no expulse apps a los ~30 s:
  `adb shell pm disable-user --user 0 com.amazon.knight.ecs`
- PC con `adb` (platform-tools) y cable microUSB de datos.

## Instalación

Descarga `EchoOverlay-1.7.apk` de [Releases](../../releases) o compílalo (abajo). Con el Echo conectado por USB:

```bat
adb install -r EchoOverlay-1.7.apk
adb shell appops set com.ws.echooverlay SYSTEM_ALERT_WINDOW allow
adb shell settings put global disable_bouncer 1
adb shell am start -n com.ws.echooverlay/com.ws.echooverlay.MainActivity
```

En la app, toca **Activar puntito**. El punto aparece en el borde derecho; arrástralo donde quieras y tócalo para abrir el menú.

SHA-256 del APK v1.7 publicado: `8e2484de86d008ae0eb6c63b6dbc5773cfc40b543f64177e277506ed64d986a8`

## Compilar

Sin Gradle: Java puro + `aapt2`/`d8`/`zipalign`/`apksigner` de build-tools y `android.jar` de Android 7.1.1 (API 25).

```bash
# Deja en tools/ un JDK 17 y en sdk/ build-tools + platforms/android-7.1.1
# (o ajusta JAVA_HOME / rutas en build.sh)
./build.sh
# → out/EchoOverlay-1.7.apk firmado y verificado
```

El script genera un `debug.keystore` local si no existe (no se versiona).

## Estructura

```
app/AndroidManifest.xml
app/res/values/strings.xml
app/res/xml/accessibility.xml
app/src/com/ws/echooverlay/
  MainActivity.java      ajustes + activar/ocultar puntito
  OverlayService.java    puntito, menú, favoritos, lanzamiento
  BootReceiver.java      arranque al reiniciar
  KeepAliveService.java  accesibilidad opcional keep-alive
build.sh
```

## Notas y límites honestos

- El diseño es funcional, no pulido: es la primera versión pública y se seguirá mejorando.
- Spotify como app no existe en cronos (solo el servicio de Alexa); por eso abre la web en Silk y pide iniciar sesión ahí.
- No toques particiones críticas del Echo (LK/Preloader/TZ-TEE) al desbloquear: brick permanente. Haz respaldo TWRP completo antes de modificar nada.

## Licencia

MIT — ver [LICENSE](LICENSE).
