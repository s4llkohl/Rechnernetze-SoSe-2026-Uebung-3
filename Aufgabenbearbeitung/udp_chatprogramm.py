import socket
import sys
import threading

def receiveLines(port):
    with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as s_sock:
        s_sock.bind(('0.0.0.0', port))
        while True:
            line, c_address = s_sock.recvfrom(4096)
            line = line.decode().rstrip()
            print(f'Message <{repr(line)}> received from client {c_address}')
            if line.lower() == 'stop':
                break

def sendMessage(host, port, message):
    with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as c_sock:
        c_sock.sendto(message.encode(), (host, port))

def main():
    if len(sys.argv) != 2:
        name = sys.argv[0]
        print(f'Usage: "{name} <listen-port>"')
        print('Then type: send <target-ip> <target-port> <message>')
        sys.exit()

    port = int(sys.argv[1])

    # Start receiver thread
    receiver = threading.Thread(target=receiveLines, args=(port,), daemon=True)
    receiver.start()

    print(f"Listening on port {port}. Type 'send <ip> <port> <message>' to send.")

    # Main loop for sending
    for line in sys.stdin:
        line = line.rstrip()
        if line.lower() == 'stop':
            # Send stop to self to terminate receiver
            sendMessage('127.0.0.1', port, 'stop')
            break
        if line.startswith('send '):
            parts = line.split(' ', 3)
            if len(parts) >= 4:
                _, target_ip, target_port, message = parts
                sendMessage(target_ip, int(target_port), message)
            else:
                print("Usage: send <target-ip> <target-port> <message>")
        else:
            print("Unknown command. Use: send <target-ip> <target-port> <message>")

if __name__ == '__main__':
    main()
