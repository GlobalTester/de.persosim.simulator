package de.persosim.simulator.adapter.socket.ui.chameleonmini;

import java.util.List;

import org.globaltester.logging.BasicLogger;
import org.globaltester.logging.tags.LogLevel;
import org.globaltester.logging.tags.LogTag;

import de.persosim.driver.connector.IfdComm;
import de.persosim.driver.connector.pcsc.PcscListener;
import de.persosim.simulator.adapter.socket.ui.Activator;
import de.persosim.simulator.adapter.socket.ui.handlers.ChameleonMiniHandler;
import de.persosim.simulator.log.PersoSimLogTags;

public class ChameleonMiniComm implements IfdComm
{
	@Override
	public void stop()
	{
		BasicLogger.log("Chameleon Mini Comm stop", LogLevel.TRACE, new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CHAMELEON_MINI_TAG_ID));
		Activator.stopChameleonMini();
	}

	@Override
	public void start()
	{
		BasicLogger.log("Chameleon Mini Comm start", LogLevel.TRACE, new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CHAMELEON_MINI_TAG_ID));
		Activator.startChameleonMini();
	}

	@Override
	public void setListeners(List<PcscListener> listeners)
	{
		// Do nothing, we do not actually simulate a PCSC reader
	}

	@Override
	public void reset()
	{
		BasicLogger.log("Chameleon Mini Comm reset", LogLevel.TRACE, new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CHAMELEON_MINI_TAG_ID));
		if (Activator.isChameleonMiniRunning())
			Activator.stopChameleonMini();
		Activator.startChameleonMini();
	}

	@Override
	public boolean isRunning()
	{
		boolean isRunning = Activator.isChameleonMiniRunning();
		BasicLogger.log("Chameleon Mini Comm is running: " + isRunning, LogLevel.TRACE, new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CHAMELEON_MINI_TAG_ID));
		return isRunning;
	}

	@Override
	public String getUserString()
	{
		return "Chameleon Mini Adapter";
	}

	@Override
	public String getName()
	{
		return ChameleonMiniHandler.NAME;
	}
}
