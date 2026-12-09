// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.help

import com.neomambi.meshchat.ui.icons.Heart
import com.neomambi.meshchat.ui.icons.WifiOff
import com.neomambi.meshchat.ui.icons.Bluetooth
import com.neomambi.meshchat.ui.icons.Cloud
import com.neomambi.meshchat.ui.icons.Key
import com.neomambi.meshchat.ui.icons.Lock
import com.neomambi.meshchat.ui.icons.People
import com.neomambi.meshchat.ui.icons.Shield
import com.neomambi.meshchat.ui.icons.Smartphone
import com.neomambi.meshchat.ui.icons.Verified
import com.neomambi.meshchat.ui.icons.NmIcons
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Diversity3
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.SignalWifiConnectedNoInternet4
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Sección de la ayuda interna. El contenido va en Markdown plano y se
 * renderiza con `multiplatform-markdown-renderer-m3`.
 *
 * Las secciones están ordenadas por progresión natural del usuario:
 * primero los pasos básicos, después seguridad, después casos avanzados
 * (red barrial, nodos relay desktop).
 */
data class HelpSection(
    val id: String,
    val title: String,
    val summary: String,
    val icon: ImageVector,
    val content: String,
)

object HelpContent {

    val sections: List<HelpSection> = listOf(
        HelpSection(
            id = "primeros-pasos",
            title = "Primeros pasos",
            summary = "Cómo arrancar y hablar con tu primer contacto.",
            icon = NmIcons.Key,
            content = primerosPasosMd,
        ),
        HelpSection(
            id = "sin-internet",
            title = "Hablar sin internet",
            summary = "Bluetooth en lugar de WiFi o datos.",
            icon = NmIcons.Bluetooth,
            content = sinInternetMd,
        ),
        HelpSection(
            id = "verificar",
            title = "Verificar a tus contactos",
            summary = "La palomita verde y por qué importa.",
            icon = NmIcons.Verified,
            content = verificarMd,
        ),
        HelpSection(
            id = "grupos",
            title = "Grupos",
            summary = "Crear grupos e invitar gente con un QR.",
            icon = NmIcons.People,
            content = gruposMd,
        ),
        HelpSection(
            id = "es-seguro",
            title = "¿Es seguro?",
            summary = "Quién puede leer tus mensajes y quién no.",
            icon = NmIcons.Shield,
            content = esSeguroMd,
        ),
        HelpSection(
            id = "como-cifra",
            title = "Cómo cifra Neo Mambí",
            summary = "El protocolo, explicado simple.",
            icon = NmIcons.Lock,
            content = comoCifraMd,
        ),
        HelpSection(
            id = "apagaron-internet",
            title = "Cuando cortan el internet",
            summary = "Por qué la app sigue funcionando.",
            icon = NmIcons.WifiOff,
            content = apagonMd,
        ),
        HelpSection(
            id = "relay-internet",
            title = "El relay por internet",
            summary = "Mensajes que viajan lejos cuando hay red.",
            icon = NmIcons.Cloud,
            content = relayInternetMd,
        ),
        HelpSection(
            id = "nodo-mesh",
            title = "Nodo en una laptop",
            summary = "Una computadora siempre encendida que extiende el alcance.",
            icon = NmIcons.Smartphone,
            content = nodoMeshMd,
        ),
        HelpSection(
            id = "red-barrial",
            title = "Armar la red en tu barrio",
            summary = "Manual para construir una malla sólida con vecinos.",
            icon = NmIcons.Heart,
            content = redBarrialMd,
        ),
    )

    fun byId(id: String): HelpSection? = sections.firstOrNull { it.id == id }
}

// ────────────────────────────────────────────────────────────────────────
// Contenido Markdown — cada string es una sección independiente.
// Lenguaje sencillo, sin jerga técnica, audiencia general.
// ────────────────────────────────────────────────────────────────────────

