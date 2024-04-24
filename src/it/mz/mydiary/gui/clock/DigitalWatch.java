package it.mz.mydiary.gui.clock;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.*;
import java.text.*;
import java.util.*;

/**
 * @author https://www.javatpoint.com/digital-watch
 */
public class DigitalWatch extends JLabel implements Runnable {

    private Thread thread = null;
    private int hours = 0, minutes = 0, seconds = 0;
    private String timeString = "";
    
    private SimpleDateFormat timeFormatter;

    public DigitalWatch() {
        this(false);
    }


    public DigitalWatch(boolean showSeconds) {
        super();
        setFont(new Font("Verdana", Font.BOLD, 18));
        setHorizontalAlignment(JLabel.CENTER);

        timeFormatter = new SimpleDateFormat("HH:mm");
        thread = new Thread(this);
        thread.start();
    }

    
    @Override
    public void run() {
        try {
            while (true) {

                Calendar cal = Calendar.getInstance();
                hours = cal.get(Calendar.HOUR_OF_DAY);
                minutes = cal.get(Calendar.MINUTE);
                seconds = cal.get(Calendar.SECOND);

                Date date = cal.getTime();
                timeString = timeFormatter.format(date);

                printTime();

                Thread.sleep(5000);
            }
        } catch (InterruptedException e) {
            System.err.println(e.toString());
        }
    }


    public void printTime() {
        setText(timeString);
    }

    
    /**
     * Test purpose only
     * @param args 
     */
    public static void main(String[] args) {
        JFrame frame = new JFrame("Watch");
          frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
          frame.getContentPane().add(new DigitalWatch(true), BorderLayout.CENTER);
          frame.setBounds(100, 100, 300, 400);
          frame.setVisible(true);

    }
    

}
