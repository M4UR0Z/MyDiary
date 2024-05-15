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
 * @version 1.0 - 202405
 *
 * Icons: https://www.iconsdb.com/
 */
public class MyDiary {

    public static final String VERSION = "MyDiary 1.0 - Build 202405";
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

            applyLaf(df);

            logDebug("Initializing controller: registering ui to controller instance, dao/db connection...");
            controller.setup(df);

            df.setVisible(true);
            
            controller.cleanDb();
            
            logInfo(MyDiary.VERSION + " ready.");
        } catch (Exception _ex) {
            if (df != null) {
                df.showError(_ex.getMessage());
            }
            logError("Error: " + _ex.toString());
            logError("Error details: " + getStackTrace(_ex));
        }
    }

    public static final void logDebug(String message) {
        System.out.println(DF.format(new Date()) + " - [DEBUG]: " + message);
    }

    public static final void logInfo(String message) {
        System.out.println(DF.format(new Date()) + " - [ INFO]: " + message);
    }

    public static final void logWarn(String message) {
        System.out.println(DF.format(new Date()) + " - [ WARN]: " + message);
    }

    public static final void logError(String message) {
        System.out.println(DF.format(new Date()) + " - [ERROR]: " + message);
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
        try {
            logDebug("Applying L&F to ui...");
            UIManager.setLookAndFeel(RuntimeContext.getInstance().getLookAndFeel());
        } 
        catch (ClassNotFoundException | IllegalAccessException | InstantiationException | UnsupportedLookAndFeelException cfe) {
            logWarn("Cannot apply laf: " + RuntimeContext.getInstance().getLookAndFeel());
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } 
            catch (ClassNotFoundException | IllegalAccessException | InstantiationException | UnsupportedLookAndFeelException ex) {
                logError("Error applying L&F: " + ex.toString());
            }
        }
        SwingUtilities.updateComponentTreeUI(df);
    }

    
}
