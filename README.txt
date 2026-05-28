============================================================
Aufgabe 1: Wireshark
====================

Für Aufgabe 1 wurden die vorgegebenen Java-Programme für UDP und TCP lokal auf demselben Rechner getestet. Da beide Programme lokal über 127.0.0.1 kommuniziert haben, wurde in Wireshark der Adapter "Adapter for loopback traffic capture" verwendet.

---

## UDP-Aufzeichnung

Für UDP wurde zuerst ein Empfänger auf Port 6001 gestartet. Danach wurde mit einer zweiten Programminstanz eine Nachricht an 127.0.0.1:6001 gesendet.

Verwendeter Wireshark-Filter:

udp.port == 6001

In der UDP-Aufzeichnung ist Paket 594 relevant.

Paket 594:

* Protokoll: UDP
* Quelladresse: 127.0.0.1
* Zieladresse: 127.0.0.1
* Quellport: 49499
* Zielport: 6001
* Nutzdaten: hello udp

Bei UDP ist zu sehen, dass die Nachricht direkt als Datagramm gesendet wird. Vorher gibt es keinen Verbindungsaufbau. Es gibt also kein SYN, kein SYN/ACK und kein ACK wie bei TCP. UDP sendet die Nachricht direkt an die Zieladresse und den Zielport.

---

## TCP-Aufzeichnung

Für TCP wurde zuerst ein Server auf Port 5001 gestartet. Danach wurde mit einer zweiten Programminstanz eine Verbindung zu 127.0.0.1:5001 aufgebaut und die Nachricht "hello tcp" gesendet.

Verwendeter Wireshark-Filter:

tcp.port == 5001

In der TCP-Aufzeichnung sind die Pakete 350, 351 und 352 für den Verbindungsaufbau relevant.

TCP-Verbindungsaufbau:

* Paket 350: SYN
* Paket 351: SYN, ACK
* Paket 352: ACK

Diese drei Pakete bilden den TCP-Drei-Wege-Handshake. Erst nach diesem Verbindungsaufbau werden die eigentlichen Nutzdaten übertragen.

Paket 353 enthält die gesendeten Anwendungsdaten. In Wireshark ist dort "PSH, ACK" mit Len=11 zu sehen. Das entspricht der gesendeten Nachricht:

hello tcp

Paket 354 ist anschließend ein ACK-Paket vom Empfänger zurück zum Sender. Damit bestätigt TCP den Empfang der Daten.

---

## Vergleich von UDP und TCP

UDP und TCP haben gemeinsam, dass beide IP-Adressen und Portnummern verwenden, um die Kommunikation zwischen Programmen zu ermöglichen. In beiden Tests wurde lokal von 127.0.0.1 nach 127.0.0.1 kommuniziert.

Der wichtigste Unterschied ist, dass UDP verbindungslos arbeitet. Die Nachricht wird direkt als einzelnes Datagramm verschickt. Es findet kein vorheriger Verbindungsaufbau statt und es gibt keine Bestätigung auf Transportebene.

TCP arbeitet dagegen verbindungsorientiert. Vor dem Senden der eigentlichen Nachricht wird zuerst eine Verbindung aufgebaut. Dies ist in den Paketen 350 bis 352 als Drei-Wege-Handshake zu sehen. Danach werden die Daten übertragen und vom Empfänger bestätigt. TCP bietet dadurch eine zuverlässige und geordnete Übertragung, während UDP einfacher und direkter arbeitet.

Zusammengefasst:

* UDP: verbindungslos, kein Handshake, keine eingebaute Bestätigung, einzelne Datagramme
* TCP: verbindungsorientiert, Drei-Wege-Handshake, Bestätigungen, zuverlässiger Datenstrom


============================================================
Aufgabe 2: UDP Chatprogramm
============================================================

Für Aufgabe 2 wurde ein neues Java-Programm mit dem Namen aufgabe2.java erstellt.

Pfad der Datei:

Java - netcat UDP/src/oxoo2a/aufgabe2.java

Das Programm startet eine UDP-Chat-Instanz auf einem lokalen Port. Beim Start wird der Port als Kommandozeilenargument übergeben.

Beispiel:

java oxoo2a.aufgabe2 6001

Das Programm verwendet einen DatagramSocket, der an den angegebenen lokalen Port gebunden wird. Zusätzlich wird ein eigener Empfänger-Thread gestartet. Dieser Thread wartet dauerhaft auf eingehende UDP-Pakete und gibt empfangene Nachrichten zusammen mit der Absenderadresse und dem Absenderport aus.

Dadurch kann das Programm gleichzeitig Nachrichten empfangen und der Benutzer kann im Terminal neue Nachrichten eingeben.

Nachrichten werden mit folgendem Befehl gesendet:

send <Ziel-IP-Adresse> <Ziel-Port> <Nachricht>

Beispiel:

send 127.0.0.1 6002 hello back from 6001

Für den lokalen Test wurden zwei Instanzen gestartet:

Instanz 1:

java oxoo2a.aufgabe2 6001

Instanz 2:

java oxoo2a.aufgabe2 6002

Danach wurde von Port 6002 eine Nachricht an Port 6001 gesendet. Die Instanz auf Port 6001 hat die Nachricht erfolgreich empfangen:

127.0.0.1:6002 -> hello from 6002

