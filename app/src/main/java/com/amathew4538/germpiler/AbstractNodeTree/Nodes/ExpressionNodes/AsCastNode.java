package com.amathew4538.germpiler.AbstractNodeTree.Nodes.ExpressionNodes;

import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.ExpressionNode;

public class AsCastNode extends ExpressionNode {
    public final ExpressionNode expressionNode;
    public final String targetType;

    public AsCastNode(ExpressionNode expressionNode, String targetType) {
        this.expressionNode = expressionNode;
        this.targetType = targetType;
    }

    @Override
    public String toString() {
        return "AsCast(" + this.expressionNode + " as " + this.targetType + ")";
    }
}
