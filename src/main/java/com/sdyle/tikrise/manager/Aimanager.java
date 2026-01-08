package com.sdyle.tikrise.manager;

import cn.hutool.core.collection.CollUtil;
import com.sdyle.tikrise.common.ErrorCode;
import com.sdyle.tikrise.exception.BusinessException;
import com.volcengine.ark.runtime.model.completion.chat.ChatCompletionChoice;
import com.volcengine.ark.runtime.model.completion.chat.ChatCompletionRequest;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessage;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessageRole;
import com.volcengine.ark.runtime.service.ArkService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class Aimanager {

    @Resource
    private ArkService aiService;

    private final String DEFAULT_Model = "deepseek-v3-250324";

    public String dochat (String userPrompt) {
        return dochat("",userPrompt, DEFAULT_Model);

    }

    public String dochat (String systemPrompt, String userPrompt) {
        return dochat(systemPrompt, userPrompt, DEFAULT_Model);

    }

    /**
     * 调用ai接口，返回响应字符串
     * @param
     */
    public String dochat (String systemPrompt, String userPrompt, String model) {
        final List<ChatMessage> messages = new ArrayList<>();
        final ChatMessage systemMessage = ChatMessage.builder().role(ChatMessageRole.SYSTEM).content(systemPrompt).build();
        final ChatMessage userMessage = ChatMessage.builder().role(ChatMessageRole.USER).content(userPrompt).build();
        messages.add(systemMessage);
        messages.add(userMessage);

        return dochat(messages, model);

//        aiService.shutdownExecutor();

    }


    /**
     * 调用ai接口，返回响应字符串
     * @param
     */
    public String dochat (List<ChatMessage> messages) {
        return dochat(messages, DEFAULT_Model);

    }

    /**
     * 调用ai接口，返回响应字符串
     * @param
     */
    public String dochat (List<ChatMessage> messages, String model) {

        //构造请求
        ChatCompletionRequest chatCompletionRequest = ChatCompletionRequest.builder()
                // 指定您创建的方舟推理接入点 ID，此处已帮您修改为您的推理接入点 ID
//                .model("deepseek-v3-250324")
                .model(model)
                .messages(messages)
                .build();

        //发送请求
        List<ChatCompletionChoice> choices = aiService.createChatCompletion(chatCompletionRequest).getChoices();
        if(CollUtil.isNotEmpty(choices)){
            return (String) choices.get(0).getMessage().getContent();
        }
        throw new BusinessException(ErrorCode.OPERATION_ERROR, "AI调用失败");

//        aiService.shutdownExecutor();

    }



}
