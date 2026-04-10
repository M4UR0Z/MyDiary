package it.mz.mydiary;

import it.mz.mydiary.controller.DiaryController;
import it.mz.mydiary.gui.DiaryFrame;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/**
 * Main class
 *
 * @author M4UR0Z
 * @version 1.0 - Build 202604.100940
 *
 * Icons: https://www.iconsdb.com/
 */
public class MyDiary {

    public static final String VERSION = "MyDiary 1.0 - Build 202604.100940";
    public static final String JAVA_VERSION = System.getProperty("java.version");
    public static final String JAVA_VENDOR = System.getProperty("java.vendor");
    public static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    public static final SimpleDateFormat SMART_DF = new SimpleDateFormat("yyyy-MM-dd");

    public static final List<String> DAY_BACK_FOR_LOG_FILES = List.of("Never", "1", "2", "3", "7", "15", "30", "45", "60", "90", "120" );
    
    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        logInfo("Starting MyDiary...");

        DiaryFrame df = null;
        try {
            logDebug(MyDiary.class, "Creating controller...");
            DiaryController controller = new DiaryController();

            logDebug(MyDiary.class, "Initializing ui...");
            df = new DiaryFrame(VERSION, controller, RuntimeContext.getInstance().showWatch());

            applyLaf(df);

            logDebug(MyDiary.class, "Setting up controller instance: referencing UI, db connection...");
            controller.setup(df);

            controller.cleanOldLog();
            df.setVisible(true);
            
            controller.cleanDb();

            logInfo(MyDiary.VERSION + " ready.");
        }
        catch (Exception ex) {
            if (df != null) {
                df.showError(ex.getMessage());
            }
            logError("Error: " + ex.toString(), ex);
            System.exit(1);
        }
    }

    
    public static final void logDebug(Class caller, String message) {
        if(RuntimeContext.getInstance().getLogLevel() <= RuntimeContext.DEBUG_LEVEL) {
            String msg = String.format("%s - [DEBUG] - %s: %s", 
                    DATE_FORMAT.format(new Date()), 
                    caller.getSimpleName(), message);
                    
            System.out.println(msg);
        }
    }

    public static final void logInfo(String message) {
        if(RuntimeContext.getInstance().getLogLevel() <= RuntimeContext.INFO_LEVEL) {
            System.out.println(DATE_FORMAT.format(new Date()) + " - [ INFO]: " + message);
        }
    }

    public static final void logWarn(String message) {
        if(RuntimeContext.getInstance().getLogLevel() <= RuntimeContext.WARN_LEVEL) {
            System.out.println(DATE_FORMAT.format(new Date()) + " - [ WARN]: " + message);
        }
    }

   
    public static final void logError(String message, Exception ex) {
        if(RuntimeContext.getInstance().getLogLevel() <= RuntimeContext.INFO_LEVEL) {
            System.out.println(DATE_FORMAT.format(new Date()) + " - [ERROR]: " + message);
        }
        
        if(ex != null && RuntimeContext.getInstance().logStackTrace()) {
            System.out.println(DATE_FORMAT.format(new Date()) + " - [ERROR]: Stack trace: " + Utils.getStackTrace(ex) );
        }
    }

    
    private static void applyLaf(DiaryFrame df) {
        String logicalLaf = RuntimeContext.getInstance().getLookAndFeel();
        try {
            logDebug(MyDiary.class, "Applying L&F to ui: ");
            UIManager.setLookAndFeel(RuntimeContext.getInstance().getLafClassName(logicalLaf));
        } 
        catch (ClassNotFoundException | IllegalAccessException | InstantiationException | UnsupportedLookAndFeelException cfe) {
            logWarn("Cannot apply laf: " + logicalLaf);
            try {
                logInfo("Applying default Look 'n feel... " );
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } 
            catch (ClassNotFoundException | IllegalAccessException | InstantiationException | UnsupportedLookAndFeelException ex) {
                logError("Error applying L&F: " + ex.toString(), ex);
            }
        }
        SwingUtilities.updateComponentTreeUI(df);
    }

}
