package com.amathew4538.germpiler.AbstractNodeTree.Nodes.StatementNodes;

import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.ExpressionNode;
import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.GenericNode;
import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.StatementNode;

import java.util.ArrayList;
import java.util.List;

public class WhileLoopNode extends StatementNode {
    public final List<GenericNode> body = new ArrayList<>();

    public WhileLoopNode(ExpressionNode condition) {
        this.condition = condition;
    }
}