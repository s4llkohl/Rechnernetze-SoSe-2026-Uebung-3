import socket
import threading

clients = {}  # name -> connection
clients_lock = threading.Lock()

def broadcast(message, exclude=None):
    with clients_lock:
        for name, conn in clients.items():
            if name != exclude:
                try:
                    conn.sendall(message.encode())
                except:
                    pass

def handle_client(conn, addr):
    name = None
    try:
        conn.sendall(b"Welcome! Please register with: register <name>\n")

        while True:
            data = conn.recv(4096)
            if not data:
                break

            message = data.decode().rstrip()

            if message.startswith('register '):
                requested_name = message.split(' ', 1)[1]
                with clients_lock:
                    if requested_name in clients:
                        conn.sendall(b"Name already taken. Try another.\n")
                        continue
                    clients[requested_name] = conn
                    name = requested_name

                conn.sendall(f"Registered as '{name}'.\n".encode())
                conn.sendall(b"\nAvailable commands:\n")
                conn.sendall(b"  list              - Show connected clients\n")
                conn.sendall(b"  send <name> <msg> - Send message to a client\n")
                conn.sendall(b"  broadcast <msg>   - Send message to all clients\n")
                conn.sendall(b"  quit              - Disconnect\n\n")

                with clients_lock:
                    others = [n for n in clients.keys() if n != name]
                if others:
                    conn.sendall(f"Connected clients: {', '.join(others)}\n".encode())
                else:
                    conn.sendall(b"No other clients connected.\n")

                broadcast(f"*** {name} has joined the chat ***\n", exclude=name)

            elif name is None:
                conn.sendall(b"Please register first with: register <name>\n")

            elif message == 'list':
                with clients_lock:
                    others = [n for n in clients.keys() if n != name]
                if others:
                    conn.sendall(f"Connected clients: {', '.join(others)}\n".encode())
                else:
                    conn.sendall(b"No other clients connected.\n")

            elif message.startswith('send '):
                parts = message.split(' ', 2)
                if len(parts) >= 3:
                    _, target, msg = parts
                    with clients_lock:
                        target_conn = clients.get(target)
                    if target_conn:
                        try:
                            target_conn.sendall(f"[{name}]: {msg}\n".encode())
                            conn.sendall(f"Message sent to {target}.\n".encode())
                        except:
                            conn.sendall(f"Failed to send to {target}.\n".encode())
                    else:
                        conn.sendall(f"User '{target}' not found.\n".encode())
                else:
                    conn.sendall(b"Usage: send <name> <message>\n")

            elif message.startswith('broadcast '):
                msg = message.split(' ', 1)[1]
                broadcast(f"[{name} (broadcast)]: {msg}\n", exclude=name)
                conn.sendall(b"Broadcast sent.\n")

            elif message == 'quit':
                conn.sendall(b"Goodbye!\n")
                break

            else:
                conn.sendall(b"Unknown command. Use: list, send, broadcast, quit\n")

    except Exception as e:
        print(f"Error with {addr}: {e}")

    finally:
        if name:
            with clients_lock:
                if name in clients:
                    del clients[name]
            broadcast(f"*** {name} has left the chat ***\n")
        conn.close()
        print(f"Connection closed: {addr}")

def main():
    import sys
    if len(sys.argv) != 2:
        print(f"Usage: {sys.argv[0]} <port>")
        sys.exit(1)

    port = int(sys.argv[1])

    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as server:
        server.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
        server.bind(('0.0.0.0', port))
        server.listen(5)
        print(f"Chat server listening on port {port}...")

        while True:
            conn, addr = server.accept()
            print(f"New connection from {addr}")
            thread = threading.Thread(target=handle_client, args=(conn, addr))
            thread.daemon = True
            thread.start()

if __name__ == '__main__':
    main()
