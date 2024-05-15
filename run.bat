echo off
cls
rem javax.swing.plaf.metal.MetalLookAndFeel,
rem javax.swing.plaf.nimbus.NimbusLookAndFeel
rem com.sun.java.swing.plaf.motif.MotifLookAndFeel
rem com.sun.java.swing.plaf.windows.WindowsLookAndFeel
rem com.sun.java.swing.plaf.windows.WindowsClassicLookAndFeel

java -Dswing.defaultlaf=com.sun.java.swing.plaf.windows.WindowsLookAndFeel -jar .\dist\MyDiary.jar