package it.mz.mydiary.controller;

import it.mz.mydiary.MyDiary;
import it.mz.mydiary.dao.H2DiaryDAO;
import it.mz.mydiary.dto.DailyRecord;
import it.mz.mydiary.gui.DiaryFrame;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * @author  M4UR0Z
 */
public class DiaryController implements java.awt.event.ActionListener {

    private DiaryFrame diaryGui;
    private H2DiaryDAO dao;
    
    public DiaryController() {
    }
    
    
    @Override
    public void actionPerformed(ActionEvent e) {

        String actionName = e.getActionCommand();
        switch (actionName) {
            case "Date selected":
                _refreshGuiBySelectedDay();
                break;

            case "SAVE":
                diaryGui.status("SAVED");
                break;

            case "DELETE":
                diaryGui.status("DELETED");
                break;

            case "DO_SEARCH":
                _doSearch();
                break;

            case "EXIT":
                if(diaryGui.exitRequest()) {
                    _exit();
                }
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
        dao = new H2DiaryDAO();
        
        diaryGui.setViewDailyRecord( dao.getTodayAndYesterday() );
        diaryGui.updateView();
        return true;
    }

    
    private void _doSearch() {
        //diaryGui.getSearchFormData();
        //dao.
    }


    private void _doSave() {
        //diaryGui.getViewDailyRecord();
        //dao.
    }

    
    private void _refreshGuiBySelectedDay() {
        Date date = diaryGui.getSelectedDay().getTime();
        
        DailyRecord searchRecord = new DailyRecord().setCreationDate(date);
        
        try {
            List<DailyRecord> recList = dao.getByDay(searchRecord);
            diaryGui.setViewDailyRecord(recList);
            diaryGui.updateView();
        }
        catch(Exception ex) {
            diaryGui.showError( ex.getMessage() );
            MyDiary.logError("Error occurred in DiaryController: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    

    /**
     * Disposes gui, close db connection and all related app resources.
     */
    private void _exit() {
        try {
            dao.close();
        }
        catch(SQLException _sqlEx) {
            MyDiary.logWarn("Error occurred while attempt to close DB connection: " + _sqlEx.getMessage());
        }
        
        MyDiary.logInfo("Exiting...");
        diaryGui.setVisible(false);
        diaryGui.dispose();
        System.exit(0);
    }

}
