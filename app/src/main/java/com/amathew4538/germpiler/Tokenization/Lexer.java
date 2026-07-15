package com.amathew4538.germpiler.Tokenization;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import com.amathew4538.germpiler.ErrorHandler;

public class Lexer {
    private int column;
    private int line;
    private int position;
    private String source;
    private String filePath;

    public List<Token> Tokenize(String pathString) {
        if (!pathString.endsWith(".seed")) {
            ErrorHandler.ThrowGenericError("File '" + pathString + "' does not end with .seed!");
        }

        String sourceCode;
        try {
            Path path = Paths.get(pathString);

            sourceCode =  Files.readString(path);
        } catch (Exception e) {
            ErrorHandler.ThrowGenericError("Could not find or read file: " + pathString);
            sourceCode = null;
        }

        this.source = sourceCode;
        this.position = 0;
        this.line = 1;
        this.column = 1;
        this.filePath = pathString;

        List<Token> tokens = new ArrayList<>();
        String word;
        char c;
        while (position < source.length()) {
            c = Peek();

            if (c == ' ' || c == '\t' || c == '\r') {
                Advance();
                continue;
            }

            if (c == '\n') {
                Advance();
                continue;
            }

            if (Character.isLetter(c) || c == '_') {
                word = readIdentifier();
                switch (word) {
                    case "var" -> tokens.add(new Token(Token.Type.VARIABLE, "var", line, column));
                    case "mut" -> tokens.add(new Token(Token.Type.MUTABLE, "mut", line, column));
                    case "pblc" -> tokens.add(new Token(Token.Type.PUBLIC, "pblc", line, column));
                    case "prvt" -> tokens.add(new Token(Token.Type.PRIVATE, "prvt", line, column));
                    case "temp" -> tokens.add(new Token(Token.Type.TEMP, "temp", line, column));
                    case "static" -> tokens.add(new Token(Token.Type.STATIC, "static", line, column));
                    case "no" -> tokens.add(new Token(Token.Type.NONE, "no", line, column));
                    case "rd" -> tokens.add(new Token(Token.Type.READ, "rd", line, column));
                    case "wt" -> tokens.add(new Token(Token.Type.WRITE, "wt", line, column));
                    case "bt" -> tokens.add(new Token(Token.Type.BOTH, "bt", line, column));
                    case "fun" -> tokens.add(new Token(Token.Type.FUNCTION, "fun", line, column));
                    case "import" -> tokens.add(new Token(Token.Type.IMPORT, "import", line, column));
                    case "nmspc" -> tokens.add(new Token(Token.Type.NAMESPACE, "nmspc", line, column));
                    case "struct" -> tokens.add(new Token(Token.Type.STRUCT, "struct", line, column));
                    case "bool" -> tokens.add(new Token(Token.Type.BOOL, "bool", line, column));
                    case "true" -> tokens.add(new Token(Token.Type.TRUE, "true", line, column));
                    case "false" -> tokens.add(new Token(Token.Type.FALSE, "false", line, column));
                    case "and" -> tokens.add(new Token(Token.Type.AND, "and", line, column));
                    case "or" -> tokens.add(new Token(Token.Type.OR, "or", line, column));
                    case "xor" -> tokens.add(new Token(Token.Type.XOR, "xor", line, column));
                    case "not" -> tokens.add(new Token(Token.Type.NOT, "not", line, column));
                    case "nor" -> tokens.add(new Token(Token.Type.NOR, "nor", line, column));
                    case "if" -> tokens.add(new Token(Token.Type.IF, "if", line, column));
                    case "else" -> tokens.add(new Token(Token.Type.ELSE, "else", line, column));
                    case "elif" -> tokens.add(new Token(Token.Type.ELSEIF, "elif", line, column));
                    case "for" -> tokens.add(new Token(Token.Type.FOR, "for", line, column));
                    case "wle" -> tokens.add(new Token(Token.Type.WHILE, "wle", line, column));
                    case "break" -> tokens.add(new Token(Token.Type.BREAK, "break", line, column));
                    case "cont" -> tokens.add(new Token(Token.Type.CONTINUE, "cont", line, column));
                    case "rtrn" -> tokens.add(new Token(Token.Type.RETURN, "rtrn", line, column));
                    case "str" -> tokens.add(new Token(Token.Type.STR, "str", line, column));
                    case "as" -> tokens.add(new Token(Token.Type.AS, "as", line, column));
                    default -> tokens.add(new Token(Token.Type.IDENTIFIER, word, line, column));
                }
                continue;
            }

            if (Character.isDigit(c)) {
                tokens.add(readNumber());
                continue;
            }

            if (c == '"') {
                tokens.add(readString());
                continue;
            }

            Advance();
            switch (c) {
                case '+':
                    if (Peek() == '=') {
                        tokens.add(new Token(Token.Type.ADDASSIGN, "+=", line, column));
                        Advance();
                    } else if (Peek() == '+') {
                        tokens.add(new Token(Token.Type.INCREMENT, "++", line, column));
                        Advance();
                    } else {
                        tokens.add(new Token(Token.Type.ADD, "+", line, column));
                    }
                    break;
                case '-':
                    if (Peek() == '=') {
                        tokens.add(new Token(Token.Type.SUBASSIGN, "-=", line, column));
                        Advance();
                    } else if (Peek() == '-') {
                        tokens.add(new Token(Token.Type.DECREMENT, "--", line, column));
                        Advance();
                    } else if (Peek() == '>') {
                        tokens.add(new Token(Token.Type.ARROW, "->", line, column));
                        Advance();
                    } else {
                        tokens.add(new Token(Token.Type.SUB, "-", line, column));
                    }
                    break;
                case '*':
                    if (Peek() == '=') {
                        tokens.add(new Token(Token.Type.MULTASSIGN, "*=", line, column));
                        Advance();
                    } else if (Peek() == '*') {
                        tokens.add(new Token(Token.Type.POWER, "**", line, column));
                        Advance();
                    } else {
                        tokens.add(new Token(Token.Type.MULTIPLY, "*", line, column));
                    }
                    break;
                case '/':
                    if (Peek() == '=') {
                        tokens.add(new Token(Token.Type.DIVASSIGN, "/=", line, column));
                        Advance();
                    } else {
                        tokens.add(new Token(Token.Type.DIVIDE, "/", line, column));
                    }
                    break;
                case '(':
                    tokens.add(new Token(Token.Type.LPAR, "(", line, column));
                    break;
                case ')':
                    tokens.add(new Token(Token.Type.RPAR, ")", line, column));
                    break;
                case '%':
                    tokens.add(new Token(Token.Type.MODULUS, "%", line, column));
                    break;
                case '=':
                    if (Peek() == '=') {
                        tokens.add(new Token(Token.Type.EQUALTO, "==", line, column));
                        Advance();
                    } else {
                        tokens.add(new Token(Token.Type.EQUALS, "=", line, column));
                    }
                    break;
                case ':':
                    tokens.add(new Token(Token.Type.COLON, ":", line, column));
                    break;
                case '{':
                    tokens.add(new Token(Token.Type.LBRAC, "{", line, column));
                    break;
                case '}':
                    tokens.add(new Token(Token.Type.RBRAC, "}", line, column));
                    break;
                case '!':
                    if (Peek() == '=') {
                        tokens.add(new Token(Token.Type.NOTEQUAL, "!=", line, column));
                        Advance();
                    } else if (Peek() == '|') {
                        tokens.add(new Token(Token.Type.NOR, "!|", line, column));
                        Advance();
                    } else {
                        tokens.add(new Token(Token.Type.NOT, "!", line, column));
                    }
                    break;
                case '>':
                    if (Peek() == '=') {
                        tokens.add(new Token(Token.Type.GREATEREQUAL, ">=", line, column));
                        Advance();
                    } else {
                        tokens.add(new Token(Token.Type.GREATER, ">", line, column));
                    }
                    break;
                case '<':
                    if (Peek() == '=') {
                        tokens.add(new Token(Token.Type.LESSEQUAL, "<=", line, column));
                        Advance();
                    } else {
                        tokens.add(new Token(Token.Type.LESS, "<", line, column));
                    }
                    break;
                case '&':
                    if (Peek() == '&') {
                        tokens.add(new Token(Token.Type.AND, "&&", line, column));
                        Advance();
                    }
                    break;
                case '|':
                    if (Peek() == '|') {
                        tokens.add(new Token(Token.Type.OR, "||", line, column));
                        Advance();
                    }
                    break;
                case '^':
                    if (Peek() == '^') {
                        tokens.add(new Token(Token.Type.XOR, "^^", line, column));
                        Advance();
                    }
                    break;
                case ',':
                    tokens.add(new Token(Token.Type.COMMA, ",", line, column));
                    break;
                case ';':
                    tokens.add(new Token(Token.Type.SEMICOLON, ";", line, column));
                    break;
                case '.':
                    tokens.add(new Token(Token.Type.DOT, ".", line, column));
                    break;
                case '\0':
                    tokens.add(new Token(Token.Type.EOF, "\0", line, column));
                    break;
                default:
                    ErrorHandler.ThrowCompilationError(source, filePath, line, column, 1, "Unexpected symbol: " + c);
            }
        }

        tokens.add(new Token(Token.Type.EOF, "\0", line, column));
        return tokens;
    }

