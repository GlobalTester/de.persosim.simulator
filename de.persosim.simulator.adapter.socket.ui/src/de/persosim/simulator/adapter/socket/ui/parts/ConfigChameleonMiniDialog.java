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
import org.globaltester.logging.tags.LogTag;

import com.fazecast.jSerialComm.SerialPort;

import de.persosim.simulator.log.PersoSimLogTags;
import de.persosim.simulator.preferences.PersoSimPreferenceManager;

public class ConfigChameleonMiniDialog extends Dialog
{
	private static final String DIALOG_NAME = "PersoSim - Configure Chameleon Mini";

	private String comPort;

	public ConfigChameleonMiniDialog(Shell parentShell)
	{
		super(parentShell);
		BasicLogger.log(DIALOG_NAME + " dialog opened", LogLevel.INFO, new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CHAMELEON_MINI_TAG_ID));
	}

	@Override
	protected void createButtonsForButtonBar(Composite parent)
	{
		Button button = createButton(parent, IDialogConstants.OK_ID, IDialogConstants.OK_LABEL, true);
		button.addListener(SWT.Selection, e -> BasicLogger.log(DIALOG_NAME + " dialog closed", LogLevel.INFO, new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CHAMELEON_MINI_TAG_ID)));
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
		BasicLogger.log(DIALOG_NAME + " closed", LogLevel.INFO, new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CHAMELEON_MINI_TAG_ID));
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

		Label comPortLabel = new Label(container, SWT.NONE);
		comPortLabel.setLayoutData(new GridData(SWT.BEGINNING, SWT.CENTER, false, false));
		comPortLabel.setText("COM Port:");

		final ComboViewer viewer = new ComboViewer(container, SWT.READ_ONLY);
		viewer.setContentProvider(ArrayContentProvider.getInstance());
		viewer.setLabelProvider(new LabelProvider() {
			@Override
			public String getText(Object element)
			{
				return ((SerialPort) element).getSystemPortName();
			}
		});
		viewer.getControl().setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));

		viewer.setInput(serialPorts);

		comPort = PersoSimPreferenceManager.getPreference(org.globaltester.chameleonmini.PreferenceConstants.CHAMELEON_MINI_COM_PORT);
		if (comPort == null)
			viewer.setSelection(StructuredSelection.EMPTY);
		else {
			SerialPort serialPortFound = null;
			for (SerialPort serialPort : serialPorts) {
				if (comPort.equals(serialPort.getSystemPortName())) {
					serialPortFound = serialPort;
				}
			}
			if (serialPortFound != null)
				viewer.setSelection(new StructuredSelection(serialPortFound), true);
			else {
				BasicLogger.log("Chameleon Mini - COM Port '" + comPort + "' not available.", LogLevel.WARN, new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CHAMELEON_MINI_TAG_ID));
			}
		}

		viewer.addSelectionChangedListener(event -> {
			IStructuredSelection selection = (IStructuredSelection) event.getSelection();
			if (!selection.isEmpty()) {
				Object firstElement = selection.getFirstElement();
				if (firstElement instanceof SerialPort serialPort) {
					comPort = serialPort.getSystemPortName();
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
			if (comPort == null)
				comPort = "";
			PersoSimPreferenceManager.storePreference(org.globaltester.chameleonmini.PreferenceConstants.CHAMELEON_MINI_COM_PORT, comPort);
			BasicLogger.log("Chameleon Mini - COM Port stored in preferences: '" + comPort + "'", LogLevel.DEBUG, new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CHAMELEON_MINI_TAG_ID));

			// de.persosim.simulator.adapter.socket.ui.Activator.getDefault().mapConfiguration(); ???

			okPressed(); // close dialog
		}
	}

}
