# Sesión 6: XMPP (grupo 15, servidor `ingserv15`)

## Puesta en marcha (desde `PL6`, en Ubuntu)

    docker run --privileged --rm tonistiigi/binfmt --install amd64   # tras reiniciar la VM
    ./lanza-prosody.sh
    source ~/xmppenv/bin/activate
    python3 bot/bot.py          # pide la contraseña de bot

Clientes (Adium): dominio `ingserv15`, servidor de conexión = IP de Ubuntu (`hostname -I`), puerto 5222.

## Bot en contenedor (opcional)

    docker build -t xmpp-bot bot
    read -rs CLAVEBOT && export CLAVEBOT
    docker run -d --name xmpp-bot --network pruebas -e SERVIDORBOT=prosody -e CLAVEBOT \
      -v "$PWD/etc/prosody/certs/ingserv15.crt:/app/etc/prosody/certs/ingserv15.crt:ro" xmpp-bot
    docker logs xmpp-bot

## Estados (`<show>`)

| Estado | `<show>` |
|---|---|
| Disponible | (sin `<show>`) |
| Hablador | `chat` |
| Ausente | `away` |
| Ausencia extendida | `xa` |
| No molestar | `dnd` |

Observados en el servidor: Disponible y Ausente. El resto son los valores del estándar (RFC 6121).
El mensaje de estado va en `<status>`.

## Mensajes

- Al teclear se envía una estrofa `<message>` con `<composing/>`; al parar, `<paused/>`; al enviar, `<active/>` y `<body>`.
- Con formato sigue apareciendo `<body>`, con el texto sin formato.
- Además aparece `<html>`: extensión XHTML-IM (XEP-0071).

## Seguridad de la calculadora

Con `eval()` un mensaje puede ejecutar código en el bot y llegar a leer su contraseña o sus ficheros.
`bot.py` borra `CLAVEBOT` del entorno y quita `__builtins__`, pero eso no hace seguro `eval()`.
La solución correcta es no usarlo y analizar la expresión (por ejemplo con el módulo `ast`,
admitiendo solo números y operadores, con límites de tamaño).
