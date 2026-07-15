package com.amathew4538.germpiler.Semantic;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;

import com.amathew4538.germpiler.AbstractNodeTree.ProgramNode;
import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.ExpressionNode;
import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.GenericNode;
import com.amathew4538.germpiler.AbstractNodeTree.Nodes.DeclarationNodes.FunctionDeclarationNode;
import com.amathew4538.germpiler.AbstractNodeTree.Nodes.DeclarationNodes.StructDeclarationNode;
import com.amathew4538.germpiler.AbstractNodeTree.Nodes.DeclarationNodes.VariableDeclarationNode;
import com.amathew4538.germpiler.AbstractNodeTree.Nodes.ExpressionNodes.AsCastNode;
import com.amathew4538.germpiler.AbstractNodeTree.Nodes.ExpressionNodes.BinaryOperatorNode;
import com.amathew4538.germpiler.AbstractNodeTree.Nodes.ExpressionNodes.LiteralNode;
import com.amathew4538.germpiler.AbstractNodeTree.Nodes.ExpressionNodes.VariableAccessNode;
import com.amathew4538.germpiler.AbstractNodeTree.Nodes.StatementNodes.ReturnNode;
import com.amathew4538.germpiler.ErrorHandler;

public class SemanticAnalyzer {
    private final ProgramNode program;
    private final List<String> validPrimitiveTypes = Arrays.asList("u8", "s8","u16", "s16", "u32", "s32", "u64", "s64", "str", "bool");
    private final List<String> forbiddenIdentifiers = Arrays.asList("u8", "s8","u16", "s16", "u32", "s32", "u64", "s64", "str", "bool", "void");

    public SemanticAnalyzer(ProgramNode program) {
        this.program = program;
    }

    public void analyze() {
        SymbolTable globalScope = new SymbolTable(null);

        // Register global declarations
        for (GenericNode node : program.declarations) {
            if (node instanceof VariableDeclarationNode) {
                VariableDeclarationNode varNode = (VariableDeclarationNode) node;

                if (!varNode.isPublic && !varNode.otherFileStatus.equals("no")) {
                    ErrorHandler.ThrowGenericError("Private variable " + varNode.name + " must not have token " + varNode.otherFileStatus);
                }

                if (!validPrimitiveTypes.contains(varNode.dataType)) {
                    ErrorHandler.ThrowGenericError("Unknown data type: '" + varNode.dataType + "' for variable '" + varNode.name + "'");
                }

                if (forbiddenIdentifiers.contains(varNode.name)) {
                    ErrorHandler.ThrowGenericError("Cannot assign value to forbidden identifier \"" + varNode.name + "\"");
                }
                
                globalScope.defineVariable(varNode.name, varNode.dataType);
            } else if (node instanceof FunctionDeclarationNode functionNode) {
                globalScope.defineFunction(functionNode.name, functionNode.returnType);
            } else if (node instanceof StructDeclarationNode structNode) {
                globalScope.defineStruct(structNode.name, structNode.fields);
            }
        }

        // Deep Type Checking
        for (GenericNode node : program.declarations) {
            if (node instanceof VariableDeclarationNode varNode) {
                String initializerType = checkExpression(varNode.initializer, globalScope);

                if (varNode.dataType.equals("str") && varNode.dataType.equals("bool")) {
                    if (varNode.dataType != initializerType) {
                        ErrorHandler.ThrowGenericError("Cannot assign type '" + initializerType + "' to variable '" + varNode.name + "' of type '" + varNode.dataType + "'");
                    }
                } else {
                    if (!isTypeCompatible(varNode.dataType, initializerType, varNode.initializer)) {
                        ErrorHandler.ThrowGenericError("Cannot assign number of type '" + initializerType + "' to variable '" + varNode.name + "' of type '" + varNode.dataType + "'");
                    }
                }
            } else if (node instanceof FunctionDeclarationNode functionNode) {
                checkFunctionDeclaration(functionNode, globalScope);
            }
        }
    }

