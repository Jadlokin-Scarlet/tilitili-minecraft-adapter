package club.tilitili.minecraft.util;

import javax.net.SocketFactory;
import java.io.IOException;
import java.net.ConnectException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.UnknownHostException;

public class Test {
	public static void main(String[] args) throws UnknownHostException,
			IOException {
		boolean open = true;
		Socket socket = SocketFactory.getDefault().createSocket();
		try {
			socket.setSoTimeout(5000);
			socket.connect(new InetSocketAddress("127.0.0.1", 25565));
			socket.close();
		} catch (ConnectException e) {
			open = false;
			System.err.println(e);
		}

		System.out.println(open);
	}
}