private val primerosPasosMd = """
### Primeros pasos

Bienvenido a **Neo Mambí Mesh Chat**, una app pensada para que puedas comunicarte con personas cercanas **incluso cuando no hay internet**.

Tus mensajes viajan cifrados, de forma que solo tú y la persona destinataria puedan leerlos.

---

### 1. Ponte un nombre

Abre **Neo Mambí Mesh Chat** y entra en la pestaña **Ajustes**.

Luego toca tu identidad, en la parte superior, y escribe el nombre con el que quieres aparecer ante los demás.

Puedes cambiarlo cuando quieras.

---

### 2. Enciende la mesh

Ve a la pestaña **Cercanos** y toca el botón **Encender mesh**.

Esto activa el Bluetooth de Neo Mambí Mesh Chat para descubrir y conectarse con otras personas cercanas que también tengan la app encendida.

> La mesh es una red local entre teléfonos. No necesitas internet. Tu teléfono empieza a “escuchar” a otros teléfonos cercanos, normalmente en un rango de 10 a 30 metros.

---

### 3. Verifica a tu primer contacto

Para verificar a un contacto, deben estar cara a cara:

1. En **Ajustes**, toca **Mi QR**.
2. Tu amigo abre **Neo Mambí Mesh Chat** y toca **Escanear**.
3. Apunta la cámara al QR.
4. Cuando termine, aparecerá en la lista de Cercanos con una **palomita verde**.
5. Repitan el proceso al revés: tu amigo muestra su QR y tú lo escaneas.

La palomita verde significa que ese contacto fue verificado en persona.

---

### 4. Envía tu primer mensaje

En la pestaña **Chat**, toca el nombre de tu amigo.

Escribe tu mensaje y envíalo.

Si está cerca, el mensaje llegará por Bluetooth. Si está lejos y ambos tienen internet, puede viajar por el relay seguro.

---

### Listo

Ya tienes una conversación cifrada con un contacto verificado, sin compartir tu número de teléfono, correo electrónico ni datos personales con un servidor.
""".trimIndent()

private val sinInternetMd = """
### Hablar sin internet

**Neo Mambí Mesh Chat** puede funcionar sin datos móviles, sin WiFi y sin conexión a internet.

La comunicación se realiza mediante **Bluetooth Low Energy**, una tecnología parecida a la que usan los audífonos inalámbricos.

---

### ¿Cómo es posible?

Los teléfonos modernos pueden comunicarse por Bluetooth con otros dispositivos cercanos.

Normalmente el alcance es de 10 a 30 metros en interiores, y puede llegar hasta unos 50 metros en espacios abiertos con buena visibilidad.

Cuando la mesh está encendida, cada teléfono anuncia su presencia de forma local y puede conectarse con otros teléfonos cercanos.

---

### Los mensajes saltan de teléfono a teléfono

Si tu amigo está dentro del alcance de tu Bluetooth, el mensaje le llega directamente.

Si está más lejos, pero hay otras personas con **Neo Mambí Mesh Chat** en el medio, esos teléfonos pueden actuar como puente y pasar el mensaje hasta llegar al destinatario.

```

Tú  ──────►  Vecino  ──────►  Vecino  ──────►  Destinatario
BLE             BLE             BLE

```

Esto se llama **mesh** o red de malla.

Los teléfonos intermedios **no pueden leer tu mensaje**. Solo transportan paquetes cifrados, como si pasaran una carta sellada de mano en mano.

---

### ¿Cuánta gente puede usarla?

No hay un límite estricto.

**Neo Mambí Mesh Chat** está pensada para barrios, edificios, plazas, grupos de vecinos, eventos, manifestaciones o cualquier lugar donde haya varias personas con la app encendida.

Mientras más teléfonos haya cerca, mayor será el alcance y más resistente será la red.

---

### ¿Y si nadie está cerca?

Si no hay personas cercanas y tampoco hay internet, el mensaje queda pendiente en tu teléfono.

Cuando aparezca una ruta posible —por Bluetooth o por internet— **Neo Mambí Mesh Chat** intentará enviarlo automáticamente.
""".trimIndent()

