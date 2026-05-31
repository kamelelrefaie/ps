package com.kamel.ps.tracker;

final class ProblemPackages {
    private ProblemPackages() {
    }

    /** Unique Java package per problem folder (avoids duplicate Solution classes in Maven). */
    static String fromFolderName(String folderName) {
        String pkg = folderName.replaceAll("[^a-zA-Z0-9]", "");
        if (pkg.isEmpty()) {
            return "problem";
        }
        if (!Character.isJavaIdentifierStart(pkg.charAt(0))) {
            pkg = "p" + pkg;
        }
        return pkg;
    }
}
