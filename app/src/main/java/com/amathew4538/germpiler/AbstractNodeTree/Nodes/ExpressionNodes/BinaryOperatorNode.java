package com.amathew4538.germpiler.AbstractNodeTree.Nodes.ExpressionNodes;

import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.ExpressionNode;

public class BinaryOperatorNode extends ExpressionNode {
    public final ExpressionNode left;
    public final String operator;
    public final ExpressionNode right;

    public BinaryOperatorNode(ExpressionNode left, String operator, ExpressionNode right) {
        this.left = left;
        this.operator = operator;
        this.right = right;
    }
    @Override
    public String toString() {
        return "(" + left.toString() + " " + operator + " " + right.toString() + ")";
    }
}
