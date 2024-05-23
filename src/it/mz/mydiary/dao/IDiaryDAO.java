package it.mz.mydiary.dao;

import it.mz.mydiary.dto.DailyRecord;
import it.mz.mydiary.dto.SearchDTO;
import java.sql.SQLException;
import java.util.List;

/**
 * The only reason to define a DAO interface for a such simple application <br>
 * is to give you the ability to use other dbases, if you want.
 * @author  M4UR0Z
 * @version 202405.01
 */
public interface IDiaryDAO {
    static final String NEWLINE = System.getProperty("line.separator");
    
    static final String COLUMN_ID = "ID";
    static final String COLUMN_CREATION_DATE = "CREATION_DATE";
    static final String COLUMN_NOTE_TEXT     = "NOTE_TEXT";
    static final String COLUMN_LAST_UPDATE   = "LAST_UPDATE";

    /**
     * Method should check if database is inited or not (example: DAILYNOTE table exists).
     * @return
     * @throws SQLException 
     */
    public boolean verifyDb() throws SQLException;


    /**
     * This method should init the database (e.g. creating needed table(s) is they don't exist)
     * @throws SQLException 
     */
    public void initDb() throws SQLException;
    
    /**
     * Inserts a new row in table <code>DAILYNOTE</code>
     * @param record
     * @return
     * @throws SQLException 
     */
    public DailyRecord insert(DailyRecord record) throws SQLException;

    /**
     * Updates a row in table <code>DAILYNOTE</code>
     * @param record
     * @return
     * @throws SQLException 
     */
    public DailyRecord update(DailyRecord record) throws SQLException;
    

    /**
     * Deletes a records
     * @param record
     * @return
     * @throws SQLException 
     */
    public int delete(DailyRecord record) throws SQLException;


    /**
     * Performs maintenance task on table. <br>
     * For example, when application starts, this method deletes empty records on table DAILYNOTE
     * @return
     * @throws SQLException 
     */
    public int clean() throws SQLException;

    
    /**
     * Returns the most recent row in table <code>DAILYNOTE</code>
     * @return
     * @throws SQLException 
     */
    public DailyRecord getLastRecord() throws SQLException;


    /**
     * Returns the record identified by provided <code>id<code>
     * @param id    The record pKey
     * @return
     * @throws SQLException 
     */
    public DailyRecord getById(String id) throws SQLException;
    

    /**
     * Returns the records identified by provided <code>id<code>
     * @return
     * @throws SQLException 
     */
    public List<DailyRecord> getTodayAndYesterday() throws SQLException;


    /**
     * Returns the record identified by provided <code>id<code>
     * @return
     * @throws SQLException 
     */
    public List<DailyRecord> getByDay(DailyRecord input) throws SQLException;
        
    
    /**
     * Searches for record identified by date interval and/or text.
     * 
     * @param searchData
     * @return
     * @throws SQLException 
     */
    public List<DailyRecord> find(SearchDTO searchData) throws SQLException;

    
    /**
     * Just closes the current DB connection.
     * @throws SQLException 
     */
    public void close() throws SQLException;
}
