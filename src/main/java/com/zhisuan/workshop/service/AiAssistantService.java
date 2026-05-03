package com.zhisuan.workshop.service;

import com.zhisuan.workshop.dto.AiCodeRequest;
import com.zhisuan.workshop.dto.AiCodeResponse;
import com.zhisuan.workshop.entity.Project;
import com.zhisuan.workshop.entity.User;

public interface AiAssistantService {

    AiCodeResponse generateCode(AiCodeRequest request);

    AiCodeResponse generateProjectStructure(AiCodeRequest request, String projectName);

    AiCodeResponse suggestImprovements(String code, String context);

    AiCodeResponse explainCode(String code);

    AiCodeResponse fixBug(String code, String errorMessage);

    AiCodeResponse convertToAnotherLanguage(String code, String targetLanguage);

    boolean applyGeneratedCodeToProject(Long projectId, AiCodeResponse response, User user);
}
