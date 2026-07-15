package com.amathew4538.germpiler.AbstractNodeTree.Nodes.ExpressionNodes;

import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.ExpressionNode;

public class VariableAccessNode extends ExpressionNode {
    public final String name;

    public VariableAccessNode(String name) {
        this.name = name;
    }
    @Override
    public String toString() {
        return "VarAccess(" + name + ")";
    }
}