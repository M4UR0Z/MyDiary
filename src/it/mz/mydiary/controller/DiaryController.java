package it.mz.mydiary.controller;

import it.mz.mydiary.MyDiary;
import it.mz.mydiary.RuntimeContext;
import it.mz.mydiary.Utils;
import it.mz.mydiary.dao.H2DiaryDAO;
import it.mz.mydiary.dao.IDiaryDAO;
import it.mz.mydiary.dto.DailyRecord;
import it.mz.mydiary.dto.SearchDTO;
import it.mz.mydiary.gui.DiaryFrame;
import it.mz.mydiary.gui.OptionsDialog;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * @author  M4UR0Z
 * @version 2024.11
 */
public class DiaryController implements java.awt.event.ActionListener, MouseListener {

    private DiaryFrame diaryGui;

    private OptionsDialog optionsGui;
    private IDiaryDAO dao;
    private PrintStream consoleRedirect;

    
    @Override
    public void actionPerformed(ActionEvent e) {

        String actionName = e.getActionCommand();
        switch (actionName) {
            case "Date selected":
                _refreshGuiBySelectedDay();
                break;

            case "SAVE":
                _doSave();
                diaryGui.status("SAVED");
                break;

            case "DO_SEARCH":
                _doSearch();
                break;


            case "DEL_ROW":
                _doDeleteRow();
                break;

            case "CLEAR_SEARCH":
                _clearSearch();
                break;

            case "Settings":
                optionsGui.setVisible(true);
                break;

            case "TRAY_SHOW":
                diaryGui.setVisible(true);
                break;

            case "ON_TRAY":
                diaryGui.setVisible(false);
                break;

            case "EXIT":
            case "TRAY_CLOSE":
                if(diaryGui.exitRequest()) {
                    _exit();
                }
                break;

            case "RELOAD_DAY":
                _reloadDay(((Component)e.getSource()).getName());
                diaryGui.status("RELOAD");

                break;

            case "RELOAD_YESTERDAY":
                _reloadDay("YESTERDAY_AREA");
                diaryGui.status("RELOAD");
                break;
                
            case "RELOAD_TODAY":
                _reloadDay("TODAY_AREA");
                diaryGui.status("RELOAD");
                break;
                
            default:
                break;
        }
    }

    
    /**
     * Registers the gui to this controller class and creates the Dao implementation.<br>
     * Note that {@link DiaryController} is delegated to also operate as AWT Listener. <br>
     * This method is public because it is called from outside ({@link MyDiary} ), to avoid issues in awt event management.
     * 
     * @param gui   An instance of  {@link DiaryFrame}
     * @return
     * @throws Exception If any error occurs during, for example, DAO creation.
     */
    public boolean setup(DiaryFrame gui) throws Exception {
        this.diaryGui = gui;
        if(RuntimeContext.getInstance().isLogRedirected()) {
            _redirectConsole();
        }

        dao = new H2DiaryDAO();
        if(!dao.verifyDb()) {
            dao.initDb();
        }

        optionsGui = new OptionsDialog(diaryGui, true, this);
        TrayController trayCtrl = new TrayController(this);

        diaryGui.setSize( diaryGui.getFrameDimensionProperties() );
        diaryGui.setDailyRecordInMainView( dao.getTodayAndYesterday() );
        diaryGui.updateTodayView();
        diaryGui.updateYesterdayView();
        
        trayCtrl.setupSystemTray();
        
        return true;
    }

    
    /**
     * Cleans the db by deleting empty records. <br>
     * A record is empty if its note_txt is null or zero-length.
     * @return
     * @throws Exception 
     */
    public int cleanDb() throws Exception {
        int rowCleaned = 0;
        if (RuntimeContext.getInstance().onStartCleanEmptyRecords()) {
            MyDiary.logDebug(DiaryController.class, "Cleaning database...");
            rowCleaned = dao.clean();

            MyDiary.logInfo("Cleaning task has deleted [" + rowCleaned + "] empty records.");
        }

        return rowCleaned;
    }


