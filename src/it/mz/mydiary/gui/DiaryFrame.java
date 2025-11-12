package it.mz.mydiary.gui;

import it.mz.mydiary.MyDiary;
import it.mz.mydiary.RuntimeContext;
import it.mz.mydiary.controller.DiaryController;
import it.mz.mydiary.dto.DailyRecord;
import it.mz.mydiary.dto.SearchDTO;
import it.mz.mydiary.gui.clock.DigitalWatch;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import org.jdatepicker.AbstractDateModel;

/**
 * @author M4UR0Z
 * @version 2024.11
 */
public class DiaryFrame extends javax.swing.JFrame implements KeyListener {

    private final SimpleDateFormat dayFormatter = new SimpleDateFormat("dd");
    private final SimpleDateFormat monthFormatter = new SimpleDateFormat("E, MMMM");

    private List<DailyRecord> records;

    private final DiaryController guiListener;

    private final java.awt.Font TAHOMA_12 = new java.awt.Font("Tahoma", 0, 12);
    
    /**
     * Creates the main frame for MyDiary
     *
     * @param version The software version, passed from main class
     * {@link MyDiary}
     * @param showWatch Shows watch (bottom, right corner) or hides it
     * @param uiListener
     */
    @SuppressWarnings("LeakingThisInConstructor")
    public DiaryFrame(String version, DiaryController uiListener, boolean showWatch) {
        this.guiListener = uiListener;
        initComponents();
        postInit(showWatch);
        setTitle(version);
    }

    /**
     * Reads and returns the dimension to be set to main JFrame object
     *
     * @return
     */
    public Dimension getFrameDimensionProperties() {
        int w = RuntimeContext.getInstance().getFrameWidth();
        int h = RuntimeContext.getInstance().getFrameHeight();

        return new Dimension(w, h);
    }

    /**
     * Returns the selected day in DatePanel
     *
     * @return
     */
    public java.util.Calendar getSelectedDay() {
        return (java.util.Calendar) calendarPanel.getModel().getValue();
    }

    /**
     * Returns the selected record clicked in Search dialog, if any
     *
     * @return
     */
    public DailyRecord getSelectedRecordInSearchDialog() {
        if (resultsTable.getSelectedRow() != -1) {
            int selected = resultsTable.getSelectedRow();

            DiaryTableDataModel model = (DiaryTableDataModel) resultsTable.getModel();
            return model.getRowAt(selected);
        }

        return null;
    }

    /**
     * Returns the 2 DailyRecords currently displayed - if any - in the note
     * panel
     *
     * @return
     */
    public List<DailyRecord> getDailyRecordInMainView() {
        return records;
    }

    /**
     * Sets the 2 DailyRecords currently displayed - if any - in the note panel
     *
     * @param recordsToDisplay
     */
    public void setDailyRecordInMainView(List<DailyRecord> recordsToDisplay) {
        records = recordsToDisplay;
    }

    /**
     * Sets the 2 DailyRecords currently displayed - if any - in the note panel
     *
     * @param newDate
     */
    public void setDateForCalendarPanel(java.util.Date newDate) {
        java.util.Calendar newCal = java.util.Calendar.getInstance();
        newCal.setTime(newDate);

        ((AbstractDateModel) calendarPanel.getModel()).setValue(newCal);
    }

    /**
     * Sets the DailyRecords found by search button
     *
     * @param records
     */     
    public void setSearchResult(List<DailyRecord> records) {
        DiaryTableDataModel tabModel = (DiaryTableDataModel) resultsTable.getModel();
        tabModel.setDataModel(records);

        labCounter.setText("Records found: " + 
                            ( records != null ? Integer.toString( records.size() ) : "0") );

        SwingUtilities.invokeLater( () -> { 
            resultsTable.repaint(); 
            //tableScrollPane.repaint();
        } );

    }


