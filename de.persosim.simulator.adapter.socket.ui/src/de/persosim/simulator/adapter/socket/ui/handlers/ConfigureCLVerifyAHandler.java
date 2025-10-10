
package de.persosim.simulator.adapter.socket.ui.handlers;

import org.eclipse.e4.core.di.annotations.Execute;
import org.eclipse.swt.widgets.Shell;

import de.persosim.simulator.adapter.socket.ui.parts.ConfigCLVerifyADialog;

public class ConfigureCLVerifyAHandler
{
	@Execute
	public void execute(Shell shell)
	{
		// configuration dialog
		ConfigCLVerifyADialog dialog = new ConfigCLVerifyADialog(shell);
		dialog.open();
	}

}