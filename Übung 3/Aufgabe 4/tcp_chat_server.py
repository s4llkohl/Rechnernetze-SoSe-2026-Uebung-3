import socket
import sys
import threading

# ----------------------------------------------------------------------
# Gemeinsam genutzter Zustand (thread-sicher durch Lock)
# ----------------------------------------------------------------------
clients_lock = threading.Lock()
# { name: socket }
clients = {}


# ======================================================================
# SERVER
# ======================================================================

def send_to(sock, message: str):
    """Hilfsfunktion: sendet eine Zeile (mit Newline) an einen Socket."""
    try:
        sock.sendall((message + '\n').encode())
    except OSError:
        pass


def broadcast(message: str, exclude_name: str = None):
    """Sendet eine Nachricht an alle registrierten Clients (optional einen ausschließen)."""
    with clients_lock:
        for name, sock in clients.items():
            if name != exclude_name:
                send_to(sock, message)


def handle_client(c_sock, c_address):
    """
    Wird in einem eigenen Thread für jeden verbundenen Client ausgeführt.

    Protokoll:
        1. Server fordert Registrierung an: "register <Name>"
        2. Nach erfolgreicher Registrierung stehen folgende Befehle zur Verfügung:
             send <Empfänger> <Nachricht>   – Direktnachricht
             list                           – Liste aller aktiven Clients
             quit                           – Verbindung trennen
    """
    client_name = None

    try:
        # --- Schritt 1: Registrierung ---
        send_to(c_sock, 'Willkommen! Bitte registrieren Sie sich mit: register <IhrName>')

        while client_name is None:
            data = c_sock.recv(4096)
            if not data:
                return                          # Verbindung sofort getrennt
            line = data.decode().strip()

            parts = line.split(maxsplit=1)
            if len(parts) == 2 and parts[0].lower() == 'register':
                name = parts[1].strip()

                with clients_lock:
                    if name in clients:
                        send_to(c_sock, f'[Fehler] Name "{name}" ist bereits vergeben. Bitte anderen Namen wählen.')
                        continue
                    clients[name] = c_sock
                    client_name = name

                # Bestätigung + Befehlsliste an neuen Client
                with clients_lock:
                    active = list(clients.keys())
                send_to(c_sock, f'[Server] Registrierung erfolgreich. Willkommen, {client_name}!')
                send_to(c_sock, '[Server] Verfügbare Befehle:')
                send_to(c_sock, '  send <Empfänger> <Nachricht>  – Nachricht an einen Client senden')
                send_to(c_sock, '  list                          – Alle aktiven Clients anzeigen')
                send_to(c_sock, '  quit                          – Verbindung trennen')
                send_to(c_sock, f'[Server] Aktive Clients: {", ".join(active)}')

                # Alle anderen informieren
                broadcast(f'[Server] {client_name} hat den Chat betreten.', exclude_name=client_name)
                print(f'[Server] {client_name} ({c_address}) registriert. Aktive Clients: {len(active)}')

            else:
                send_to(c_sock, '[Fehler] Bitte zuerst registrieren: register <IhrName>')

        # --- Schritt 2: Befehle entgegennehmen ---
        while True:
            data = c_sock.recv(4096)
            if not data:
                break                           # Client hat Verbindung getrennt

            line = data.decode().strip()
            if not line:
                continue

            parts = line.split(maxsplit=2)
            cmd = parts[0].lower()

            # -- send <Empfänger> <Nachricht> --
            if cmd == 'send':
                if len(parts) < 3:
                    send_to(c_sock, '[Fehler] Verwendung: send <Empfänger> <Nachricht>')
                    continue
                recipient = parts[1]
                message   = parts[2]

                with clients_lock:
                    recipient_sock = clients.get(recipient)

                if recipient_sock is None:
                    send_to(c_sock, f'[Fehler] Client "{recipient}" nicht gefunden oder nicht verbunden.')
                elif recipient == client_name:
                    send_to(c_sock, '[Fehler] Sie können keine Nachricht an sich selbst senden.')
                else:
                    send_to(recipient_sock, f'[{client_name} -> {recipient}] {message}')
                    send_to(c_sock,         f'[Du -> {recipient}] {message}')
                    print(f'[Server] {client_name} -> {recipient}: {message}')

            # -- list --
            elif cmd == 'list':
                with clients_lock:
                    active = list(clients.keys())
                send_to(c_sock, f'[Server] Aktive Clients ({len(active)}): {", ".join(active)}')

            # -- quit --
            elif cmd == 'quit':
                send_to(c_sock, '[Server] Auf Wiedersehen!')
                break

            # -- unbekannter Befehl --
            else:
                send_to(c_sock, f'[Fehler] Unbekannter Befehl: "{cmd}". Bekannte Befehle: send, list, quit')

    except OSError as e:
        print(f'[Server] Verbindungsfehler bei {c_address}: {e}')

    finally:
        # Client aus der Liste entfernen und alle benachrichtigen
        if client_name:
            with clients_lock:
                clients.pop(client_name, None)
            broadcast(f'[Server] {client_name} hat den Chat verlassen.')
            print(f'[Server] {client_name} ({c_address}) getrennt. Aktive Clients: {len(clients)}')
        c_sock.close()


def server(port):
    """Startet den TCP-Chat-Server und akzeptiert eingehende Verbindungen."""
    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s_sock:
        s_sock.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
        s_sock.bind(('0.0.0.0', port))
        s_sock.listen()
        print(f'[Server] TCP-Chat-Server läuft auf Port {port} ...')

        while True:
            c_sock, c_address = s_sock.accept()
            print(f'[Server] Neue Verbindung von {c_address}')
            t = threading.Thread(target=handle_client, args=(c_sock, c_address), daemon=True)
            t.start()


# ======================================================================
# CLIENT
# ======================================================================

def receive_messages(c_sock):
    """Empfängt Nachrichten vom Server (läuft in eigenem Thread)."""
    while True:
        try:
            data = c_sock.recv(4096)
            if not data:
                print('\n[Verbindung vom Server getrennt]')
                break
            print(data.decode(), end='', flush=True)
        except OSError:
            break


def client(host, port):
    """Verbindet sich mit dem Chat-Server."""
    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as c_sock:
        try:
            c_sock.connect((host, port))
            print(f'[Client] Verbunden mit {host}:{port}')
        except ConnectionRefusedError:
            print(f'[Fehler] Verbindung zu {host}:{port} abgelehnt.')
            sys.exit(1)

        # Empfangs-Thread (Daemon: wird beendet wenn Hauptthread endet)
        recv_thread = threading.Thread(target=receive_messages, args=(c_sock,), daemon=True)
        recv_thread.start()

        # Hauptthread: stdin lesen und senden
        try:
            for line in sys.stdin:
                message = line.rstrip('\n')
                c_sock.sendall((message + '\n').encode())
                if message.strip().lower() == 'quit':
                    break
        except (BrokenPipeError, OSError):
            pass
        finally:
            print('[Client] Verbindung wird geschlossen.')


# ======================================================================
# MAIN
# ======================================================================

def main():
    if len(sys.argv) < 3:
        print(f'Verwendung: {sys.argv[0]} -l <port>         (Server starten)')
        print(f'            {sys.argv[0]} <host> <port>      (Client verbinden)')
        sys.exit(1)

    port = int(sys.argv[2])

    if sys.argv[1].lower() == '-l':
        server(port)
    else:
        client(sys.argv[1], port)


if __name__ == '__main__':
    main()
