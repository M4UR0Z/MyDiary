package it.mz.mydiary.controller;

import it.mz.mydiary.MyDiary;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * @author  M4UR0Z
 * @version 202405.01
 */
public class BackupController {

    private final static File BACKUP_DIR  =  new File("backup/");

    private final static String DB_DIR      = "data/";
    private final static String DB_FILE     = "mydiary.mv.db";
    private final static String TRACE_FILE  = "mydiary.trace.db";
    
    
    public static void doBackup() throws IOException {
        if(!BACKUP_DIR.exists() ) {
            BACKUP_DIR.mkdir();
        }

        if(!BACKUP_DIR.exists() ) {
            throw new IOException("Unable to create backup dir");
        }

        File newBackup = createBackupFileName();
        ZipOutputStream zos = new ZipOutputStream( new FileOutputStream(newBackup) );
        zipFile( new File(DB_DIR), DB_DIR, zos );
        
        zos.close();
        MyDiary.logInfo("Backup completed for " + newBackup.getAbsolutePath() + "; size: " + newBackup.length() + " bytes.");
    }

    
    /**
     * Generates a new file backup name
     * @return 
     */
    private static File createBackupFileName() {
        String filename = "backup_" 
            + MyDiary.SMART_DF.format(new java.util.Date() ) 
            + ".zip";
        
        return new File(BACKUP_DIR, filename);
    }
    

    /**
     * Adds the provided <code>fileToZip</code> content to the zipOut, with the specified <code>entryName</code>.
     * @param fileToZip
     * @param entryName
     * @param zipOut
     * @throws IOException 
     */
    private static void zipFile(File fileToZip, String entryName, ZipOutputStream zipOut) throws IOException {
        if (fileToZip.isHidden()) {
            return;
        }

        if (fileToZip.isDirectory()) {
            if (!entryName.endsWith("/")) {
                entryName = entryName + "/";
            }
            zipOut.putNextEntry(new ZipEntry(entryName));
            zipOut.closeEntry();

            File[] children = fileToZip.listFiles();
            for (File childFile : children) {
                MyDiary.logInfo("Compressing " + childFile.getName() + ", bytes: " + childFile.length());
                zipFile(childFile, entryName + childFile.getName(), zipOut);
            }
            return;
        }
        
        FileInputStream fis = new FileInputStream(fileToZip);
        ZipEntry zipEntry = new ZipEntry(entryName);
        zipOut.putNextEntry(zipEntry);
        byte[] bytes = new byte[1024*8];
        int length;
     
        MyDiary.logDebug("Reading " + fileToZip.getName() );
        while ((length = fis.read(bytes)) >= 0) {
            zipOut.write(bytes, 0, length);
        }
        fis.close();
    }
}

/*
public class ZipDirectory {
    public static void main(String[] args) throws IOException {
        String sourceFile = "zipTest";
        File fileToZip = new File(sourceFile);
        zipFile(fileToZip, fileToZip.getName(), zipOut);
        zipOut.close();
        fos.close();
    }
*/

