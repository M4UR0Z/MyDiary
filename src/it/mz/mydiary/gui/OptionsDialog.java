package it.mz.mydiary.gui;

import it.mz.mydiary.MyDiary;
import it.mz.mydiary.RuntimeContext;
import java.awt.Dimension;
import java.util.Properties;
import javax.swing.JOptionPane;
import javax.swing.SpinnerNumberModel;

/**
 * @author  M4UR0Z
 * @version 202511.01
 */
public class OptionsDialog extends javax.swing.JDialog {

    private final java.awt.Font TAHOMA_14 = new java.awt.Font("Tahoma", 0, 14);

    /**
     * Creates new form OptionsDialog
     * @param parent
     * @param modal 
     */
    public OptionsDialog(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        postInit();
    }


    @Override
    public void setVisible(boolean visible) {
        if(visible) {
            updateGuiWithProperties();
        }
        super.setVisible(visible);
    }


    /**
     * This method is called from within the constructor to initialize the form.
     */
    @SuppressWarnings("unchecked")
    private void initComponents() {

        optionsPanel = new javax.swing.JPanel();

        labCleanDb = new javax.swing.JLabel();
        chkCleanDbOnStartup = new javax.swing.JCheckBox();

        labBackupDb = new javax.swing.JLabel();
        chkBackupDb = new javax.swing.JCheckBox();

        labShowWatch = new javax.swing.JLabel();
        chkShowWatch = new javax.swing.JCheckBox();

        labLogStacktrace = new javax.swing.JLabel();
        chkLogStackTrace = new javax.swing.JCheckBox();

        labLogToFile = new javax.swing.JLabel();
        chkLogToFile = new javax.swing.JCheckBox();

        labDeleteOldLogFiles = new javax.swing.JLabel();
        cmbDaysToDeleteOldLog = new javax.swing.JComboBox();

        labLaf = new javax.swing.JLabel();
        cmbLaf = new javax.swing.JComboBox<>();

        labLogLevel = new javax.swing.JLabel();
        cmbLogLevel = new javax.swing.JComboBox<>();

        labFrameW = new javax.swing.JLabel();
        tfFrameWidth = new javax.swing.JTextField();
        labFrameH = new javax.swing.JLabel();
        tfFrameHeight = new javax.swing.JTextField();

        int tabSize = RuntimeContext.getInstance().getTabSize();
        labTabSize = new javax.swing.JLabel();
        spinTabSize = new javax.swing.JSpinner();
        spinTabSize.setModel(new SpinnerNumberModel(tabSize, 2, 8, 1) );

        jPanel2 = new javax.swing.JPanel();
        btSave = new javax.swing.JButton();
        btReloadCurrent = new javax.swing.JButton();
        btDefaults = new javax.swing.JButton();
        btClose = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setMaximumSize(null);
        setMinimumSize(new java.awt.Dimension(420, 360));
        setName("OptionDialog"); // NOI18N
        setSize(new java.awt.Dimension(420, 360));

        optionsPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Options", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 1, 12))); // NOI18N
        optionsPanel.setMaximumSize(new java.awt.Dimension(300, 270));
        optionsPanel.setMinimumSize(new java.awt.Dimension(300, 270));
        optionsPanel.setLayout(new java.awt.GridLayout(11, 2, 0, 5));

        labCleanDb.setFont(TAHOMA_14);
        labCleanDb.setText("Clean db on start-up");
        labCleanDb.setToolTipText("On starting application, empty records will be deleted.");
        optionsPanel.add(labCleanDb);

        chkCleanDbOnStartup.setToolTipText("On starting application, empty records will be deleted.");
        optionsPanel.add(chkCleanDbOnStartup);

        labBackupDb.setFont(TAHOMA_14);
        labBackupDb.setText("Backup db on exit");
        labBackupDb.setToolTipText("On exit,  a copy of db files are zipped and moved to backup folder");
        optionsPanel.add(labBackupDb);

        chkBackupDb.setToolTipText("On exit,  a copy of db files are zipped and moved to backup folder");
        optionsPanel.add(chkBackupDb);

        labShowWatch.setFont(TAHOMA_14);
        labShowWatch.setText("Show watch");
        optionsPanel.add(labShowWatch);
        optionsPanel.add(chkShowWatch);

        labLogStacktrace.setFont(TAHOMA_14);
        labLogStacktrace.setText("Log stack trace");
        labLogStacktrace.setToolTipText("Adds stack trace in log message, when an error occurs");
        optionsPanel.add(labLogStacktrace);

        chkLogStackTrace.setToolTipText("Adds stack trace in log message, when an error occurs");
        optionsPanel.add(chkLogStackTrace);

        labLogToFile.setFont(TAHOMA_14);
        labLogToFile.setText("Log to file");
        labLogToFile.setToolTipText("Redirect console log to a file (mydiary.log)");
        optionsPanel.add(labLogToFile);

        chkLogToFile.setToolTipText("Redirect console log to a file (mydiary.log)");
        optionsPanel.add(chkLogToFile);

        labDeleteOldLogFiles.setFont(TAHOMA_14);
        labDeleteOldLogFiles.setText("Delete old log after (days)");
        labDeleteOldLogFiles.setToolTipText("Log files older than selected value (in days) will be deleted on start up.");
        optionsPanel.add(labDeleteOldLogFiles);

        cmbDaysToDeleteOldLog.setToolTipText("Log files older than selected value (in days) will be deleted on start up.");
        cmbDaysToDeleteOldLog.setFont(new java.awt.Font("Tahoma", 0, 12));
        cmbDaysToDeleteOldLog.setModel( new javax.swing.DefaultComboBoxModel<>(MyDiary.DAY_BACK_FOR_LOG_FILES.toArray(String[]::new)) );
        
        optionsPanel.add(cmbDaysToDeleteOldLog);

        labLaf.setFont(TAHOMA_14);
        labLaf.setText("Look and Feel");
        optionsPanel.add(labLaf);

        cmbLaf.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        cmbLaf.setModel(
            new javax.swing.DefaultComboBoxModel<>(
                new String[] {
                    "Metal",
                    "Nimbus",
                    "Motif",
                    "Windows",
                    "Windows Classic"
                }));
                cmbLaf.setPreferredSize(new java.awt.Dimension(72, 20));
                optionsPanel.add(cmbLaf);

                labLogLevel.setFont(TAHOMA_14);
                labLogLevel.setText("Log level");
                optionsPanel.add(labLogLevel);

                cmbLogLevel.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
                cmbLogLevel.setModel(new javax.swing.DefaultComboBoxModel<>(
                    new String[] { "DEBUG", "INFO", "WARNING", "ERROR" })
            );
            optionsPanel.add(cmbLogLevel);

            labFrameW.setFont(TAHOMA_14);
            labFrameW.setText("Frame width");
            optionsPanel.add(labFrameW);
            optionsPanel.add(tfFrameWidth);

            labFrameH.setFont(TAHOMA_14);
            labFrameH.setText("Frame height");
            optionsPanel.add(labFrameH);
            optionsPanel.add(tfFrameHeight);

            labTabSize.setFont(TAHOMA_14);
            labTabSize.setText("Tab size");
            spinTabSize.setFont(TAHOMA_14);
            optionsPanel.add(labTabSize);
            optionsPanel.add(spinTabSize);
            
            getContentPane().add(optionsPanel, java.awt.BorderLayout.CENTER);

            btSave.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
            btSave.setForeground(new java.awt.Color(0, 51, 255));
            btSave.setText("Save");
            btSave.addActionListener((java.awt.event.ActionEvent evt) -> {
                btSaveActionPerformed(evt);
            });
            jPanel2.add(btSave);

            btReloadCurrent.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
            btReloadCurrent.setForeground(new java.awt.Color(255, 204, 0));
            btReloadCurrent.setText("Refresh");
            btReloadCurrent.setToolTipText("Reloads current properties file");
            btReloadCurrent.addActionListener( (java.awt.event.ActionEvent evt) -> {
                btReloadCurrentActionPerformed(evt);
            });
            jPanel2.add(btReloadCurrent);

            btDefaults.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
            btDefaults.setForeground(new java.awt.Color(0, 153, 153));
            btDefaults.setText("Defaults");
            btDefaults.setToolTipText("Reload factory defaults");
            btDefaults.addActionListener((java.awt.event.ActionEvent evt) -> {
                btDefaultsActionPerformed(evt);
            });
            jPanel2.add(btDefaults);

            btClose.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
            btClose.setForeground(new java.awt.Color(255, 51, 51));
            btClose.setText("Close");
            btClose.addActionListener((java.awt.event.ActionEvent evt) -> {
                btCloseActionPerformed(evt);
            });
            jPanel2.add(btClose);

            getContentPane().add(jPanel2, java.awt.BorderLayout.SOUTH);

            pack();
        }