    /**
     * If user chosen the <code>app.log.removeOlderThanDays</code>, 
     * deletes the log file older than <code>app.log.removeOlderThanDays</code> days.<br>
     * The file_created info will be used.
     * @return
     * @throws Exception 
     */
    public int cleanOldLog() throws Exception {
        int logDeleted = 0;
        int daysBack = RuntimeContext.getInstance().getDaysToDeleteLogFiles();

        if (RuntimeContext.getInstance().getDaysToDeleteLogFiles() > 0) {
            MyDiary.logDebug(DiaryController.class, "Cleaning old files...");

            File logDir = new File("log");
            if(!logDir.exists()) {
                MyDiary.logInfo("Logging dir does not exist. Task ended");
                return 0;
            }
            
            File[] logFiles = logDir.listFiles(
                (File dir, String name) -> name.endsWith("log")
            );
            
            for(File file: logFiles) {
                if(file.exists()) {
                    BasicFileAttributes attrs = Files.readAttributes(file.toPath(), BasicFileAttributes.class);
                    Instant lastModifiedTime = attrs.lastModifiedTime().toInstant();
                    Instant currentTime = Instant.now();

                    // Calcola la differenza in giorni tra l'ultima modifica e la data attuale
                    long giorniDifferenza = ChronoUnit.DAYS.between(lastModifiedTime, currentTime);
                    if (giorniDifferenza > daysBack) {
                        if (file.delete()) {
                            logDeleted++;
                        } 
                        else {
                            MyDiary.logError("Error occurred on deleting log file: " + file.getName(), null);
                        }
                    }
                }
                else {
                    MyDiary.logWarn("Log File does NOT exist: " + file.getName());
                }
            }
            MyDiary.logInfo("Cleaning older log task has deleted [" + logDeleted + "] log file(s).");
        }

        return logDeleted;
    }
    
    
    public String getDatabaseInfo() {
        return dao.getDatabaseInfo();
    }
    

    public boolean changePassword(String newPwd) {
        try {
            return dao.changePassword(newPwd);
        }
        catch (java.sql.SQLException ex) {
            MyDiary.logError("Error (SQL) occurred in DiaryController: " + ex.getMessage(), ex);
        }
        return false;
    }


    private void _doSearch() {
        SearchDTO searchData = diaryGui.getSearchFormData();
        try {
            List<DailyRecord> results = dao.find(searchData);
            diaryGui.setSearchResult(results);
        } 
        catch (java.sql.SQLException ex) {
            MyDiary.logError("Error (SQL) occurred in DiaryController: " + ex.getMessage(), ex);
        }
    }


    private void _clearSearch() {
        diaryGui.clearSearchResult();
    }

    
    /**
     * Calls the insert/update on DAO. <br>
     * In case of insert operation, it will be check if record contains text.
     */
    private void _doSave() {
        diaryGui.updateData();
        
        List<DailyRecord> displayed = diaryGui.getDailyRecordInMainView();
        try {
            if (displayed.get(1).isNewRecord() && displayed.get(1).isFilled()) {
                MyDiary.logDebug(DiaryController.class, "Record[1] (DAY-1) marked as 'new' and filled: proceeding with INSERT [text: " + Utils.left(displayed.get(1).getNoteText(), 10) + "]");
                dao.insert(displayed.get(1));
            }
            else {
                MyDiary.logDebug(DiaryController.class, "Record[1] (DAY-1) marked as 'NOT new'; proceeding with UPDATE..");
                dao.update(displayed.get(1));
            }

            if (displayed.get(0).isNewRecord() && displayed.get(0).isFilled() ) {
                MyDiary.logDebug(DiaryController.class, "Record[0] (DAY) marked as 'new' and filled: proceeding with INSERT..");
                dao.insert(displayed.get(0));
            }
            else {
                MyDiary.logDebug(DiaryController.class, "Record[0] (DAY) marked as 'NOT new'; proceeding with UPDATE..");
                dao.update(displayed.get(0));
            }
        } 
        catch (java.sql.SQLException sqlEx) {
            MyDiary.logError("Error (SQL) occurred in DiaryController._doSave(): " + sqlEx.getMessage(), sqlEx);
        }
    }

    /**
     * Deletes a record, selected in the search dialog form
     */
    private void _doDeleteRow() {
        DailyRecord selectedRec = diaryGui.getSelectedRecordInSearchDialog();
        if(selectedRec == null) {
            return;
        }
        int userKey = JOptionPane.showConfirmDialog(null, 
                                                    "Delete selected record?", 
                                                    "Confirm delete", 
                                                    JOptionPane.OK_CANCEL_OPTION);
        if (userKey == JOptionPane.OK_OPTION) {
            try {
                dao.delete(selectedRec);
                _doSearch();
            } 
            catch (java.sql.SQLException sqlEx) {
                MyDiary.logError("Error (SQL) occurred in DiaryController._doDeleteRow(): " + sqlEx.getMessage(), sqlEx);
            }
            diaryGui.status("DELETED");
        }
    }