    /**
     * Cleans the search form
     */
    public void clearSearchResult() {
        tfSearch.setText("");
        datePickerFrom.getModel().setValue(null);
        datePickerTo.getModel().setValue(null);
        setSearchResult(new ArrayList<>(0));
    }


    /**
     * Returns <code>true</code> if today or yesterday panel contains user input text.
     * @return 
     */
    public boolean userInputExist() {
        return 
            todayPanel.getNote() != null && todayPanel.getNote().length() > 0
            ||
            yestardayPanel.getNote() != null && yestardayPanel.getNote().length() > 0;
    }

    
    /**
     * Sets the 2 DailyRecords currently displayed - if any - in the note panel
     */
    public void updateYesterdayView() {
        yestardayPanel.setDay(dayFormatter.format(records.get(1).getCreationDate()));
        yestardayPanel.setMonth(monthFormatter.format(records.get(1).getCreationDate()));
        yestardayPanel.setNote(records.get(1).getNoteText());
    }

    /**
     * Sets the 2 DailyRecords currently displayed - if any - in the note panel
     */
    public void updateTodayView() {
        todayPanel.setDay(dayFormatter.format(records.get(0).getCreationDate()));
        todayPanel.setMonth(monthFormatter.format(records.get(0).getCreationDate()));
        todayPanel.setNote(records.get(0).getNoteText());
    }


