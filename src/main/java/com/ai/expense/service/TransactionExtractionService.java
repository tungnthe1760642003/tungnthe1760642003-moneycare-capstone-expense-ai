//package com.ai.expense.service;
//
//import com.ai.expense.dto.TransactionData;
//import com.ai.expense.model.AiPrompt;
//import com.ai.shared.client.DeepSeekClient;
//import com.ai.shared.exception.DeepSeekException;
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//
//import java.time.LocalDate;
//
//@Service
//@RequiredArgsConstructor
//public class TransactionExtractionService {
//
//    private final AiPromptService promptService;
//    private final DeepSeekClient deepSeekClient;
//    private final ObjectMapper mapper;
//
//    public TransactionData extract(String message,
//                                   Object categoryList,
//                                   Object memberList)
//            throws DeepSeekException, JsonProcessingException {
//
//        AiPrompt prompt = promptService
//                .getActiveAiPromptByCode("transaction")
//                .orElseThrow(() -> new RuntimeException("transaction_extract prompt missing"));
//
//        String today = LocalDate.now().toString();
//
//        String finalPrompt = prompt.getUserTemplate()
//                .replace("{today}", today)
//                .replace("{message}", message)
//                .replace("{categories}", mapper.writeValueAsString(categoryList))
//                .replace("{members}", mapper.writeValueAsString(memberList));
//
//        String rawJson = deepSeekClient.extractJson(finalPrompt);
//
//        // 🔥 CLEAN UP Markdown: remove ```json, ``` and trim
//        String json = rawJson
//                .replaceAll("```json", "")
//                .replaceAll("```", "")
//                .replaceAll("^\\s*```[a-zA-Z]*", "")
//                .trim();
//
//        try {
//            return mapper.readValue(json, TransactionData.class);
//        } catch (Exception e) {
//            throw new RuntimeException("AI JSON invalid after cleanup: " + json);
//        }
//    }
//}
