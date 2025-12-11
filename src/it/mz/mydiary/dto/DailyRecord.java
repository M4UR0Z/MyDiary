package it.mz.mydiary.dto;

import java.util.Calendar;
import java.util.Date;

/**
 * A simple Data Transfer Object representing a single row in diary table
 *
 * @author M4UR0Z
 */
public class DailyRecord implements Cloneable {

    /** When MyDiary manages today and yestarday, the first ('0') record in the returned list is today      */
    public static final int TODAY = 0;

    /** When MyDiary manages today and yestarday, the second ('1') record in the returned list is yestarday */
    public static final int YESTARDAY = 1;
    
    private long id;
    private Date creationDate;
    private String noteText;
    private Date lastUpdate;

    private boolean isNew = true;

    public long getId() {
        return id;
    }

    public DailyRecord setId(long id) {
        this.id = id;
        return this;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public DailyRecord setCreationDate(Date noteDate) {
        this.creationDate = noteDate;
        return this;
    }

    public String getNoteText() {
        return noteText;
    }

    public DailyRecord setNoteText(String noteText) {
        this.noteText = noteText;
        return this;
    }

    public Date getLastUpdate() {
        return lastUpdate;
    }

    public DailyRecord setLastUpdate(Date lastUpdate) {
        this.lastUpdate = lastUpdate;
        return this;
    }


    public boolean isFilled() {
        return noteText != null 
            && noteText.length() > 0;
    }

    
    /**
     * By default, an instance of DailyRecord is 'new' and when saved, an INSERT
     * is performed.<br>
     * But when a record is retrieved, it is marked as 'not new', so that if
     * <code>|Save|</code> button is pressed, an UPDATE will be performed.
     *
     * @return  <code>true</code> if this record is still marked as 'new'; 
     */
    public boolean isNewRecord() {
        return isNew;
    }

    
    /**
     * Returns
     * <ul>
     * <li><code>true</code> if this object represent data not yet saved on DB; </li>
     * <li><code>false</code> otherwise.</li>
     * </ul>
     * By default, a new object or a cloned one is always marked as <code>new</code>.
     * 
     * @param marker
     * @return this object
     */
    public DailyRecord setNewRecord(boolean marker) {
        this.isNew = marker;
        return this;
    }
    

    /**
     * Returns a new DailyRecord with CREATION_DATE set to 1 day before current
     * @return 
     */
    public DailyRecord previous() {
        Calendar cal = Calendar.getInstance();
            cal.setTime( getCreationDate() );
            cal.add(Calendar.DAY_OF_MONTH, -1);

        DailyRecord newRecord = DailyRecord.ofDay(cal);

        return newRecord;
    }

    
    @Override
    public DailyRecord clone() throws CloneNotSupportedException {
        DailyRecord newRecord = (DailyRecord) super.clone();
        newRecord.setNewRecord(true);

        return newRecord;
    }


    /**
     * Factory method to create a DailyRecord with specified <code>aDate</code> as CREATION_DATE.
     * @param aDate
     * @return 
     */
    public static DailyRecord ofDay(Calendar aDate) {
        DailyRecord record = new DailyRecord()
                            .setNoteText("")
                            .setCreationDate(aDate.getTime())
                            .setLastUpdate(aDate.getTime())
                            .setNewRecord(true);

            return record;
    }


}
