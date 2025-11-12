package it.mz.mydiary.gui;

import it.mz.mydiary.RuntimeContext;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyListener;
import javax.swing.AbstractAction;
import javax.swing.KeyStroke;
import javax.swing.undo.UndoManager;

/**
 * @author M4UR0Z
 */
public class SpiralDayPanel extends javax.swing.JPanel {
   
    private javax.swing.JButton btReloadDay;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel labelDay;
    private javax.swing.JLabel labelMonth;
    private javax.swing.JPanel panelDate;
    private javax.swing.JTextArea taDayText;

    private final UndoManager manager = new UndoManager();

    /**
     * Creates new form SpiralDayPanel
     */
    public SpiralDayPanel() {
        int tabSize = RuntimeContext.getInstance().getTabSize();

        initComponents();
        setName("TODAY_PANEL");
        taDayText.setName("TODAY_AREA");
        taDayText.getDocument().addUndoableEditListener(manager);

        taDayText.getInputMap().put(KeyStroke.getKeyStroke("TAB"), "insert-spaces");

        // Definiamo l’azione da eseguire lla presisone di 'TAB'
        taDayText.getActionMap().put("insert-spaces", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int pos = taDayText.getCaretPosition();
                String spaces = " ".repeat(tabSize);
                taDayText.insert(spaces, pos);
            }
        });
    }

    /**
     * This method is called from within the constructor to initialize the form.
     */
    @SuppressWarnings("unchecked")

    private void initComponents() {
        panelDate = new javax.swing.JPanel();
        labelMonth = new javax.swing.JLabel();
        labelDay = new javax.swing.JLabel();
        btReloadDay = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        taDayText = new javax.swing.JTextArea();

        setLayout(new java.awt.BorderLayout());

        panelDate.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 5));

        labelMonth.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        panelDate.add(labelMonth);

        labelDay.setFont(new java.awt.Font("Tahoma", 0, 36)); // NOI18N
        labelDay.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        labelDay.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(153, 153, 255)));
        panelDate.add(labelDay);

        btReloadDay.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/refresh-2-24.png"))); // NOI18N
        btReloadDay.setActionCommand("RELOAD_TODAY");
        panelDate.add(btReloadDay);

        add(panelDate, java.awt.BorderLayout.NORTH);

        taDayText.setColumns(20);
        taDayText.setFont(new java.awt.Font("Verdana", 0, 14)); // NOI18N
        taDayText.setRows(20);
        taDayText.setTabSize(4);
        taDayText.setToolTipText("Press CTRL-S to save, CTRL-R to refresh");
        jScrollPane1.setViewportView(taDayText);

        add(jScrollPane1, java.awt.BorderLayout.CENTER);
    }


    public void setKeyListener(KeyListener keyListener) {
        taDayText.addKeyListener(keyListener);
    }


    public void setActionListener(ActionListener actionListener) {
        btReloadDay.addActionListener(actionListener);
    }

    public void setDay(String day) {
        labelDay.setText(day);
    }
 
    public void setMonth(String month) {
        labelMonth.setText(month);
    }

    
    public void setNote(String text) {
        taDayText.setText(text);
    }

    public String getNote() {
        return taDayText.getText();
    }
    
    
    public void undo() {
        manager.undo();
    }
    

    public void redo() {
        manager.redo();
    }
}
