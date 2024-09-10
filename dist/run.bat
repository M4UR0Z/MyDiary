echo off
cls
rem For METAL LAF,   use: javax.swing.plaf.metal.MetalLookAndFeel,
rem For Nimbus LAF,  use: javax.swing.plaf.nimbus.NimbusLookAndFeel
rem For Motif LAF,   use: com.sun.java.swing.plaf.motif.MotifLookAndFeel
rem For Windows LAF, use: com.sun.java.swing.plaf.windows.WindowsLookAndFeel
rem For Win classic, use: com.sun.java.swing.plaf.windows.WindowsClassicLookAndFeel

REM java -Duser.language=EN -Dswing.defaultlaf=com.sun.java.swing.plaf.windows.WindowsLookAndFeel -jar .\MyDiary.jar

java -Dswing.defaultlaf=com.sun.java.swing.plaf.windows.WindowsLookAndFeel -jar .\MyDiary.jar