package de.persosim.simulator.adapter.socket.ui.parts;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.preference.StringFieldEditor;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.Shell;
import org.globaltester.logging.BasicLogger;
import org.globaltester.logging.tags.LogLevel;
import org.globaltester.logging.tags.LogTag;

import de.persosim.simulator.log.PersoSimLogTags;
import de.persosim.simulator.preferences.PersoSimPreferenceManager;

public class ConfigCLVerifyADialog extends Dialog {
	private static final String DIALOG_NAME = "PersoSim - Configure CL Verify A";

	private String address;
	private boolean traceOpenSocket;
	private String selectedModulationType;
	private String selectedSpeed;

	public ConfigCLVerifyADialog(Shell parentShell) {
		super(parentShell);
		BasicLogger.log(DIALOG_NAME + " dialog opened", LogLevel.INFO,
				new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CLVERIFYA_TAG_ID));
	}

	@Override
	protected void createButtonsForButtonBar(Composite parent) {
		Button button = createButton(parent, IDialogConstants.OK_ID, IDialogConstants.OK_LABEL, true);
		button.addListener(SWT.Selection, e -> BasicLogger.log(DIALOG_NAME + " dialog closed", LogLevel.INFO,
				new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CLVERIFYA_TAG_ID)));
	}

	@Override
	protected boolean isResizable() {
		return true;
	}

	@Override
	protected void handleShellCloseEvent() {
		super.handleShellCloseEvent();
		BasicLogger.log(DIALOG_NAME + " closed", LogLevel.INFO,
				new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CLVERIFYA_TAG_ID));
	}

	@Override
	protected Control createDialogArea(Composite parentComposite) {
		final Composite parent = parentComposite;

		Composite container = (Composite) super.createDialogArea(parent);
		GridData containerData = new GridData(GridData.FILL, GridData.FILL, true, false);
		containerData.minimumWidth = 350;
		containerData.horizontalSpan = 1;

		container.setLayoutData(containerData);
		GridLayout layout = new GridLayout(1, false);
		container.setLayout(layout);

		Group connectionGroup;
		connectionGroup = new Group(container, SWT.NONE);
		connectionGroup.setText("Cl Verify connection");
		GridData gdConnectionGroup = new GridData(GridData.FILL, GridData.FILL, true, false);
		gdConnectionGroup.horizontalSpan = 2;
		connectionGroup.setLayoutData(gdConnectionGroup);
		connectionGroup.setLayout(new GridLayout(2, false));

		StringFieldEditor sfeAddress = new StringFieldEditor(
				org.globaltester.clverify.preferences.PreferenceConstants.CL_VERIFY_ADDRESS, "Address of CL Verify",
				connectionGroup);

		address = PersoSimPreferenceManager
				.getPreference(org.globaltester.clverify.preferences.PreferenceConstants.CL_VERIFY_ADDRESS);
		if (address == null)
			address = org.globaltester.clverify.preferences.PreferenceConstants.CL_VERIFY_ADDRESS_DEFAULT;
		sfeAddress.setStringValue(address);

		sfeAddress.getTextControl(connectionGroup)
				.addModifyListener(e -> address = sfeAddress.getTextControl(connectionGroup).getText());

		Button checkboxTraceSocket = new Button(connectionGroup, SWT.CHECK);
		checkboxTraceSocket.setText("Open tracing socket");

		String traceOpenSocketAsString = PersoSimPreferenceManager
				.getPreference(org.globaltester.clverify.preferences.PreferenceConstants.CL_VERIFY_TRACE_OPEN_SOCKET);
		if (traceOpenSocketAsString == null)
			traceOpenSocket = org.globaltester.clverify.preferences.PreferenceConstants.CL_VERIFY_TRACE_OPEN_SOCKET_DEFAULT;
		else
			traceOpenSocket = Boolean.parseBoolean(traceOpenSocketAsString);
		checkboxTraceSocket.setSelection(traceOpenSocket);
		checkboxTraceSocket.addListener(SWT.Selection, e -> traceOpenSocket = checkboxTraceSocket.getSelection());

		Group radioGroupModulationType = new Group(container, SWT.NONE);
		radioGroupModulationType.setText("Modulation type");
		radioGroupModulationType.setLayout(new GridLayout(1, false));
		radioGroupModulationType.setLayoutData(new GridData(SWT.FILL, SWT.TOP, true, false));

		Button radioModulationTypeA = new Button(radioGroupModulationType, SWT.RADIO);
		radioModulationTypeA.setText("Type A");
		radioModulationTypeA.setData("key", "a");

		Button radioModulationTypeB = new Button(radioGroupModulationType, SWT.RADIO);
		radioModulationTypeB.setText("Type B");
		radioModulationTypeB.setData("key", "b");

		String modulationType = PersoSimPreferenceManager
				.getPreference(org.globaltester.clverify.preferences.PreferenceConstants.CL_VERIFY_PICC_TYPE);
		if (radioModulationTypeB.getData("key").equals(modulationType)) {
			radioModulationTypeB.setSelection(true);
			selectedModulationType = (String) radioModulationTypeB.getData("key");
		} else {
			radioModulationTypeA.setSelection(true);
			selectedModulationType = (String) radioModulationTypeA.getData("key");
		}

		SelectionAdapter listenerModulationType = new SelectionAdapter() {
			@Override
			public void widgetSelected(SelectionEvent e) {
				Button src = (Button) e.getSource();
				if (src.getSelection()) {
					selectedModulationType = (String) src.getData("key");
				}
			}
		};

		radioModulationTypeA.addSelectionListener(listenerModulationType);
		radioModulationTypeB.addSelectionListener(listenerModulationType);

		Group radioGroupSpeed = new Group(container, SWT.NONE);
		radioGroupSpeed.setText("Maximum bit rate PICC -> PCD");
		radioGroupSpeed.setLayout(new GridLayout(1, false));
		radioGroupModulationType.setLayoutData(new GridData(SWT.FILL, SWT.TOP, true, false));

		Button radioSpeed0 = new Button(radioGroupSpeed, SWT.RADIO);
		radioSpeed0.setText("106 kbps");
		radioSpeed0.setData("key", "0");

		Button radioSpeed1 = new Button(radioGroupSpeed, SWT.RADIO);
		radioSpeed1.setText("212 kbps");
		radioSpeed1.setData("key", "1");

		Button radioSpeed2 = new Button(radioGroupSpeed, SWT.RADIO);
		radioSpeed2.setText("424 kbps");
		radioSpeed2.setData("key", "2");

		Button radioSpeed3 = new Button(radioGroupSpeed, SWT.RADIO);
		radioSpeed3.setText("848 kbps");
		radioSpeed3.setData("key", "3");

		String speed = PersoSimPreferenceManager
				.getPreference(org.globaltester.clverify.preferences.PreferenceConstants.CL_VERIFY_SPEED);
		if (radioSpeed1.getData("key").equals(speed)) {
			radioSpeed1.setSelection(true);
			selectedSpeed = (String) radioSpeed1.getData("key");
		} else if (radioSpeed2.getData("key").equals(speed)) {
			radioSpeed2.setSelection(true);
			selectedSpeed = (String) radioSpeed2.getData("key");
		} else if (radioSpeed3.getData("key").equals(speed)) {
			radioSpeed3.setSelection(true);
			selectedSpeed = (String) radioSpeed3.getData("key");
		} else {
			radioSpeed0.setSelection(true);
			selectedSpeed = (String) radioSpeed0.getData("key");
		}

		SelectionAdapter listenerSpeed = new SelectionAdapter() {
			@Override
			public void widgetSelected(SelectionEvent e) {
				Button src = (Button) e.getSource();
				if (src.getSelection()) {
					selectedSpeed = (String) src.getData("key");
				}
			}
		};

		radioSpeed0.addSelectionListener(listenerSpeed);
		radioSpeed1.addSelectionListener(listenerSpeed);
		radioSpeed2.addSelectionListener(listenerSpeed);
		radioSpeed3.addSelectionListener(listenerSpeed);

		return container;
	}

	@Override
	protected void configureShell(Shell newShell) {
		super.configureShell(newShell);
		newShell.setText(DIALOG_NAME);
	}

	@Override
	protected void buttonPressed(int buttonId) {
		if (buttonId == IDialogConstants.OK_ID) {
			PersoSimPreferenceManager.storePreference(
					org.globaltester.clverify.preferences.PreferenceConstants.CL_VERIFY_ADDRESS, address);
			BasicLogger.log("CL Verify A - address stored in preferences: '" + address + "'", LogLevel.DEBUG,
					new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CLVERIFYA_TAG_ID));

			PersoSimPreferenceManager.storePreference(
					org.globaltester.clverify.preferences.PreferenceConstants.CL_VERIFY_TRACE_OPEN_SOCKET,
					Boolean.toString(traceOpenSocket));
			BasicLogger.log("CL Verify A - trace socket stored in preferences: " + Boolean.toString(traceOpenSocket),
					LogLevel.DEBUG, new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CLVERIFYA_TAG_ID));

			PersoSimPreferenceManager.storePreference(
					org.globaltester.clverify.preferences.PreferenceConstants.CL_VERIFY_PICC_TYPE,
					selectedModulationType);
			BasicLogger.log("CL Verify A - modulation type stored in preferences: " + selectedModulationType,
					LogLevel.DEBUG, new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CLVERIFYA_TAG_ID));

			PersoSimPreferenceManager.storePreference(
					org.globaltester.clverify.preferences.PreferenceConstants.CL_VERIFY_SPEED, selectedSpeed);
			BasicLogger.log("CL Verify A - maximum bit rate stored in preferences: " + selectedSpeed, LogLevel.DEBUG,
					new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CLVERIFYA_TAG_ID));

			de.persosim.simulator.adapter.socket.ui.Activator.getDefault().mapConfiguration();

			okPressed(); // close dialog
		}
	}

}
