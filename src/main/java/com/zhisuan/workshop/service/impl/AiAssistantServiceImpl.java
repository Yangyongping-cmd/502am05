package com.zhisuan.workshop.service.impl;

import com.zhisuan.workshop.dto.AiCodeRequest;
import com.zhisuan.workshop.dto.AiCodeResponse;
import com.zhisuan.workshop.entity.Project;
import com.zhisuan.workshop.entity.ProjectFile;
import com.zhisuan.workshop.entity.User;
import com.zhisuan.workshop.repository.ProjectFileRepository;
import com.zhisuan.workshop.repository.ProjectRepository;
import com.zhisuan.workshop.service.AiAssistantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AiAssistantServiceImpl implements AiAssistantService {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ProjectFileRepository projectFileRepository;

    @Value("${ai.assistant.enabled:true}")
    private boolean aiEnabled;

    @Override
    public AiCodeResponse generateCode(AiCodeRequest request) {
        AiCodeResponse response = new AiCodeResponse();
        
        String prompt = request.getPrompt();
        String projectType = request.getProjectType() != null ? request.getProjectType() : "general";
        String language = request.getLanguage() != null ? request.getLanguage() : "java";
        
        response.setGeneratedCode(generateCodeFromPrompt(prompt, projectType, language));
        response.setExplanation(generateExplanation(prompt));
        response.setSuggestions(generateSuggestions(prompt, projectType));
        
        return response;
    }

    @Override
    public AiCodeResponse generateProjectStructure(AiCodeRequest request, String projectName) {
        AiCodeResponse response = new AiCodeResponse();
        List<AiCodeResponse.GeneratedFile> files = new ArrayList<>();
        
        String prompt = request.getPrompt();
        String projectType = request.getProjectType() != null ? request.getProjectType() : "spring-boot";
        
        if (projectType.equalsIgnoreCase("spring-boot")) {
            files.addAll(generateSpringBootStructure(projectName, prompt));
        } else if (projectType.equalsIgnoreCase("console")) {
            files.addAll(generateConsoleStructure(projectName, prompt));
        } else if (projectType.equalsIgnoreCase("web-app")) {
            files.addAll(generateWebAppStructure(projectName, prompt));
        } else {
            files.addAll(generateGeneralStructure(projectName, prompt));
        }
        
        response.setFiles(files);
        response.setExplanation("根据您的需求 '" + prompt + "' 生成的项目结构，包含 " + files.size() + " 个文件。");
        response.setSuggestions(List.of(
            "您可以根据实际需求修改生成的代码",
            "建议添加单元测试以保证代码质量",
            "考虑添加异常处理和日志记录"
        ));
        
        return response;
    }

    @Override
    public AiCodeResponse suggestImprovements(String code, String context) {
        AiCodeResponse response = new AiCodeResponse();
        
        List<String> suggestions = new ArrayList<>();
        suggestions.add("考虑添加JavaDoc注释以提高代码可读性");
        suggestions.add("建议使用try-with-resources来管理资源");
        suggestions.add("考虑添加日志记录以便于调试");
        suggestions.add("建议添加单元测试覆盖关键逻辑");
        suggestions.add("考虑使用设计模式优化代码结构");
        
        response.setSuggestions(suggestions);
        response.setExplanation("基于您的代码，以下是一些改进建议：");
        
        return response;
    }

    @Override
    public AiCodeResponse explainCode(String code) {
        AiCodeResponse response = new AiCodeResponse();
        
        StringBuilder explanation = new StringBuilder();
        explanation.append("### 代码分析\n\n");
        explanation.append("这是一段Java代码。以下是代码的主要功能：\n\n");
        
        if (code.contains("class")) {
            explanation.append("- 定义了一个类\n");
        }
        if (code.contains("public static void main")) {
            explanation.append("- 包含主方法，作为程序入口点\n");
        }
        if (code.contains("@RestController") || code.contains("@Controller")) {
            explanation.append("- 这是一个Spring MVC控制器\n");
        }
        if (code.contains("@Service")) {
            explanation.append("- 这是一个服务层组件\n");
        }
        if (code.contains("@Repository")) {
            explanation.append("- 这是一个数据访问层组件\n");
        }
        if (code.contains("interface")) {
            explanation.append("- 定义了一个接口\n");
        }
        
        response.setExplanation(explanation.toString());
        
        return response;
    }

    @Override
    public AiCodeResponse fixBug(String code, String errorMessage) {
        AiCodeResponse response = new AiCodeResponse();
        
        StringBuilder fixedCode = new StringBuilder(code);
        StringBuilder explanation = new StringBuilder();
        
        explanation.append("### Bug分析与修复建议\n\n");
        
        if (errorMessage != null && !errorMessage.isEmpty()) {
            if (errorMessage.contains("NullPointerException")) {
                explanation.append("- **问题**: 空指针异常\n");
                explanation.append("- **建议**: 在使用对象前进行非空检查\n");
                explanation.append("- **修复示例**: if (obj != null) { ... }\n");
            }
            if (errorMessage.contains("IndexOutOfBoundsException")) {
                explanation.append("- **问题**: 索引越界异常\n");
                explanation.append("- **建议**: 确保索引在有效范围内\n");
            }
            if (errorMessage.contains("ClassCastException")) {
                explanation.append("- **问题**: 类型转换异常\n");
                explanation.append("- **建议**: 使用instanceof进行类型检查\n");
            }
            if (errorMessage.contains("SQLException")) {
                explanation.append("- **问题**: 数据库异常\n");
                explanation.append("- **建议**: 检查SQL语句和数据库连接\n");
            }
        }
        
        response.setExplanation(explanation.toString());
        response.setSuggestions(List.of(
            "建议添加日志记录以便追踪问题",
            "考虑添加单元测试覆盖边界情况",
            "建议使用try-catch处理潜在异常"
        ));
        
        return response;
    }

    @Override
    public AiCodeResponse convertToAnotherLanguage(String code, String targetLanguage) {
        AiCodeResponse response = new AiCodeResponse();
        
        response.setExplanation("代码转换功能需要集成外部AI服务。当前支持将Java代码转换为以下语言：\n" +
            "- Python\n" +
            "- JavaScript\n" +
            "- Kotlin\n" +
            "- C#\n\n" +
            "请配置AI服务以启用完整的代码转换功能。");
        
        response.setSuggestions(List.of(
            "转换后的代码可能需要手动调整",
            "注意不同语言的特性差异",
            "建议测试转换后的代码"
        ));
        
        return response;
    }

    @Override
    @Transactional
    public boolean applyGeneratedCodeToProject(Long projectId, AiCodeResponse response, User user) {
        Optional<Project> projectOpt = projectRepository.findById(projectId);
        if (!projectOpt.isPresent()) {
            return false;
        }
        
        Project project = projectOpt.get();
        
        if (response.getFiles() != null && !response.getFiles().isEmpty()) {
            for (AiCodeResponse.GeneratedFile generatedFile : response.getFiles()) {
                ProjectFile file = new ProjectFile();
                file.setProject(project);
                file.setPath(generatedFile.getPath());
                file.setName(generatedFile.getName());
                file.setContent(generatedFile.getContent());
                file.setFileType(generatedFile.getFileType());
                file.setDirectory(false);
                
                projectFileRepository.save(file);
            }
            return true;
        }
        
        return false;
    }

    private String generateCodeFromPrompt(String prompt, String projectType, String language) {
        if (prompt.toLowerCase().contains("用户登录") || prompt.toLowerCase().contains("login")) {
            return generateLoginCode(projectType);
        } else if (prompt.toLowerCase().contains("用户注册") || prompt.toLowerCase().contains("register")) {
            return generateRegisterCode(projectType);
        } else if (prompt.toLowerCase().contains("crud") || prompt.toLowerCase().contains("增删改查")) {
            return generateCrudCode(projectType);
        } else if (prompt.toLowerCase().contains("api") || prompt.toLowerCase().contains("接口")) {
            return generateApiCode(projectType);
        }
        
        return "// 根据您的描述 '" + prompt + "' 生成的代码示例\n" +
            "// 项目类型: " + projectType + "\n" +
            "// 语言: " + language + "\n\n" +
            "public class GeneratedCode {\n\n" +
            "    public static void main(String[] args) {\n" +
            "        System.out.println(\"Hello from AI Generated Code!\");\n" +
            "        System.out.println(\"Project: " + prompt + "\");\n" +
            "    }\n\n" +
            "    public String processRequest(String input) {\n" +
            "        // 处理逻辑\n" +
            "        return \"Processed: \" + input;\n" +
            "    }\n" +
            "}";
    }

    private String generateLoginCode(String projectType) {
        if (projectType.equalsIgnoreCase("spring-boot")) {
            return "@RestController\n" +
                "@RequestMapping(\"/api/auth\")\n" +
                "public class AuthController {\n\n" +
                "    @Autowired\n" +
                "    private UserService userService;\n\n" +
                "    @Autowired\n" +
                "    private JwtTokenProvider tokenProvider;\n\n" +
                "    @PostMapping(\"/login\")\n" +
                "    public ResponseEntity<?> login(@RequestBody LoginRequest request) {\n" +
                "        Authentication authentication = authenticationManager.authenticate(\n" +
                "            new UsernamePasswordAuthenticationToken(\n" +
                "                request.getUsername(),\n" +
                "                request.getPassword()\n" +
                "            )\n" +
                "        );\n\n" +
                "        SecurityContextHolder.getContext().setAuthentication(authentication);\n" +
                "        String jwt = tokenProvider.generateToken(authentication);\n\n" +
                "        return ResponseEntity.ok(new JwtAuthenticationResponse(jwt));\n" +
                "    }\n" +
                "}";
        }
        
        return "public class LoginService {\n\n" +
            "    public boolean login(String username, String password) {\n" +
            "        // 验证用户名和密码\n" +
            "        if (username == null || username.isEmpty()) {\n" +
            "            throw new IllegalArgumentException(\"用户名不能为空\");\n" +
            "        }\n" +
            "        if (password == null || password.isEmpty()) {\n" +
            "            throw new IllegalArgumentException(\"密码不能为空\");\n" +
            "        }\n\n" +
            "        // 实际应用中应该从数据库查询用户信息\n" +
            "        // 这里使用简单的示例\n" +
            "        if (\"admin\".equals(username) && \"password123\".equals(password)) {\n" +
            "            return true;\n" +
            "        }\n\n" +
            "        return false;\n" +
            "    }\n" +
            "}";
    }

    private String generateRegisterCode(String projectType) {
        return "@Service\n" +
            "public class UserService {\n\n" +
            "    @Autowired\n" +
            "    private UserRepository userRepository;\n\n" +
            "    @Autowired\n" +
            "    private PasswordEncoder passwordEncoder;\n\n" +
            "    public User register(RegisterRequest request) {\n" +
            "        // 验证用户名是否已存在\n" +
            "        if (userRepository.existsByUsername(request.getUsername())) {\n" +
            "            throw new RuntimeException(\"用户名已存在\");\n" +
            "        }\n\n" +
            "        // 验证邮箱是否已存在\n" +
            "        if (userRepository.existsByEmail(request.getEmail())) {\n" +
            "            throw new RuntimeException(\"邮箱已被注册\");\n" +
            "        }\n\n" +
            "        // 创建用户\n" +
            "        User user = new User();\n" +
            "        user.setUsername(request.getUsername());\n" +
            "        user.setEmail(request.getEmail());\n" +
            "        user.setPassword(passwordEncoder.encode(request.getPassword()));\n" +
            "        user.setActive(true);\n\n" +
            "        return userRepository.save(user);\n" +
            "    }\n" +
            "}";
    }

    private String generateCrudCode(String projectType) {
        return "@Service\n" +
            "public class EntityService<T> {\n\n" +
            "    @Autowired\n" +
            "    private JpaRepository<T, Long> repository;\n\n" +
            "    public T create(T entity) {\n" +
            "        return repository.save(entity);\n" +
            "    }\n\n" +
            "    public Optional<T> findById(Long id) {\n" +
            "        return repository.findById(id);\n" +
            "    }\n\n" +
            "    public List<T> findAll() {\n" +
            "        return repository.findAll();\n" +
            "    }\n\n" +
            "    public T update(Long id, T entity) {\n" +
            "        return repository.findById(id)\n" +
            "            .map(existing -> {\n" +
            "                // 更新字段\n" +
            "                return repository.save(existing);\n" +
            "            })\n" +
            "            .orElseThrow(() -> new RuntimeException(\"实体不存在\"));\n" +
            "    }\n\n" +
            "    public void delete(Long id) {\n" +
            "        repository.deleteById(id);\n" +
            "    }\n" +
            "}";
    }

    private String generateApiCode(String projectType) {
        return "@RestController\n" +
            "@RequestMapping(\"/api/entities\")\n" +
            "public class EntityController {\n\n" +
            "    @Autowired\n" +
            "    private EntityService entityService;\n\n" +
            "    @PostMapping\n" +
            "    public ResponseEntity<Entity> create(@RequestBody Entity entity) {\n" +
            "        Entity created = entityService.create(entity);\n" +
            "        return ResponseEntity.status(HttpStatus.CREATED).body(created);\n" +
            "    }\n\n" +
            "    @GetMapping(\"/{id}\")\n" +
            "    public ResponseEntity<Entity> getById(@PathVariable Long id) {\n" +
            "        return entityService.findById(id)\n" +
            "            .map(ResponseEntity::ok)\n" +
            "            .orElse(ResponseEntity.notFound().build());\n" +
            "    }\n\n" +
            "    @GetMapping\n" +
            "    public List<Entity> getAll() {\n" +
            "        return entityService.findAll();\n" +
            "    }\n\n" +
            "    @PutMapping(\"/{id}\")\n" +
            "    public ResponseEntity<Entity> update(@PathVariable Long id, @RequestBody Entity entity) {\n" +
            "        try {\n" +
            "            Entity updated = entityService.update(id, entity);\n" +
            "            return ResponseEntity.ok(updated);\n" +
            "        } catch (RuntimeException e) {\n" +
            "            return ResponseEntity.notFound().build();\n" +
            "        }\n" +
            "    }\n\n" +
            "    @DeleteMapping(\"/{id}\")\n" +
            "    public ResponseEntity<Void> delete(@PathVariable Long id) {\n" +
            "        entityService.delete(id);\n" +
            "        return ResponseEntity.noContent().build();\n" +
            "    }\n" +
            "}";
    }

    private String generateExplanation(String prompt) {
        return "### 代码说明\n\n" +
            "根据您的需求 '" + prompt + "'，我为您生成了相应的代码。\n\n" +
            "### 使用说明\n\n" +
            "1. 您可以根据实际需求调整生成的代码\n" +
            "2. 建议添加适当的错误处理\n" +
            "3. 考虑添加单元测试\n" +
            "4. 根据项目需求调整配置";
    }

    private List<String> generateSuggestions(String prompt, String projectType) {
        List<String> suggestions = new ArrayList<>();
        suggestions.add("建议添加日志记录以便调试");
        suggestions.add("考虑添加输入验证");
        suggestions.add("建议添加异常处理");
        suggestions.add("考虑添加单元测试");
        
        if (projectType != null && projectType.toLowerCase().contains("spring")) {
            suggestions.add("建议使用Spring的依赖注入");
            suggestions.add("考虑使用Spring Data JPA简化数据访问");
        }
        
        return suggestions;
    }

    private List<AiCodeResponse.GeneratedFile> generateSpringBootStructure(String projectName, String prompt) {
        List<AiCodeResponse.GeneratedFile> files = new ArrayList<>();
        
        String packageName = "com." + projectName.toLowerCase().replace(" ", "");
        
        AiCodeResponse.GeneratedFile pomXml = new AiCodeResponse.GeneratedFile();
        pomXml.setPath("/pom.xml");
        pomXml.setName("pom.xml");
        pomXml.setFileType("xml");
        pomXml.setContent("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<project xmlns=\"http://maven.apache.org/POM/4.0.0\"\n" +
            "         xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"\n" +
            "         xsi:schemaLocation=\"http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd\">\n" +
            "    <modelVersion>4.0.0</modelVersion>\n" +
            "\n" +
            "    <parent>\n" +
            "        <groupId>org.springframework.boot</groupId>\n" +
            "        <artifactId>spring-boot-starter-parent</artifactId>\n" +
            "        <version>2.7.18</version>\n" +
            "    </parent>\n" +
            "\n" +
            "    <groupId>" + packageName + "</groupId>\n" +
            "    <artifactId>" + projectName.toLowerCase().replace(" ", "-") + "</artifactId>\n" +
            "    <version>1.0.0</version>\n" +
            "\n" +
            "    <properties>\n" +
            "        <java.version>11</java.version>\n" +
            "    </properties>\n" +
            "\n" +
            "    <dependencies>\n" +
            "        <dependency>\n" +
            "            <groupId>org.springframework.boot</groupId>\n" +
            "            <artifactId>spring-boot-starter-web</artifactId>\n" +
            "        </dependency>\n" +
            "        <dependency>\n" +
            "            <groupId>org.springframework.boot</groupId>\n" +
            "            <artifactId>spring-boot-starter-data-jpa</artifactId>\n" +
            "        </dependency>\n" +
            "        <dependency>\n" +
            "            <groupId>org.springframework.boot</groupId>\n" +
            "            <artifactId>spring-boot-starter-validation</artifactId>\n" +
            "        </dependency>\n" +
            "        <dependency>\n" +
            "            <groupId>mysql</groupId>\n" +
            "            <artifactId>mysql-connector-java</artifactId>\n" +
            "            <scope>runtime</scope>\n" +
            "        </dependency>\n" +
            "        <dependency>\n" +
            "            <groupId>org.projectlombok</groupId>\n" +
            "            <artifactId>lombok</artifactId>\n" +
            "            <optional>true</optional>\n" +
            "        </dependency>\n" +
            "    </dependencies>\n" +
            "</project>");
        files.add(pomXml);
        
        AiCodeResponse.GeneratedFile application = new AiCodeResponse.GeneratedFile();
        application.setPath("/src/main/java/" + packageName.replace(".", "/") + "/Application.java");
        application.setName("Application.java");
        application.setFileType("java");
        application.setContent("package " + packageName + ";\n\n" +
            "import org.springframework.boot.SpringApplication;\n" +
            "import org.springframework.boot.autoconfigure.SpringBootApplication;\n\n" +
            "@SpringBootApplication\n" +
            "public class Application {\n\n" +
            "    public static void main(String[] args) {\n" +
            "        SpringApplication.run(Application.class, args);\n" +
            "    }\n" +
            "}");
        files.add(application);
        
        AiCodeResponse.GeneratedFile applicationYml = new AiCodeResponse.GeneratedFile();
        applicationYml.setPath("/src/main/resources/application.yml");
        applicationYml.setName("application.yml");
        applicationYml.setFileType("yml");
        applicationYml.setContent("server:\n" +
            "  port: 8080\n\n" +
            "spring:\n" +
            "  datasource:\n" +
            "    url: jdbc:mysql://localhost:3306/" + projectName.toLowerCase().replace(" ", "_") + "?useSSL=false&serverTimezone=Asia/Shanghai\n" +
            "    username: root\n" +
            "    password: root\n" +
            "    driver-class-name: com.mysql.cj.jdbc.Driver\n\n" +
            "  jpa:\n" +
            "    hibernate:\n" +
            "      ddl-auto: update\n" +
            "    show-sql: true");
        files.add(applicationYml);
        
        return files;
    }

    private List<AiCodeResponse.GeneratedFile> generateConsoleStructure(String projectName, String prompt) {
        List<AiCodeResponse.GeneratedFile> files = new ArrayList<>();
        
        AiCodeResponse.GeneratedFile mainClass = new AiCodeResponse.GeneratedFile();
        mainClass.setPath("/src/Main.java");
        mainClass.setName("Main.java");
        mainClass.setFileType("java");
        mainClass.setContent("import java.util.Scanner;\n\n" +
            "public class Main {\n\n" +
            "    public static void main(String[] args) {\n" +
            "        System.out.println(\"=== " + projectName + " ===\");\n" +
            "        System.out.println(\"项目描述: " + prompt + "\");\n" +
            "        System.out.println();\n\n" +
            "        Scanner scanner = new Scanner(System.in);\n\n" +
            "        while (true) {\n" +
            "            System.out.println(\"请选择操作:\");\n" +
            "            System.out.println(\"1. 执行操作\");\n" +
            "            System.out.println(\"2. 查看帮助\");\n" +
            "            System.out.println(\"0. 退出\");\n" +
            "            System.out.print(\"请输入选项: \");\n\n" +
            "            int choice = scanner.nextInt();\n" +
            "            scanner.nextLine();\n\n" +
            "            switch (choice) {\n" +
            "                case 1:\n" +
            "                    executeOperation(scanner);\n" +
            "                    break;\n" +
            "                case 2:\n" +
            "                    showHelp();\n" +
            "                    break;\n" +
            "                case 0:\n" +
            "                    System.out.println(\"程序已退出。\");\n" +
            "                    return;\n" +
            "                default:\n" +
            "                    System.out.println(\"无效选项，请重试。\");\n" +
            "            }\n" +
            "        }\n" +
            "    }\n\n" +
            "    private static void executeOperation(Scanner scanner) {\n" +
            "        System.out.println(\"正在执行操作...\");\n" +
            "        // TODO: 实现具体操作逻辑\n" +
            "    }\n\n" +
            "    private static void showHelp() {\n" +
            "        System.out.println(\"\\n=== 帮助信息 ===\");\n" +
            "        System.out.println(\"这是一个控制台应用程序。\");\n" +
            "        System.out.println(\"您可以通过菜单选择不同的操作。\");\n" +
            "        System.out.println();\n" +
            "    }\n" +
            "}");
        files.add(mainClass);
        
        return files;
    }

    private List<AiCodeResponse.GeneratedFile> generateWebAppStructure(String projectName, String prompt) {
        return generateSpringBootStructure(projectName, prompt);
    }

    private List<AiCodeResponse.GeneratedFile> generateGeneralStructure(String projectName, String prompt) {
        List<AiCodeResponse.GeneratedFile> files = new ArrayList<>();
        
        AiCodeResponse.GeneratedFile readme = new AiCodeResponse.GeneratedFile();
        readme.setPath("/README.md");
        readme.setName("README.md");
        readme.setFileType("md");
        readme.setContent("# " + projectName + "\n\n" +
            "## 项目描述\n\n" +
            prompt + "\n\n" +
            "## 开始使用\n\n" +
            "### 环境要求\n\n" +
            "- JDK 11+\n" +
            "- Maven 3.6+\n\n" +
            "### 构建项目\n\n" +
            "```bash\n" +
            "mvn clean package\n" +
            "```\n\n" +
            "### 运行项目\n\n" +
            "```bash\n" +
            "java -jar target/" + projectName.toLowerCase().replace(" ", "-") + "-1.0.0.jar\n" +
            "```");
        files.add(readme);
        
        return files;
    }
}
