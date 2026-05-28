Rechnernetze SS 26

Matrikel-Nr.: "-----61"

# Aufgabe 1

Nachrichten mit den Referenzimplementierungen ist bereits ohne Modifizerung
des Codes möglich.
Hierzu einfach zunächst als Empfänger das Programm mit dem -l (listen) flag starten,
z.B. `python ./nc_tcp.py -l 8080`.
Danach kann sich der Sender damit verbinden, z.B. lokal (Sender und Empfänger auf einem
Rechner) `python ./nc_tcp.py 127.0.0.1`.
Hat der sich der Sender erfolgreich mit dem Empfänger verbunden, werden Textstrings,
gefolgt von einem Zeilenumbruch Chatartig direkt übertragen.

TCP: Eine einfache Nachricht konnte innerhalb eines einzelnen
Paketes verschickt werden. Sie befand sich in einem Paket mit
dem Flag PSH (Push).
Trotzdem ging der Nachricht ein Handshake voraus und es folgte eine Empfangsbestätigung:

Paket 1: SYN
Paket 2: SYN, ACK
Paket 3: ACK
Paket 4: PSH, ACK  (die Nachricht samt Inhalt)
Paket 5: ACK

UDP: Die gleiche Nachricht via UDP bestand dagegen nur aus einem einzigen Paket

# Aufgabe 2
Die Implementierung des Chatprogramms findet sich in udp_chatprogramm.
Beispiel für einen lokalen Test:

Teilnehmer auf eigenem Port starten:
`python udp_chatprogramm.py 8080`
`python udp_chatprogramm.py 8081`
`python udp_chatprogramm.py 8082`

Danach lassen sich Nachrichten wie vorgeschlagen zwischen den Teilnehmern verschicken:

```
Listening on port 8080. Type 'send <ip> <port> <message>' to send.
send 127.0.0.1 8081 Moshi Moshi
Message <'Bonjour'> received from client ('127.0.0.1', 53026)
```

```
Listening on port 8082. Type 'send <ip> <port> <message>' to send.
send 127.0.0.1 8081 Salut
```

```
Listening on port 8081. Type 'send <ip> <port> <message>' to send.
Message <'Moshi Moshi'> received from client ('127.0.0.1', 56227)
send 127.0.0.1 8080 Bonjour
Message <'Salut'> received from client ('127.0.0.1', 63455)
```

# Aufgabe 3 & 4
Leider konnte ich den bereitgestellten Server nicht testen, darum habe ich
Aufgaben 3 und 4 kombiniert und direkt sowohl client als auch server implementiert.

Die client implementierung findet sich in Datei `tcp_chatclient.py`, die Server Implementierung in
`tcp_chatserver.py`.

Sie funktionieren wie angeregt. Die eingebauten features/Kommandos sind das listen der verbundenen clients,
senden einer Nachricht an einen Teilnehmer nach Namem via `send <name> <msg>`.
Ein `broadcast` Kommando um eine Nachricht an alle
anderen Teilnehmer zu senden, und `quit` um die Sitzung zu verlassen.

Der Server erwartet einen port als eingabe parameter:
`python tcp_chatserver.py 8080`
Die clients kann man mit diesem verbinden, in diesem Beispiel jeweils als eigene
Prozesse, lokal:
`python tcp_chatclient.py 127.0.0.1 8080`

## Beispiel vom ausprobieren:
### Server
```text
Chat server listening on port 8080...
New connection from ('127.0.0.1', 62652)
New connection from ('127.0.0.1', 62688)
New connection from ('127.0.0.1', 62763)
```

### Client 1
```text
python .\tcp_chatclient.py 127.0.0.1 8080
Connected to 127.0.0.1:8080
Welcome! Please register with: register <name>
register Ryu
Registered as 'Ryu'.

Available commands:
  list              - Show connected clients
  send <name> <msg> - Send message to a client
  broadcast <msg>   - Send message to all clients
  quit              - Disconnect

Connected clients: Bingus, Sploingus
broadcast Hadouken
Broadcast sent.
```
### Client 2
```text
python .\tcp_chatclient.py 127.0.0.1 8080
Connected to 127.0.0.1:8080
Welcome! Please register with: register <name>
register Sploingus
Registered as 'Sploingus'.

Available commands:
  list              - Show connected clients
  send <name> <msg> - Send message to a client
  broadcast <msg>   - Send message to all clients
  quit              - Disconnect

Connected clients: Bingus
    Ryu has joined the chat ***
[Ryu (broadcast)]: Hadouken
[Bingus]: I'm hungry
```
### Client 3
```text
python .\tcp_chatclient.py 127.0.0.1 8080
Connected to 127.0.0.1:8080
Welcome! Please register with: register <name>
register Bingus
Registered as 'Bingus'.

Available commands:
  list              - Show connected clients
  send <name> <msg> - Send message to a client
  broadcast <msg>   - Send message to all clients
  quit              - Disconnect

No other clients connected.
*** Sploingus has joined the chat ***
*** Ryu has joined the chat ***
[Ryu (broadcast)]: Hadouken
send Sploingus I'm hungry
Message sent to Sploingus.
```

# Aufgabe 5
Nach der IEEE Definition wird eine 0 durch ein high-low signal und eine 1 durch ein low-high Signal
repräsentiert. Siehe Grafik `manchester.png`.
