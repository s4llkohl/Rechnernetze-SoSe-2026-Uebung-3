import socket
import sys
import threading


def receive_loop(sock):
    buffer = ""
    while True:
        try:
            data = sock.recv(4096).decode()
            if not data:
                print("\n Verbindung zum Server getrennt")
                break
            buffer += data
            while '\n' in buffer:
                line, buffer = buffer.split('\n', 1)
                print(line.rstrip())
        except OSError:
            break


def main():
    host = "138.68.104.179"
    port = 5000
    if len(sys.argv) == 3:
        host = sys.argv[1]
        port = int(sys.argv[2])

    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as sock:
        sock.connect((host, port))
        print(f"Verbunden mit {host}:{port}")

        t = threading.Thread(target=receive_loop, args=(sock,), daemon=True)
        t.start()

        try:
            for line in sys.stdin:
                line = line.rstrip()
                if not line:
                    continue
                sock.sendall((line + '\n').encode())
                if line.lower() in ('quit', 'exit'):
                    break
        except (BrokenPipeError, OSError):
            pass


if __name__ == '__main__':
    main()
