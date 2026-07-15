package com.amathew4538.germpiler.AbstractNodeTree.Nodes.ExpressionNodes;

import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.ExpressionNode;

public class UnaryOperatorNode extends ExpressionNode {
    public final String operator;
    public final ExpressionNode target;
    public final boolean isPostfix;

    public UnaryOperatorNode(String operator, ExpressionNode target, boolean isPostfix) {
        this.operator = operator;
        this.target = target;
        this.isPostfix = isPostfix;
    }
}