    @SuppressWarnings("UseSpecificCatch")
    private void _refreshGuiBySelectedDay() {
        if(diaryGui.getSelectedDay() == null) {
            // This occurs when 'clear' button is pressed on calendar panel
            return;
        }

        // 2024.08.29 - patch:  to avoid data lost, auto save when user changes day AND text exists in diary panels.
        if( diaryGui.userInputExist() ) {
            _doSave();
        }

        java.util.Date date = diaryGui.getSelectedDay().getTime();
        
        DailyRecord searchRecord = new DailyRecord().setCreationDate(date);
        
        try {
            List<DailyRecord> recList = dao.getByDay(searchRecord);

            diaryGui.setDailyRecordInMainView(recList);
            diaryGui.updateTodayView();
            diaryGui.updateYesterdayView();
        }
        catch(Exception ex) {
            diaryGui.showError( ex.getMessage() );
            MyDiary.logError("Error occurred in DiaryController: " + ex.getMessage(), ex);
        }
    }
    
    
    private void _reloadDay(String panelName) {
        if(diaryGui.getDailyRecordInMainView() == null || diaryGui.getDailyRecordInMainView().isEmpty()) {
            return;
        }

        try {
            List<DailyRecord> currentDays  = diaryGui.getDailyRecordInMainView();
            if(currentDays == null || currentDays.isEmpty()) {
                return;
            }

            switch(panelName){
                case "TODAY_AREA":
                    diaryGui.getDailyRecordInMainView().set(0, currentDays.get(0));
                    diaryGui.updateTodayView();
                break;

                case "YESTERDAY_AREA":
                    diaryGui.getDailyRecordInMainView().set(1, currentDays.get(1));
                    diaryGui.updateYesterdayView();
                    break;

                default:
                    break;
            }
        }
        catch(Exception ex) {
            diaryGui.showError( ex.getMessage() );
            MyDiary.logError("Error occurred in DiaryController: " + ex.getMessage(), ex);
        }
    }
    
    
    /**
     * Disposes gui, close db connection and all related app resources.
     */
    private void _exit() {
        try {
            dao.close();
        }
        catch(java.sql.SQLException sqlEx) {
            MyDiary.logWarn("Error occurred while attempt to close DB connection: " + sqlEx.getMessage());
        }
        
        MyDiary.logInfo("Exiting...");
        diaryGui.setVisible(false);
        diaryGui.dispose();
        
        if(RuntimeContext.getInstance().onExitBackupDB()) {
            try {
                BackupController.doBackup();
            }
            catch(IOException ioEx) {
                MyDiary.logWarn("Error occurred while attempt to backup database: " + ioEx.getMessage());
            }
        }
        
        if(consoleRedirect != null) {
            consoleRedirect.flush();
            consoleRedirect.close();
        }
        
        System.exit(0);
    }

    
    /**
     * If the related property is enabled, this method redirects stdout and stderr to a file named 'mydiary_yyyy-mm-dd.log'
     * @throws IOException 
     */
    private void _redirectConsole() throws IOException {
        String fileName = "mydiary_" 
                            + MyDiary.SMART_DF.format( new java.util.Date() ) 
                            + ".log";

        File logPath = new File("log", fileName);

        MyDiary.logDebug(DiaryController.class, "Redirecting console on file: " + logPath.getCanonicalPath());

        if(!logPath.getParentFile().exists()) {
            logPath.getParentFile().mkdir();
        }
        consoleRedirect = new PrintStream(logPath);
        System.setOut(consoleRedirect);
        System.setErr(consoleRedirect);
    }
    

    /* ########################################################################################## */
    /* ##   These methods manage the user selection in result table created by Search Dialog   ## */
    /* ########################################################################################## */
    @Override
    public void mouseClicked(MouseEvent e) {
        if(e.getClickCount() < 2) {
            return;
        }

        try {
            DailyRecord foundRec = diaryGui.getSelectedRecordInSearchDialog();
            if(foundRec != null) {
                List<DailyRecord> recList = dao.getByDay(foundRec);
                diaryGui.setDailyRecordInMainView(recList);
                diaryGui.updateTodayView();
                diaryGui.updateYesterdayView();
                
                diaryGui.setDateForCalendarPanel(foundRec.getCreationDate());
            }
        }
        catch(java.sql.SQLException _sqlEx) {
            MyDiary.logError("SQL Error occurred while querying db: " + _sqlEx.getMessage(), _sqlEx);
            diaryGui.showError("SQL Error occurred: " + _sqlEx.getMessage()) ;
        }
        catch(Exception _ex) {
            MyDiary.logError("Error occurred: " + _ex.getMessage() , _ex);
            diaryGui.showError("Error occurred: " + _ex.getMessage() );
        }
    }

    
    @Override
    public void mousePressed(MouseEvent e) { /* NOT USED */ }

    @Override
    public void mouseReleased(MouseEvent e) { /* NOT USED */ }

    @Override
    public void mouseEntered(MouseEvent e) { /* NOT USED */ }

    @Override
    public void mouseExited(MouseEvent e) { /* NOT USED */ }

}
