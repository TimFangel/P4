package backend;

public final class InstructionFormatter {
    static final String COMMENT_CHARACTER = "#";
    static final int INS_LEN = 9; // max instruction length
    static final int ARG_LEN = 4; // max argument length

    private InstructionFormatter() {
    }

    public static String getCommentCharacter() {
        return COMMENT_CHARACTER;
    }

    /**
     * Format lines
     * 
     * @param str     new-line separated lines
     * @param comment new-line separated comments
     * @return formatted lines with comments
     */
    public static String format(String str, String comment) {
        String[] commentArr = comment.split("\n");
        return format(str, commentArr, false);
    }

    /**
     * Format lines for long names
     * 
     * @param str     new-line separated lines
     * @param comment new-line separated comments
     * @return formatted lines with comments
     */
    public static String formatLong(String str, String comment) {
        String[] commentArr = comment.split("\n");
        return format(str, commentArr, true);
    }

    /**
     * Format lines
     * 
     * @param str        new-line separated lines
     * @param comments   array of comments
     * @param longFormat true for long format
     * @return formatted lines with comments
     */
    public static String format(String str, String[] comments, boolean longFormat) {
        StringBuilder result = new StringBuilder();

        // Does not format already formatted strings (starting with a comment)
        if (str.strip().startsWith(InstructionFormatter.getCommentCharacter())) {
            return str;
        }

        String[] lines = str.split("\n");

        // Write each line with or without comment
        int i = 0;
        for (; i < lines.length; i++) {
            if (comments.length > i && !comments[i].isBlank()) {
                result.append(formatString(lines[i], comments[i], longFormat));
            } else {
                result.append(formatString(lines[i], "", longFormat));
            }
        }

        // Add excess comments
        for (; i < comments.length; i++) {
            if (comments[i].isBlank()) {
                continue;
            }

            result.deleteCharAt(result.length() - 1); // Remove new line
            result.append("; ").append(comments[i].strip()).append("\n"); // Add comment and new line
        }

        return result.toString();
    }

    /**
     * Format singular line/instruction
     * 
     * @param line       to format
     * @param comment    to add
     * @param longFormat if it uses long format
     * @return formatted line with comment
     */
    private static String formatString(String line, String comment, boolean longFormat) {
        int argLen = longFormat ? ARG_LEN + 18 : ARG_LEN;
        // format: ins arg, arg, arg ; comment
        String format = "%-" + INS_LEN + "s %" + ARG_LEN + "s %" + argLen + "s %" + ARG_LEN + "s %s";

        String com = "";
        StringBuilder newLine = new StringBuilder();

        // Split strings by space
        String[] tokens = line.trim().split(" ");

        // Get comment if exists
        if (!comment.isBlank()) {
            com = COMMENT_CHARACTER + " " + comment;
        }

        // Format based on amount of arguments
        switch (tokens.length) {
            case 2:
                newLine.append(String.format(format, tokens[0], tokens[1] + " ", "", "", com));
                break;
            case 3:
                newLine.append(String.format(format, tokens[0], tokens[1], tokens[2] + " ", "", com));
                break;
            case 4:
                newLine.append(String.format(format, tokens[0], tokens[1], tokens[2], tokens[3], com));
                break;

            default:
                newLine.append(String.format(format, tokens[0] + " ", "", "", "", com));
                break;
        }

        // Remove excess whitespaces before comment
        int commentStartIndex = INS_LEN + ARG_LEN * 2 + argLen + 4;
        while (newLine.length() > commentStartIndex && newLine.charAt(commentStartIndex) == ' ') {
            newLine.deleteCharAt(commentStartIndex);
        }

        return newLine.toString() + "\n";
    }
}