
package de.persosim.simulator.adapter.socket.ui.handlers;

import org.eclipse.e4.core.di.annotations.Execute;
import org.eclipse.swt.widgets.Shell;

import de.persosim.simulator.adapter.socket.ui.parts.ConfigChameleonMiniDialog;

public class ConfigureChameleonMiniHandler
{
	@Execute
	public void execute(Shell shell)
	{
		// configuration dialog
		ConfigChameleonMiniDialog dialog = new ConfigChameleonMiniDialog(shell);
		dialog.open();
	}

}