private val verificarMd = """
### Verificar a tus contactos

Cuando escaneas el QR de una persona cara a cara, su perfil muestra una **palomita verde** sobre el avatar.

Eso significa:

> “Esta persona fue verificada en persona. Sé que es quien dice ser.”

---

### ¿Por qué es importante?

En cualquier sistema de mensajería, alguien podría intentar hacerse pasar por otra persona.

En **Neo Mambí Mesh Chat**, verificar el QR en persona ayuda a confirmar que ese contacto realmente controla las claves criptográficas asociadas a su identidad.

---

### La verificación es una prueba humana

El QR funciona como una forma sencilla de confirmar identidad.

Las pantallas, nombres y perfiles pueden copiarse. Pero cuando verificas cara a cara, reduces mucho el riesgo de hablar con alguien falso.

---

### ¿Cómo verifico a alguien?

1. Reúnete físicamente con la persona.
2. En tu teléfono, ve a **Ajustes → Mi QR**.
3. La otra persona abre **Neo Mambí Mesh Chat** y toca **Escanear**.
4. Apunta la cámara al QR.
5. Luego repitan el proceso al revés.

Después de esto, ambos verán la palomita verde en conversaciones, grupos, listas de chats y perfiles.

---

### ¿Y si nunca verifiqué a esa persona?

Aún puedes chatear, pero sin la palomita verde no tienes una garantía fuerte de que esa persona sea quien dice ser.

Para conversaciones delicadas, como organización, planes importantes o información sensible, es mejor verificar antes de hablar.

---

### ¿Cuánto dura la verificación?

La verificación se mantiene mientras no borres la conversación ni restablezcas tu identidad.

Una sola reunión cara a cara puede ser suficiente para confiar en ese contacto a largo plazo.
""".trimIndent()

private val gruposMd = """
### Grupos

En **Neo Mambí Mesh Chat** puedes crear conversaciones con varias personas, como en otras apps de mensajería.

La diferencia importante es que, por seguridad, los grupos están pensados para crecer mediante **invitaciones verificadas en persona**.

---

### Crear un grupo

1. En la pestaña **Chat**, toca el botón **➕ Grupo**.
2. Escribe un nombre para el grupo.
3. Toca **Crear**.
4. Neo Mambí Mesh Chat generará un QR de invitación.

La persona que crea el grupo se convierte en el **administrador**.

---

### Invitar miembros

Para añadir a alguien al grupo:

1. Abre el grupo.
2. Toca el nombre del grupo en la parte superior.
3. Selecciona **Invitar miembros (QR)**.
4. La otra persona abre **Neo Mambí Mesh Chat** y escanea el QR.

En unos segundos, esa persona aparecerá dentro del grupo.

Los miembros existentes recibirán una notificación indicando que alguien nuevo se unió.

---

### Caducidad del QR

El QR de invitación tiene una duración limitada.

> El QR caduca después de **24 horas** y solo puede usarse **una vez**.

Si caduca o ya fue usado, el administrador puede generar otro.

---

### ¿Por qué invitar por QR físico?

En **Neo Mambí Mesh Chat** no se usan enlaces públicos para entrar a grupos.

Esto evita que una invitación se filtre y termine entrando alguien no deseado.

La invitación cara a cara ayuda a garantizar que:

- El administrador sabe quién entra al grupo.
- Nadie puede colarse remotamente con un enlace filtrado.
- Cada nuevo miembro fue presentado físicamente.

---

### Cifrado del grupo

Cuando escribes en un grupo, el mensaje se cifra para cada miembro.

Eso significa que nadie fuera del grupo puede leerlo.

No existe una “clave de grupo” compartida por todos. Cada mensaje se protege usando la sesión cifrada con cada participante.
""".trimIndent()

