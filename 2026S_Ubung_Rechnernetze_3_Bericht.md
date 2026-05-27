# Rechnernetze 2026-SS - Übungsblatt 03
`#19D9DA - s4joregn`


## Aufgabe 1 - Wireshark
Die Hauptunterschiede zwischen UDP und TCP liegen in der Art und Weise, wie sie Daten übertragen:

- UDP: Sendet Daten ohne Bestätigung, was bedeutet, dass es keine Garantie dafür gibt, dass alle Daten korrekt und vollständig ankommen. Dies macht es ideal für Echtzeitanwendungen, wo die Latenz wichtig ist.

## Aufgabe 2: UDP Chatprogramm
Leider konnte ich den Server unter der IP 138.68.104.179 trotz funktionierendem VPN ins Uni-Netz nicht erreichen.
## Aufgabe 3: TCP Chat-Client
wie A2
## Aufgabe 4: TCP Chat-Server
wie A2
## Aufgabe 5: Manchester-Code

     During the first half of the bit-symbol, the encoded signal is the logical complement of the bit value being encoded. During the second half of the bit-symbol, the encoded signal is the uncomplemented value of the bit being encoded.
https://einstein.informatik.uni-oldenburg.de/rechnernetze/manchester.htm

### Bitfolge
```
Clock:         10|10|10|10|10|10|10|10|10|10|10|10|10|10
Data:          00|11|11|00|11|00|00|11|00|11|00|11|11|00
MC-G.F.Thomas: 01|10|10|01|10|01|01|10|01|10|01|10|10|01
MC-IEEE 802.3: 10|01|01|10|01|10|10|01|10|01|10|01|01|10

```
