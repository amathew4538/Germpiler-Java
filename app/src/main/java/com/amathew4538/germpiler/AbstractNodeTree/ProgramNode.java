package com.amathew4538.germpiler.AbstractNodeTree;

import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.DeclarationNode;
import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.GenericNode;
import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.StatementNode;

import java.util.ArrayList;
import java.util.List;

public class ProgramNode extends GenericNode {
    public String namespace = "";
    public final List<String> imports = new ArrayList<>();
    public final List<DeclarationNode> declarations = new ArrayList<>();
    public final List<StatementNode> ifwStatements = new ArrayList<>();
}