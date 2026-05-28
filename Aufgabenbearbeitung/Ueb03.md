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