    private void btDefaultsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btDefaultsActionPerformed
        _reloadDefaults();
        updateGuiWithProperties();
    }//GEN-LAST:event_btDefaultsActionPerformed

    
    private void btCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btCloseActionPerformed
        setVisible(false);
    }//GEN-LAST:event_btCloseActionPerformed

    
    private void btReloadCurrentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btReloadCurrentActionPerformed
        _reloadProperties();
        updateGuiWithProperties();
    }//GEN-LAST:event_btReloadCurrentActionPerformed

    
    private void btSaveActionPerformed(java.awt.event.ActionEvent evt) {
        Properties props = RuntimeContext.getInstance().currentProps();

            props.put("app.db.backupOnExit", (chkBackupDb.isSelected() ? "1" :"0") );
            props.put("app.db.cleanOnStart", (chkCleanDbOnStartup.isSelected() ? "1" :"0") );
            props.put("app.frame.width", tfFrameWidth.getText() );
            props.put("app.frame.height", tfFrameHeight.getText() );
            props.put("app.laf", (String) cmbLaf.getSelectedItem() );
            props.put("app.log.level", (String) cmbLogLevel.getSelectedItem() );
            props.put("app.log.stacktrace", (chkLogStackTrace.isSelected() ? "1" :"0") );
            props.put("app.watch", (chkShowWatch.isSelected() ? "1" :"0") );
            props.put("app.log.removeOlderThanDays", cmbDaysToDeleteOldLog.getSelectedItem() );
            props.put("app.diary.page.tabsize", String.valueOf(spinTabSize.getValue()) );
            RuntimeContext.getInstance().saveProperties(props);

            ((DiaryFrame) getParent()).status("Optiond saved (Restart to apply).");
    }



    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btClose;
    private javax.swing.JButton btDefaults;
    private javax.swing.JButton btReloadCurrent;
    private javax.swing.JButton btSave;
    private javax.swing.JCheckBox chkBackupDb;
    private javax.swing.JCheckBox chkCleanDbOnStartup;
    private javax.swing.JCheckBox chkLogStackTrace;
    private javax.swing.JCheckBox chkLogToFile;
    private javax.swing.JComboBox<String> cmbDaysToDeleteOldLog;
    private javax.swing.JCheckBox chkShowWatch;
    private javax.swing.JComboBox<String> cmbLaf;
    private javax.swing.JComboBox<String> cmbLogLevel;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel labBackupDb;
    private javax.swing.JLabel labCleanDb;
    private javax.swing.JLabel labFrameH;
    private javax.swing.JLabel labFrameW;
    private javax.swing.JLabel labLaf;
    private javax.swing.JLabel labLogLevel;
    private javax.swing.JLabel labLogStacktrace;
    private javax.swing.JLabel labLogToFile;
    private javax.swing.JLabel labDeleteOldLogFiles;
    private javax.swing.JLabel labShowWatch;
    private javax.swing.JLabel labTabSize;
    private javax.swing.JPanel optionsPanel;
    private javax.swing.JTextField tfFrameHeight;
    private javax.swing.JTextField tfFrameWidth;
    private javax.swing.JSpinner   spinTabSize;
    // End of variables declaration//GEN-END:variables

    
    /**
     * Asks to user if he wants to reload current property file
     */
    private void _reloadProperties() {
        int response = JOptionPane.showConfirmDialog(this, "Reload current file properties values?", "Load current props", JOptionPane.YES_NO_OPTION);
        if(response == JOptionPane.YES_OPTION) {
            RuntimeContext.getInstance().reloadProperties();
        }
    }

    
    /**
     * Asks to user if he wants to override the current configuration with embedded default values.
     */
    private void _reloadDefaults() {
        int response = JOptionPane.showConfirmDialog(this, "Reload default factory properties?", "Load defaults", JOptionPane.YES_NO_OPTION);
        if(response == JOptionPane.YES_OPTION) {
            RuntimeContext.getInstance().defaults();
        }
    }

    
    /**
     * Updates gui components with properties value
     */
    private void updateGuiWithProperties() {
        tfFrameWidth.setText( String.valueOf(RuntimeContext.getInstance().getFrameWidth()) );
        tfFrameHeight.setText( String.valueOf(RuntimeContext.getInstance().getFrameHeight()) );

        chkCleanDbOnStartup.setSelected( RuntimeContext.getInstance().onStartCleanEmptyRecords() );
        chkBackupDb.setSelected( RuntimeContext.getInstance().onExitBackupDB() );

        chkLogStackTrace.setSelected( RuntimeContext.getInstance().logStackTrace() );
        chkLogToFile.setSelected( RuntimeContext.getInstance().isLogRedirected() );
        cmbLogLevel.setSelectedItem(RuntimeContext.getInstance().getLogLevelName() );

        chkShowWatch.setSelected( RuntimeContext.getInstance().showWatch() );

        cmbLaf.setSelectedItem( RuntimeContext.getInstance().getLookAndFeel() );

        int dayBack = RuntimeContext.getInstance().getDaysToDeleteLogFiles();
        if(dayBack < 0) {
            cmbDaysToDeleteOldLog.setSelectedIndex(0);
        }
        else {
            cmbDaysToDeleteOldLog.setSelectedItem( String.valueOf(dayBack) );
        }

        spinTabSize.setValue(RuntimeContext.getInstance().getTabSize());
    }

    
    /**
     * Performs few finalizations
     */
    private void postInit() {
        Dimension parentSize = getParent().getSize();
        
        int x = (int) (parentSize.getWidth()  - getWidth() ) /2;
        int y = (int) (parentSize.getHeight() - getHeight() )/2;
        
        setLocation(x, y);

        MyDiary.logDebug("OptionDialog created");
    }
}
