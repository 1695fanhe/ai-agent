package org.example.aiagent.agent;

import cn.hutool.core.util.StrUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.example.aiagent.agent.model.AgentState;
@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
public abstract class ReActAgent extends BaseAgent{

    // 最后一次思考的文字回复（无工具调用时作为最终回答）
    private String lastResponseText;

    public abstract boolean think();
    public abstract String act();
    @Override
    public String step() {
        try {
            boolean shouldAct = think();
            if (!shouldAct) {
                // 如果有文字回复且无工具调用，说明模型给出了最终回答，结束循环
                String text = getLastResponseText();
                if (StrUtil.isNotBlank(text)) {
                    setState(AgentState.FINISHED);
                    return text;
                }
                return "思考完成-无需行动";
            }
            return act();
        } catch (Exception e) {
            e.printStackTrace();
            return "执行错误: " + e.getMessage();
        }
    }
}
