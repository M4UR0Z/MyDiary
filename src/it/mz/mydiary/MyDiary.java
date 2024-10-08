package it.mz.mydiary;

import it.mz.mydiary.controller.DiaryController;
import it.mz.mydiary.gui.DiaryFrame;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/**
 * Main class
 *
 * @author M4UR0Z
 * @version 1.0 - 2024.10
 *
 * Icons: https://www.iconsdb.com/
 */
public class MyDiary {

    public static final String VERSION = "MyDiary 1.0 - Build 2024.10";
    public static final String JAVA_VERSION = System.getProperty("java.version");
    public static final String JAVA_VENDOR = System.getProperty("java.vendor");
    public static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    public static final SimpleDateFormat SMART_DF = new SimpleDateFormat("yyyy-MM-dd");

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

            applyLaf(df);

            logDebug("Initializing controller: registering ui to controller instance, dao/db connection...");
            controller.setup(df);

            df.setVisible(true);
            
            controller.cleanDb();
            
            logInfo(MyDiary.VERSION + " ready.");
        }
        catch (Exception _ex) {
            if (df != null) {
                df.showError(_ex.getMessage());
            }
            logError("Error: " + _ex.toString(), _ex);
        }
    }

    
    public static final void logDebug(String message) {
        if(RuntimeContext.getInstance().getLogLevel() <= RuntimeContext.DEBUG_LEVEL) {
            System.out.println(DATE_FORMAT.format(new Date()) + " - [DEBUG]: " + message);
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
            System.out.println(DATE_FORMAT.format(new Date()) + " - [ERROR]: Stack trace: " + getStackTrace(ex) );
        }
    }



    /**
     * Converts the StackTrace into a single String
     *
     * @param ex
     * @return
     */
    public static final String getStackTrace(Exception ex) {
        StackTraceElement[] st = ex.getStackTrace();
        StringBuilder msg = new StringBuilder(1024);
        Arrays.stream(st).forEach(s -> msg.append(s.toString())
                                               .append("\n"));

        return msg.toString();
    }


    private static void applyLaf(DiaryFrame df) {
        String logicalLaf = RuntimeContext.getInstance().getLookAndFeel();
        try {
            logDebug("Applying L&F to ui: ");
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
