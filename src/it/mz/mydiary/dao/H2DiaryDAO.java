package it.mz.mydiary.dao;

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
 */
public class H2DiaryDAO implements IDiaryDAO {
    
    private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-mm-dd");
    
    private static final String INSERT = "INSERT INTO PUBLIC.DAILYNOTE(CREATION_DATE, NOTE_TEXT, LAST_UPDATE) VALUES (?, ?, CURRENT_DATE)";
    private static final String UPDATE = "UPDATE PUBLIC.DAILYNOTE SET NOTE_TEXT = ?, LAST_UPDATE = CURRENT_DATE WHERE ID = ?";
    private static final String DELETE = "DELETE FROM PUBLIC.DAILYNOTE WHERE ID = ?";

    private static final String SELECT_BY_DAY = "SELECT * FROM DAILYNOTE WHERE CREATION_DATE = ? ";
    private static final String SELECT_LAST_WEEK = "SELECT * FROM DAILYNOTE WHERE CREATION_DATE <= CURRENT_DATE-7 ";

    private static final String SELECT_BY_ID = "SELECT * FROM DAILYNOTE WHERE ID = ?";
    private static final String SELECT_LAST  = "SELECT * FROM DAILYNOTE WHERE CREATION_DATE = (SELECT MAX(CREATION_DATE) FROM DAILYNOTE);";
    
    private static final String BASE_SELECT = "SELECT * FROM DAILYNOTE WHERE 1 = 1";
    
    private Connection conn;
    

    public H2DiaryDAO() throws SQLException {
        _init();
    }
    
    
    /**
     * Creates a new record and returns the row just created within a new {@link DailyRecord}
     * @param dayNote
     * @return
     * @throws SQLException 
     */
    public DailyRecord insert(String dayNote) throws SQLException  {
        PreparedStatement ps = conn.prepareStatement(INSERT);

        ps.setString(1, dayNote);
        int rowsAffected = ps.executeUpdate();
        
        ps.close();

        if(rowsAffected == 1) {
            DailyRecord newRec = getLastRecord();
            return newRec;
        }
        
        return null;
    }
    

    /**
     * Updates a records
     * @param record
     * @return
     * @throws SQLException 
     */
    public DailyRecord update(DailyRecord record) throws SQLException  {
        PreparedStatement ps = conn.prepareStatement(UPDATE);
            ps.setString(1, record.getNoteText());
            ps.setDate(2, new java.sql.Date( new Date().getTime()) );
            ps.setInt(3,  record.getId());
        
        int rowsAffected = ps.executeUpdate();
        
        ps.close();

        if(rowsAffected == 1) {
            DailyRecord newRec = getLastRecord();
            return newRec;
        }
        
        return null;
    }
    

    /**
     * Deletes a records
     * @param record
     * @return
     * @throws SQLException 
     */
    public int delete(DailyRecord record) throws SQLException  {
        PreparedStatement ps = conn.prepareStatement(DELETE);
            ps.setInt(1, record.getId() );
        
        int rowsAffected = ps.executeUpdate();
        
        ps.close();

        return rowsAffected;
    }


    /**
     * Returns the most recent row in table <code>DAILYNOTE</code>
     * @return
     * @throws SQLException 
     */
    public DailyRecord getLastRecord() throws SQLException {
        Statement st = conn.createStatement();
        ResultSet cursor = st.executeQuery(SELECT_LAST);
        
        DailyRecord record = fetchSingleRow(cursor, null);
        
        st.close();
        return record;
    }


