package com.zhisuan.workshop.controller;

import com.zhisuan.workshop.dto.AiCodeRequest;
import com.zhisuan.workshop.dto.AiCodeResponse;
import com.zhisuan.workshop.entity.User;
import com.zhisuan.workshop.service.AiAssistantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiAssistantController {

    @Autowired
    private AiAssistantService aiAssistantService;

    @PostMapping("/generate-code")
    public ResponseEntity<AiCodeResponse> generateCode(@RequestBody AiCodeRequest request) {
        AiCodeResponse response = aiAssistantService.generateCode(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/generate-project")
    public ResponseEntity<AiCodeResponse> generateProjectStructure(
            @RequestBody AiCodeRequest request,
            @RequestParam String projectName) {
        AiCodeResponse response = aiAssistantService.generateProjectStructure(request, projectName);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/suggest-improvements")
    public ResponseEntity<AiCodeResponse> suggestImprovements(@RequestBody Map<String, String> request) {
        String code = request.get("code");
        String context = request.get("context");
        AiCodeResponse response = aiAssistantService.suggestImprovements(code, context);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/explain-code")
    public ResponseEntity<AiCodeResponse> explainCode(@RequestBody Map<String, String> request) {
        String code = request.get("code");
        AiCodeResponse response = aiAssistantService.explainCode(code);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/fix-bug")
    public ResponseEntity<AiCodeResponse> fixBug(@RequestBody Map<String, String> request) {
        String code = request.get("code");
        String errorMessage = request.get("errorMessage");
        AiCodeResponse response = aiAssistantService.fixBug(code, errorMessage);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/convert-code")
    public ResponseEntity<AiCodeResponse> convertCode(@RequestBody Map<String, String> request) {
        String code = request.get("code");
        String targetLanguage = request.get("targetLanguage");
        AiCodeResponse response = aiAssistantService.convertToAnotherLanguage(code, targetLanguage);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/apply-to-project/{projectId}")
    public ResponseEntity<Map<String, Object>> applyToProject(
            @PathVariable Long projectId,
            @RequestBody AiCodeResponse response,
            @RequestParam Long userId) {
        User user = new User();
        user.setId(userId);
        
        boolean success = aiAssistantService.applyGeneratedCodeToProject(projectId, response, user);
        
        Map<String, Object> result = Map.of(
            "success", success,
            "message", success ? "代码已成功应用到项目" : "应用失败"
        );
        
        return ResponseEntity.ok(result);
    }
}
