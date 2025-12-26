package com.example;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CodeVisualizer {

    // Simple inner class to hold our building data
    static class Building {
        String name;
        int height; // Lines of Code
        int width;  // Number of methods
        String color;

        public Building(String name, int height, int width, String color) {
            this.name = name;
            this.height = height;
            this.width = width;
            this.color = color;
        }
    }

    public static void main(String[] args) {
        // 1. THE INPUT: We will analyze this code snippet (You can swap this to read a real file)
        String codeToAnalyze = "class UserManager {\n" +
                "    // A complex class with many lines\n" +
                "    void login() { System.out.println(1); System.out.println(2); System.out.println(3); }\n" +
                "    void logout() { }\n" +
                "    void register() { }\n" +
                "}\n" +
                "\n" +
                "class Helper {\n" +
                "    // A small simple class\n" +
                "    void help() { }\n" +
                "}";

        List<Building> city = new ArrayList<>();

        try {
            // 2. PARSE: Turn text into an Abstract Syntax Tree (AST)
            CompilationUnit cu = StaticJavaParser.parse(codeToAnalyze);

            // 3. ANALYZE: Loop through every class found in the code
            cu.findAll(ClassOrInterfaceDeclaration.class).forEach(c -> {
                String className = c.getNameAsString();

                // Height = Number of lines in the class (inclusive)
                int loc = c.getRange().map(r -> r.end.line - r.begin.line + 1).orElse(1);

                // Width = Number of methods * 10 (to make it visible)
                int methods = c.findAll(MethodDeclaration.class).size();
                int width = Math.max(10, methods * 10);

                // Color = Red if big, Green if small
                String color = (loc > 5) ? "0xff4444" : "0x44ff44";

                city.add(new Building(className, loc * 10, width, color));
                System.out.println("Analyzed class: " + className);
            });

            // 4. EXPORT: Write to a JS file (so we don't have CORS issues in browser)
            writeToJS(city);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void writeToJS(List<Building> buildings) {
        StringBuilder sb = new StringBuilder();
        sb.append("const cityData = [\n");
        for (Building b : buildings) {
            sb.append(String.format("  { name: '%s', height: %d, width: %d, color: '%s' },\n",
                    b.name, b.height, b.width, b.color));
        }
        sb.append("];\n");

        try (FileWriter writer = new FileWriter("web/city_data.js")) {
            writer.write(sb.toString());
            System.out.println("Successfully generated 'web/city_data.js'!");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
