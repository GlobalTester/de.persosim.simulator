package de.persosim.simulator.adapter.socket.protocol;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintStream;
import java.net.SocketException;

import org.globaltester.simulator.Simulator;

import de.persosim.simulator.CommandParser;
import de.persosim.simulator.adapter.socket.SimulatorProvider;
import de.persosim.simulator.utils.HexString;

public class ChameleonMiniProtocol implements SocketProtocol
{
	SimulatorProvider simProvider;

	public ChameleonMiniProtocol(SimulatorProvider simProvider)
	{
		this.simProvider = simProvider;
	}

	@Override
	public boolean handleConnectionExchange(InputStream inputStream, OutputStream outputStream) throws IOException
	{
		BufferedReader in = new BufferedReader(new InputStreamReader(inputStream));
		PrintStream out = new PrintStream(outputStream);

		// read APDU from socket
		String apduLine = null;
		try {
			apduLine = in.readLine();
		}
		catch (SocketException e) {
			// if the other side closed the the connection, this is expected behavior
		}

		if (apduLine == null) {
			// connection closed by peer
			return false;
		}

		// parse hex APDU
		byte[] apdu = null;
		byte[] response = new byte[] { 0x6F, 0x23 };
		try {
			apdu = HexString.toByteArray(apduLine);
		}
		catch (RuntimeException e) {
			CommandParser.showExceptionToUser(e);
			// nothing else needs to be done, will lead to an empty
			// apdu==null, thus no processing is done and the default SW
			// 6F23 is returned
		}

		// process the APDU, generate response


		Simulator sim = simProvider.getSimulator();
		// if there is a simulator available, get the response
		if (sim != null) {
			response = sim.processCommand(apdu);
		}

		// encode response and return it
		String respLine = HexString.encode(response);
		out.println(respLine);
		out.flush();
		return true;
	}
}
