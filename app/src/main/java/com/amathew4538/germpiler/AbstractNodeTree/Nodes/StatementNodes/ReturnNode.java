package com.amathew4538.germpiler.AbstractNodeTree.Nodes.StatementNodes;

import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.ExpressionNode;
import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.GenericNode;

public class ReturnNode extends GenericNode {
    public final ExpressionNode expressionNode;

    public ReturnNode(ExpressionNode expressionNode) {
        this.expressionNode = expressionNode;
    }
}
