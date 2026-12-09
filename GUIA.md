# Focus Detox: guia de instalacion y uso

Esta guia esta pensada para hacerse una sola vez. Toma unos 20 minutos, la mayor parte en el paso del blanco y negro.

## 1. Preparar el telefono (una vez)

Samsung trae una proteccion llamada **Bloqueador automatico** que impide instalar apps que no vienen de Play Store o Galaxy Store, y tambien bloquea los comandos por cable USB. Hay que apagarla mientras instalas (puedes volver a encenderla despues de los pasos 2 y 4).

Ajustes > Seguridad y privacidad > Bloqueador automatico > Desactivado.

## 2. Descargar e instalar la app

1. En el telefono, abre el navegador e inicia sesion en github.com con tu cuenta (el repositorio es privado, asi que sin sesion no veras nada).
2. Entra a `https://github.com/JuanMorales43/focus-detox/releases/latest`.
3. Toca **FocusDetox.apk** para descargarlo.
4. Abre el archivo descargado. Android te va a pedir permiso para que el navegador instale apps: acepta, vuelve atras y toca **Instalar**.
5. Si aparece un aviso de Play Protect diciendo que la app es desconocida, toca "Mas detalles" e "Instalar de todas formas". Es normal: la app no esta en Play Store porque es solo tuya.

Cada vez que haya una version nueva, repites los pasos 2 a 4. Se instala encima de la anterior y conserva tu configuracion.

## 3. Dar los permisos dentro de la app

Abre Focus Detox y ve a la pestana **Permisos**. Cada fila tiene un boton que te lleva al ajuste correcto.

- **Notificaciones**: para ver el reloj del pomodoro en la barra de notificaciones.
- **No molestar**: en la lista que se abre, busca Focus Detox y activalo.
- **Bloqueo de apps (Accesibilidad)**: en Accesibilidad entra a "Aplicaciones instaladas" (o "Servicios instalados"), toca "Focus Detox: bloqueo de apps" y activalo. Si el interruptor aparece gris o Android dice que es un **ajuste restringido**, haz esto: Ajustes > Aplicaciones > Focus Detox > menu de tres puntos arriba a la derecha > **Permitir ajustes restringidos**. Luego vuelve a Accesibilidad y activalo. Este servicio solo mira que app se abrio; no lee lo que escribes ni el contenido de la pantalla.
- **App de inicio**: solo si vas a usar el modo detox (ver seccion 5).

## 4. Blanco y negro (una sola vez, con el computador)

Android no deja que una app ponga la pantalla en blanco y negro por su cuenta. La unica forma es dar un permiso especial desde un computador con un comando. Se hace una vez y queda para siempre (incluso cuando actualices la app). Si desinstalas la app, hay que repetirlo.

**En el telefono:**

1. Ajustes > Acerca del telefono > Informacion de software > toca **Numero de compilacion** siete veces. Aparece "Modo de desarrollador activado".
2. Ajustes > Opciones de desarrollador > activa **Depuracion USB**.
3. Conecta el telefono al computador con el cable. En el telefono aparece "Permitir depuracion USB?": marca "Permitir siempre desde este equipo" y acepta.

**En el computador:**

1. Descarga las "SDK Platform-Tools" de Google: `https://developer.android.com/tools/releases/platform-tools` (hay version para Windows, Mac y Linux). Descomprime el zip; queda una carpeta llamada `platform-tools`.
2. Abre una terminal dentro de esa carpeta:
   - Windows: abre la carpeta `platform-tools` en el Explorador, escribe `cmd` en la barra de direccion y presiona Enter.
   - Mac: abre Terminal, escribe `cd ` (con espacio), arrastra la carpeta a la ventana y presiona Enter.
3. Pega este comando y presiona Enter (en Mac o Linux, empieza con `./adb` en lugar de `adb`):

```
adb shell pm grant com.focusdetox.app android.permission.WRITE_SECURE_SETTINGS
```

Si no aparece ningun mensaje, funciono. En la pestana Permisos de la app, "Blanco y negro" debe decir "Listo". Si dice "no devices" o "unauthorized", revisa que aceptaste el aviso del paso 3 en el telefono.

Despues puedes desconectar el cable, apagar la Depuracion USB y volver a encender el Bloqueador automatico.

## 5. Como se usa

**Pomodoro.** Configura los minutos de trabajo, descanso corto y descanso largo, y cada cuantos bloques toca el largo. Al tocar Empezar, el reloj corre aunque cierres la app: lo ves en la barra de notificaciones con botones para pausar, saltar o detener. Cuando termina un bloque, el telefono vibra y te avisa. Si dejas activado "Activar el modo trabajo con el pomodoro", el modo trabajo se enciende al empezar y se apaga al tocar Detener.

**Modo trabajo.** Hace tres cosas, cada una se puede apagar por separado:

- Pone la pantalla en blanco y negro.
- Enciende No molestar, dejando pasar solo llamadas y SMS de tus contactos favoritos (los que tienen estrella en Contactos), las alarmas y quien te llame dos veces en 15 minutos. Desde la misma pantalla puedes agregar o quitar personas de favoritos. Para WhatsApp u otros chats: manten presionada una notificacion de ese chat y marcala como **Prioridad**; esas conversaciones tambien entran. Al apagar el modo, tu No molestar vuelve a como estaba.
- Bloquea las apps que elijas. Si intentas abrir una, te devuelve al inicio con un aviso. Por defecto quedan libres durante los descansos del pomodoro.

**Modo detox.** Cambia la pantalla de inicio por una lista de texto con pocas apps, en blanco y negro, al estilo Minimalist Phone. Las demas apps quedan detras de "Todas las apps", con un buscador. Para que funcione, Focus Detox tiene que ser tu app de inicio (la app te lo pide con un boton). Cuando el detox esta apagado, al tocar Inicio te lleva directo al inicio normal de Samsung. Para volver a la app desde el inicio minimalista, toca "Focus Detox" abajo o manten presionada la hora.

**Accesos rapidos.** Puedes encender los modos sin abrir la app: desliza dos veces desde arriba, toca el lapiz (editar) y arrastra los botones "Modo trabajo" y "Modo detox" al panel.

## Limitaciones conocidas

- No se puede activar el modo "Trabajo" propio de Samsung desde otra app; por eso Focus Detox hace lo mismo por su cuenta.
- Con el detox apagado puede verse un parpadeo breve al tocar Inicio, porque Focus Detox pasa el control al inicio de Samsung. Si te molesta y no usas el detox seguido, puedes devolver Samsung como app de inicio y volver a cambiarla cuando quieras hacer detox.
- Samsung a veces cierra apps en segundo plano para ahorrar bateria. Si notas que el bloqueo deja de funcionar, ve a Ajustes > Bateria > Limites de uso en segundo plano y agrega Focus Detox a "Aplicaciones que nunca se suspenden".
