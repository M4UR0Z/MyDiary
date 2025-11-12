package it.mz.mydiary;

import it.mz.mydiary.gui.DiaryFrame;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * @author M4UR0Z
 * @version 202405.01 (Bill Pugh implementation removed)
 */
public class RuntimeContext {

    public static final int DEBUG_LEVEL = 0;
    public static final int INFO_LEVEL = 10;
    public static final int WARN_LEVEL = 30;
    public static final int ERROR_LEVEL = 40;

    private static final RuntimeContext INSTANCE = new RuntimeContext();
    private static final String CONFIGURATION = "configuration.properties";
    private static final String PROP_HEADER = "################################################################\n" +
                                              " MyDiary configuration properties file - ver. 1.0 | Build 202405 \n" +
                                              "#################################################################\n";

    private final Properties appPropertiesProperties;

    private String logLevelName = "INFO"; // Assume INFO as default

    private final Map<String, String> LAF = new HashMap<>(10);

    
    private RuntimeContext() {
        LAF.put("Metal", "javax.swing.plaf.metal.MetalLookAndFeel");
        LAF.put("Nimbus", "javax.swing.plaf.nimbus.NimbusLookAndFeel");
        LAF.put("Motif", "com.sun.java.swing.plaf.motif.MotifLookAndFeel");
        LAF.put("Windows", "com.sun.java.swing.plaf.windows.WindowsLookAndFeel");
        LAF.put("Windows Classic", "com.sun.java.swing.plaf.windows.WindowsClassicLookAndFeel");

        appPropertiesProperties = new Properties();
        _loadProperties();
    }

    
    public static RuntimeContext getInstance() {
        return INSTANCE;
    }

    
    public String getDbUrl() {
        return appPropertiesProperties.getProperty("app.db.url");
    }

    public String getDbPassword() {
        String pwd =  appPropertiesProperties.getProperty("app.db.pwd");
        if(pwd == null || pwd.length() == 0) {
            pwd = _requirePwd();
            
            if(pwd == null || pwd.length() == 0) {
                throw new IllegalStateException("Missing password");
            }
            return pwd;
        }
        else {
            return new String(Base64.getDecoder().decode(pwd));
        }
    }

    public String getDbUsername() {
        return appPropertiesProperties.getProperty("app.db.username");
    }

    /**
     * Returns the (logical) name of configured LAF
     * @return 
     */
    public String getLookAndFeel() {
        return appPropertiesProperties.getProperty("app.laf");
    }

   
    public boolean onStartCleanEmptyRecords() {
        String prop = appPropertiesProperties.getProperty("app.db.cleanOnStart");
        return evaluateBoolean(prop);
    }


    public boolean onExitBackupDB() {
        String prop = appPropertiesProperties.getProperty("app.db.backupOnExit");
        return evaluateBoolean(prop);
    }

    
    public boolean showWatch() {
        String prop = appPropertiesProperties.getProperty("app.watch");
        return evaluateBoolean(prop);
    }

    
    public boolean logStackTrace() {
        String prop = appPropertiesProperties.getProperty("app.log.stacktrace");
        return evaluateBoolean(prop);
    }


    public boolean isLogRedirected() {
        String prop = appPropertiesProperties.getProperty("app.log.redirectToFile");
        return evaluateBoolean(prop);
    }

        
    public int getDaysToDeleteLogFiles() {
        String prop = appPropertiesProperties.getProperty("app.log.removeOlderThanDays");
        if(prop.equalsIgnoreCase("Never")) {
            return -1;
        }
        
        if(!MyDiary.DAY_BACK_FOR_LOG_FILES.contains(prop) ) {
            MyDiary.logError("Error reading property [app.log.removeOlderThanDays]. Setting default: 7", null);
            return 7;
        }

        try {
            return Integer.parseInt(prop);
        }
        catch(NumberFormatException nfEx) {
            MyDiary.logError("Error parsing property [app.log.removeOlderThanDays]. Setting default: 7", nfEx);
            return 7;
        }
    }

    public boolean onErrorExit() {
        String prop = appPropertiesProperties.getProperty("app.onErrorExit");
        return evaluateBoolean(prop);
    }

    
    public int getFrameWidth() {
        try {
            String guiWidth = appPropertiesProperties.getProperty("app.frame.width");
            return Integer.parseInt(guiWidth);
        } 
        catch (NumberFormatException | NullPointerException _nEx) {
            MyDiary.logWarn("Wrong or missing value for property [app.frame.width]: " + _nEx.getMessage() + ". Using default: 1200");
            return 1200;
        }
    }

    
    public int getFrameHeight() {
        try {
            String guiHeight = appPropertiesProperties.getProperty("app.frame.height");
            return Integer.parseInt(guiHeight);
        }
        catch (NumberFormatException | NullPointerException _nEx) {
            MyDiary.logWarn("Wrong or missing value for property [app.frame.height]: " + _nEx.getMessage() + ". Using default: 800");
            return 800;
        }
    }

    
    public int getLogLevel() {
        int logLevel;
        switch (logLevelName) {
            case "ERROR":
                logLevel = ERROR_LEVEL;
                break;

            case "INFO":
                logLevel = INFO_LEVEL;
                break;

            case "DEBUG":
                logLevel = DEBUG_LEVEL;
                break;

            default:
                logLevel = INFO_LEVEL;
                break;
        }

        return logLevel;
    }

    
    public String getLogLevelName() {
        return logLevelName;
    }
    
