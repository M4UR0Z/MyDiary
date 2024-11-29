echo off
cls
REM Metal LaF:    javax.swing.plaf.metal.MetalLookAndFeel,
REM Nimbus Laf:   javax.swing.plaf.nimbus.NimbusLookAndFeel
REM Motif LaF:    com.sun.java.swing.plaf.motif.MotifLookAndFeel
REM Win (modern): com.sun.java.swing.plaf.windows.WindowsLookAndFeel
REM Wi (classic): com.sun.java.swing.plaf.windows.WindowsClassicLookAndFeel

REM To force a specific locale, use: -Duser.language=[lang]; eg: -Duser.language=en

REM To force a specific LaF, use: -Dswing.defaultlaf=[laf class]; e.g.:  java -Dswing.defaultlaf=com.sun.java.swing.plaf.windows.WindowsLookAndFeel -jar .\dist\MyDiary.jar
REM java -Dswing.defaultlaf=com.sun.java.swing.plaf.windows.WindowsLookAndFeel -Duser.language=en -jar .\dist\MyDiary.jar

java -Duser.language=en -jar .\dist\MyDiary.jar