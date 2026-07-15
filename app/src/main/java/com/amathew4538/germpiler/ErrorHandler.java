package com.amathew4538.germpiler;

public class ErrorHandler {
    public static final String RESET = "\033[0m";
    public static final String BOLD = "\033[1m";
    public static final String RED = "\033[31m";
    public static final String YELLOW = "\033[33m";
    public static final String GREEN = "\033[32m";
    public static final String GRAY = "\033[90m";

    public static void ThrowGenericNote(String errorMessage) {
        System.out.println(GREEN + BOLD + "[NOTE] " + RESET + errorMessage);
        System.out.println();
    }
    public static void ThrowGenericWarning(String errorMessage) {
        System.out.println(YELLOW + BOLD + "[WARNING] " + RESET + errorMessage);
        System.out.println();
    }
    public static void ThrowGenericError(String errorMessage) {
        System.out.println(RED + BOLD + "[ERROR] " + RESET + errorMessage);
        System.out.println();

        System.exit(1);
    }

    public static void ThrowCompilationError(String source, String filePath, int errorLine, int errorColumn, int errorLength, String errorMessage) {
        System.out.println(RED + BOLD + "[ERROR] " + RESET + errorMessage);
        System.out.println("--> " + filePath + " at Line " + errorLine + ", Column " + errorColumn);

        String[] lines = source.split("\\r?\\n");
        if (errorLine > 0 && errorLine <= lines.length) {
            String faultyLine = lines[errorLine - 1];
            System.out.println(GRAY + String.format("%3d  | ", errorLine) + RESET + faultyLine);

            StringBuilder squiggleLine = new StringBuilder();
            for (int i = 1; i < errorColumn; i++) {
                if (i <= faultyLine.length() && faultyLine.charAt(i - 1) == '\t') {
                    squiggleLine.append('\t');
                } else {
                    squiggleLine.append(' ');
                }
            }

            if (errorLength <= 1) {
                squiggleLine.append("^");
            } else {
                for (int i = 0; i < errorLength; i++) {
                    squiggleLine.append("~");
                }
            }
            System.out.println(GRAY + "     | " + RESET + BOLD + RED + squiggleLine.toString() + RESET);
        }
        System.out.println();

        System.exit(1);
    }
}