private val esSeguroMd = """
### ¿Es seguro?

Sí. **Neo Mambí Mesh Chat** usa criptografía moderna para proteger tus mensajes.

La idea es simple: tus conversaciones deben poder ser leídas solo por ti y por la persona destinataria.

---

### Lo que nadie puede leer

Nadie puede leer el contenido de tus mensajes mientras viajan:

- No pueden leerlos los teléfonos intermedios de la mesh.
- No puede leerlos el servidor relay.
- No puede leerlos tu operador móvil.
- No puede leerlos alguien capturando paquetes Bluetooth.

Tus claves criptográficas viven en el almacenamiento seguro de tu teléfono.

No se suben a ningún servidor.

---

### Lo que sí puede verse

Es importante ser honestos con los metadatos.

Los metadatos no son el contenido del mensaje, pero sí información sobre el envío.

Si usas el relay por internet, el servidor puede ver:

- Quién envía el mensaje, mediante una huella criptográfica.
- Quién lo recibe, también mediante una huella criptográfica.
- El tamaño del mensaje.
- La hora aproximada del envío.

Pero **no puede leer el contenido**.

---

### En la mesh Bluetooth local

En la red Bluetooth, una persona con equipo especializado podría detectar que hay tráfico cifrado cerca.

Pero no podría leer los mensajes.

Solo vería actividad, no el contenido de las conversaciones.

---

### ¿Por qué confiar?

**Neo Mambí Mesh Chat** se apoya en tres ideas importantes:

- **Código abierto**: cualquier persona puede revisar cómo funciona.
- **Criptografía estándar**: usa algoritmos conocidos, estudiados y auditados.
- **Sin cuenta obligatoria**: no necesitas teléfono, email ni datos personales para comenzar.

---

### Comparación rápida

| Función | WhatsApp | Telegram normal | Neo Mambí Mesh Chat |
|---|---|---|---|
| Cifrado end-to-end | Sí | No, excepto chats secretos | Sí |
| Requiere teléfono o email | Sí | Sí | No |
| Funciona sin internet | No | No | Sí, vía Bluetooth |
| Servidor central obligatorio | Sí | Sí | No, es opcional |
| El servidor ve metadatos | Sí | Sí | Solo si activas el relay |
""".trimIndent()

private val comoCifraMd = """
### Cómo cifra Neo Mambí Mesh Chat

No necesitas ser técnico para entender la idea básica.

**Neo Mambí Mesh Chat** protege tus mensajes usando claves criptográficas y cifrado punto a punto.

---

### 1. Cada teléfono tiene una identidad única

Cuando instalas **Neo Mambí Mesh Chat**, tu teléfono genera dos llaves matemáticas:

- Una llave pública.
- Una llave privada.

La llave privada nunca sale de tu teléfono.

La llave pública es la que se comparte mediante tu QR.

---

### 2. Antes de hablar, los teléfonos se presentan

La primera vez que dos teléfonos se comunican, realizan un proceso criptográfico llamado **Noise XX**.

Ese proceso permite:

- Confirmar la identidad criptográfica de cada teléfono.
- Crear claves temporales para proteger la conversación.
- Evitar que terceros puedan leer los mensajes.

---

### 3. Cada mensaje se cifra individualmente

Cada mensaje se guarda dentro de un “sobre digital”.

Solo el destinatario correcto tiene la clave necesaria para abrirlo.

Si alguien copia ese mensaje mientras viaja por Bluetooth o por internet, no podrá leerlo.

---

### 4. Las claves se renuevan

**Neo Mambí Mesh Chat** usa una propiedad llamada **perfect forward secrecy**.

Esto significa que, aunque alguien consiguiera una clave en el futuro, no podría usarla para leer mensajes antiguos.

Las claves temporales se van renovando y descartando.

---

### ¿Quién diseñó esta tecnología?

El protocolo **Noise XX** forma parte del **Noise Protocol Framework**, un estándar abierto usado en sistemas modernos de comunicación segura.

También se basa en ideas utilizadas por tecnologías como Signal y WireGuard.

La idea importante es esta:

> Neo Mambí Mesh Chat no inventa su propio cifrado. Usa mecanismos conocidos y estudiados por la comunidad técnica.

---

### Para curiosos

Las primitivas criptográficas principales son:

- **X25519** para intercambio de claves.
- **ChaCha20-Poly1305** para cifrar y autenticar mensajes.
- **SHA-256** para hashing.
- **Ed25519** para firmar la identidad al usar el relay.

Si quieres profundizar, puedes buscar información sobre **Noise Protocol Framework**.
""".trimIndent()

