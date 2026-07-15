package com.amathew4538.germpiler.AbstractNodeTree.Nodes.StatementNodes;

import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.ExpressionNode;
import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.GenericNode;
import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.StatementNode;

import java.util.ArrayList;
import java.util.List;

public class ForLoopNode extends StatementNode {
    public final GenericNode initialize;
    public final ExpressionNode increment;
    public final List<GenericNode> body = new ArrayList<>();

    public ForLoopNode(GenericNode initialize, ExpressionNode condition, ExpressionNode increment) {
        this.initialize = initialize;
        this.condition = condition;
        this.increment = increment;
    }
}