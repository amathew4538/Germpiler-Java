package com.amathew4538.germpiler;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import com.amathew4538.germpiler.AbstractNodeTree.ProgramNode;
import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.ExpressionNode;
import com.amathew4538.germpiler.AbstractNodeTree.Nodes.ParameterNode;
import com.amathew4538.germpiler.AbstractNodeTree.Nodes.DeclarationNodes.FunctionDeclarationNode;
import com.amathew4538.germpiler.AbstractNodeTree.Nodes.DeclarationNodes.StructDeclarationNode;
import com.amathew4538.germpiler.AbstractNodeTree.Nodes.DeclarationNodes.VariableDeclarationNode;
import com.amathew4538.germpiler.AbstractNodeTree.Nodes.ExpressionNodes.AsCastNode;
import com.amathew4538.germpiler.AbstractNodeTree.Nodes.ExpressionNodes.BinaryOperatorNode;
import com.amathew4538.germpiler.AbstractNodeTree.Nodes.ExpressionNodes.FunctionCallNode;
import com.amathew4538.germpiler.AbstractNodeTree.Nodes.ExpressionNodes.LiteralNode;
import com.amathew4538.germpiler.AbstractNodeTree.Nodes.ExpressionNodes.VariableAccessNode;
import com.amathew4538.germpiler.AbstractNodeTree.Nodes.StatementNodes.ReturnNode;
import com.amathew4538.germpiler.Tokenization.Token;

public class Parser {
    private final List<Token> tokens;
    private int current = 0;
    private String sourceCode;
    private String pathString;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public ProgramNode GenerateANT(String pathString) {
        String sourceCode;
        try {
            Path path = Paths.get(pathString);

            sourceCode =  Files.readString(path);
        } catch (Exception e) {
            ErrorHandler.ThrowGenericError("Could not find or read file: " + pathString);
            sourceCode = null;
        }

        this.sourceCode = sourceCode;
        this.pathString = pathString;

        if (!Match(Token.Type.NAMESPACE)) {
            ErrorHandler.ThrowCompilationError(sourceCode, pathString, 1, 1, 1, "Expected \"nmspc\", but found: " + Peek().getValue());
        }

        StringBuilder nsBuilder = new StringBuilder();
        while (!IsAtEnd()) {
            if (Match(Token.Type.IDENTIFIER, Token.Type.DOT)) {
                nsBuilder.append(tokens.get(current - 1).value);
            } else if (Match(Token.Type.SEMICOLON)) {
                break;
            } else {
                ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected \";\", but found: " + Peek().getValue());
            }
        }

        ErrorHandler.ThrowGenericNote("Namespace: " + nsBuilder.toString());

        ProgramNode program = new ProgramNode();
        program.namespace = nsBuilder.toString();

