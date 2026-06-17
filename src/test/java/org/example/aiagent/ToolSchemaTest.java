package org.example.aiagent;

import org.example.aiagent.tools.FileOperationTool;
import org.example.aiagent.tools.TerminateTool;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;

import java.util.Arrays;

public class ToolSchemaTest {
    public static void main(String[] args) {
        FileOperationTool fileOp = new FileOperationTool();
        TerminateTool term = new TerminateTool();

        ToolCallback[] callbacks = ToolCallbacks.from(fileOp, term);
        for (ToolCallback cb : callbacks) {
            var def = cb.getToolDefinition();
            System.out.println("=== Tool: " + def.name() + " ===");
            System.out.println("  description: " + def.description());
            System.out.println("  inputSchema: " + def.inputSchema());
            System.out.println("  callback class: " + cb.getClass().getName());
            System.out.println();
        }
    }
}
