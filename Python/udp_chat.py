import socket
import sys
import threading

PACKET_SIZE = 4096


def receive_loop(sock):
    while True:
        try:
            data, addr = sock.recvfrom(PACKET_SIZE)
            msg = data.decode().rstrip()
            print(f"\n[{addr[0]}:{addr[1]}] {msg}")
        except OSError:
            break


def main():
    if len(sys.argv) not in (2, 4):
        name = sys.argv[0]
        print(f"Usage:")
        print(f"  {name} <listen-port> # kein Standardziel")
        print(f"  {name} <listen-port> <ziel-ip> <ziel-port>  # mit Standardziel")
        sys.exit(1)

    listen_port = int(sys.argv[1])
    default_target = (sys.argv[2], int(sys.argv[3])) if len(sys.argv) == 4 else None

    sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    sock.bind(('0.0.0.0', listen_port))

    t = threading.Thread(target=receive_loop, args=(sock,), daemon=True)
    t.start()

    print(f"Lausche auf Port {listen_port}.")
    if default_target:
        print(f"Standardziel: {default_target[0]}:{default_target[1]}")
        print("Einfach tippen zum Senden. Oder: send <ip> <port> <nachricht>")
    else:
        print("Kein Standardziel. Befehl: send <ip> <port> <nachricht>")
    print("'stop' zum Beenden.\n")

    try:
        for line in sys.stdin:
            line = line.rstrip()
            if line.lower() == 'stop':
                break
            elif line.lower().startswith('send '):
                parts = line.split(' ', 3)
                if len(parts) == 4:
                    _, ip, port_str, msg = parts
                    sock.sendto(msg.encode(), (ip, int(port_str)))
                else:
                    print("Syntax: send <ip> <port> <nachricht>")
            elif default_target:
                sock.sendto(line.encode(), default_target)
            else:
                print("Kein Standardziel gesetzt. Nutze: send <ip> <port> <nachricht>")
    finally:
        sock.close()


if __name__ == '__main__':
    main()
