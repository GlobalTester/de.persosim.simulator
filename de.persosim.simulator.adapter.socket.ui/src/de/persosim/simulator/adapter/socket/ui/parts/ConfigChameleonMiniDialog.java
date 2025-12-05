package de.persosim.simulator.adapter.socket.ui.parts;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.viewers.ArrayContentProvider;
import org.eclipse.jface.viewers.ComboViewer;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.viewers.LabelProvider;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.globaltester.logging.BasicLogger;
import org.globaltester.logging.tags.LogLevel;

import com.fazecast.jSerialComm.SerialPort;

import de.persosim.simulator.log.PersoSimLogTags;
import de.persosim.simulator.preferences.PersoSimPreferenceManager;

public class ConfigChameleonMiniDialog extends Dialog
{
	private static final String DIALOG_NAME = "PersoSim - Configure Chameleon Mini";

	private String serialPort;

	public ConfigChameleonMiniDialog(Shell parentShell)
	{
		super(parentShell);
		BasicLogger.log(DIALOG_NAME + " dialog opened", LogLevel.INFO, PersoSimLogTags.CHAMELEON_MINI);
	}

	@Override
	protected void createButtonsForButtonBar(Composite parent)
	{
		Button button = createButton(parent, IDialogConstants.OK_ID, IDialogConstants.OK_LABEL, true);
		button.addListener(SWT.Selection, e -> BasicLogger.log(DIALOG_NAME + " dialog closed", LogLevel.INFO, PersoSimLogTags.CHAMELEON_MINI));
	}

	@Override
	protected boolean isResizable()
	{
		return true;
	}

	@Override
	protected void handleShellCloseEvent()
	{
		super.handleShellCloseEvent();
		BasicLogger.log(DIALOG_NAME + " closed", LogLevel.INFO, PersoSimLogTags.CHAMELEON_MINI);
	}

	@Override
	protected Control createDialogArea(Composite parentComposite)
	{
		final Composite parent = parentComposite;

		Composite container = (Composite) super.createDialogArea(parent);
		GridData containerData = new GridData(GridData.FILL, GridData.FILL, true, false);
		containerData.minimumWidth = 400;
		containerData.horizontalSpan = 1;

		container.setLayoutData(containerData);
		GridLayout layout = new GridLayout(2, false);
		container.setLayout(layout);

		SerialPort[] serialPorts = SerialPort.getCommPorts();
		Object[] menuEntries = new Object[serialPorts.length + 1];
		menuEntries[0] = org.globaltester.chameleonmini.PreferenceConstants.CHAMELEON_MINI_AUTODETECT;
		for (var i = 1; i <= serialPorts.length; i++) {
			menuEntries[i] = serialPorts[i-1];
		}

		Label comPortLabel = new Label(container, SWT.NONE);
		comPortLabel.setLayoutData(new GridData(SWT.BEGINNING, SWT.CENTER, false, false));
		comPortLabel.setText("Serial Port:");

		final ComboViewer viewer = new ComboViewer(container, SWT.READ_ONLY);
		viewer.setContentProvider(ArrayContentProvider.getInstance());
		viewer.setLabelProvider(new LabelProvider() {
			@Override
			public String getText(Object element)
			{
				if (element instanceof SerialPort) {
					return ((SerialPort) element).getSystemPortName();
				}
				return element.toString();
			}
		});
		viewer.getControl().setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));

		viewer.setInput(menuEntries);

		serialPort = PersoSimPreferenceManager.getPreference(org.globaltester.chameleonmini.PreferenceConstants.CHAMELEON_MINI_COM_PORT);
		if (serialPort == null || serialPort.equals(menuEntries[0]))
			viewer.setSelection(new StructuredSelection(menuEntries[0]));
		else {
			SerialPort serialPortFound = null;
			for (SerialPort s : serialPorts) {
				if (serialPort.equals(s.getSystemPortName())) {
					serialPortFound = s;
				}
			}
			if (serialPortFound != null)
				viewer.setSelection(new StructuredSelection(serialPortFound), true);
			else {
				BasicLogger.log("Chameleon Mini - Serial port '" + serialPort + "' not available.", LogLevel.WARN, PersoSimLogTags.CHAMELEON_MINI);
			}
		}

		viewer.addSelectionChangedListener(event -> {
			IStructuredSelection selection = (IStructuredSelection) event.getSelection();
			if (!selection.isEmpty()) {
				Object firstElement = selection.getFirstElement();
				if (firstElement instanceof SerialPort s) {
					serialPort = s.getSystemPortName();
				} else {
					serialPort = firstElement.toString();
				}
			}
		});

		return container;
	}

	@Override
	protected void configureShell(Shell newShell)
	{
		super.configureShell(newShell);
		newShell.setText(DIALOG_NAME);
	}


	@Override
	protected void buttonPressed(int buttonId)
	{
		if (buttonId == IDialogConstants.OK_ID) {
			if (serialPort == null)
				serialPort = "";
			PersoSimPreferenceManager.storePreference(org.globaltester.chameleonmini.PreferenceConstants.CHAMELEON_MINI_COM_PORT, serialPort);
			BasicLogger.log("Chameleon Mini - COM Port stored in preferences: '" + serialPort + "'", LogLevel.DEBUG, PersoSimLogTags.CHAMELEON_MINI);

			// de.persosim.simulator.adapter.socket.ui.Activator.getDefault().mapConfiguration(); ???

			okPressed(); // close dialog
		}
	}

}
