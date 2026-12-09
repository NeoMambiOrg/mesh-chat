# Capturas de tienda (Mesh Chat)

Capturas **reales** de la app (con los datos de demostración del modo capturas), compuestas sobre el fondo de la marca con titular y
marco (`compose.py`, fondos en `bg/`). `build_all.py` las genera todas:

| Carpeta raw | Dispositivo | Destino |
|---|---|---|
| `iphone/` | iPhone 6,9" (1320 × 2868) | `fastlane/screenshots/es-MX/` |
| `ipad/` | iPad Pro 13" (2064 × 2752) | `fastlane/screenshots/es-MX/ipad_*` |
| `duo_interior/` | iPhone Duo abierto, horizontal (2853 × 2007) | `fastlane/screenshots/es-MX/APP_IPHONE_DUO/` |
| `duo_exterior/` | iPhone Duo cerrado (1398 × 2034) | `fastlane/screenshots/es-MX/APP_IPHONE_DUO/` |
| `android_phone/` | teléfono | `metadata/android/es-US/images/phoneScreenshots/` |
| `android_fold/` | plegable abierto (7") | `.../sevenInchScreenshots/` |
| `android_tablet/` | tablet horizontal (10") | `.../tenInchScreenshots/` |

```sh
python3 fastlane/store_screenshots/build_all.py <carpeta raw>
```

## Capturar

Modo capturas (`ScreenshotMode.kt`, sólo en builds de depuración): siembra contactos y
mensajes de ejemplo y abre la pantalla pedida (`chats`, `chat`, `peers`, `settings`).

```sh
# iOS (build Debug instalada en el simulador)
xcrun simctl launch --terminate-running-process <udid> com.neomambi.mesh.chat -screenshotMode screen=chat
# Android (build debug)
adb shell am start -S -n com.neomambi.meshchat/.MainActivity --es screenshot chat
```

Nombres de las capturas raw: `01_chats`, `02_chat`, `03_cercanos`, `04_ajustes`.

En el iPhone Duo la bisagra sólo se mueve a mano en DeviceHub (abrirlo y girarlo a
horizontal para el interior); cada pantalla se captura con
`xcrun devicectl device capture screenshot --device <udid> --display-unique-id <id>`.

## Subir

- App Store: `fastlane ios screenshots` (iPhone + iPad con deliver y después el set del
  iPhone Duo; `fastlane ios iphone_duo_screenshots` para sólo ese).
- Google Play: `fastlane android screenshots` (ficha es-US).
