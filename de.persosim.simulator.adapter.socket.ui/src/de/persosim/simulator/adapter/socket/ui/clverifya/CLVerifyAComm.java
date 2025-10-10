package de.persosim.simulator.adapter.socket.ui.clverifya;

import java.util.List;

import org.globaltester.logging.BasicLogger;
import org.globaltester.logging.tags.LogLevel;
import org.globaltester.logging.tags.LogTag;

import de.persosim.driver.connector.IfdComm;
import de.persosim.driver.connector.pcsc.PcscListener;
import de.persosim.simulator.adapter.socket.ui.Activator;
import de.persosim.simulator.adapter.socket.ui.handlers.CLVerifyAHandler;
import de.persosim.simulator.log.PersoSimLogTags;

public class CLVerifyAComm implements IfdComm
{
	@Override
	public void stop()
	{
		BasicLogger.log("CL Verify A Comm stop", LogLevel.TRACE, new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CLVERIFYA_TAG_ID));
		Activator.stopCLVerifyA();
	}

	@Override
	public void start()
	{
		BasicLogger.log("CL Verify A Comm start", LogLevel.TRACE, new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CLVERIFYA_TAG_ID));
		Activator.startCLVerifyA();
	}

	@Override
	public void setListeners(List<PcscListener> listeners)
	{
		// Do nothing, we do not actually simulate a PCSC reader
	}

	@Override
	public void reset()
	{
		BasicLogger.log("CL Verify A Comm reset", LogLevel.TRACE, new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CLVERIFYA_TAG_ID));
		if (Activator.isCLVerifyARunning())
			Activator.stopCLVerifyA();
		Activator.startCLVerifyA();
	}

	@Override
	public boolean isRunning()
	{
		boolean isRunning = Activator.isCLVerifyARunning();
		BasicLogger.log("CL Verify A Comm is running: " + isRunning, LogLevel.TRACE, new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CLVERIFYA_TAG_ID));
		return isRunning;
	}

	@Override
	public String getUserString()
	{
		return "CL Verify A Adapter";
	}

	@Override
	public String getName()
	{
		return CLVerifyAHandler.NAME;
	}
}
