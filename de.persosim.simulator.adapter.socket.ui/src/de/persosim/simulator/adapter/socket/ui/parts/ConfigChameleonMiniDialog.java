package de.persosim.simulator.adapter.socket.ui.parts;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;
import org.globaltester.logging.BasicLogger;
import org.globaltester.logging.tags.LogLevel;
import org.globaltester.logging.tags.LogTag;

import de.persosim.simulator.log.PersoSimLogTags;

public class ConfigChameleonMiniDialog extends Dialog {
	private static final String DIALOG_NAME = "PersoSim - Configure Chameleon Mini";

	public ConfigChameleonMiniDialog(Shell parentShell) {
		super(parentShell);
		BasicLogger.log(DIALOG_NAME + " dialog opened", LogLevel.INFO,
				new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CHAMELEON_MINI_TAG_ID));
	}

	@Override
	protected void createButtonsForButtonBar(Composite parent) {
		Button button = createButton(parent, IDialogConstants.OK_ID, IDialogConstants.OK_LABEL, true);
		button.addListener(SWT.Selection, e -> BasicLogger.log(DIALOG_NAME + " dialog closed", LogLevel.INFO,
				new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CHAMELEON_MINI_TAG_ID)));
	}

	@Override
	protected boolean isResizable() {
		return true;
	}

	@Override
	protected void handleShellCloseEvent() {
		super.handleShellCloseEvent();
		BasicLogger.log(DIALOG_NAME + " closed", LogLevel.INFO,
				new LogTag(BasicLogger.LOG_TAG_TAG_ID, PersoSimLogTags.CHAMELEON_MINI_TAG_ID));
	}

	@Override
	protected Control createDialogArea(Composite parentComposite) {
		final Composite parent = parentComposite;

		Composite container = (Composite) super.createDialogArea(parent);
		GridData containerData = new GridData(GridData.FILL, GridData.FILL, true, false);
		containerData.minimumWidth = 400;
		containerData.horizontalSpan = 1;

		container.setLayoutData(containerData);
		GridLayout layout = new GridLayout(1, false);
		container.setLayout(layout);

		// TODO !!!

		return container;
	}

	@Override
	protected void configureShell(Shell newShell) {
		super.configureShell(newShell);
		newShell.setText(DIALOG_NAME);
	}

}