    private String checkExpression(ExpressionNode expr, SymbolTable scope) {
        if (expr instanceof LiteralNode literalNode) {
            if (literalNode.literalType.equals("str")) {
                ErrorHandler.ThrowGenericNote("\"" + literalNode.value + "\"" + " is of type string");
                return "str";
            } else if (literalNode.literalType.equals("bool")) {
                ErrorHandler.ThrowGenericNote(literalNode.value + " is of type boolean");
                return "bool";
            }
            try {
                BigInteger value = new BigInteger(literalNode.value);
                String determinedType;

                if (value.compareTo(BigInteger.ZERO) < 0) {
                    if (value.compareTo(BigInteger.valueOf(-2147483648L)) >= 0) {
                        determinedType = "s32";
                    } else if (value.compareTo(new BigInteger("-9223372036854775808")) >= 0) {
                        determinedType = "s64";
                    } else {
                        throw new ArithmeticException("Literal exceeds s64 limits");
                    }
                } else {
                    if (value.compareTo(BigInteger.valueOf(2147483647L)) <= 0) {
                        determinedType = "s32";
                    } else if (value.compareTo(BigInteger.valueOf(4294967295L)) <= 0) {
                        determinedType = "u32";
                    } else if (value.compareTo(new BigInteger("18446744073709551615")) <= 0) {
                        determinedType = "u64";
                    } else {
                        throw new ArithmeticException("Literal exceeds u64 limits");
                    }
                }

                literalNode.literalType = determinedType;
                ErrorHandler.ThrowGenericNote(literalNode.value + " is of value " + determinedType);
                return determinedType;

            } catch (NumberFormatException | ArithmeticException e) {
                ErrorHandler.ThrowGenericError("Value out of range: " + literalNode.value);
            }
        } else if (expr instanceof AsCastNode asCastNode) {
            String innerType = checkExpression(asCastNode.expressionNode, scope);

            ErrorHandler.ThrowGenericNote("Expression evaluated as " + innerType + " explicitly cast to " + asCastNode.targetType);

            return asCastNode.targetType;
        } else if (expr instanceof BinaryOperatorNode binaryOperatorNode) {
            String leftType = checkExpression(binaryOperatorNode.left, scope);
            String rightType = checkExpression(binaryOperatorNode.right, scope);

            ErrorHandler.ThrowGenericNote("Left side is of type " + leftType);
            ErrorHandler.ThrowGenericNote("Right side is of type " + rightType);

            if (leftType.equals("unknown") || rightType.equals("unknown")) {
                return "unknown";
            }

            if (!leftType.equals(rightType)) {
                ErrorHandler.ThrowGenericError("Type mismatch operator '" + binaryOperatorNode.operator +
                    "' cannot be applied to types '" + leftType + "' and '" + rightType + "'");
            }

            return leftType;
        } else if (expr instanceof VariableAccessNode variableAccessNode) {
            String variableType = scope.lookupVariable(variableAccessNode.name);

            if (variableType == null) {
                ErrorHandler.ThrowGenericError("Variable '" + variableAccessNode.name + "' doesn't exist in the current scope!");
            }

            ErrorHandler.ThrowGenericNote(variableAccessNode.name +  " is of type " + variableType + " when accessed.");
            return variableType;
        }
        return "unknown";
    }

    private boolean isTypeCompatible(String expectedType, String actualType, ExpressionNode expr) {
        if (expectedType.equals(actualType)) {
            return true;
        }

        while (expr instanceof AsCastNode asCastNode) {
            expr = asCastNode.expressionNode;
        }

        if (expr instanceof LiteralNode literalNode) {
            try {
                BigInteger value = new BigInteger(literalNode.value);

                return switch (expectedType) {
                    case "u8"  -> value.compareTo(BigInteger.ZERO) >= 0 && value.compareTo(BigInteger.valueOf(255)) <= 0;
                    case "s8"  -> value.compareTo(BigInteger.valueOf(-128)) >= 0 && value.compareTo(BigInteger.valueOf(127)) <= 0;
                    case "u16" -> value.compareTo(BigInteger.ZERO) >= 0 && value.compareTo(BigInteger.valueOf(65535)) <= 0;
                    case "s16" -> value.compareTo(BigInteger.valueOf(-32768)) >= 0 && value.compareTo(BigInteger.valueOf(32767)) <= 0;
                    case "u32" -> value.compareTo(BigInteger.ZERO) >= 0 && value.compareTo(BigInteger.valueOf(4294967295L)) <= 0;
                    case "s32" -> value.compareTo(BigInteger.valueOf(-2147483648L)) >= 0 && value.compareTo(BigInteger.valueOf(2147483647L)) <= 0;
                    case "u64" -> value.compareTo(BigInteger.ZERO) >= 0 && value.compareTo(new BigInteger("18446744073709551615")) <= 0;
                    case "s64" -> value.compareTo(new BigInteger("-9223372036854775808")) >= 0 && value.compareTo(new BigInteger("9223372036854775807")) <= 0;
                    default    -> false;
                };
            } catch (NumberFormatException e) {
                return false;
            }
        }

        return false;
    }
    private void checkFunctionDeclaration(FunctionDeclarationNode functionNode, SymbolTable globalScope) {
        SymbolTable functionScope = new SymbolTable(globalScope);

        if (functionNode.parameters != null) {
            for (var param : functionNode.parameters) {
                if (!validPrimitiveTypes.contains(param.dataType)) {
                    ErrorHandler.ThrowGenericError("Unknown parameter type: '" + param.dataType + "' in function '" + functionNode.name + "'");
                }
                functionScope.defineVariable(param.name, param.dataType);
            }
        }

        boolean hasReturnStatement = false;
        for (GenericNode bodyNode : functionNode.body) {
            if (bodyNode instanceof VariableDeclarationNode localVar) {
                if (!validPrimitiveTypes.contains(localVar.dataType)) {
                    ErrorHandler.ThrowGenericError("Unknown data type: '" + localVar.dataType + "' for local variable '" + localVar.name + "'");
                }
                functionScope.defineVariable(localVar.name, localVar.dataType);

                String initType = checkExpression(localVar.initializer, functionScope);
                if (!isTypeCompatible(localVar.dataType, initType, localVar.initializer)) {
                    ErrorHandler.ThrowGenericError("Cannot assign type '" + initType + "' to local variable '" + localVar.name + "' of type '" + localVar.dataType + "'");
                }
            } else if (bodyNode instanceof ReturnNode returnNode) {
                hasReturnStatement = true;

                String actualReturnType = checkExpression(returnNode.expressionNode, functionScope);

                if (!isTypeCompatible(functionNode.returnType, actualReturnType, returnNode.expressionNode)) {
                    ErrorHandler.ThrowGenericError("Function '" + functionNode.name + "' expects return type '" +
                        functionNode.returnType + "', but got value of type '" + actualReturnType + "'");
                }
            }
        }

        if (!functionNode.returnType.equals("void") && !hasReturnStatement) {
            ErrorHandler.ThrowGenericError("Missing return statement in function '" + functionNode.name + "', expecting '" + functionNode.returnType + "'");
        }
    }
}