private val apagonMd = """
### Cuando cortan el internet

**Neo Mambí Mesh Chat** está diseñada para situaciones donde no se puede depender de la red tradicional.

Si no hay internet, la app puede seguir funcionando mediante Bluetooth y la red mesh local.

---

### ¿Cómo pueden cortar internet?

Un corte puede ocurrir de varias formas:

- **Apagón total**: se caen o se apagan los datos móviles, el WiFi público y las conexiones principales.
- **Bloqueo selectivo**: internet existe, pero algunas apps o sitios dejan de funcionar.
- **Velocidad limitada**: la conexión sigue activa, pero es tan lenta que casi no sirve.

En estos escenarios, **Neo Mambí Mesh Chat** puede seguir funcionando si hay teléfonos cercanos con la mesh encendida.

---

### ¿Por qué Neo Mambí Mesh Chat no depende de internet?

Porque su transporte principal puede ser **Bluetooth Low Energy entre teléfonos**.

No necesita una compañía telefónica, un proveedor de internet ni un servidor central para enviar mensajes cercanos.

```

Apagón de internet
┌──────────────────────┐
│  ✕ Datos móviles     │      Tu mesh Bluetooth
│  ✕ WiFi              │      sigue activa.
│  ✕ Servidores remotos│      Hablas con personas cercanas.
└──────────────────────┘

```

---

### Qué hacer cuando se va internet

1. Mantén el Bluetooth encendido.
2. Enciende la mesh en **Neo Mambí Mesh Chat**.
3. Acércate físicamente a otras personas con la app.
4. Coordina con tus contactos antes de una crisis.
5. Verifica QRs con familiares, vecinos y personas de confianza cuando todo esté tranquilo.

---

### Mensajes pendientes

Si escribes un mensaje y no hay una ruta disponible:

- El mensaje queda guardado como pendiente.
- Neo Mambí Mesh Chat intentará enviarlo cuando aparezca una conexión.
- Esa conexión puede ser por Bluetooth o por internet.
- Si no llega en ese momento, podrás reenviarlo cuando el contacto vuelva a estar disponible.

---

### Resistencia distribuida

Una persona sola con la app no crea una mesh.

Pero varias personas en un barrio, edificio o comunidad pueden formar una red local mucho más resistente.

Mientras más personas usen **Neo Mambí Mesh Chat** en una zona, más difícil será apagar la comunicación desde un solo punto.
""".trimIndent()

private val relayInternetMd = """
### El relay por internet

Cuando sí hay internet, **Neo Mambí Mesh Chat** puede usar un servidor intermedio llamado **relay**.

El relay es opcional y puede desactivarse desde **Ajustes → Internet**.

---

### ¿Qué hace el relay?

El relay ayuda cuando la persona con la que quieres hablar está lejos y no puede recibir el mensaje por Bluetooth.

Por ejemplo, si tu amigo está en otra ciudad o en otro país, la mesh local no puede alcanzarlo.

En ese caso, si ambos tienen internet, el relay puede transportar el mensaje cifrado.

```

Tú ──► [relay seguro] ──► Tu amigo
solo transporta
mensajes cifrados

```

---

### ¿El relay puede leer mis mensajes?

No.

Los mensajes siguen cifrados de extremo a extremo.

El relay solo transporta el paquete, pero no tiene las claves para abrirlo.

Es parecido a un cartero que lleva una carta cerrada: sabe que existe una entrega, pero no puede leer lo que hay dentro.

---

### ¿Qué puede ver el relay?

El relay puede ver algunos metadatos:

- La huella criptográfica de quien envía.
- La huella criptográfica de quien recibe.
- El tamaño del mensaje.
- La hora aproximada.

Pero no puede ver el contenido del mensaje.

---

### ¿Cuándo se usa?

Neo Mambí Mesh Chat puede intentar varias rutas:

- Bluetooth, si el destinatario está cerca.
- Relay, si ambos tienen internet.

La primera ruta que funcione entrega el mensaje.

Si el mensaje llega por más de una vía, el receptor descarta automáticamente el duplicado.

---

### ¿Cuándo conviene apagarlo?

Puedes preferir apagar el relay en estas situaciones:

- Cuando solo quieres usar comunicación local por Bluetooth.
- Cuando no confías en la conexión a internet disponible.
- Cuando quieres probar la mesh sin depender de ningún servidor.
- Cuando estás cerca de tus contactos y no necesitas internet.

Puedes hacerlo desde **Ajustes → Internet → Relay por internet**.

---

### Dónde vive el relay

Actualmente, el relay puede ser operado por el equipo de Neo Mambí Mesh Chat en infraestructura en la nube.

El código del relay puede ser abierto para que otras personas puedan autoalojarlo.

En el futuro, podrían existir varios relays independientes funcionando de forma federada.
""".trimIndent()

