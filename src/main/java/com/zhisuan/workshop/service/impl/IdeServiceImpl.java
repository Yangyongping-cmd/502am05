package com.zhisuan.workshop.service.impl;

import com.zhisuan.workshop.entity.Project;
import com.zhisuan.workshop.entity.ProjectFile;
import com.zhisuan.workshop.repository.ProjectFileRepository;
import com.zhisuan.workshop.service.IdeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class IdeServiceImpl implements IdeService {

    @Autowired
    private ProjectFileRepository projectFileRepository;

    @Override
    public List<ProjectFile> getProjectFiles(Project project) {
        return projectFileRepository.findByProject(project);
    }

    @Override
    public List<ProjectFile> getProjectFilesByParent(Project project, Long parentId) {
        return projectFileRepository.findByProjectAndParentId(project, parentId);
    }

    @Override
    @Transactional
    public ProjectFile createFile(Project project, String path, String name, String content, boolean isDirectory, Long parentId) {
        ProjectFile file = new ProjectFile();
        file.setProject(project);
        file.setPath(path);
        file.setName(name);
        file.setContent(content);
        file.setDirectory(isDirectory);
        file.setParentId(parentId);
        
        if (!isDirectory && name.contains(".")) {
            String extension = name.substring(name.lastIndexOf(".") + 1);
            file.setFileType(extension.toLowerCase());
        }
        
        return projectFileRepository.save(file);
    }

    @Override
    @Transactional
    public ProjectFile updateFile(Long fileId, String content) {
        Optional<ProjectFile> fileOpt = projectFileRepository.findById(fileId);
        if (fileOpt.isPresent()) {
            ProjectFile file = fileOpt.get();
            file.setContent(content);
            return projectFileRepository.save(file);
        }
        return null;
    }

    @Override
    @Transactional
    public void deleteFile(Long fileId) {
        Optional<ProjectFile> fileOpt = projectFileRepository.findById(fileId);
        if (fileOpt.isPresent()) {
            ProjectFile file = fileOpt.get();
            if (file.isDirectory()) {
                deleteDirectoryRecursively(file);
            } else {
                projectFileRepository.delete(file);
            }
        }
    }

    private void deleteDirectoryRecursively(ProjectFile directory) {
        List<ProjectFile> children = projectFileRepository.findByProjectAndParentId(directory.getProject(), directory.getId());
        for (ProjectFile child : children) {
            if (child.isDirectory()) {
                deleteDirectoryRecursively(child);
            } else {
                projectFileRepository.delete(child);
            }
        }
        projectFileRepository.delete(directory);
    }

    @Override
    public ProjectFile getFileByPath(Project project, String path) {
        return projectFileRepository.findByProjectAndPath(project, path).orElse(null);
    }

    @Override
    @Transactional
    public ProjectFile copyFile(Long fileId, String newPath) {
        Optional<ProjectFile> fileOpt = projectFileRepository.findById(fileId);
        if (fileOpt.isPresent()) {
            ProjectFile original = fileOpt.get();
            ProjectFile copy = new ProjectFile();
            copy.setProject(original.getProject());
            copy.setPath(newPath);
            copy.setName(original.getName());
            copy.setContent(original.getContent());
            copy.setDirectory(original.isDirectory());
            copy.setFileType(original.getFileType());
            return projectFileRepository.save(copy);
        }
        return null;
    }

    @Override
    @Transactional
    public ProjectFile moveFile(Long fileId, Long newParentId) {
        Optional<ProjectFile> fileOpt = projectFileRepository.findById(fileId);
        if (fileOpt.isPresent()) {
            ProjectFile file = fileOpt.get();
            file.setParentId(newParentId);
            return projectFileRepository.save(file);
        }
        return null;
    }

    @Override
    @Transactional
    public void createTemplateFiles(Project project, String templateType) {
        switch (templateType.toLowerCase()) {
            case "spring-boot":
                createSpringBootTemplate(project);
                break;
            case "java-servlet":
                createJavaServletTemplate(project);
                break;
            case "maven":
                createMavenTemplate(project);
                break;
            case "console":
                createConsoleTemplate(project);
                break;
            default:
                createDefaultTemplate(project);
        }
    }

    private void createSpringBootTemplate(Project project) {
        String pomContent = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<project xmlns=\"http://maven.apache.org/POM/4.0.0\"\n" +
                "         xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"\n" +
                "         xsi:schemaLocation=\"http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd\">\n" +
                "    <modelVersion>4.0.0</modelVersion>\n" +
                "\n" +
                "    <parent>\n" +
                "        <groupId>org.springframework.boot</groupId>\n" +
                "        <artifactId>spring-boot-starter-parent</artifactId>\n" +
                "        <version>2.7.18</version>\n" +
                "        <relativePath/>\n" +
                "    </parent>\n" +
                "\n" +
                "    <groupId>com.example</groupId>\n" +
                "    <artifactId>" + project.getName().toLowerCase().replace(" ", "-") + "</artifactId>\n" +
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
                "    </dependencies>\n" +
                "\n" +
                "    <build>\n" +
                "        <plugins>\n" +
                "            <plugin>\n" +
                "                <groupId>org.springframework.boot</groupId>\n" +
                "                <artifactId>spring-boot-maven-plugin</artifactId>\n" +
                "            </plugin>\n" +
                "        </plugins>\n" +
                "    </build>\n" +
                "</project>";
        
        String applicationClass = "package com.example;\n\n" +
                "import org.springframework.boot.SpringApplication;\n" +
                "import org.springframework.boot.autoconfigure.SpringBootApplication;\n" +
                "\n" +
                "@SpringBootApplication\n" +
                "public class Application {\n" +
                "\n" +
                "    public static void main(String[] args) {\n" +
                "        SpringApplication.run(Application.class, args);\n" +
                "    }\n" +
                "}";
        
        String helloController = "package com.example.controller;\n\n" +
                "import org.springframework.web.bind.annotation.GetMapping;\n" +
                "import org.springframework.web.bind.annotation.RestController;\n" +
                "\n" +
                "@RestController\n" +
                "public class HelloController {\n" +
                "\n" +
                "    @GetMapping(\"/\")\n" +
                "    public String hello() {\n" +
                "        return \"Hello, " + project.getName() + "!\";\n" +
                "    }\n" +
                "}";
        
        String applicationYml = "server:\n" +
                "  port: 8080\n";

        createFile(project, "/pom.xml", "pom.xml", pomContent, false, null);
        createFile(project, "/src/main/java/com/example/Application.java", "Application.java", applicationClass, false, null);
        createFile(project, "/src/main/java/com/example/controller/HelloController.java", "HelloController.java", helloController, false, null);
        createFile(project, "/src/main/resources/application.yml", "application.yml", applicationYml, false, null);
    }

    private void createJavaServletTemplate(Project project) {
        String webXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<web-app xmlns=\"http://xmlns.jcp.org/xml/ns/javaee\"\n" +
                "         xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"\n" +
                "         xsi:schemaLocation=\"http://xmlns.jcp.org/xml/ns/javaee\n" +
                "         http://xmlns.jcp.org/xml/ns/javaee/web-app_4_0.xsd\"\n" +
                "         version=\"4.0\">\n" +
                "    <display-name>" + project.getName() + "</display-name>\n" +
                "</web-app>";
        
        String helloServlet = "package com.example;\n\n" +
                "import javax.servlet.annotation.WebServlet;\n" +
                "import javax.servlet.http.HttpServlet;\n" +
                "import javax.servlet.http.HttpServletRequest;\n" +
                "import javax.servlet.http.HttpServletResponse;\n" +
                "import java.io.IOException;\n\n" +
                "@WebServlet(\"/hello\")\n" +
                "public class HelloServlet extends HttpServlet {\n" +
                "\n" +
                "    @Override\n" +
                "    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {\n" +
                "        response.setContentType(\"text/html\");\n" +
                "        response.getWriter().write(\"<h1>Hello, " + project.getName() + "!</h1>\");\n" +
                "    }\n" +
                "}";

        createFile(project, "/WEB-INF/web.xml", "web.xml", webXml, false, null);
        createFile(project, "/src/com/example/HelloServlet.java", "HelloServlet.java", helloServlet, false, null);
    }

    private void createMavenTemplate(Project project) {
        String pomContent = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<project xmlns=\"http://maven.apache.org/POM/4.0.0\"\n" +
                "         xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"\n" +
                "         xsi:schemaLocation=\"http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd\">\n" +
                "    <modelVersion>4.0.0</modelVersion>\n" +
                "\n" +
                "    <groupId>com.example</groupId>\n" +
                "    <artifactId>" + project.getName().toLowerCase().replace(" ", "-") + "</artifactId>\n" +
                "    <version>1.0.0</version>\n" +
                "\n" +
                "    <properties>\n" +
                "        <maven.compiler.source>11</maven.compiler.source>\n" +
                "        <maven.compiler.target>11</maven.compiler.target>\n" +
                "        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>\n" +
                "    </properties>\n" +
                "</project>";
        
        String mainClass = "package com.example;\n\n" +
                "public class Main {\n" +
                "\n" +
                "    public static void main(String[] args) {\n" +
                "        System.out.println(\"Hello, " + project.getName() + "!\");\n" +
                "    }\n" +
                "}";

        createFile(project, "/pom.xml", "pom.xml", pomContent, false, null);
        createFile(project, "/src/main/java/com/example/Main.java", "Main.java", mainClass, false, null);
    }

    private void createConsoleTemplate(Project project) {
        String mainClass = "public class Main {\n\n" +
                "    public static void main(String[] args) {\n" +
                "        System.out.println(\"Hello, " + project.getName() + "!\");\n" +
                "    }\n" +
                "}";

        createFile(project, "/Main.java", "Main.java", mainClass, false, null);
    }

    private void createDefaultTemplate(Project project) {
        String readme = "# " + project.getName() + "\n\n" +
                (project.getDescription() != null ? project.getDescription() + "\n\n" : "") +
                "## 开始使用\n\n" +
                "这是一个在智算工坊创建的新项目。";
        
        createFile(project, "/README.md", "README.md", readme, false, null);
    }
}