    private char Peek() {
        if (position >= source.length()) return '\0';
        return source.charAt(position);
    }

    private char PeekAt(int extraChars) {
        if (position + extraChars >= source.length()) return '\0';
        return source.charAt(position + extraChars);
    }

    private char Advance() {
        char current = source.charAt(position);

        position++;

        if (current == '\n') {
            line++;
            column = 1;
        } else {
            column++;
        }
        return current;
    }

    private String readIdentifier() {
        StringBuilder builder = new StringBuilder();
        while (Character.isLetterOrDigit(Peek()) || Peek() == '_') {
            builder.append(Advance());
        }

        return builder.toString();
    }

    private Token readNumber() {
        StringBuilder builder = new StringBuilder();

        if (Peek() == '0' && PeekAt(1) == 'x') {
            builder.append(Advance());
            builder.append(Advance());

            while (isHexDigit(Peek())) {
                builder.append(Advance());
            }

            return new Token(Token.Type.NUMBER, builder.toString(), line, column);
        }

        while (Character.isDigit(Peek())) {
            builder.append(Advance());
        }

        if (Peek() == '.' && Character.isDigit(PeekAt(1))) {
            builder.append(Advance());

            while (Character.isDigit(Peek())) {
                builder.append(Advance());
            }
        }

        return new Token(Token.Type.NUMBER, builder.toString(), line, column);
    }

    private boolean isHexDigit(char c) {
        return Character.isDigit(c) ||
            (c >= 'a' && c <= 'f') ||
            (c >= 'A' && c <= 'F');
    }

    private Token readString() {
        StringBuilder builder = new StringBuilder();

        int startColumn = column;
        int startLine = line;
        boolean tripleQuote = false;

        if (PeekAt(1) == '"' && PeekAt(2) == '"') {
            tripleQuote = true;
            Advance();
            Advance();
        }
        Advance();

        while (Peek() != '"' && Peek() != '\0') {
            builder.append(Advance());
        }

        if (Peek() == '\0') {
            ErrorHandler.ThrowCompilationError(
                source,
                filePath,
                startLine,
                startColumn,
                1,
                "Unterminated string literal. Expected a closing double-quote '\"'"
            );
        } else if (tripleQuote) {
            Advance();
            Advance();
        }

        Advance();

        return new Token(Token.Type.STRING, builder.toString(), line, column);
    }
}