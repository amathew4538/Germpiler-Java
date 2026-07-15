package com.amathew4538.germpiler.AbstractNodeTree.Nodes.ExpressionNodes;

import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.ExpressionNode;
import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.GenericNode;
import com.amathew4538.germpiler.AbstractNodeTree.Nodes.ParameterNode;
import java.util.ArrayList;
import java.util.List;

public class LambdaNode extends ExpressionNode {
    public final List<ParameterNode> parameters = new ArrayList<>();
    public final List<GenericNode> body = new ArrayList<>();
    public ExpressionNode singleExpressionExpression = null; 
}