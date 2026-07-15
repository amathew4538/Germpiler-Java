package com.amathew4538.germpiler.AbstractNodeTree.Nodes.DeclarationNodes;

import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.DeclarationNode;
import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.ExpressionNode;

public class VariableDeclarationNode extends DeclarationNode {
    public boolean isMutable = false; // var or mut
    public String otherFileStatus = "no"; // no, rd, wt, bt
    public String storageMode = "temp"; // temp or static
    public String dataType;
    public ExpressionNode initializer;

    public VariableDeclarationNode(String name, String dataType) {
        this.name = name;
        this.dataType = dataType;
    }

    @Override
    public String toString() {
        return "VariableDeclaration(name=" + name +
            ", type=" + dataType +
            ", mutable=" + isMutable +
            ", public=" + isPublic +
            ", OFS=" + otherFileStatus +
            ", SM=" + storageMode +
            ", init=" + (initializer != null ? initializer.toString() : "null") + ")";
    }
}