private val nodoMeshMd = """
### Nodo en una laptop

Una laptop o mini-computadora con el **Mesh Node** instalado puede funcionar como un repetidor permanente para la red local.

Esto ayuda a que la mesh sea más estable y tenga más alcance.

---

### ¿Por qué usar un nodo?

Los teléfonos se mueven.

Una persona sale de casa, se aleja del barrio o apaga el Bluetooth, y la mesh puede perder alcance.

En cambio, una laptop encendida en una ventana, balcón o punto fijo puede ayudar a mantener la red activa durante más tiempo.

```

```
          Laptop con Mesh Node
                siempre encendida
                        │
          ┌─────────────┼─────────────┐
        BLE           BLE           BLE
          │             │             │
      Teléfono A    Teléfono B    Teléfono C
```

```

Una laptop bien ubicada puede mejorar mucho la cobertura de un edificio o una zona cercana.

---

### ¿Qué hardware necesito?

Puedes usar:

- Una laptop moderna con Bluetooth y macOS, Linux o Windows.
- Una Raspberry Pi 4 o 5 con Linux.
- En el futuro, dispositivos pequeños y baratos tipo ESP32.

Lo ideal es que el dispositivo esté siempre encendido y conectado a la corriente.

---

### ¿Qué hace el nodo?

El nodo funciona como un repetidor.

Puede:

- Escuchar tráfico Bluetooth.
- Recibir paquetes cifrados.
- Retransmitirlos a otros teléfonos cercanos.
- Ayudar a que los mensajes lleguen más lejos.

El nodo **no lee los mensajes**.

No tiene las claves de las conversaciones y no aparece como contacto de chat.

---

### ¿Cómo se instala?

El código del nodo vive en un repositorio separado llamado `neo_mambi_mesh_node`.

Pasos resumidos en Mac:

1. Descarga o clona el repositorio.
2. Ejecuta en la terminal: `./scripts/package-macos.sh --open`.
3. Concede permiso de Bluetooth cuando el sistema lo pida.
4. Aparecerá un icono en la barra de menú.
5. Activa la opción para iniciar automáticamente al encender la computadora.

En Linux o Raspberry Pi, puede configurarse con una unidad de `systemd`.

En Windows puede funcionar con limitaciones según las restricciones del sistema operativo.

---

### Dashboard local

El Mesh Node puede incluir un dashboard local con estadísticas en tiempo real.

Desde ahí puedes ver:

- Cuántos teléfonos están conectados.
- Cuántos paquetes han pasado por el nodo.
- Si el nodo está activo o aislado.
- El tráfico aproximado de la red.

---

### Privacidad del operador del nodo

Quien opera el nodo no puede leer los mensajes que pasan por él.

Solo puede ver actividad general, como cantidad de paquetes o momentos de tráfico.

El contenido de los chats sigue cifrado y protegido en los teléfonos de origen y destino.
""".trimIndent()

