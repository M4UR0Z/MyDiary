package it.mz.mydiary;

import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.Properties;

/**
 * @author M4UR0Z
 * @version 202404.02 (Bill Pugh implemetation removed)
 */
public class RuntimeContext {

    public static final int DEBUG_LEVEL = 0;
    public static final int INFO_LEVEL  = 10;
    public static final int ERROR_LEVEL = 20;
    
    private static final RuntimeContext INSTANCE = new RuntimeContext();
    private static final String CONFIGURATION = "configuration.properties";
    
    private final Properties appPropertiesProperties;
    
    private String propLevel = "INFO"; // Assume INFO as default


    private RuntimeContext() {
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
        return new String(Base64.getDecoder().decode(appPropertiesProperties.getProperty("app.db.pwd")));
    }

    public String getDbUsername() {
        return appPropertiesProperties.getProperty("app.db.username");
    }

    public String getLookAndFeel() {
        return appPropertiesProperties.getProperty("app.laf");
    }

    public boolean onStartCleanEmptyRecords() {
        String watchProp = appPropertiesProperties.getProperty("app.cleanDBOnStart");
        return watchProp.equalsIgnoreCase("true")
                || watchProp.equalsIgnoreCase("yes")
                || watchProp.equalsIgnoreCase("1");    }


    public boolean showWatch() {
        String watchProp = appPropertiesProperties.getProperty("app.watch");
        return watchProp.equalsIgnoreCase("true")
                || watchProp.equalsIgnoreCase("yes")
                || watchProp.equalsIgnoreCase("1");
    }


    public int getFrameWidth() {
        try {
            String guiWidth = appPropertiesProperties.getProperty("app.frame.width");
            return Integer.parseInt(guiWidth);
        }
        catch(NumberFormatException |  NullPointerException _nEx) {
            MyDiary.logWarn("Wrong or missing value for property [app.frame.width]: " + _nEx.getMessage() + ". Using default: 1200");
            return 1200;
        }
    }

    
    public int getFrameHeight() {
        try {
            String guiHeight = appPropertiesProperties.getProperty("app.frame.height");
            return Integer.parseInt(guiHeight);
        }
        catch(NumberFormatException | NullPointerException _nEx) {
            MyDiary.logWarn("Wrong or missing value for property [app.frame.height]: " + _nEx.getMessage() + ". Using default: 800");
            return 800;
        }

    }
    
    
    public int getLogLevel() {
        int logLevel = INFO_LEVEL;
        switch(propLevel) {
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

    
    
    private void _loadProperties() {
        InputStream propStream = Thread.currentThread().getContextClassLoader().getResourceAsStream(CONFIGURATION);

        try {
            appPropertiesProperties.load(propStream);
            
            // This property needs to be read immediately
            propLevel = appPropertiesProperties.getProperty("app.logLevel");
        }
        catch (IOException ex) {
            System.err.println("Cannot load app properties: " + ex.toString());
        }
    }

/*
    Bill Pugh Singleton Implementation; may be useless in a standalone context
    static class ContextInstance {...}
*/
}
