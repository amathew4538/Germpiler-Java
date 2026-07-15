package com.amathew4538.germpiler.AbstractNodeTree.Nodes.ExpressionNodes;

import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.ExpressionNode;
import java.util.ArrayList;
import java.util.List;

public class FunctionCallNode extends ExpressionNode {
    public final String functionName;
    public final List<ExpressionNode> arguments = new ArrayList<>();

    public FunctionCallNode(String functionName) {
        this.functionName = functionName;
    }
    @Override
    public String toString() {
        return "Call(" + functionName + ", args=" + arguments.toString() + ")";
    }
}