package it.mz.mydiary.dao;

import it.mz.mydiary.MyDiary;
import it.mz.mydiary.RuntimeContext;
import it.mz.mydiary.dto.DailyRecord;
import it.mz.mydiary.dto.SearchDTO;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * @author  M4UR0Z
 * @version 1.0 - 202405
 */
public class H2DiaryDAO implements IDiaryDAO {
    
    private final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd");
    
    private static final String INSERT = "INSERT INTO PUBLIC.DAILYNOTE(CREATION_DATE, NOTE_TEXT, LAST_UPDATE) VALUES (?, ?, CURRENT_DATE)";
    private static final String UPDATE = "UPDATE PUBLIC.DAILYNOTE SET NOTE_TEXT = ?, LAST_UPDATE = CURRENT_DATE WHERE ID = ?";
    private static final String DELETE = "DELETE FROM PUBLIC.DAILYNOTE WHERE ID = ?";
    private static final String CLEAN  = "DELETE FROM PUBLIC.DAILYNOTE WHERE (NOTE_TEXT IS NULL OR LENGTH(NOTE_TEXT) = 0)";

    private static final String SELECT_BY_DAY = "SELECT * FROM DAILYNOTE WHERE CREATION_DATE = ? ";
    private static final String SELECT_LAST  = "SELECT * FROM DAILYNOTE WHERE ID = (SELECT MAX(ID) FROM DAILYNOTE)";
    
    private static final String BASE_SELECT = "SELECT * FROM DAILYNOTE WHERE 1 = 1";

    // Future use, for example to pre-load first week on start-up
    // private static final String SELECT_LAST_WEEK = "SELECT * FROM DAILYNOTE WHERE CREATION_DATE <= CURRENT_DATE-7 ";

    private Connection conn;
    

    public H2DiaryDAO() throws SQLException {
        _init();
    }

    
    /**
     * This method, at first run, return '0' because the database is empty and table DAILYNOTE does not exist.
     * @return
     * @throws SQLException 
     */
    @Override
    public boolean verifyDb() throws SQLException {
        String verifyDb = "SELECT count(TABLE_NAME) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'DAILYNOTE'";
        int countTable;
        try (Statement stat = conn.createStatement()) {
            ResultSet rs = stat.executeQuery(verifyDb);
            rs.next();
            countTable = rs.getInt(1);
            rs.close();
        }
        
        return countTable == 1;
    }
    
    
    @Override
    public void initDb() throws SQLException {
        String createDb = "CREATE TABLE PUBLIC.DAILYNOTE (\n" +
                            " ID INTEGER    NOT NULL  AUTO_INCREMENT,\n" +
                            " CREATION_DATE DATE      DEFAULT CURRENT_DATE NOT NULL,\n" +
                            " NOTE_TEXT     CHARACTER VARYING(16000),\n" +
                            " LAST_UPDATE   DATE      DEFAULT CURRENT_DATE,\n" +
                            " CONSTRAINT    DAILYNOTE_PK PRIMARY KEY (ID)\n" +
                            ") ";
        
        String comment = "COMMENT ON COLUMN PUBLIC.DAILYNOTE.ID IS 'PRIMARY KEY' ";

        try (Statement stat = conn.createStatement()) {
            stat.addBatch(createDb);
            stat.addBatch(comment);
            stat.executeBatch();
        }
        
        MyDiary.logInfo("MyDiary has successfully inited the database.");
    }
    

    /**
     * Creates a new record and returns the row just created within a new {@link DailyRecord}
     * @param aRecord
     * @return
     * @throws SQLException 
     */
    @Override
    public DailyRecord insert(DailyRecord aRecord) throws SQLException  {
        MyDiary.logDebug("Inserting new record ...");
        int rowsAffected;
        try (PreparedStatement ps = conn.prepareStatement(INSERT)) {
            ps.setDate(1, toSqlDate( aRecord.getCreationDate() ));
            ps.setString(2, aRecord.getNoteText());
            rowsAffected = ps.executeUpdate();
        }

        if(rowsAffected == 1) {
            aRecord = getLastRecord();
            aRecord.setNewRecord(false);
            MyDiary.logDebug("Last record retrieved with id: " + aRecord.getId() );

            return aRecord;
        }
        else {
            MyDiary.logWarn("WARNING: insert returns 0 record affected!" );
        }
        
        return null;
    }
    

    /**
     * Updates a records
     * @param aRecord
     * @return
     * @throws SQLException 
     */
    @Override
    public DailyRecord update(DailyRecord aRecord) throws SQLException  {
        int rowsAffected;
        
        MyDiary.logDebug("Executing: [" + UPDATE  + "] for ID: " + aRecord.getId());

        try (PreparedStatement ps = conn.prepareStatement(UPDATE)) {

            ps.setString(1, aRecord.getNoteText());
            ps.setInt(2,  aRecord.getId());
        
            rowsAffected = ps.executeUpdate();
        }

        if(rowsAffected == 1) {
            return aRecord;
        }
        else {
            MyDiary.logWarn("WARNING: update returns 0 record affected!" );
        }
        return null;
    }
    