    /**
     * Returns the concrete class name identified by provided logical name defined in properties
     * @param propValue
     * @return 
     */
    public String getLafClassName(String propValue) {
        return LAF.get(propValue);
    }


    /**
     * Returns the tab size characters dimension
     * @return 
     */
    public int getTabSize() {
        String tabSize = appPropertiesProperties.getProperty("app.diary.page.tabsize");
        return Integer.parseInt(tabSize);
    }
    
    /**
     * The public API to (re)loads properties file.
     */
    public void reloadProperties() {
        _loadProperties();
    }


    /**
     * Writes to properties file
     * @param newValuesMap
     */
    public void saveProperties(Properties newValuesMap) {
        // these values comes from OptionDialog gui, when the user press the button 'Save'
        if(newValuesMap != null && !newValuesMap.isEmpty()) {
            appPropertiesProperties.putAll(newValuesMap);
        }
        try (FileOutputStream propStream = new FileOutputStream(Thread.currentThread().getContextClassLoader().getResource(CONFIGURATION).getFile())) {
            appPropertiesProperties.store(propStream, 
                                          String.format(PROP_HEADER, MyDiary.DATE_FORMAT.format( new java.util.Date())
                                         ) 
                                    );
        }
        catch (IOException ioEx) {
            MyDiary.logError("Cannot save application properties: " + ioEx.toString(), ioEx);
        }
    }

    
    /**
     * Overrides the current properties with these embedded factory values
     */
    public void defaults() {
        appPropertiesProperties.put("app.db.backupOnExit", "1");
        appPropertiesProperties.put("app.db.cleanOnStart", "1");
        appPropertiesProperties.put("app.db.pwd", "");
        appPropertiesProperties.put("app.db.url", "jdbc:h2:file:./data/mydiary");
        appPropertiesProperties.put("app.db.username", "sa");
        appPropertiesProperties.put("app.frame.width", "1200");
        appPropertiesProperties.put("app.frame.height", "800");
        appPropertiesProperties.put("app.laf", "Windows");
        appPropertiesProperties.put("app.log.level", "INFO");
        appPropertiesProperties.put("app.log.stacktrace", "1");
        appPropertiesProperties.put("app.log.redirectToFile", "1");
        appPropertiesProperties.put("app.log.removeOlderThanDays", "7");
        appPropertiesProperties.put("app.onErrorExit", "1");
        appPropertiesProperties.put("app.watch", "1");
        appPropertiesProperties.put("app.diary.page.tabsize", "2");
    }


    /**
     * Returns a copy of current properties, used to update the file properties
     * @return A copy of application properties
     */
    public Properties currentProps() {
        //Properties props = new Properties();
        //props.putAll(appPropertiesProperties);
        // return props;
        return appPropertiesProperties;
        
    }

    
    /**
     * Loads the cofiguration file
     */
    private void _loadProperties() {
        InputStream propStream = Thread.currentThread().getContextClassLoader().getResourceAsStream(CONFIGURATION);

        try {
            appPropertiesProperties.load(propStream);
            if(appPropertiesProperties.isEmpty()) {
                MyDiary.logWarn("File properties is empty. Restoring with embedded defaults...");
                defaults();
                saveProperties(null);
            }

            // This property needs to be read immediately
            logLevelName = appPropertiesProperties.getProperty("app.log.level");
        } 
        catch (IOException ioEx) {
            MyDiary.logError("Cannot load application properties: " + ioEx.toString(), ioEx);
        }
    }

    /**
     * Tries to evaluate provided <code>value</code> as a boolean ('YES', 'yes', '1', 'true'..)
     * @param value
     * @return 
     */
    private boolean evaluateBoolean(String value) {
        return value.equalsIgnoreCase("true")
            || value.equalsIgnoreCase("yes")
            || value.equalsIgnoreCase("1");        
    }

    
    private String _requirePwd() {
        return DiaryFrame.askForDBPassword();
    }
    
    /* Bill Pugh Singleton Implementation; may be useless in a standalone context */
    // static class ContextInstance {...}

}