        StringBuilder importBuilder = new StringBuilder();
        while (!IsAtEnd()) {
            if (Match(Token.Type.IMPORT)) {
                int importTokenLine = PeekAt(-1).getLine();
                int importTokenColumn = PeekAt(-1).getColumn();
                while (!IsAtEnd()) {
                    if (Match(Token.Type.IDENTIFIER, Token.Type.DOT)) {
                        importBuilder.append(tokens.get(current - 1).value);
                    } else if (Match(Token.Type.SEMICOLON)) {
                        break;
                    } else {
                        ErrorHandler.ThrowCompilationError(sourceCode, pathString, importTokenLine, importTokenColumn - 6, 1, "Expected \";\", but found: " + Peek().getValue());
                    }
                }
                ErrorHandler.ThrowGenericNote(importBuilder.toString());
                program.imports.add(importBuilder.toString());
                importBuilder.setLength(0);
            } else if (Match(Token.Type.PUBLIC, Token.Type.PRIVATE)) {
                boolean declarationPublicity = PeekAt(-1).getValue().equals("pblc");
                if (Match(Token.Type.NONE, Token.Type.READ, Token.Type.WRITE, Token.Type.BOTH)) {
                    if (Match(Token.Type.VARIABLE, Token.Type.MUTABLE)) {
                        boolean declarationMutability = PeekAt(-1).getValue().equals("mut");
                        program.declarations.add(createVariableDeclarationNode(declarationPublicity, declarationMutability, true));
                        continue;
                    } else if (Match(Token.Type.STRUCT)) {
                        program.declarations.add(createStructDeclarationNode(declarationPublicity));
                        continue;
                    } else {
                        ErrorHandler.ThrowCompilationError(sourceCode, pathString, PeekAt(-1).getLine(), PeekAt(-1).getColumn(), 1, "Unexpected token: " + Peek().getValue());
                    }
                } else if (Match(Token.Type.FUNCTION)) {
                    program.declarations.add(createFunctionDeclarationNode(declarationPublicity));
                    continue;
                } else {
                    ErrorHandler.ThrowCompilationError(sourceCode, pathString, PeekAt(-1).getLine(), PeekAt(-1).getColumn(), 1, "Unexpected token: " + Peek().getValue());
                }
            } else {
                ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Unexpected token: " + Peek().getValue());
            }
        }