    /**
     * Returns the record identified by provided <code>id</code>
     * @param id    The record pKey
     * @return
     * @throws SQLException 
     */
    @Override
    public DailyRecord getById(String id) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID);
        // SELECT * FROM DAILYNOTE WHERE ID = ?
        ResultSet cursor = ps.executeQuery();
        
        DailyRecord record = fetchSingleRow(cursor, null);

        ps.close();
        return record;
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
        }
        cursor.close();
        
        //ps = conn.prepareStatement(SELECT_BY_DAY);
        creationDate = toSqlDate(records.get(1).getCreationDate());
        ps.setDate(1, creationDate);
        cursor = ps.executeQuery();

        if(cursor.next()) {
            records.get(1).setNoteText( cursor.getString(IDiaryDAO.COLUMN_NOTE_TEXT));
            records.get(1).setLastUpdate(cursor.getDate(IDiaryDAO.COLUMN_LAST_UPDATE));
            records.get(1).setCreationDate(cursor.getDate(IDiaryDAO.COLUMN_CREATION_DATE));
            records.get(1).setId(cursor.getInt(IDiaryDAO.COLUMN_ID));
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
        
        List<DailyRecord> records = new ArrayList<>();
        PreparedStatement ps = conn.prepareStatement(SELECT_BY_DAY);

        ps.setDate(1, toSqlDate( input.getCreationDate() ));
        ResultSet cursor = ps.executeQuery();
        
        DailyRecord record = fetchSingleRow(cursor, input);
        records.add(record);

        DailyRecord previous = record.previous();
        ps.setDate(1, toSqlDate( previous.getCreationDate() ));
        previous = fetchSingleRow(cursor, previous);
        records.add(previous);
        
        ps.close();
        return records;
    }

     
    /**
     * Searches for record identified by date interval and/or text.
     * 
     * @param searchData
     * @return
     * @throws SQLException 
     */
    @Override
    public List<DailyRecord> getByRange(SearchDTO searchData) throws SQLException {
        StringBuilder query = new StringBuilder(256).append(BASE_SELECT);
        
        if(searchData.getNoteText() != null) {
            query.append(NEWLINE)
                 .append("AND ")
                 .append(COLUMN_NOTE_TEXT)
                 .append("LIKE ")
                 .append(searchData.isMatchWord() ? "" : "%")
                 .append(searchData.getNoteText().toUpperCase())
                 .append(searchData.isMatchWord() ? "" : "%");
        }
        
        if(searchData.getCreationDateFrom() != null)  {
            query.append(NEWLINE)
                 .append("AND ")
                 .append(COLUMN_CREATION_DATE).append(">=").append(searchData.getCreationDateFrom());
        }

        if(searchData.getCreationDateTo() != null)  {
            query.append(NEWLINE)
                 .append("AND ")
                 .append(COLUMN_CREATION_DATE).append("<=").append(searchData.getCreationDateTo());
        }

        // BASE_SELECT = "SELECT * FROM DAILYNOTE WHERE 1 = 1
        
        Statement st = conn.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
        String queryStr = query.toString();

        ResultSet cursor = st.executeQuery(queryStr);
        
        List<DailyRecord> records = fetchRows(cursor);
        st.close();

        return records;
    }

    
    /**
     * Just closes the current DB connection.
     * @throws SQLException 
     */
    @Override
    public void close() throws SQLException {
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
        
        conn = DriverManager.getConnection(url, usr, pwd);
        conn.setAutoCommit(true);
    }
  
    
    /**
     * Fetchs a single record from provided ResultSet object and fills/updates provided record.<br>
     * Passing <code>null</code> as <code>record</code> will create a new, empty {@link DailyRecord} object.
     * @param cursor
     * @param record
     * @return
     * @throws SQLException 
     */
    private DailyRecord fetchSingleRow(ResultSet cursor, DailyRecord record)  throws SQLException {
        if( cursor.isClosed() ) {
            throw new IllegalStateException("fetchSingleRow(): ResultSet is already closed.");
        }
        
        if(record == null) {
            record = new DailyRecord();
        }
        
        if(cursor.next()) {
            record.setId( cursor.getInt(COLUMN_ID) );
            record.setCreationDate( cursor.getDate(COLUMN_CREATION_DATE) );
            record.setNoteText( cursor.getString(COLUMN_NOTE_TEXT) );
            record.setLastUpdate( cursor.getDate(COLUMN_LAST_UPDATE) ) ;
            
            record.setNewRecord(false);
        }
               
        return record;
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
        
        cursor.afterLast();
        int lastRow = cursor.getRow();
        
        List<DailyRecord> recordList = new ArrayList<>(lastRow);
        while(cursor.next()) {
            DailyRecord record = new DailyRecord();
                record.setId( cursor.getInt(COLUMN_ID) );
                record.setCreationDate( cursor.getDate(COLUMN_CREATION_DATE) );
                record.setNoteText( cursor.getString(COLUMN_NOTE_TEXT) );
                record.setLastUpdate( cursor.getDate(COLUMN_LAST_UPDATE) ) ;
                record.setNewRecord(false);
                
            recordList.add(record);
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
        List<DailyRecord> records = new ArrayList<>(5);
        Calendar cal = Calendar.getInstance();
        records.add(DailyRecord.ofDay( (Calendar) cal.clone() ));

        cal.add(Calendar.DAY_OF_MONTH, -1);
        records.add(DailyRecord.ofDay(cal) );

        return records;
    }

}
