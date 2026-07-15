package com.amathew4538.germpiler.AbstractNodeTree.Nodes.StatementNodes;

import java.util.ArrayList;
import java.util.List;

import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.ExpressionNode;
import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.GenericNode;
import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.StatementNode;

public class IfStatementNode extends StatementNode {
    public final List<GenericNode> thenBranch = new ArrayList<>();
    public final List<GenericNode> elseBranch = new ArrayList<>();

    public IfStatementNode(ExpressionNode condition) {
        this.condition = condition;
    }
}
