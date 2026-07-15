package com.amathew4538.germpiler.AbstractNodeTree.Nodes;

import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.GenericNode;

public class ParameterNode extends GenericNode {
    public final String name;
    public final String dataType;

    public ParameterNode(String name, String dataType) {
        this.name = name;
        this.dataType = dataType;
    }

    @Override
    public String toString() {
        return "Parameter(name=" + name +
        ", type=" + dataType + ")";
    }
}