import socket
import sys
import threading

SERVER_HOST = '138.68.104.179'
SERVER_PORT = 5000

def receive_messages(c_sock):
    """Empfängt Nachrichten vom Server in einem eigenen Thread und gibt sie aus."""
    while True:
        try:
            data = c_sock.recv(4096)
            if not data:
                print('\n[Verbindung vom Server getrennt]')
                break
            print(data.decode(), end='', flush=True)
        except OSError:
            # Socket wurde geschlossen (z.B. durch den Sende-Thread)
            break

def client(host, port):
    """Verbindet sich mit dem Chat-Server und ermöglicht gleichzeitiges Senden und Empfangen."""
    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as c_sock:
        try:
            c_sock.connect((host, port))
            print(f'[Verbunden mit {host}:{port}]')
        except ConnectionRefusedError:
            print(f'[Fehler] Verbindung zu {host}:{port} abgelehnt.')
            sys.exit(1)

        # Empfangs-Thread starten (läuft parallel zum Senden)
        recv_thread = threading.Thread(target=receive_messages, args=(c_sock,), daemon=True)
        recv_thread.start()

        # Hauptthread: Eingaben lesen und senden
        try:
            for line in sys.stdin:
                message = line.rstrip('\n')
                c_sock.sendall((message + '\n').encode())
        except (BrokenPipeError, OSError):
            pass
        finally:
            print('[Verbindung wird geschlossen]')

def main():
    # Standardmäßig mit dem vorgegebenen Server verbinden
    host = SERVER_HOST
    port = SERVER_PORT

    # Optionale Kommandozeilenargumente: python tcp_chat.py [host] [port]
    if len(sys.argv) == 3:
        host = sys.argv[1]
        port = int(sys.argv[2])
    elif len(sys.argv) == 2:
        port = int(sys.argv[1])
    elif len(sys.argv) != 1:
        print(f'Usage: {sys.argv[0]} [host] [port]')
        print(f'       Standardmäßig wird {SERVER_HOST}:{SERVER_PORT} verwendet.')
        sys.exit(1)

    client(host, port)

if __name__ == '__main__':
    main()
