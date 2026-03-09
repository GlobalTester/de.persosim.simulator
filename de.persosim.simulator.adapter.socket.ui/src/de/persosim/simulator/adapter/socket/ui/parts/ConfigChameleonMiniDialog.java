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
import org.globaltester.chameleonmini.PreferenceConstants;
import org.globaltester.logging.BasicLogger;
import org.globaltester.logging.tags.LogLevel;

import com.fazecast.jSerialComm.SerialPort;

import de.persosim.simulator.log.PersoSimLogTags;
import de.persosim.simulator.preferences.PersoSimPreferenceManager;

public class ConfigChameleonMiniDialog extends Dialog
{
	private static final String DIALOG_NAME = "PersoSim - Configure Chameleon Mini";

	private String serialPort;
	private String ats;

	private boolean wtxAfterIblock;
	private boolean wtxAfterNak;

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
		Object[] serialPortMenuEntries = new Object[serialPorts.length + 1];
		serialPortMenuEntries[0] = org.globaltester.chameleonmini.PreferenceConstants.CHAMELEON_MINI_AUTODETECT;
		for (var i = 1; i <= serialPorts.length; i++) {
			serialPortMenuEntries[i] = serialPorts[i-1];
		}

		Label serialPortLabel = new Label(container, SWT.NONE);
		serialPortLabel.setLayoutData(new GridData(SWT.BEGINNING, SWT.CENTER, false, false));
		serialPortLabel.setText("Serial Port:");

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

		viewer.setInput(serialPortMenuEntries);

		serialPort = PersoSimPreferenceManager.getPreference(org.globaltester.chameleonmini.PreferenceConstants.CHAMELEON_MINI_SERIAL_PORT);
		if (serialPort == null || serialPort.equals(serialPortMenuEntries[0]))
			viewer.setSelection(new StructuredSelection(serialPortMenuEntries[0]));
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

		Label atsLabel = new Label(container, SWT.NONE);
		atsLabel.setLayoutData(new GridData(SWT.BEGINNING, SWT.CENTER, false, false));
		atsLabel.setText("ATS:");

		final ComboViewer atsViewer = new ComboViewer(container, SWT.READ_ONLY);
		atsViewer.setContentProvider(ArrayContentProvider.getInstance());
		atsViewer.setLabelProvider(new LabelProvider() {
			@Override
			public String getText(Object element)
			{
				return PreferenceConstants.CHAMELEON_MINI_PREDEFINED_ATS_DESCRIPTIONS.get(element.toString());
			}
		});
		atsViewer.getControl().setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));

		atsViewer.setInput(PreferenceConstants.CHAMELEON_MINI_PREDEFINED_ATS.toArray());

		ats = PersoSimPreferenceManager.getPreference(PreferenceConstants.CHAMELEON_MINI_ATS);
		if (ats == null)
			atsViewer.setSelection(new StructuredSelection(PreferenceConstants.CHAMELEON_MINI_PREDEFINED_ATS.get(0)));
		else
			atsViewer.setSelection(new StructuredSelection(ats));
		
		atsViewer.addSelectionChangedListener(event -> {
			IStructuredSelection selection = (IStructuredSelection) event.getSelection();
			if (!selection.isEmpty()) {
				Object firstElement = selection.getFirstElement();
				ats = firstElement.toString();
			}
		});
		

		GridData gdCheckbox = new GridData(GridData.FILL, GridData.FILL, true, false);
		gdCheckbox.horizontalSpan = 2;
		
		Label workarounds = new Label(container, SWT.NONE);
		workarounds.setText("Workarounds (use with caution, not useful for every reader)");
		workarounds.setLayoutData(gdCheckbox);
		
		Button checkboxWtxAfterIblock = new Button(container, SWT.CHECK);
		checkboxWtxAfterIblock.setText("Send WTX request after every I-block");
		checkboxWtxAfterIblock.setLayoutData(gdCheckbox);

		wtxAfterIblock = Boolean.parseBoolean(PersoSimPreferenceManager.getPreference(PreferenceConstants.CHAMELEON_MINI_WORKAROUND_WTX_AFTER_IBLOCK, PreferenceConstants.CHAMELEON_MINI_WORKAROUND_WTX_AFTER_IBLOCK_DEFAULT));
		
		checkboxWtxAfterIblock.setSelection(wtxAfterIblock);
		checkboxWtxAfterIblock.addListener(SWT.Selection, e -> wtxAfterIblock = checkboxWtxAfterIblock.getSelection());
		
		Button checkboxWtxAfterNak = new Button(container, SWT.CHECK);
		checkboxWtxAfterNak.setText("Send WTX request after every R-block with a set NAK-bit");
		checkboxWtxAfterIblock.setLayoutData(gdCheckbox);

		wtxAfterNak = Boolean.parseBoolean(PersoSimPreferenceManager.getPreference(PreferenceConstants.CHAMELEON_MINI_WORKAROUND_WTX_AFTER_NAK, PreferenceConstants.CHAMELEON_MINI_WORKAROUND_WTX_AFTER_NAK_DEFAULT));
		
		checkboxWtxAfterNak.setSelection(wtxAfterNak);
		checkboxWtxAfterNak.addListener(SWT.Selection, e -> wtxAfterNak = checkboxWtxAfterNak.getSelection());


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
				serialPort = PreferenceConstants.CHAMELEON_MINI_AUTODETECT;
			PersoSimPreferenceManager.storePreference(PreferenceConstants.CHAMELEON_MINI_SERIAL_PORT, serialPort);
			if (ats == null)
				ats = PreferenceConstants.CHAMELEON_MINI_PREDEFINED_ATS.get(0);
			PersoSimPreferenceManager.storePreference(PreferenceConstants.CHAMELEON_MINI_ATS, ats);
			PersoSimPreferenceManager.storePreference(PreferenceConstants.CHAMELEON_MINI_WORKAROUND_WTX_AFTER_IBLOCK, Boolean.toString(wtxAfterIblock));
			PersoSimPreferenceManager.storePreference(PreferenceConstants.CHAMELEON_MINI_WORKAROUND_WTX_AFTER_NAK, Boolean.toString(wtxAfterNak));
			okPressed(); // close dialog
		}
	}

}
