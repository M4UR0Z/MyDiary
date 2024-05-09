package it.mz.mydiary;

import it.mz.mydiary.controller.DiaryController;
import it.mz.mydiary.gui.DiaryFrame;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/**
 * @author  M4UR0Z
 * @version 1.0 - 202404
 * 
 * Icons: https://www.iconsdb.com/
 */
public class MyDiary {
    
    public static final String VERSION = "MyDiary 1.0 - Build 202404"; 
    private static final SimpleDateFormat DF = new SimpleDateFormat("dd/MM/yyyy HH:mm");
   
    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        DiaryFrame df = null;
        try {
            logInfo("Creating controller...");
            DiaryController controller = new DiaryController();

            logInfo("Initializing ui...");
            df = new DiaryFrame(VERSION, controller, RuntimeContext.getInstance().showWatch());
            try {
                logDebug("Applying L&F to ui...");
                UIManager.setLookAndFeel( RuntimeContext.getInstance().getLookAndFeel());
            }
            catch(ClassNotFoundException | IllegalAccessException | InstantiationException | UnsupportedLookAndFeelException cfe) {
                logWarn("Cannot apply laf: " + RuntimeContext.getInstance().getLookAndFeel());
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                }
                catch(ClassNotFoundException | IllegalAccessException | InstantiationException | UnsupportedLookAndFeelException ex) {
                    logError("Error applying L&F: " + ex.toString());
                }
            }
            SwingUtilities.updateComponentTreeUI(df);

            logDebug("Initializing controller: registering ui to controller instance, dao/db connection...");
            controller.setup(df);

            df.setVisible(true);
            if(RuntimeContext.getInstance().onStartCleanEmptyRecords()) {
                logDebug("Cleaning database...");
                int rowAffected = controller.cleanDb();
                if(rowAffected > 0) {
                    logInfo("Cleaning task has deleted [" + rowAffected + "] empty records.");
                    df.showMessage("Cleaning task has deleted [" + rowAffected + "] empty records.");
                }
            }
            logInfo(MyDiary.VERSION + " ready.");
        }
        catch(Exception _ex) {
            logError("Error: " + _ex.toString());
            if(df != null) {
                df.showError(_ex.getMessage());
            }
            _ex.printStackTrace();
        }
    }
    
    
    public static final void logDebug(String message) {
        System.out.println( DF.format(new Date() ) + " - [DEBUG]: " + message);
    }

    public static final void logInfo(String message) {
        System.out.println( DF.format(new Date() ) + " - [ INFO]: " + message);
    }

    public static final void logWarn(String message) {
        System.out.println( DF.format(new Date() ) + " - [ WARN]: " + message);
    }

    public static final void logError(String message) {
        System.out.println( DF.format(new Date() ) + " - [ERROR]: " + message);
    }
}
