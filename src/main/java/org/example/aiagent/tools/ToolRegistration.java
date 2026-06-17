package org.example.aiagent.tools;

import org.example.yuimagesearchmcpserver.tools.ImageSearchTool;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ToolRegistration {

    @Value("${search-api.api-key}")
    private String searchApiKey;

    @Bean
    public ToolCallback[] allTools() {

        FileOperationTool fileOperationTool = new FileOperationTool();
        WebSearchTool webSearchTool = new WebSearchTool(searchApiKey);
        WebScrapingTool webScrapingTool = new WebScrapingTool();
        ResourceDownloadTool resourceDownloadTool = new ResourceDownloadTool();
        TerminalOperationTool terminalOperationTool = new TerminalOperationTool();
        PDFGenerationTool pdfGenerationTool = new PDFGenerationTool();
        ImageSearchTool imageSearchTool = new ImageSearchTool();  // ✅ 添加这行
        TerminateTool terminateTool = new TerminateTool();
        System.out.println("fileOperationTool loaded");
        System.out.println("webSearchTool loaded");
        System.out.println("webScrapingTool loaded");
        System.out.println("resourceDownloadTool loaded");
        System.out.println("terminalOperationTool loaded");
        System.out.println("pdfGenerationTool loaded");
        System.out.println("imageSearchTool loaded");  // ✅ 添加这行

        return ToolCallbacks.from(
                fileOperationTool,
                webSearchTool,
                webScrapingTool,
                resourceDownloadTool,
                terminalOperationTool,
                pdfGenerationTool,
                imageSearchTool  // ✅ 添加这行
                , terminateTool
        );
    }
}