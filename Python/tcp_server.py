import socket
import sys
import threading

clients: dict[str, socket.socket] = {}
clients_lock = threading.Lock()


def broadcast(msg: str, exclude: str | None = None):
    with clients_lock:
        for name, sock in list(clients.items()):
            if name != exclude:
                try:
                    sock.sendall(msg.encode())
                except OSError:
                    pass


def handle_client(conn: socket.socket, addr):
    name: str | None = None
    buffer = ""
    try:
        conn.sendall("Willkommen! Bitte registrieren mit: register <IhrName>\n".encode())

        while True:
            data = conn.recv(4096).decode()
            if not data:
                break
            buffer += data

            while '\n' in buffer:
                line, buffer = buffer.split('\n', 1)
                line = line.rstrip()
                if not line:
                    continue

                if name is None:
                    if line.lower().startswith("register "):
                        requested_name = line.split(' ', 1)[1].strip()
                        with clients_lock:
                            if requested_name in clients:
                                conn.sendall(f"Name '{requested_name}' ist bereits vergeben.\n".encode())
                                continue
                            clients[requested_name] = conn
                            name = requested_name
                        with clients_lock:
                            active = ', '.join(clients.keys())
                        conn.sendall(
                            f"Registriert als '{name}'.\n"
                            f"Befehle: send <Name> <Nachricht> | list | quit\n"
                            f"Aktive Clients: {active}\n"
                            .encode()
                        )
                        print(f"[+] {name} ({addr[0]}:{addr[1]}) verbunden")
                        broadcast(f"[Server] {name} ist dem Chat beigetreten.\n", exclude=name)
                    else:
                        conn.sendall("Bitte zuerst registrieren: register <IhrName>\n".encode())

                else:
                    if line.lower() == "list":
                        with clients_lock:
                            active = ', '.join(clients.keys())
                        conn.sendall(f"Aktive Clients: {active}\n".encode())

                    elif line.lower().startswith("send "):
                        parts = line.split(' ', 2)
                        if len(parts) == 3:
                            _, recipient, msg = parts
                            with clients_lock:
                                target = clients.get(recipient)
                            if target:
                                target.sendall(f"[{name}] {msg}\n".encode())
                                conn.sendall(f"Nachricht an {recipient} gesendet.\n".encode())
                            else:
                                conn.sendall(f"Fehler: '{recipient}' nicht gefunden.\n".encode())
                        else:
                            conn.sendall("Syntax: send <Name> <Nachricht>\n".encode())

                    elif line.lower() in ("quit", "exit"):
                        conn.sendall("Auf Wiedersehen!\n".encode())
                        return

                    else:
                        conn.sendall(
                            "Unbekannter Befehl. Verfügbar: send <Name> <Nachricht> | list | quit\n"
                            .encode()
                        )

    except (ConnectionResetError, OSError):
        pass
    finally:
        if name:
            with clients_lock:
                clients.pop(name, None)
            print(f"[-] {name} getrennt")
            broadcast(f"[Server] {name} hat den Chat verlassen.\n")
        conn.close()


def main():
    port = int(sys.argv[1]) if len(sys.argv) == 2 else 9000

    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as server:
        server.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
        server.bind(('0.0.0.0', port))
        server.listen()
        print(f"TCP Chat-Server läuft auf Port {port}. Warte auf Verbindungen...")

        while True:
            conn, addr = server.accept()
            t = threading.Thread(target=handle_client, args=(conn, addr), daemon=True)
            t.start()


if __name__ == '__main__':
    main()
