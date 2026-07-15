package com.amathew4538.germpiler.Tokenization;

public class Token {
    public enum Type {
        NUMBER, // Number
        ADD, // Addition
        SUB, // Subtraction
        MULTIPLY, // Multiplication
        DIVIDE, // Division
        LPAR, // Left Parenthesis
        RPAR, // Right Parenthesis
        MODULUS, // Modulus (%)
        POWER, // Power (**)
        INCREMENT, // Increment (++)
        DECREMENT, // Decrement (--)
        ADDASSIGN, // Addition Assignment (+=)
        SUBASSIGN, // Subtraction Assignment (-=)
        MULTASSIGN, // Multiplication Assignment (*=)
        DIVASSIGN, // Division Assignment (/=)
        VARIABLE, // Variable
        MUTABLE, // Mutable
        PUBLIC, // Public
        PRIVATE, // Private
        TEMP, // Temporary
        STATIC, // Static
        NONE, // None
        READ, // Read
        WRITE, // Write
        BOTH, //Both
        EQUALS, // Equals
        COLON, // Colon
        FUNCTION, // Function
        LBRAC, // Left Bracket
        RBRAC, // Right Bracket
        IMPORT, // Import
        NAMESPACE, // Namespace
        STRUCT, // Struct
        BOOL, // Boolean
        TRUE, // True
        FALSE, // False
        EQUALTO, // Equal To (==)
        NOTEQUAL, // Not Equal To (!=)
        GREATER, // Greater Than (>)
        LESS, // Less than (<)
        GREATEREQUAL, // Greater than or equal to (>=)
        LESSEQUAL, // Less than or equal to (<=)
        AND, // And Operator
        OR, // Or Operator
        XOR, // Exclusive Or Operator
        NOT, // Not Operator
        NOR, // Not Or Operator
        IF, // If Statement
        ELSE, // Else Statement
        ELSEIF, // Else If Statement
        FOR, // For Loop
        WHILE, // While Loop
        BREAK, // Break
        CONTINUE, // Continue
        COMMA, // Comma
        SEMICOLON, // Semicolon
        ARROW, // Arrow
        IDENTIFIER, // Custom Variable Name
        STRING, // String
        STR, // STR (string variable definition)
        RETURN, // Return
        DOT, // Dot (.)
        AS, // As
        EOF // End Of File
    }

    public final Type type;
    public final String value;
    public final int line;
    public final int column;

    public Token(Type type, String value, int line, int column) {
        this.type = type;
        this.value = value;
        this.line = line;
        this.column = column;
    }

    @Override
    public String toString() {
        return String.format("Token(%s, '%s', %d, %d)", type, value, line, column);
    }

    public Type getType() {
        return type;
    }

    public String getValue() {
        return value;
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }

    public static final Token.Type[] PURE_MATH_OPERATORS = {
        Type.ADD, Type.SUB, Type.MULTIPLY, Type.DIVIDE, Type.MODULUS, Type.POWER
    };
}