    /**
     * Updates current {@link DailyRecord} (today and yesterday) with the
     * current note text
     */
    public void updateData() {
        records.get(0).setNoteText(todayPanel.getNote());
        records.get(1).setNoteText(yestardayPanel.getNote());
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    private void initComponents() {

        searchDialog = new javax.swing.JDialog();
        searchInputPanel = new javax.swing.JPanel();
        textToFindPanel = new javax.swing.JPanel();
        labTextToFind1 = new javax.swing.JLabel();
        tfSearch = new javax.swing.JTextField();
        chkMatchWord = new javax.swing.JCheckBox();
        otherSearchOptionPanel = new javax.swing.JPanel();
        chkLimitToCurrentYear = new javax.swing.JCheckBox();
        cmbSearchOrderBy = new javax.swing.JComboBox<>( new String[] {"ID", "CREATION_DATE", "NOTE_TEXT"});
        cmbSearchOrderBy.setFont(TAHOMA_12);
        cmbSearchOrderBy.setSelectedIndex(1);

        cmbSearchSortDirection = new javax.swing.JComboBox<>( new String[] {"ASC", "DESC"});
        cmbSearchSortDirection.setFont(TAHOMA_12);
        cmbSearchSortDirection.setForeground(Color.BLUE.darker());
        cmbSearchSortDirection.setSelectedIndex(0);

        labSearchOrderBy = new javax.swing.JLabel(" Order by: ");
        labSearchOrderBy.setFont(TAHOMA_12); 
        labSearchOrderBy.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        
        filler2 = new javax.swing.Box.Filler(new java.awt.Dimension(0, 0), new java.awt.Dimension(200, 0), new java.awt.Dimension(32767, 0));
        
        dateRangeSearchPanel = new javax.swing.JPanel();
        datePanel = new javax.swing.JPanel();
        labSearchFrom = new javax.swing.JLabel();
        labSearchTo = new javax.swing.JLabel();
        datePickerFrom = new org.jdatepicker.JDatePicker();
        datePickerTo = new org.jdatepicker.JDatePicker();
        searchCmdPanel = new javax.swing.JPanel();
        btDoSearch = new javax.swing.JButton();
        btDoSearch.addActionListener(guiListener);
        searchBtFiller = new javax.swing.Box.Filler(new java.awt.Dimension(0, 0), new java.awt.Dimension(0, 10), new java.awt.Dimension(0, 32767));
        resultsTable = new javax.swing.JTable();
        resultsTable.addMouseListener(guiListener);

        cmPanel = new javax.swing.JPanel();
        labCounter = new javax.swing.JLabel();
        searchCmdFiller = new javax.swing.Box.Filler(new java.awt.Dimension(100, 0), new java.awt.Dimension(100, 0), new java.awt.Dimension(32767, 0));
        btClearSearch = new javax.swing.JButton();
        btClearSearch.addActionListener(guiListener);
        btDeleteRecord = new javax.swing.JButton();
        MainDiaryPanel = new javax.swing.JPanel();
        yestardayPanel = new it.mz.mydiary.gui.DayPanel();
        todayPanel = new it.mz.mydiary.gui.SpiralDayPanel();
        northPanel = new javax.swing.JPanel();
        calendarPanel = new org.jdatepicker.JDatePanel();
        calendarPanel.addActionListener(guiListener);
        logoPanel = new javax.swing.JPanel();
        labMiniLogo = new javax.swing.JLabel();
        southPanel = new javax.swing.JPanel();
        tfStatus = new javax.swing.JTextField();
        statusSeparator = new javax.swing.JSeparator();
        btSave = new javax.swing.JButton();
        btSave.addActionListener(guiListener);
        southButtonsSeparator = new javax.swing.JSeparator();
        btSearch = new javax.swing.JButton();
        southButtonsSeparator1 = new javax.swing.JSeparator();
        btSettings = new javax.swing.JButton();
        btSettings.addActionListener(guiListener);
        southButtonsSeparator3 = new javax.swing.JSeparator();
        btAbout = new javax.swing.JButton();
        southButtonsSeparator2 = new javax.swing.JSeparator();
        btExit = new javax.swing.JButton();
        btExit.addActionListener(guiListener);
        southWatchSeparator = new javax.swing.JSeparator();

        searchDialog.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        searchDialog.setTitle("Search records");
        searchDialog.setName("Search"); 
        searchDialog.setSize(new java.awt.Dimension(650, 750));

        searchInputPanel.setLayout(new javax.swing.BoxLayout(searchInputPanel, javax.swing.BoxLayout.PAGE_AXIS));

        textToFindPanel.setRequestFocusEnabled(false);
        textToFindPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        labTextToFind1.setFont(TAHOMA_12); 
        labTextToFind1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        labTextToFind1.setText("Text to find:  ");
        textToFindPanel.add(labTextToFind1);

        tfSearch.setColumns(30);
        tfSearch.setAutoscrolls(false);
        tfSearch.setFont(TAHOMA_12);
        tfSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                tfSearchKeyPressed(evt);
            }
        });
        textToFindPanel.add(tfSearch);

        chkMatchWord.setFont(TAHOMA_12); 
        chkMatchWord.setText("Match  word");
        chkMatchWord.setBorder(null);
        chkMatchWord.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        chkMatchWord.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        chkMatchWord.setIconTextGap(8);
        chkMatchWord.setMargin(new java.awt.Insets(2, 5, 2, 2));
        textToFindPanel.add(chkMatchWord);

        searchInputPanel.add(textToFindPanel);

        otherSearchOptionPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        chkLimitToCurrentYear.setFont(TAHOMA_12); 
        chkLimitToCurrentYear.setSelected(true);
        chkLimitToCurrentYear.setText("Auto limit to current year");
        chkLimitToCurrentYear.setToolTipText("<html>If selected, the search is limited to those records created in the current year. <br> The option is ignored if 'From'  and/or 'To' date is provided.</html>");
        chkLimitToCurrentYear.setActionCommand("LIMIT_TO_CURRENT_YEAR");
        chkLimitToCurrentYear.setBorder(null);
        chkLimitToCurrentYear.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        chkLimitToCurrentYear.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        chkLimitToCurrentYear.setIconTextGap(8);
        
        javax.swing.Box.Filler otherOptionFiller = new javax.swing.Box.Filler(new java.awt.Dimension(20, 0), new java.awt.Dimension(25, 0), new java.awt.Dimension(0, 32767));
        otherSearchOptionPanel.add(chkLimitToCurrentYear);
        otherSearchOptionPanel.add( otherOptionFiller );
        otherSearchOptionPanel.add( labSearchOrderBy );
        otherSearchOptionPanel.add(cmbSearchOrderBy);
        otherSearchOptionPanel.add(cmbSearchSortDirection);

        searchInputPanel.add(otherSearchOptionPanel);
        searchInputPanel.add(filler2);

        dateRangeSearchPanel.setPreferredSize(new java.awt.Dimension(515, 120));
        dateRangeSearchPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 2, 5));

        datePanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Creation date", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 1, 12))); 
        datePanel.setPreferredSize(new java.awt.Dimension(475, 110));
        datePanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        labSearchFrom.setText("From");
        datePanel.add(labSearchFrom, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, -1, -1));

        labSearchTo.setText("To:");
        datePanel.add(labSearchTo, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 70, 150, 29));
        datePanel.add(datePickerFrom, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 20, 280, 29));
        datePanel.add(datePickerTo, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 70, 280, 29));

        dateRangeSearchPanel.add(datePanel);

        searchCmdPanel.setLayout(new javax.swing.BoxLayout(searchCmdPanel, javax.swing.BoxLayout.Y_AXIS));

        btDoSearch.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/active-search-2-128.gif"))); 
        btDoSearch.setActionCommand("DO_SEARCH");
        btDoSearch.setMargin(new java.awt.Insets(2, 2, 2, 2));
        btDoSearch.setMaximumSize(null);
        searchCmdPanel.add(btDoSearch);

        searchBtFiller.setFocusable(false);
        searchCmdPanel.add(searchBtFiller);

        dateRangeSearchPanel.add(searchCmdPanel);

        searchInputPanel.add(dateRangeSearchPanel);

        searchDialog.getContentPane().add(searchInputPanel, java.awt.BorderLayout.NORTH);

        resultsTable.setFont(TAHOMA_12); 
        resultsTable.setModel(new DiaryTableDataModel());
        resultsTable.setFocusable(false);
        resultsTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        resultsTable.setShowGrid(true);
        resultsTable.setVerifyInputWhenFocusTarget(false);
        resultsTable.setFillsViewportHeight(true);
        resultsTable.setMinimumSize(new Dimension(600, 1200) );
        resultsTable.setPreferredSize(null);
        resultsTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        resultsTable.getTableHeader().setResizingAllowed(true);
        
        //resultsTable.setAutoCreateRowSorter(true);
        
	tableScrollPane = new javax.swing.JScrollPane(resultsTable, 
                                                     ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, 
                                                     ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        tableScrollPane.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Results", 
                                                                               javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, 
                                                                               javax.swing.border.TitledBorder.DEFAULT_POSITION, 
                                                                               new java.awt.Font("Tahoma", Font.BOLD, 12))
        ); 
        tableScrollPane.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_ALWAYS);
        tableScrollPane.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        tableScrollPane.setFocusable(false);
        searchDialog.getContentPane().add(tableScrollPane, java.awt.BorderLayout.CENTER);

        labCounter.setFont(new java.awt.Font("Tahoma", 1, 10)); 
        labCounter.setForeground(new java.awt.Color(0, 51, 204));
        labCounter.setText("Records found: ");
        cmPanel.add(labCounter);
        cmPanel.add(searchCmdFiller);

        btClearSearch.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/x-mark-24.png"))); 
        btClearSearch.setToolTipText("Clear search form");
        btClearSearch.setActionCommand("CLEAR_SEARCH");
        btClearSearch.setMinimumSize(null);
        btClearSearch.setPreferredSize(null);
        cmPanel.add(btClearSearch);

        btDeleteRecord.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/trash-9-24.png"))); 
        btDeleteRecord.setToolTipText("Delete selected record");
        btDeleteRecord.setActionCommand("DEL_ROW");
        btDeleteRecord.addActionListener(guiListener);
        cmPanel.add(btDeleteRecord);

        searchDialog.getContentPane().add(cmPanel, java.awt.BorderLayout.PAGE_END);

        setSize(new java.awt.Dimension(0, 0));

        MainDiaryPanel.setLayout(new java.awt.GridLayout(1, 2, 2, 2));

        yestardayPanel.setPreferredSize(new java.awt.Dimension(250, 410));
        MainDiaryPanel.add(yestardayPanel);
        MainDiaryPanel.add(todayPanel);

        getContentPane().add(MainDiaryPanel, java.awt.BorderLayout.CENTER);

        northPanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        northPanel.setLayout(new java.awt.GridLayout(1, 0));

        calendarPanel.setFont(new java.awt.Font("Verdana", 0, 12)); 
        calendarPanel.setName("DatePanel"); 
        calendarPanel.setPreferredSize(null);
        northPanel.add(calendarPanel);

        logoPanel.setMaximumSize(new java.awt.Dimension(100, 180));
        logoPanel.setMinimumSize(new java.awt.Dimension(100, 180));
        logoPanel.setPreferredSize(new java.awt.Dimension(256, 180));

        labMiniLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/MyDiaryAppLogo256.png"))); 
        labMiniLogo.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        labMiniLogo.setPreferredSize(null);
        logoPanel.add(labMiniLogo);

        northPanel.add(logoPanel);

        getContentPane().add(northPanel, java.awt.BorderLayout.PAGE_START);

        southPanel.setBackground(new java.awt.Color(143, 180, 209));
        southPanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        tfStatus.setBackground(new java.awt.Color(143, 180, 209));
        tfStatus.setFont(new java.awt.Font("Verdana", 1, 12)); 
        tfStatus.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        tfStatus.setAutoscrolls(false);
        tfStatus.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(204, 204, 204), 1, true));
        tfStatus.setFocusable(false);
        tfStatus.setMinimumSize(new java.awt.Dimension(65, 22));
        tfStatus.setPreferredSize(new java.awt.Dimension(220, 22));
        tfStatus.setRequestFocusEnabled(false);
        southPanel.add(tfStatus);

        statusSeparator.setFont(new java.awt.Font("Verdana", 0, 12)); 
        statusSeparator.setMinimumSize(new java.awt.Dimension(30, 5));
        statusSeparator.setPreferredSize(new java.awt.Dimension(30, 5));
        southPanel.add(statusSeparator);

        btSave.setFont(new java.awt.Font("Tahoma", 1, 12)); 
        btSave.setForeground(new java.awt.Color(0, 204, 0));
        btSave.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/save-128.png"))); 
        btSave.setText("Save");
        btSave.setActionCommand("SAVE");
        btSave.setMinimumSize(new java.awt.Dimension(60, 25));
        btSave.setName(""); 
        southPanel.add(btSave);

        southButtonsSeparator.setForeground(new java.awt.Color(0, 153, 204));
        southButtonsSeparator.setMinimumSize(new java.awt.Dimension(30, 3));
        southButtonsSeparator.setPreferredSize(new java.awt.Dimension(30, 3));
        southPanel.add(southButtonsSeparator);

        btSearch.setFont(new java.awt.Font("Tahoma", 1, 12)); 
        btSearch.setForeground(new java.awt.Color(51, 0, 255));
        btSearch.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/search-icon-png-9983.png"))); 
        btSearch.setText("Search");
        btSearch.setMinimumSize(new java.awt.Dimension(95, 25));
        btSearch.addActionListener((java.awt.event.ActionEvent evt) -> {
            btSearchActionPerformed(evt);
        });
        southPanel.add(btSearch);

        southButtonsSeparator1.setForeground(new java.awt.Color(0, 153, 204));
        southButtonsSeparator1.setMinimumSize(new java.awt.Dimension(30, 3));
        southButtonsSeparator1.setPreferredSize(new java.awt.Dimension(30, 3));
        southPanel.add(southButtonsSeparator1);

        btSettings.setFont(new java.awt.Font("Tahoma", 1, 12)); 
        btSettings.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/settings-12-32.png"))); 
        btSettings.setText("Settings");
        southPanel.add(btSettings);

        southButtonsSeparator3.setForeground(new java.awt.Color(0, 153, 204));
        southButtonsSeparator3.setMinimumSize(new java.awt.Dimension(30, 3));
        southButtonsSeparator3.setPreferredSize(new java.awt.Dimension(30, 3));
        southPanel.add(southButtonsSeparator3);

        btAbout.setFont(new java.awt.Font("Tahoma", 1, 12)); 
        btAbout.setForeground(new java.awt.Color(102, 102, 102));
        btAbout.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/about-us-icon-34422.png"))); 
        btAbout.setText("About");
        btAbout.setMinimumSize(new java.awt.Dimension(65, 25));
        btAbout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btAboutActionPerformed(evt);
            }
        });
        southPanel.add(btAbout);

        southButtonsSeparator2.setForeground(new java.awt.Color(0, 153, 204));
        southButtonsSeparator2.setMinimumSize(new java.awt.Dimension(30, 3));
        southButtonsSeparator2.setPreferredSize(new java.awt.Dimension(30, 3));
        southPanel.add(southButtonsSeparator2);

        btExit.setFont(new java.awt.Font("Tahoma", 1, 12)); 
        btExit.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/exit-64.png"))); 
        btExit.setText("Exit");
        btExit.setActionCommand("EXIT");
        btExit.setMaximumSize(null);
        btExit.setMinimumSize(new java.awt.Dimension(60, 25));
        btExit.setName("Exit"); 
        btExit.setPreferredSize(null);
        southPanel.add(btExit);
        btExit.getAccessibleContext().setAccessibleDescription("");

        southWatchSeparator.setForeground(new java.awt.Color(0, 153, 204));
        southWatchSeparator.setMinimumSize(new java.awt.Dimension(30, 3));
        southWatchSeparator.setPreferredSize(new java.awt.Dimension(120, 3));
        southPanel.add(southWatchSeparator);

        getContentPane().add(southPanel, java.awt.BorderLayout.PAGE_END);

        pack();
    }

    private void btAboutActionPerformed(java.awt.event.ActionEvent evt) {
        _showInfoDialog();
    }

    private void btSearchActionPerformed(java.awt.event.ActionEvent evt) {
        searchDialog.setVisible(true);
    }

    private void tfSearchKeyPressed(java.awt.event.KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            btDoSearch.doClick();
        }
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel MainDiaryPanel;
    private javax.swing.JButton btAbout;
    private javax.swing.JButton btClearSearch;
    private javax.swing.JButton btDeleteRecord;
    private javax.swing.JButton btDoSearch;
    private javax.swing.JButton btExit;
    private javax.swing.JButton btSave;
    private javax.swing.JButton btSearch;
    private javax.swing.JButton btSettings;
    private org.jdatepicker.JDatePanel calendarPanel;
    private javax.swing.JCheckBox chkLimitToCurrentYear;
    private javax.swing.JCheckBox chkMatchWord;
    private javax.swing.JComboBox<String> cmbSearchOrderBy;
    private javax.swing.JComboBox<String> cmbSearchSortDirection;
    private javax.swing.JPanel cmPanel;
    private javax.swing.JPanel datePanel;
    private org.jdatepicker.JDatePicker datePickerFrom;
    private org.jdatepicker.JDatePicker datePickerTo;
    private javax.swing.JPanel dateRangeSearchPanel;
    private javax.swing.Box.Filler filler2;
    private javax.swing.JLabel labCounter;
    private javax.swing.JLabel labMiniLogo;
    private javax.swing.JLabel labSearchFrom;
    private javax.swing.JLabel labSearchTo;
    private javax.swing.JLabel labTextToFind1;
    private javax.swing.JLabel labSearchOrderBy;
    private javax.swing.JPanel logoPanel;
    private javax.swing.JPanel northPanel;
    private javax.swing.JPanel otherSearchOptionPanel;
    private javax.swing.JTable resultsTable;
    private javax.swing.Box.Filler searchBtFiller;
    private javax.swing.Box.Filler searchCmdFiller;
    private javax.swing.JPanel searchCmdPanel;
    private javax.swing.JDialog searchDialog;
    private javax.swing.JPanel searchInputPanel;
    private javax.swing.JSeparator southButtonsSeparator;
    private javax.swing.JSeparator southButtonsSeparator1;
    private javax.swing.JSeparator southButtonsSeparator2;
    private javax.swing.JSeparator southButtonsSeparator3;
    private javax.swing.JPanel southPanel;
    private javax.swing.JSeparator southWatchSeparator;
    private javax.swing.JSeparator statusSeparator;
    private javax.swing.JScrollPane tableScrollPane;
    private javax.swing.JPanel textToFindPanel;
    private javax.swing.JTextField tfSearch;
    private javax.swing.JTextField tfStatus;
    private it.mz.mydiary.gui.SpiralDayPanel todayPanel;
    private it.mz.mydiary.gui.DayPanel yestardayPanel;
    // End of variables declaration//GEN-END:variables

    /**
     * Writes a msg in status texfield (lower left corner); after 1.5 secs the
     * tf is automatically cleared.
     *
     * @param msg
     */
    public void status(String msg) {
        tfStatus.setText(msg);
        SwingUtilities.invokeLater(() -> {
            try {
                Thread.sleep(1500);
            } catch (InterruptedException ex) {
            }
            tfStatus.setText("");
        });
    }

    /**
     * Returns an instance of {@link SearchDTO}, containing the values to be
     * used for querying the dbsae.
     *
     * @return
     */
    public SearchDTO getSearchFormData() {

        SearchDTO searchDto = new SearchDTO();
        searchDto.setNoteText(tfSearch.getText());
        searchDto.setMatchWord(chkMatchWord.isSelected());
        searchDto.setLimitToCurrentYear(chkLimitToCurrentYear.isSelected());
        searchDto.setOrderResultsBy( cmbSearchOrderBy.getModel().getElementAt( cmbSearchOrderBy.getSelectedIndex()) );
        searchDto.setSortType(cmbSearchSortDirection.getModel().getElementAt( cmbSearchSortDirection.getSelectedIndex()) );
        
        if (datePickerFrom.getModel().getValue() != null) {
            Date from = ((java.util.Calendar) datePickerFrom.getModel().getValue()).getTime();
            searchDto.setCreationDateFrom(from);
        }

        if (datePickerTo.getModel().getValue() != null) {
            Date from = ((java.util.Calendar) datePickerTo.getModel().getValue()).getTime();
            searchDto.setCreationDateTo(from);
        }

        return searchDto;
    }

    /**
     * Yes/No dialogs for close app.
     *
     * @return If user pressed YES
     */
    public boolean exitRequest() {
        int response = JOptionPane.showConfirmDialog(this, "Close MyDiary?", "Exit", JOptionPane.YES_NO_OPTION);
        return response == JOptionPane.YES_OPTION;
    }

    
    public void showError(String msg) {
        JOptionPane.showMessageDialog(this, "<html><body>"
            + "Error occurred:"
            + "<br>"
            + "<b>"
            + msg
            + "</b>"
            + "</body></html>",
            "Error",
            JOptionPane.ERROR_MESSAGE);
    }

    
    /**
     * Shows a tipycal info message dialog
     *
     * @param msg
     */
    public void showMessage(String msg) {
        JOptionPane.showMessageDialog(this,
            msg,
            "Info",
            JOptionPane.INFORMATION_MESSAGE);
    }

    
    @Override
    public void keyTyped(KeyEvent e) { }

    @Override
    public void keyPressed(KeyEvent e) { }

    @Override
    public void keyReleased(KeyEvent e) {

        if(e.isControlDown() && e.getKeyCode() == KeyEvent.VK_S ) {
            ActionEvent saveEvt = new ActionEvent(btSave, ActionEvent.ACTION_PERFORMED, "SAVE");
            guiListener.actionPerformed(saveEvt);
        }

        if(e.isControlDown() && e.getKeyCode() == KeyEvent.VK_R ) {
            ActionEvent refreshEvt = new ActionEvent(btSave, ActionEvent.ACTION_PERFORMED, "RELOAD_DAY");
            refreshEvt.setSource( e.getSource() );
            guiListener.actionPerformed(refreshEvt);
        }


        if(e.isControlDown() && e.getKeyCode() == KeyEvent.VK_Z ) {
            String name = ((Component) e.getSource()).getName();
            if("TODAY_AREA".equals(name)) {
                todayPanel.undo();
            }
            else if("YESTERDAY_AREA".equals(name)) {
                yestardayPanel.undo();
            }
        }
    }


    private void _showInfoDialog() {
        JOptionPane.showMessageDialog(this, "<html><body>"
            + "<br><b>" + this.getTitle() + "</b>"
            + "<br> by M4UR0Z, Rome - IT"
            + "<hr>"
            + "<br> Powered by: <b>Java " + MyDiary.JAVA_VERSION + " - " + MyDiary.JAVA_VENDOR + "</b>"
            + "<br> Powered by: <b>" + guiListener.getDatabaseInfo() + "</b>"
            + "<br> Date picker by <b>Juan Heyns</b>"
            + "<br> Icons: <a href=\"#\">www.iconsdb.com/</a>"
            + "</body></html>");
    }

    
    private void postInit(boolean showWatch) {
        if (showWatch) {
            southPanel.add(new DigitalWatch());
        }
        todayPanel.setKeyListener(this);
        todayPanel.setActionListener(guiListener);

        yestardayPanel.setKeyListener(this);
        yestardayPanel.setActionListener(guiListener);

        resultsTable.getTableHeader().setForeground(Color.BLUE.darker());
        resultsTable.getTableHeader().setFont(new Font("tahoma", Font.BOLD, 11));

        resultsTable.getColumnModel().getColumn(0).setMinWidth(50);
        resultsTable.getColumnModel().getColumn(1).setMinWidth(100);
        resultsTable.getColumnModel().getColumn(2).setMinWidth(450);
        resultsTable.setToolTipText("Double click on row to load result in diary");
       

        int x = getSize().width - (searchDialog.getWidth() / 2);

        searchDialog.setLocation(x, 40);
    }

    
    public static String askForDBPassword() {
        JDialog pwdDialog = new JDialog();
        pwdDialog.setModal(true);
        pwdDialog.setTitle("DB Password");
        
        JPasswordField passwordField = new JPasswordField();
        
        JLabel label = new JLabel("Input db password, then press ENTER.");
        label.setFont(new java.awt.Font("Tahoma", Font.BOLD, 12));

        pwdDialog.getContentPane().setLayout(new GridLayout(2, 1));
        passwordField.setBorder(BorderFactory.createLineBorder(Color.blue));
        passwordField.setMinimumSize(new Dimension(100, 25));

        passwordField.setMaximumSize(new Dimension(250, 25));
        passwordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    pwdDialog.dispose();
                }
            }
        });
        pwdDialog.add(label); // line 18
        pwdDialog.add(passwordField);
        pwdDialog.setSize(250, 80);
        pwdDialog.setLocationRelativeTo(null);
        pwdDialog.setVisible(true);

        return new String(passwordField.getPassword());
    }
}
