import socket
import sys
import threading

def receive_messages(sock):
    while True:
        try:
            data = sock.recv(4096)
            if not data:
                print("\nDisconnected from server.")
                break
            print(data.decode(), end='')
        except:
            break

def main():
    if len(sys.argv) != 3:
        print(f"Usage: {sys.argv[0]} <server-ip> <server-port>")
        sys.exit(1)

    host = sys.argv[1]
    port = int(sys.argv[2])

    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as sock:
        try:
            sock.connect((host, port))
            print(f"Connected to {host}:{port}")
        except Exception as e:
            print(f"Failed to connect: {e}")
            sys.exit(1)

        # Start receiver thread
        receiver = threading.Thread(target=receive_messages, args=(sock,))
        receiver.daemon = True
        receiver.start()

        # Main loop for sending
        try:
            for line in sys.stdin:
                line = line.rstrip()
                if not line:
                    continue
                sock.sendall(line.encode())
                if line == 'quit':
                    break
        except KeyboardInterrupt:
            print("\nDisconnecting...")
            try:
                sock.sendall(b'quit')
            except:
                pass

if __name__ == '__main__':
    main()
