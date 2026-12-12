package com.example.employee.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.employee.dto.EmployeeAIResponse;
import com.example.employee.service.AiService;

@RestController
@RequestMapping("/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/structured")
    public EmployeeAIResponse structured(@RequestBody String question) {
        return aiService.askStructured(question);
    }

    @PostMapping("/chat/{conversationId}")
    public String chat(
            @PathVariable String conversationId,
            @RequestBody String question) {
        return aiService.askAI(question, conversationId);
    }
}



//before spring-AI


//@RestController
//@RequestMapping("/ai")
//public class AiController {
//
//    private final AiService aiService;
//
//    public AiController(AiService aiService) {
//        this.aiService = aiService;
//    }
//    
//    @PostMapping("/structured")
//    public String structured(@RequestBody String question) {
//        return aiService.askStructured(question);
//    }
//
// //   @PostMapping("/chat")
//    @PostMapping("/chat/{conversationId}")
//    public String chat(
//            @PathVariable String conversationId,
//            @RequestBody String question) {
//
//        return aiService.askAI(
//                question,
//                conversationId);
//    }
//}




//package com.example.employee.controller;
//
//import com.example.employee.service.AiService;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/ai")
//public class AiController {
//
//    private final AiService aiService;
//
//    public AiController(AiService aiService) {
//        this.aiService = aiService;
//    }
//
//    @PostMapping("/chat")
//    public String chat(@RequestBody String question) {
//
//        return aiService.askAI(question);
//    }
//}