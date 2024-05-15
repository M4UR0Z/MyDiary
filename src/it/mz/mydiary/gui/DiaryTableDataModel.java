package it.mz.mydiary.gui;

import it.mz.mydiary.dto.DailyRecord;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 * @author  M4UR0
 * @version 20240508.1
 */
public class DiaryTableDataModel extends AbstractTableModel {

    private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd");

    private static final String[] COLUMNS_NAMES = {"ID", "CREATION DATE", "NOTE TEXT"};
    private List<DailyRecord> dataModel;
    
    public DiaryTableDataModel(List<DailyRecord> data) {
        this.dataModel = data;
    }

    public DiaryTableDataModel() {}

    
    public void setDataModel(List<DailyRecord> dataModel) {
        this.dataModel = dataModel;
    }
    

    /**
     * Returns the {@link DailyRecord} at <code>row</code> position, or null if:
     * <UL>
     *   <LI> dataModel is null or empty </LI>
     *   <LI> no records exist at specified position </LI>
     * </UL>
     * @param row
     * @return 
     */
    public DailyRecord getRowAt(int row) {
        if(dataModel != null && dataModel.size() > row) { // datamodel must contains at least 'row' records
            return dataModel.get(row);
        }

        return null;
    }
    
    @Override
    public int getRowCount() {
        return (dataModel != null 
                 ? dataModel.size()
                 : 0);
    }

    @Override
    public int getColumnCount() {
        return 3;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS_NAMES[column];
    }

            
    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        if(dataModel == null || dataModel.size() == 0)  {
            return null;
        }

        DailyRecord row = dataModel.get(rowIndex);
        if(row == null) {
            return null;
        }
        
        switch(columnIndex) {
            case 0:
                return  String.valueOf( row.getId() );
                
            case 1:
                return SDF.format( row.getCreationDate() );
                
            case 2:
                String fulltext = row.getNoteText();

                if(fulltext == null) {
                    return "";
                }

                if(fulltext.length() > 30) {
                    return fulltext.substring(0, 30);
                }
                return fulltext;
                
            default:
                break;
        }
        
        return "";
    }

}
