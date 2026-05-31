package com.kamel.ps.tracker;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

final class TemplateRenderer {
    private TemplateRenderer() {
    }

    static String render(Path projectRoot, String templateFileName, Map<String, String> variables)
            throws IOException {
        Path template = projectRoot.resolve("templates/problem").resolve(templateFileName);
        if (!Files.isRegularFile(template)) {
            throw new IOException("Missing template: " + template);
        }
        String content = Files.readString(template, StandardCharsets.UTF_8);
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            content = content.replace("{{" + entry.getKey() + "}}", entry.getValue());
        }
        return content;
    }
}
