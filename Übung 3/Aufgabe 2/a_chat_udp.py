import socket
import sys
import threading

BUFFER_SIZE = 4096
STOP_COMMAND = 'stop'

stop_event = threading.Event()


def receive_thread(sock):
    while not stop_event.is_set():
        try:
            sock.settimeout(1.0)
            data, addr = sock.recvfrom(BUFFER_SIZE)
            message = data.decode().rstrip()
            print(f'\r[{addr[0]}:{addr[1]}] {message}')
            print('> ', end='', flush=True)
            if message.lower() == STOP_COMMAND:
                print(f'\r[System] {addr[0]}:{addr[1]} hat die Verbindung beendet.')
                print('> ', end='', flush=True)
        except socket.timeout:
            continue
        except OSError:
            break


def send_to(sock, peer_host, peer_port, message):
    try:
        sock.sendto(message.encode(), (peer_host, peer_port))
    except OSError as e:
        print(f'[Fehler] Konnte nicht senden an {peer_host}:{peer_port} — {e}')


def input_thread(sock):
    while not stop_event.is_set():
        try:
            print('> ', end='', flush=True)
            line = sys.stdin.readline()
            if not line:
                stop_event.set()
                break
            line = line.rstrip()
            if not line:
                continue

            parts = line.split(' ', 3)
            command = parts[0].lower()

            if command == STOP_COMMAND:
                print('[System] Chat beendet.')
                stop_event.set()
                break

            elif command == 'help':
                print_help()

            elif command == 'send':
                if len(parts) < 4:
                    print('[Fehler] Verwendung: send <ip> <port> <nachricht>')
                    continue
                _, peer_host, peer_port_str, message = parts
                try:
                    peer_port = int(peer_port_str)
                except ValueError:
                    print(f'[Fehler] Ungültiger Port: {peer_port_str}')
                    continue
                send_to(sock, peer_host, peer_port, message)

            else:
                print('[Hinweis] Unbekannter Befehl. Tippe "help" für eine Übersicht.')

        except OSError:
            break


def print_help():
    print(
        '\n[Hilfe]'
        '\n  send <ip> <port> <nachricht>  — Nachricht senden'
        '\n  stop                          — Programm beenden'
        '\n  help                          — Diese Hilfe anzeigen\n'
    )


def run_chat(local_port):
    with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as sock:
        sock.bind(('0.0.0.0', local_port))
        print(f'[System] Lausche auf Port {local_port}.')
        print_help()

        t_recv = threading.Thread(target=receive_thread, args=(sock,), daemon=True)
        t_input = threading.Thread(target=input_thread, args=(sock,), daemon=True)

        t_recv.start()
        t_input.start()

        stop_event.wait()
        t_input.join(timeout=1)
        t_recv.join(timeout=1)


def main():
    if len(sys.argv) != 2:
        print(f'Verwendung: python {sys.argv[0]} <eigener_port>')
        sys.exit(1)

    try:
        local_port = int(sys.argv[1])
    except ValueError:
        print('Fehler: Port muss eine ganze Zahl sein.')
        sys.exit(1)

    run_chat(local_port)


if __name__ == '__main__':
    main()
