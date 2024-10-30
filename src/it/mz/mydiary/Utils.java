package it.mz.mydiary;

import java.util.Arrays;

/**
 * @author M4UR0Z
 * @version 1.0 - 202410
 */
public class Utils {

    /**
     * Converts the StackTrace into a single String
     *
     * @param ex
     * @return
     */
    public static final String getStackTrace(Exception ex) {
        StackTraceElement[] st = ex.getStackTrace();
        StringBuilder msg = new StringBuilder(1024);
        Arrays.stream(st).forEach(s -> msg.append(s.toString()).append("\n"));

        return msg.toString();
    }


    /**
     * Gets the leftmost <code>len</code> characters of a String. <BR>
     * If <code>len</code> &lt; 1, an {@link IllegalArgumentException} is raised.
     * 
     * @param text
     * @param len
     * @return 
     */
    public static String left(String text, int len) {
        if (len < 1) {
            throw new IllegalArgumentException("Utils.left(): len must be >= 1.");
        }

        if (text == null || text.length() < len) {
            return text;
        }

        return text.substring(0, len);
    }

}
