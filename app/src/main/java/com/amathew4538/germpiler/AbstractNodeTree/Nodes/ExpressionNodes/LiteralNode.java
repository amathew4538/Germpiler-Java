package com.amathew4538.germpiler.AbstractNodeTree.Nodes.ExpressionNodes;

import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.ExpressionNode;

public class LiteralNode extends ExpressionNode {
    public final String value;
    public String literalType;

    public LiteralNode(String value, String literalType) {
        this.value = value;
        this.literalType = literalType;
    }
    @Override
    public String toString() {
        return "Literal(" + value + ":" + literalType + ")";
    }
}