Anschließend wurde von Port 6001 eine Antwort an Port 6002 gesendet:

send 127.0.0.1 6002 hello back from 6001

Damit funktioniert das Senden und Empfangen zwischen mehreren UDP-Chat-Instanzen.

Da bei jedem send-Befehl die Ziel-IP-Adresse und der Ziel-Port neu angegeben werden, kann das Programm auch Nachrichten an verschiedene andere Instanzen senden. Damit ist auch die Erweiterung aus Aufgabe 2b umgesetzt.

Das Programm kann mit folgendem Befehl beendet werden:

stop

============================================================
Aufgabe 3: TCP Chat-Client
============================================================

Für Aufgabe 3 wurde ein neues Java-Programm mit dem Namen aufgabe3.java erstellt.

Pfad der Datei:

Java - netcat TCP/src/oxoo2a/aufgabe3.java

Das Programm ist ein TCP-Client. Beim Start bekommt es die IP-Adresse und den Port des Servers als Kommandozeilenargumente.

Beispiel:

java oxoo2a.aufgabe3 127.0.0.1 5001

Der Client erstellt eine TCP-Verbindung zum angegebenen Server. Im Gegensatz zu UDP wird bei TCP nicht jede Nachricht einzeln an eine Zieladresse gesendet, sondern es wird zuerst eine Verbindung aufgebaut. Diese Verbindung bleibt während des Sendens und Empfangens bestehen.

Das Programm verwendet zwei Teile:

1. Ein Empfangs-Thread liest dauerhaft Nachrichten vom Server.
2. Die main-Schleife liest Benutzereingaben aus dem Terminal und sendet sie an den Server.

Dadurch kann der Client gleichzeitig Nachrichten vom Server empfangen und eigene Nachrichten an den Server senden.

Zum lokalen Test wurde zuerst der vorhandene TCP-Server auf Port 5001 gestartet:

java oxoo2a.Main -l 5001

Danach wurde der neue TCP-Client gestartet:

java oxoo2a.aufgabe3 127.0.0.1 5001

Anschließend wurde folgende Nachricht gesendet:

hello from aufgabe3

Die Nachricht kam beim TCP-Server an. Damit wurde getestet, dass der Client eine TCP-Verbindung aufbauen und Nachrichten über diese Verbindung senden kann.

Der Client kann mit folgendem Befehl beendet werden:

stop

Wenn die Verbindung beendet wird, gibt das Programm aus:

Verbindung zum Server wurde beendet.


============================================================
Aufgabe 4: TCP Chat-Server
============================================================

Für Aufgabe 4 wurde ein neues Java-Programm mit dem Namen aufgabe4.java erstellt.

Pfad der Datei:

Java - netcat TCP/src/oxoo2a/aufgabe4.java

Das Programm ist ein eigener TCP-Chat-Server. Der Server wird mit der Option -l und einer Portnummer gestartet.

Beispiel:

java oxoo2a.aufgabe4 -l 5001

Nach dem Start erstellt der Server einen ServerSocket und wartet auf eingehende TCP-Verbindungen. Für jede neue Client-Verbindung wird ein eigener Thread gestartet. Dadurch können mehrere Clients gleichzeitig mit dem Server verbunden sein.

Jeder Client muss sich zuerst mit einem Namen registrieren:

register <Name>

Beispiel:

register Majd

Der Server speichert registrierte Clients in einer ConcurrentHashMap. Dabei wird der Name des Clients dem jeweiligen ClientHandler zugeordnet. Dadurch kann der Server später anhand des Namens den richtigen Empfänger finden.

Nach der Registrierung können Nachrichten mit folgendem Befehl verschickt werden:

send <Empfängername> <Nachricht>

Beispiel:

send Test hallo test

Der Server sucht dann in der Map nach dem Empfänger mit dem Namen Test. Wenn der Empfänger existiert, leitet der Server die Nachricht an diesen Client weiter.

Beim Empfänger erscheint dann zum Beispiel:

Nachricht von Majd: hallo test

Beim Sender erscheint eine Bestätigung:

Nachricht an Test gesendet.

Zum lokalen Test wurde zuerst der Server gestartet:

java oxoo2a.aufgabe4 -l 5001

Danach wurden zwei Clients mit dem TCP-Client aus Aufgabe 3 gestartet:

java oxoo2a.aufgabe3 127.0.0.1 5001
java oxoo2a.aufgabe3 127.0.0.1 5001

Der erste Client wurde als Majd registriert:

register Majd

Der zweite Client wurde als Test registriert:

register Test

Danach wurde von Majd eine Nachricht an Test gesendet:

send Test hallo test

Der Client Test hat die Nachricht erfolgreich empfangen:

Nachricht von Majd: hallo test

Anschließend wurde von Test eine Nachricht an Majd gesendet:

send Majd hallo majd

Der Client Majd hat die Nachricht erfolgreich empfangen:

Nachricht von Test: hallo majd

Damit funktionieren die Registrierung neuer Clients und das Versenden von Nachrichten an verbundene Clients.

Zusätzlich wurden einfache Fehlerfälle berücksichtigt:
- Senden ohne vorherige Registrierung
- Registrierung mit bereits vergebenem Namen
- Senden an einen nicht vorhandenen Empfänger
- unbekannte Befehle

Der Server entfernt einen Client wieder aus der Client-Liste, wenn die Verbindung beendet wird.