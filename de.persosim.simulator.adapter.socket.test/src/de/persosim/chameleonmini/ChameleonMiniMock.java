//package de.persosim.chameleonmini;
//
//import java.io.IOException;
//import java.io.InputStream;
//import java.io.OutputStream;
//import java.net.Socket;
//
//import org.globaltester.chameleonmini.serial.SerialHandler;
//
//import de.persosim.simulator.adapter.socket.protocol.ChameleonMiniProtocol;
//import de.persosim.simulator.adapter.socket.ui.chameleonmini.Commands;
//import de.persosim.simulator.utils.HexString;
//
//public class ChameleonMiniMock
//{
//	private String host;
//	private int port;
//	private Socket socket;
//	private InputStream is;
//	private static OutputStream os;
//
//	public static void main(String[] args) throws Exception
//	{
//		ChameleonMiniMock mock = new ChameleonMiniMock("localhost", SerialHandler.CHAMELEON_MINI_DEFAULT_PORT);
//		mock.connect();
//		mock.handle();
//		mock.disconnect();
//	}
//
//	public ChameleonMiniMock(String host, int port)
//	{
//		this.host = host;
//		this.port = port;
//	}
//
//	public void connect() throws IOException
//	{
//		socket = new Socket(host, port);
//		is = socket.getInputStream();
//		os = socket.getOutputStream();
//	}
//
//	public void exchange(byte[] data) throws IOException
//	{
//		System.out.println("Sending: " + HexString.encode(data));
//		ChameleonMiniProtocol.send(data, os);
//		System.out.println("Received: " + HexString.encode(ChameleonMiniProtocol.receive(is)));
//	}
//
//	public void handle() throws IOException
//	{
//		ChameleonMiniProtocol.send(Commands.POWER_ON.getCommand(), os);
//		ChameleonMiniProtocol.send(Commands.RESET.getCommand(), os);
//		exchange(HexString.toByteArray("00a40000"));
//		exchange(HexString.toByteArray("00a40000"));
//		exchange(HexString.toByteArray("00a40000"));
//		ChameleonMiniProtocol.send(Commands.POWER_OFF.getCommand(), os);
//	};
//
//	public void disconnect() throws IOException
//	{
//		socket.close();
//		socket = null;
//	}
//
//}
