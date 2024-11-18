package it.mz.mydiary.dto;

import java.util.Date;

/**
 * A simple Data Transfer Object representing a the search form single row in diary table.
 *
 * @author M4UR0Z
 */
public class SearchDTO {

    private Date creationDateFrom;
    private Date creationDateTo;
    private String noteText;
    private Date lastUpdateFrom;
    private Date lastUpdateTo;
    private boolean limitToCurrentYear;

    private boolean matchWord;

    public Date getCreationDateFrom() {
        return creationDateFrom;
    }

    public void setCreationDateFrom(Date creationDateFrom) {
        this.creationDateFrom = creationDateFrom;
    }

    public Date getCreationDateTo() {
        return creationDateTo;
    }

    public void setCreationDateTo(Date creationDateTo) {
        this.creationDateTo = creationDateTo;
    }

    public String getNoteText() {
        return noteText;
    }

    public void setNoteText(String noteText) {
        this.noteText = noteText;
    }

    public Date getLastUpdateFrom() {
        return lastUpdateFrom;
    }

    public void setLastUpdateFrom(Date lastUpdateFrom) {
        this.lastUpdateFrom = lastUpdateFrom;
    }

    public Date getLastUpdateTo() {
        return lastUpdateTo;
    }

    public void setLastUpdateTo(Date lastUpdateTo) {
        this.lastUpdateTo = lastUpdateTo;
    }

    public boolean isMatchWord() {
        return matchWord;
    }

    public void setMatchWord(boolean matchWord) {
        this.matchWord = matchWord;
    }
    
    
    public boolean isLimitToCurrentYear() {
        return limitToCurrentYear;
    }

    public void setLimitToCurrentYear(boolean limitToCurrentYear) {
        this.limitToCurrentYear = limitToCurrentYear;
    }
    

    public boolean isEmpty() {
        return getCreationDateFrom() != null
              ||
               getCreationDateTo() != null
              ||
               getNoteText() != null
              ||
               getLastUpdateFrom() != null
              || 
               getLastUpdateTo() != null;
    }

}
