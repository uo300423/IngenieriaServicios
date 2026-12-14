# Sesión 6: XMPP

Todo desde `~/IngenieriaServicios/PL6` en la **terminal de Ubuntu**, salvo que se diga otra cosa.
Cambia `ingserv00` por `ingservXX` (tu grupo, en minúsculas) si no es el 00: también en `bot/bot.py`.

## 1. Servidor (ej. 1)
    ./preparar-prosody.sh ingserv00      # solo la primera vez
    ./lanza-prosody.sh
    docker exec -it prosody bash

Dentro del **contenedor**:

    prosodyctl cert generate ingserv00   # Intro en todo; en el email, el de Uniovi
    exit

De nuevo en **Ubuntu** (mover los certificados y reiniciar):

    docker exec -u root prosody sh -c 'mv /var/lib/prosody/ingserv00.crt /var/lib/prosody/ingserv00.key /etc/prosody/certs/ && chown prosody:prosody /etc/prosody/certs/ingserv00.*'
    docker stop prosody
    ./lanza-prosody.sh
    docker logs prosody

## 2. Usuarios
    docker exec -it prosody bash
    prosodyctl adduser manolo@ingserv00
    prosodyctl adduser ramon@ingserv00
    prosodyctl adduser bot@ingserv00
    exit

Cambia `manolo` y `ramon` por los nombres que elijáis.

## 3. Cliente (ej. 2 a 5), en el Mac
El guion usa Pidgin y recomienda **Adium** en OSX.
Cuenta XMPP: usuario, dominio `ingserv00`, y en "conectar con el servidor" la IP de Ubuntu
(`hostname -I`). Acepta el certificado autofirmado. Añade al otro usuario y autorizad la suscripción.
Para el ej. 4, crea además una cuenta en un servidor público (jabberes.org, suchat.org...).
La consola XMPP del ej. 5 es de Pidgin; en Adium puede no estar igual.

## 4. Bot (ej. 6 a 9)
    python3 -m venv ~/xmppenv
    source ~/xmppenv/bin/activate
    pip install wheel slixmpp==1.8.6
    python3 bot/bot.py            # desde PL6, para que encuentre el certificado

Pide la contraseña de `bot` (o usa la variable CLAVEBOT). Se para con Ctrl-C.
Prueba: `hola` responde `¿hola?`, y `=2**10` responde `1024`.

## 5. Contenedor (opcional)
    docker build -t xmpp-bot bot
    read -rs CLAVEBOT && export CLAVEBOT
    docker run -d --name xmpp-bot --network pruebas -e SERVIDORBOT=prosody -e CLAVEBOT \
      -v "$PWD/etc/prosody/certs/ingserv00.crt:/app/etc/prosody/certs/ingserv00.crt:ro" xmpp-bot
    docker logs xmpp-bot

## Si falla
- `exec format error`: activa la emulación (ver PL5/PASOS.md).
- Errores de permisos sobre `/var/lib/prosody` en `docker logs prosody`: `chmod 777 data` (solo para la práctica).

## Pregunta de la nota 2 (¿cómo pillar la contraseña del bot?)
Con `eval()` un mensaje puede ejecutar código y leer variables de entorno o ficheros del bot.
`bot.py` borra CLAVEBOT del entorno y quita `__builtins__`, pero eso **no** hace seguro `eval()`;
lo correcto es no usarlo y analizar la expresión.