private val redBarrialMd = """
### Armar la red en tu barrio

Esta es una guía práctica para crear una red mesh local con vecinos, familiares o personas de confianza.

No necesitas ser técnico para empezar.

---

### ¿Por qué hacerlo?

Una persona sola con **Neo Mambí Mesh Chat** tiene alcance limitado.

Pero varias personas con la app encendida pueden formar una red local que:

- Funciona sin internet.
- No depende de una empresa.
- No necesita un servidor central.
- Es más difícil de apagar.
- Mantiene los mensajes cifrados de extremo a extremo.

Es parecido a una red comunitaria de emergencia, pero usando teléfonos.

---

### Paso 1: crea un núcleo pequeño

Empieza con 3 a 5 personas de confianza.

Pueden ser familiares, vecinos cercanos, compañeros de organización o amigos.

Lo importante es que se conozcan y puedan reunirse en persona.

Durante la reunión:

1. Todos instalan **Neo Mambí Mesh Chat**.
2. Todos encienden la mesh.
3. Todos verifican sus QRs cara a cara.
4. Cada persona confirma que ve la palomita verde en los demás.

---

### Paso 2: amplía la red

Cuando el núcleo funcione, cada persona puede invitar a 2 o 3 contactos más.

El proceso debe seguir siendo presencial:

- Instalar la app.
- Encender la mesh.
- Verificar QRs.
- Explicar cómo enviar mensajes y reconocer contactos verificados.

> Es mejor crecer con cuidado que invitar personas desconocidas. La confianza humana es parte importante de la seguridad.

---

### Paso 3: instala anchors

Un anchor es un punto fijo que ayuda a mantener la red estable.

Puede ser:

- Una laptop siempre encendida.
- Una Raspberry Pi.
- Una mini-computadora en una casa o local.

Lo ideal es ubicarlo en un lugar con buena cobertura: una ventana, balcón, sala central o punto alto.

Los anchors no son el centro de la red. Solo ayudan a reforzarla.

---

### Paso 4: distribuye la red

Para que la mesh funcione mejor, las personas deben estar distribuidas por la zona.

Si todos están en una sola casa, la red cubre poco.

Si hay personas o nodos repartidos por varias manzanas, la cobertura mejora.

Una buena referencia:

> Cada 30 metros en interiores o 50 metros en exteriores debería haber una persona con la mesh activa o un nodo encendido.

---

### Mantenimiento básico

Para mantener la red saludable:

- Verifiquen QRs de nuevo cada 6 a 12 meses.
- Repitan la verificación si alguien cambia de teléfono.
- Mantengan un grupo de vecinos activos.
- Revisen los nodos una vez al mes.
- Practiquen antes de una emergencia real.

---

### En situaciones críticas

Si se espera un apagón o una situación tensa:

1. Enciendan la mesh con antelación.
2. Mantengan los teléfonos cargados.
3. Acérquense físicamente a puntos donde haya más usuarios.
4. Usen mensajes cortos y claros.
5. Den prioridad a contactos con palomita verde.

La mesh Bluetooth puede tardar más que una app normal de internet, especialmente si el mensaje debe saltar entre varios teléfonos.

---

### Una nota importante

**Neo Mambí Mesh Chat** nace pensando en lugares donde comunicarse libremente puede ser difícil.

La app puede ayudar en escenarios de apagones, bloqueos selectivos o vigilancia de servicios tradicionales.

Lo que ofrece:

- Comunicación local sin depender del operador.
- Cifrado fuerte de extremo a extremo.
- Red distribuida entre personas cercanas.
- Mayor resistencia cuando más personas participan.

---

### Lo que no resuelve

Es importante usarla con criterio.

**Neo Mambí Mesh Chat** no puede protegerte si:

- Te obligan a desbloquear el teléfono.
- Tu dispositivo está infectado con spyware.
- Alguien ve directamente tu pantalla.
- Compartes información sensible con contactos no verificados.

La criptografía protege los mensajes en tránsito, pero la seguridad también depende de tus hábitos.

---

### Recomendación final

Verifica tus contactos, mantén la mesh encendida cuando sea necesario y comparte **Neo Mambí Mesh Chat** con personas de confianza.

Una red comunitaria funciona mejor cuando se prepara antes de la crisis.
""".trimIndent()