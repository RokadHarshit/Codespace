package com.example;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;

public class App {
    public static void main(String[] args) {
        String code = "class X { void m() { System.out.println(\"Hello from JavaParser\"); } }";
        CompilationUnit cu = StaticJavaParser.parse(code);
        System.out.println("Parsed code:\n" + cu.toString());
    }
}
