package com.amathew4538.germpiler;

import java.util.List;

import com.amathew4538.germpiler.AbstractNodeTree.ProgramNode;
import com.amathew4538.germpiler.Semantic.SemanticAnalyzer;
import com.amathew4538.germpiler.Tokenization.Lexer;
import com.amathew4538.germpiler.Tokenization.Token;

public class Germpiler {
    public static void main(String[] args) {
        // System.out.print("\033[?1049h\033[?25l");
        // System.out.print("\033[8;210;180t");
        // System.out.flush();

        System.out.print("\033[32m");
        System.out.println("""
  ________                            .__.__
 /  _____/  ___________  _____ ______ |__|  |   ___________ 
/   \\  ____/ __ \\_  __ \\/     \\\\____ \\|  |  | _/ __ \\_  __ \\
\\    \\_\\  \\  ___/|  | \\/  Y Y  \\  |_> >  |  |_\\  ___/|  | \\/
 \\______  /\\___  >__|  |__|_|  /   __/|__|____/\\___  >__|
        \\/     \\/            \\/|__|                \\/
        """);
        System.out.print("\033[0m");

        // ErrorHandler.ThrowGenericNote("System: macOS 26.5.1, arm64, Macbook M2 Air");
        // ErrorHandler.ThrowGenericWarning("Compiler is outdated! Current version: 1.0, Latest Version 1.1");
        // ErrorHandler.ThrowGenericError("File doesn't end with .seed!");

        // String code = "public class Test {\n    int total = a + b\n    public static void main...\n}";
        // ErrorHandler.ThrowCompilationError(code, "src/Test.seed", 2, 22, 1, "expected ';' before 'public'");

        // String multiCharCode = "public class Test {\n    int total = \"hi\";\n    public static void main...\n}";
        // ErrorHandler.ThrowCompilationError(multiCharCode, "src/Test.seed", 2, 17, 4, "String cannot be converted to int");

        Lexer lexer = new Lexer();
        String codePath = "/Users/amathew4538/Downloads/Germpiler-Java/source/wow.seed";
        List<Token> tokens = lexer.Tokenize(codePath);
        ErrorHandler.ThrowGenericNote(tokens.toString());
        Parser parser = new Parser(tokens);
        ProgramNode program  = parser.GenerateANT(codePath);
        SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer(program);
        semanticAnalyzer.analyze();


        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // System.out.print("\033[?1049l\033[?25h");
        // System.out.flush();
    }
}