    /**
     * Deletes a records. <br>
     * Currently never used. Present just for standard DAO contract.
     * @param aRecord
     * @return
     * @throws SQLException 
     */
    @Override
    public int delete(DailyRecord aRecord) throws SQLException  {
        int rowsAffected = 0;
        try (PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, aRecord.getId() );

            MyDiary.logDebug("Executing: [" + DELETE + "] for ID: " + aRecord.getId());
            rowsAffected = ps.executeUpdate();
        }
        finally {
            MyDiary.logDebug("delete(): returning affectedRow: " + rowsAffected );
        }

        return rowsAffected;
    }


    /**
     * Cleans tables by deleting empty rows.
     * @return
     * @throws SQLException 
     */
    @Override
    public int clean() throws SQLException  {
        MyDiary.logDebug("Querying for cleaning ...");
        int rowsAffected;
        try (Statement st = conn.createStatement()) {
            MyDiary.logDebug("Executing: " + CLEAN );
            rowsAffected = st.executeUpdate(CLEAN);
        }

        return rowsAffected;
    }

    
    /**
     * Returns the most recent row in table <code>DAILYNOTE</code>
     * @return
     * @throws SQLException 
     */
    @Override
    public DailyRecord getLastRecord() throws SQLException {
        MyDiary.logDebug("Querying for last record inserted...");

        DailyRecord lastRecord;
        try (Statement st = conn.createStatement()) {
            MyDiary.logDebug("Executing: " + SELECT_LAST );
            ResultSet cursor = st.executeQuery(SELECT_LAST);
            lastRecord = fetchSingleRow(cursor, null);
        }
        return lastRecord;
    }


    /**
     * Returns the record for the current day and the one for yestarday.
     * @return
     * @throws SQLException 
     */
    @Override
    public List<DailyRecord> getTodayAndYesterday() throws SQLException {
        List<DailyRecord> records = _buildEmptyRecordsForToday();

        PreparedStatement ps = conn.prepareStatement(SELECT_BY_DAY);
        java.sql.Date creationDate = toSqlDate(records.get(0).getCreationDate());
        ps.setDate(1, creationDate);
        ResultSet cursor = ps.executeQuery();

        if(cursor.next()) {
            records.get(0).setNoteText( cursor.getString(IDiaryDAO.COLUMN_NOTE_TEXT));
            records.get(0).setLastUpdate(cursor.getDate(IDiaryDAO.COLUMN_LAST_UPDATE));
            records.get(0).setCreationDate(cursor.getDate(IDiaryDAO.COLUMN_CREATION_DATE));
            records.get(0).setId(cursor.getInt(IDiaryDAO.COLUMN_ID));
            records.get(0).setNewRecord(false);
        }
        cursor.close();
        
        creationDate = toSqlDate(records.get(1).getCreationDate());
        ps.setDate(1, creationDate);
        cursor = ps.executeQuery();

        if(cursor.next()) {
            records.get(1).setNoteText( cursor.getString(IDiaryDAO.COLUMN_NOTE_TEXT));
            records.get(1).setLastUpdate(cursor.getDate(IDiaryDAO.COLUMN_LAST_UPDATE));
            records.get(1).setCreationDate(cursor.getDate(IDiaryDAO.COLUMN_CREATION_DATE));
            records.get(1).setId(cursor.getInt(IDiaryDAO.COLUMN_ID));
            records.get(1).setNewRecord(false);
        }

        ps.close();
        return records;
    }


    /**
     * Returns the record identified by provided <code>id</code>
     * @param input
     * @return
     * @throws SQLException 
     */
    @Override
    public List<DailyRecord> getByDay(DailyRecord input) throws SQLException {
        
        List<DailyRecord> recordsList = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_BY_DAY)) 
        {
            ps.setDate(1, toSqlDate( input.getCreationDate() ));
            ResultSet cursor = ps.executeQuery();
            
            DailyRecord aRecord = fetchSingleRow(cursor, input);
            recordsList.add(aRecord);
            
            DailyRecord previous = aRecord.previous();
            ps.setDate(1, toSqlDate( previous.getCreationDate() ));
            cursor = ps.executeQuery();
            previous = fetchSingleRow(cursor, previous);
            recordsList.add(previous);
        }
        
        return recordsList;
    }

     
    /**
     * Searches for record identified by date interval and/or text.
     * 
     * @param searchData
     * @return
     * @throws SQLException 
     */
    @Override
    public List<DailyRecord> find(SearchDTO searchData) throws SQLException {
        StringBuilder query = new StringBuilder(256).append(BASE_SELECT);
        
        if(searchData.getNoteText() != null) {
            query.append(NEWLINE)
                 .append("AND UPPER(")
                 .append(COLUMN_NOTE_TEXT).append(")")
                 .append(" LIKE '")
                 .append( (searchData.isMatchWord() ) ? "" : "%" )
                 .append(searchData.getNoteText().toUpperCase())
                 .append(searchData.isMatchWord() ? "" : "%")
                 .append("' ");
        }
        
        if(searchData.getCreationDateFrom() != null)  {
            query.append(NEWLINE)
                 .append("AND ")
                 .append(COLUMN_CREATION_DATE).append(">= '")
                                                  .append(SDF.format(searchData.getCreationDateFrom()) )
                                                  .append("'");
        }

        if(searchData.getCreationDateTo() != null)  {
            query.append(NEWLINE)
                 .append("AND ")
                 .append(COLUMN_CREATION_DATE).append("<= '")
                                                  .append(SDF.format(searchData.getCreationDateTo()) )
                                                  .append("'");
        }
        
        List<DailyRecord> recordsList;
        try(Statement st = conn.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY) ) {
            String queryStr = query.toString();

            MyDiary.logDebug("Executing query: \n" + queryStr);
            ResultSet cursor = st.executeQuery(queryStr);
        
            recordsList = fetchRows(cursor);
        }
        return recordsList;
    }

    
    /**
     * Just closes the current DB connection.
     * @throws SQLException 
     */
    @Override
    public void close() throws SQLException {
        conn.createStatement()
            .execute("SHUTDOWN");

        conn.close();
    }

    
    /**
     * Initializes the connection
     * @throws SQLException 
     */
    private void _init() throws SQLException {
        String url = RuntimeContext.getInstance().getDbUrl();
        String usr = RuntimeContext.getInstance().getDbUsername();
        String pwd = RuntimeContext.getInstance().getDbPassword();

        MyDiary.logDebug("Connecting to H2 Database...");
        conn = DriverManager.getConnection(url, usr, pwd);
        
        MyDiary.logInfo("Connected to " + url + ", " + getDbInfo(conn) );
        
        conn.setAutoCommit(true);
    }
  

    private String getDbInfo(Connection conn) throws SQLException {
        java.sql.DatabaseMetaData metadata = conn.getMetaData();
        return metadata.getDatabaseProductName() + " " + metadata.getDatabaseProductVersion();
    }
    
    /**
     * Fetchs data row from provided ResultSet object and fills/updates provided record.<br>
     * Passing <code>null</code> as <code>record</code> will create a new, empty {@link DailyRecord} object.
     * @param cursor
     * @param record
     * @return
     * @throws SQLException 
     */
    private DailyRecord fetchSingleRow(ResultSet cursor, DailyRecord aRecord)  throws SQLException {
        if( cursor.isClosed() ) {
            throw new IllegalStateException("fetchSingleRow(): ResultSet is already closed.");
        }
        
        if(aRecord == null) {
            aRecord = new DailyRecord();
        }
        
        if(cursor.next()) {
            aRecord.setId( cursor.getInt(COLUMN_ID) );
            aRecord.setCreationDate( cursor.getDate(COLUMN_CREATION_DATE) );
            aRecord.setNoteText( cursor.getString(COLUMN_NOTE_TEXT) );
            aRecord.setLastUpdate( cursor.getDate(COLUMN_LAST_UPDATE) ) ;
            aRecord.setNewRecord(false);

            MyDiary.logDebug("Successfully fetched record with ID: " + aRecord.getId() );
        }
               
        return aRecord;
    }
    

    /**
     * Fecth a list of rows from provided ResultSet object.
     * @param cursor
     * @return
     * @throws SQLException 
     */
    private List<DailyRecord> fetchRows(ResultSet cursor)  throws SQLException {
        if( cursor.isClosed() ) {
            throw new IllegalStateException("fetchRows(): ResultSet is already closed.");
        }
        
        cursor.last();
        int lastRow = cursor.getRow();
        
        List<DailyRecord> recordList = new ArrayList<>(lastRow);
        
        cursor.beforeFirst();
        while(cursor.next()) {
            DailyRecord aRecord = new DailyRecord();
                aRecord.setId( cursor.getInt(COLUMN_ID) );
                aRecord.setCreationDate( cursor.getDate(COLUMN_CREATION_DATE) );
                aRecord.setNoteText( cursor.getString(COLUMN_NOTE_TEXT) );
                aRecord.setLastUpdate( cursor.getDate(COLUMN_LAST_UPDATE) ) ;
                aRecord.setNewRecord(false);

                MyDiary.logDebug("fetchRows(): extracted record with ID: " + aRecord.getId() );

            recordList.add(aRecord);
        }
               
        return recordList;
    }


    private java.sql.Date toSqlDate(Date aDate) {
        if(aDate != null) {
            return new java.sql.Date(aDate.getTime());
        }
        return null;
    }

    
    private List<DailyRecord> _buildEmptyRecordsForToday() {
        List<DailyRecord> records = new ArrayList<>(2);
        Calendar cal = Calendar.getInstance();
        records.add(DailyRecord.ofDay( (Calendar) cal.clone() ));

        cal.add(Calendar.DAY_OF_MONTH, -1);
        records.add(DailyRecord.ofDay(cal) );

        return records;
    }

}