        return program;
    }

    private Token Peek() {
        return tokens.get(current);
    }

    private Token PeekAt(int tokenDifference) {
        if (current + tokenDifference >= tokens.size()) return tokens.get(tokens.size() - 1);
        if (current + tokenDifference < 0) return tokens.get(0);
        return tokens.get(current + tokenDifference);
    }

    private boolean IsAtEnd() {
        return Peek().getType() == Token.Type.EOF;
    }

    private Token Advance() {
        if (!IsAtEnd()) current++;
        return PeekAt(-1);
    }

    private boolean Match(Token.Type... types) {
        for (Token.Type type : types) {
            if (Check(type)) {
                Advance();
                return true;
            }
        }
        return false;
    }

    private boolean Check(Token.Type type) {
        if (IsAtEnd()) return false;
        return Peek().getType() == type;
    }

    private VariableDeclarationNode createVariableDeclarationNode(boolean declarationPublicity, boolean declarationMutability, boolean isStandardVariable) {
        String declarationOFS = "no";
        if (isStandardVariable) {
            declarationOFS = PeekAt(-2).getValue();
        }

        if (!Match(Token.Type.TEMP, Token.Type.STATIC)) {
            ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected token \"temp\" or \"static\" in variable declaration!");
        }
        String declarationSM = PeekAt(-1).getValue();

        if (!Match(Token.Type.IDENTIFIER)) {
            ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected \"VARIABLE_IDENTIFIER\", but found: " + Peek().getValue());
        }
        String declarationName = PeekAt(-1).getValue();

        if (!Match(Token.Type.COLON)) {
            ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected \":\", but found: " + Peek().getValue());
        }

        if (!Match(Token.Type.IDENTIFIER) && !Match(Token.Type.STR) && !Match(Token.Type.BOOL)) {
            ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected \"VARIABLE_DATA_TYPE\", but found: " + Peek().getValue());
        }
        String variableDataType = PeekAt(-1).getValue();
        VariableDeclarationNode variableDN = new VariableDeclarationNode(declarationName, variableDataType);
        variableDN.isMutable = declarationMutability;
        variableDN.isPublic = declarationPublicity;
        variableDN.otherFileStatus = declarationOFS;
        variableDN.storageMode = declarationSM;

        if (!Match(Token.Type.EQUALS)) {
            ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected \"=\", but found: " + Peek().getValue());
        }

        variableDN.initializer = parseExpression(variableDataType);

        if (!Match(Token.Type.SEMICOLON)) {
            ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected \";\", but found: " + Peek().getValue());
        }

        ErrorHandler.ThrowGenericNote(variableDN.toString());
        return variableDN;
    }

    private ExpressionNode parseExpression(String variableDataType) {
        return parseAdditive(variableDataType);
    }

    private ExpressionNode parseAdditive(String variableDataType) {
        ExpressionNode left = parseMultiplicative(variableDataType);

        while (Match(Token.Type.ADD, Token.Type.SUB)) {
            String operator = PeekAt(-1).getValue();
            ExpressionNode right = parseMultiplicative(variableDataType);
            left = new BinaryOperatorNode(left, operator, right);
        }
        return left;
    }

    private ExpressionNode parseMultiplicative(String variableDataType) {
        ExpressionNode left = parseExponent(variableDataType);

        while (Match(Token.Type.MULTIPLY, Token.Type.DIVIDE, Token.Type.MODULUS)) {
            String operator = PeekAt(-1).getValue();
            ExpressionNode right = parseExponent(variableDataType);
            left = new BinaryOperatorNode(left, operator, right);
        }
        return left;
    }

    private ExpressionNode parseExponent(String variableDataType) {
        ExpressionNode left = parsePrimary(variableDataType);

        while (Match(Token.Type.POWER)) {
            String operator = PeekAt(-1).getValue();
            ExpressionNode right = parsePrimary(variableDataType);
            left = new BinaryOperatorNode(left, operator, right);
        }
        return left;
    }

    private ExpressionNode parsePrimary(String variableDataType) {
        ExpressionNode exprNode = null;

        if (Match(Token.Type.NUMBER)) {
            exprNode =  new LiteralNode(PeekAt(-1).getValue(), "TBD");
        } else if (Match(Token.Type.IDENTIFIER)) {
            String name = PeekAt(-1).getValue();

            if (Match(Token.Type.LPAR)) {
                FunctionCallNode callNode = new FunctionCallNode(name);

                if (!Check(Token.Type.RPAR)) {
                    do {
                        callNode.arguments.add(parseExpression(variableDataType));
                    } while (Match(Token.Type.COMMA));
                }

                if (!Match(Token.Type.RPAR)) {
                    ErrorHandler.ThrowCompilationError(
                        sourceCode,
                        pathString,
                        Peek().getLine(),
                        Peek().getColumn(),
                        1,
                        "Expected \")\", but found: \"" + Peek().getValue() + "\""
                    );

                }
                return callNode;
            }

            exprNode =  new VariableAccessNode(name);
        } else if (Match(Token.Type.STRING)) {
            exprNode = new LiteralNode(PeekAt(-1).getValue(), "str");
        } else if (Match(Token.Type.TRUE, Token.Type.FALSE)) {
            exprNode = new LiteralNode(PeekAt(-1).getValue(), "bool");
        }

        if (exprNode == null) {
            ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected expression, but found: " + Peek().getValue());
            return null;
        }

        if (Match(Token.Type.AS)) {
            if (!Match(Token.Type.IDENTIFIER) && !Match(Token.Type.STR) && !Match(Token.Type.BOOL)) {
                ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected target type after 'as', but found: " + Peek().getValue());
            }
            String targetType = PeekAt(-1).getValue();
            return new AsCastNode(exprNode, targetType);
        }

        return exprNode;
    }

    private FunctionDeclarationNode createFunctionDeclarationNode(boolean functionPublicity) {
        if (!Match(Token.Type.IDENTIFIER)) {
            ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected \"FUNCTION_IDENTIFIER\", but found: " + Peek().getValue());
        }

        String functionName = PeekAt(-1).getValue();

        FunctionDeclarationNode functionDN = new FunctionDeclarationNode(functionName);
        functionDN.isPublic = functionPublicity;

        if (!Match(Token.Type.LPAR)) {
            ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected \"(\", but found: " + Peek().getValue());
        }

        if (!Check(Token.Type.RPAR)) {
            while (!IsAtEnd()) {
                if (!Match(Token.Type.IDENTIFIER)) {
                    ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected \"PARAMETER_IDENTIFIER\", but found: " + Peek().getValue());
                }
                String parameterName = PeekAt(-1).getValue();

                if (!Match(Token.Type.COLON)) {
                    ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected \":\", but found: " + Peek().getValue());
                }
                if (!Match(Token.Type.IDENTIFIER)) {
                    ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected \"PARAMETER_TYPE_IDENTIFIER\", but found: " + Peek().getValue());
                }
                String parameterType = PeekAt(-1).getValue();

                ParameterNode parameterNode = new ParameterNode(parameterName, parameterType);
                ErrorHandler.ThrowGenericNote(parameterNode.toString());
                functionDN.parameters.add(parameterNode);

                if (Match(Token.Type.COMMA)) {
                    continue;
                } else if (Check(Token.Type.RPAR)) {
                    break;
                } else {
                    ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected \",\" or \")\" after parameter declaration, but found: " + Peek().getValue());
                }
            }
        }

        if (!Match(Token.Type.RPAR)) {
            ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected \")\", but found: " + Peek().getValue());
        }

        if (!Match(Token.Type.ARROW)) {
            ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected \"->\", but found: " + Peek().getValue());
        }

        if (!Match(Token.Type.IDENTIFIER)) {
            ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected \"RETURN_IDENTIFIER\", but found: " + Peek().getValue());
        }
        String functionReturn = PeekAt(-1).getValue();
        functionDN.returnType = functionReturn;

        if (!Match(Token.Type.LBRAC)){
            ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected \"{\", but found: " + Peek().getValue());
        }
        while (!IsAtEnd()) {
            if (Match(Token.Type.RBRAC)) {
                break;
            }

            if (Match(Token.Type.RETURN)) {
                ExpressionNode returnEN = parseExpression(functionReturn);

                if (!Match(Token.Type.SEMICOLON)) {
                    ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected \";\", but got: " + Peek().getValue());
                }

                functionDN.body.add(new ReturnNode(returnEN));
            } else if (Match(Token.Type.VARIABLE, Token.Type.MUTABLE)) {
                boolean mutability = PeekAt(-1).getValue().equals("mut");
                functionDN.body.add(createVariableDeclarationNode(false, mutability, false));
            } else {
                ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Unexpected token inside function body: " + Peek().getValue());
            }
        }

        ErrorHandler.ThrowGenericNote(functionDN.toString());
        return functionDN;
    }

    private StructDeclarationNode createStructDeclarationNode(boolean isPublic) {
        if (!Match(Token.Type.IDENTIFIER)) {
            ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected \"STRUCT_IDENTIFIER\", but found: " + Peek().getValue());
        }
        
        String structName = PeekAt(-1).getValue();
        StructDeclarationNode structDN = new StructDeclarationNode(structName, isPublic);

        if (!Match(Token.Type.LBRAC)) {
            ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected \"{\", but found: " + Peek().getValue());
        }

        while (!IsAtEnd()) {
            if (Match(Token.Type.RBRAC)) {
                break;
            } else if (Match(Token.Type.IDENTIFIER)) {
                String fieldName = PeekAt(-1).getValue();

                if (!Match(Token.Type.COLON)) {
                    ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected \":\", but found: " + Peek().getValue());
                }
                if (!Match(Token.Type.IDENTIFIER)) {
                    ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Expected \"VARIABLE_TYPE\", but found: " + Peek().getValue());
                }
                String fieldType = PeekAt(-1).getValue();
                structDN.fields.put(fieldName, fieldType);

                continue;
            } else if (Match(Token.Type.COMMA)) {
                continue;
            } else {
                ErrorHandler.ThrowCompilationError(sourceCode, pathString, Peek().getLine(), Peek().getColumn(), 1, "Unexpected token: " + Peek().getValue());
            }
        }

        ErrorHandler.ThrowGenericNote(structDN.toString());
        return structDN;
    }
}