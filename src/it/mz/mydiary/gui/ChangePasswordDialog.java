package it.mz.mydiary.gui;

import it.mz.mydiary.controller.DiaryController;
import java.awt.Component;
import javax.swing.*;

/**
 * @author  M4UR0Z
 * @version 202512.15
 */
public class ChangePasswordDialog {
    
    private Component parent;
    private DiaryController controller;
    
    public ChangePasswordDialog(Component uiParent, DiaryController ctrl) {
        this.parent = uiParent;
        this.controller = ctrl;
    }
    
    public  void showDialogForChangePwd() {
        JPasswordField nuovaPassword = new JPasswordField(15);
        JPasswordField confermaPassword = new JPasswordField(15);

        JLabel labNewPwd = new JLabel("New password");
        labNewPwd.setFont(new java.awt.Font("Tahoma", 0, 12));
        
        JLabel labConfirmPwd = new JLabel("Confirm password");
        labConfirmPwd.setFont(new java.awt.Font("Tahoma", 0, 12));
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

        mainPanel.add(labNewPwd);
        mainPanel.add(nuovaPassword);
        mainPanel.add(Box.createVerticalStrut(10));

        mainPanel.add(labConfirmPwd);
        mainPanel.add(confermaPassword);

        int risultato = JOptionPane.showConfirmDialog(parent,
                                                      mainPanel,
                                                      "Password change",
                                                      JOptionPane.OK_CANCEL_OPTION,
                                                      JOptionPane.PLAIN_MESSAGE
        );

        if (risultato == JOptionPane.OK_OPTION) {
            String pwd1 = new String(nuovaPassword.getPassword());
            String pwd2 = new String(confermaPassword.getPassword());

            if (pwd1.isEmpty() || pwd2.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "New/Confirm Password cannot be empty",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            } 
			else if (!pwd1.equals(pwd2)) {
                JOptionPane.showMessageDialog(null,
                        "New & Confirm passwords do not match",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            } 
            else {
                boolean status = controller.changePassword(pwd2);
                SwingUtilities.invokeLater( ()-> {
                    ((DiaryFrame) parent.getParent()).status( status 
                                                               ? "Pwd changed (Restart to apply)."
                                                               : "Pwd change failed. See log for details.");
                });

                JOptionPane.showMessageDialog(null,
                        status ? "Change Password succedeed."
                               : "Error occurred. See log.",
                        status ? "Success"
                               : "Error",
                        status ? JOptionPane.INFORMATION_MESSAGE
                               : JOptionPane.ERROR_MESSAGE );
            }
        }
    }
}
