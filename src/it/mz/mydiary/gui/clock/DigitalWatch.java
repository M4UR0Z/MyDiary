package it.mz.mydiary.gui.clock;

import it.mz.mydiary.MyDiary;
import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.*;
import java.text.*;
import java.util.*;

/**
 * A simple digital watch, simplified to the max
 *
 * @author https://www.javatpoint.com/digital-watch
 */
public class DigitalWatch extends JLabel implements Runnable {

    private Thread thread = null;
    private int hours = 0, minutes = 0;
    private String timeString = "";

    private final SimpleDateFormat timeFormatter;

    public DigitalWatch() {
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
                Date date = new Date();
                timeString = timeFormatter.format(date);

                printTime();
            }
        } catch (InterruptedException ex) {
            MyDiary.logError("Error occurred in DigitalSwatch: " + ex.getMessage(), ex);
        }
    }

    public void printTime() throws InterruptedException {
        setText(timeString);
        Thread.sleep(1000);

    }


    /**
     * Test purpose only
     *
     * @param args
     */
    public static void main(String[] args) {
        JFrame frame = new JFrame("Watch");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().add(new DigitalWatch(), BorderLayout.CENTER);
        frame.setBounds(100, 100, 300, 400);
        frame.setVisible(true);

    }

}
