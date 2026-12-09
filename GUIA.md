# Focus Detox: guia de instalacion y uso

Esta guia esta pensada para hacerse una sola vez. Toma unos 10 minutos.

## 1. Preparar el telefono (una vez)

Samsung trae una proteccion llamada **Bloqueador automatico** que impide instalar apps que no vienen de Play Store o Galaxy Store. Hay que apagarla mientras instalas (puedes volver a encenderla despues del paso 2).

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
- **App de inicio**: solo si vas a usar el modo detox (ver seccion 5).

## 4. Como se usa

**Pomodoro.** Toca "Trabajo" o "Descanso" arriba y gira las ruedas de minutos y segundos para elegir cada tiempo (maximo 90 minutos por bloque); se alternan solos. Las opciones extra estan en el menu de tres puntos arriba a la derecha. Al tocar Empezar, la app te pide encender tu modo Trabajo de Samsung (desliza dos veces desde arriba y toca Modos > Trabajo, o usa el boton "Abrir Modos y empezar"). Samsung no deja que otra app lo encienda por ti, por eso es un aviso. El reloj corre aunque cierres la app: lo ves en la barra de notificaciones con botones para pausar, saltar o detener. Cuando termina un bloque, el telefono vibra y te avisa. Al tocar Detener, te recuerda apagar el modo de Samsung. El aviso se puede desactivar en la misma pantalla.

**Modo detox.** Cambia la pantalla de inicio por una lista de texto con pocas apps, al estilo Minimalist Phone. Las demas apps quedan detras de "Todas las apps", con un buscador. Para que funcione, Focus Detox tiene que ser tu app de inicio (la app te lo pide con un boton). Cuando el detox esta apagado, al tocar Inicio te lleva directo al inicio normal de Samsung. Para volver a la app desde el inicio minimalista, toca "Focus Detox" abajo o manten presionada la hora.

**Acceso rapido.** Puedes encender el detox sin abrir la app: desliza dos veces desde arriba, toca el lapiz (editar) y arrastra el boton "Modo detox" al panel.

## Limitaciones conocidas

- No se puede activar el modo "Trabajo" propio de Samsung desde otra app; por eso el pomodoro te lo pide con un aviso.
- Con el detox apagado puede verse un parpadeo breve al tocar Inicio, porque Focus Detox pasa el control al inicio de Samsung. Si te molesta y no usas el detox seguido, puedes devolver Samsung como app de inicio y volver a cambiarla cuando quieras hacer detox.
- Samsung a veces cierra apps en segundo plano para ahorrar bateria. Si notas que el aviso del pomodoro llega tarde, ve a Ajustes > Bateria > Limites de uso en segundo plano y agrega Focus Detox a "Aplicaciones que nunca se suspenden".
