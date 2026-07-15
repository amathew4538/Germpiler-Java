package com.amathew4538.germpiler.AbstractNodeTree.Nodes.DeclarationNodes;

import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.DeclarationNode;
import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.GenericNode;
import com.amathew4538.germpiler.AbstractNodeTree.Nodes.ParameterNode;

import java.util.ArrayList;
import java.util.List;

public class FunctionDeclarationNode extends DeclarationNode {
    public boolean isPublic = false;
    public final String name;
    public List<ParameterNode> parameters = new ArrayList<>();
    public String returnType = "void";
    public final List<GenericNode> body = new ArrayList<>();

    public FunctionDeclarationNode(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Function(name=" + name +
        ", public=" + isPublic +
        "returns=" + returnType +
        "parameters=" + parameters.toString() + ")";
    }
}