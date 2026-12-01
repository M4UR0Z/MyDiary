


## MyDiary

MyDiary is a simple program for managing a personal diary, written entirely in Java.
This version is designed with Java Swing for the user interface (stay tuned for JavaFX release incomig...),
powered by the [H2 database](https://www.h2database.com/html/main.html) for storing data.

It can run on any JVM, starting with JDK 11, although JDK 17 and later are recommended.

When you first run the program, it creates an empty database, setting the default password to 's3cr3t'.
It is highly recommended to change it via
 - *|Settings| -> |Change Password*|

from the bottom command bar.
<br>

#### Security info
The program will prompts for a password upon startup, required to connect to the internal database,
*but keep in mind that it is not designed to secure data*, but rather as an **utility** 
(personal diary, activity log and so on).


#### Configuration example 
*[NOTE: managed by apps. Do not edit if you don't know why)]*
On application starts, empty records on db will be deleted. A record is empty if note is empty
>app.cleanDBOnStart=true

H2 db parameters: do not edit if you don't really need or you don't know about meaning
>app.db.url = jdbc:h2:file:./data/mydiary
>app.db.username = sa

 Available Look and Feel. Restarting needed is updated. 
  |_ Metal,
  |_ Nimbus
  |_ Motif
  |_ Windows
  |_ WindowsClassic
Note: Case is important!!
>app.laf = Windows

Log level:  use classical level names: DEBUG, INFO and ERROR.
>app.logLevel=INFO

Show a simple digital watch in the bottom right corner
>app.watch = 1

Main window dimension
>app.frame.width=1200
>app.frame.height=800


If you want to create a running script, here is an example:

    echo off
    cls
    REM Metal LaF:    javax.swing.plaf.metal.MetalLookAndFeel,
    REM Nimbus Laf:   javax.swing.plaf.nimbus.NimbusLookAndFeel
    REM Motif LaF:    com.sun.java.swing.plaf.motif.MotifLookAndFeel
    REM Win (modern): com.sun.java.swing.plaf.windows.WindowsLookAndFeel
    REM Wi (classic): com.sun.java.swing.plaf.windows.WindowsClassicLookAndFeel
    REM To force a specific locale, use: -Duser.language=[lang]; eg: -Duser.language=en
    
    java -Duser.language=en -jar MyDiary.jar
