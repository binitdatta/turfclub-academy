package com.rollingstone.turfclub.academy.web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Audience-facing, read-only explorer of the checked-out TurfBot Python application. */
@Controller
public class TurfBotCodeDeepDiveController {
    private static final int MAX_BYTES = 240_000;
    private static final Set<String> SAFE_EXTENSIONS = Set.of(".py", ".txt", ".md", ".html", ".js");

    @Value("${academy.chatbot-source-root:}")
    private String sourceRootOverride;

    public record SourceFile(String path, String description, String language, String content, int lines) { }
    public record Chapter(String id, String order, String title, String introduction, List<SourceFile> files) { }
    public record LessonFile(String relative, String explanation) { }

    @GetMapping("/agentic-ai/turfbot-code-deep-dive")
    public String show(Model model) {
        Path root = locate();
        model.addAttribute("currentPath", "/agentic-ai/turfbot-code-deep-dive");
        model.addAttribute("sourceAvailable", Files.isRegularFile(root.resolve("turfbot/agent/graph.py")));
        model.addAttribute("sourceRoot", root.toString());
        List<Chapter> chapters = List.of(
            chapter(root, "configuration", "01", "Configuration and bootstrapping",
                "Trace dependency declarations, the typed configuration model, the 14 ERP endpoint registry, Flask application factory, blueprint registration, and WSGI entry points.",
                f("requirements.txt", "The Python dependencies used by Flask, LangGraph, Anthropic, HTTP clients and MySQL."),
                f("turfbot/config.py", "Environment-backed Config dataclass, model and security settings, cost constants, and module URL registry."),
                f("run.py", "Local application entry point that starts the Flask application."),
                f("wsgi.py", "WSGI application entry point for managed hosting."),
                f("turfbot/__init__.py", "Flask application factory: sessions, cookies, blueprints, health endpoint and error handlers.")),
            chapter(root, "persistence", "02", "Database and persistence foundation",
                "Start with connection management. The chatbot database is separate from the ERP's domain schemas; it records conversations, messages, tool calls, and model consumption.",
                f("turfbot/db.py", "PyMySQL connectivity, transaction scope and database access helpers."),
                f("turfbot/chat/store.py", "Conversation and message repository, ownership lookup, persistent tool-call and usage recorder, history loading.")),
            chapter(root, "identity", "03", "OIDC identity and PKCE session security",
                "Browser authentication uses Keycloak OAuth2 Authorization Code + PKCE and server-held user identity. Identity verification and role extraction must precede access to the assistant.",
                f("turfbot/auth/pkce.py", "S256 code verifier/challenge, signed state and nonce helpers."),
                f("turfbot/auth/session.py", "Authenticated browser session, current-user and role helpers."),
                f("turfbot/integration/keycloak.py", "OIDC discovery, JWKS signature verification, nonce checking and service-account token acquisition."),
                f("turfbot/auth/routes.py", "Login redirect, callback, ID-token verification, and logout routes.")),
            chapter(root, "erp", "04", "Secure ERP API integration",
                "The model is not permitted to call ERP APIs directly. The integration layer obtains a service token and makes authenticated HTTP requests through one shared client.",
                f("turfbot/integration/__init__.py", "Integration construction and Flask application wiring."),
                f("turfbot/integration/api.py", "Shared read-only ERP HTTP client, Bearer tokens, request IDs, and readable failure behavior.")),
            chapter(root, "tools", "05", "Role-filtered agent tools",
                "Before LangGraph can call a tool, the system declares its JSON schema, supported ERP module and required roles. All tool execution flows through an explicit authorization and result-shaping boundary.",
                f("turfbot/agent/tools.py", "Tool registry and business-domain lookup functions across the ERP; role-based tool filtering."),
                f("turfbot/agent/executor.py", "Validation, per-call authorization, ERP invocation, result truncation, and execution telemetry.")),
            chapter(root, "reasoning", "06", "LangGraph orchestration and Anthropic reasoning",
                "The LangGraph agent loop streams model output, executes eligible tool calls, feeds results back to the model, and stops within configured tool-round limits.",
                f("turfbot/agent/prompts.py", "Stable system instructions, trusted context, and behavioral limitations."),
                f("turfbot/agent/usage.py", "Input, output, cached token accounting and cost estimation."),
                f("turfbot/agent/graph.py", "AgentState, Anthropic tool schemas, graph edges, streaming events, tool execution, and final answer.")),
            chapter(root, "chat", "07", "Conversation APIs and streaming browser experience",
                "Flask endpoints bind authenticated conversations to users, construct model runs, return Server-Sent Events, and save both the user question and agent result.",
                f("turfbot/chat/errors.py", "Application-facing error classification and failure messages."),
                f("turfbot/chat/export.py", "Spreadsheet export of stored tool results and evidence."),
                f("turfbot/chat/routes.py", "Authenticated chat and history APIs, SSE token streaming, conversation archive, and tool-result exports."),
                f("turfbot/home/routes.py", "Landing and application navigation routes.")),
            chapter(root, "operations", "08", "Administration, observability, and user interface",
                "Production-grade adoption also depends on accountability: tool usage, cost, failure diagnostics, transcript evidence, and a usable browser experience.",
                f("turfbot/admin/routes.py", "Administrative usage views, rollups by model/user/day, and Excel exports."),
                f("turfbot/templates/base.html", "Shared Flask Jinja layout; separate from the Academy's Thymeleaf navbar."),
                f("turfbot/templates/landing.html", "TurfBot landing experience and architecture overview."),
                f("turfbot/templates/chat.html", "Chat interface structure."),
                f("turfbot/templates/usage.html", "Usage and cost dashboard view."),
                f("turfbot/static/chat.js", "Browser chat, Server-Sent Events and interactive tool display.")),
            chapter(root, "verification", "09", "Automated verification",
                "The tests exercise the Flask surface, PKCE state handling, tool policy, graph behavior and usage accounting without requiring live model responses for every assertion.",
                f("tests/conftest.py", "Reusable test fixtures and controlled app configuration."),
                f("tests/fake_anthropic.py", "Deterministic model substitute for agent execution tests."),
                f("tests/test_app.py", "Flask application and route tests."),
                f("tests/test_pkce.py", "Authorization and state integrity tests."),
                f("tests/test_tools.py", "Tool execution/role filtering tests."),
                f("tests/test_graph.py", "LangGraph turn/tool loop tests."),
                f("tests/test_usage.py", "Token and cost accounting tests."))
        );
        model.addAttribute("chapters", chapters);
        model.addAttribute("fileCount", chapters.stream().mapToInt(c -> c.files().size()).sum());
        return "agentic-ai/turfbot-code-deep-dive";
    }

    private static LessonFile f(String path, String explanation) { return new LessonFile(path, explanation); }

    private Chapter chapter(Path root, String id, String order, String title, String intro, LessonFile... candidates) {
        List<SourceFile> files = new ArrayList<>();
        for (LessonFile f : candidates) {
            SourceFile source = read(root, f);
            if (source != null) files.add(source);
        }
        return new Chapter(id, order, title, intro, List.copyOf(files));
    }

    private Path locate() {
        Path cwd = Paths.get(System.getProperty("user.dir", ".")).toAbsolutePath();
        List<Path> paths = new ArrayList<>();
        if (sourceRootOverride != null && !sourceRootOverride.isBlank()) {
            paths.add(Paths.get(sourceRootOverride.trim()));
        }
        paths.add(cwd.resolve("../turfclub-erp/chatbot"));
        paths.add(cwd.resolve("turfclub-erp/chatbot"));
        paths.add(Paths.get(System.getProperty("user.home", ""), "Development", "Turf_Club", "turfclub-erp", "chatbot"));
        for (Path candidate : paths) {
            Path p = candidate.toAbsolutePath().normalize();
            if (Files.isRegularFile(p.resolve("turfbot/agent/graph.py"))) return p;
        }
        return paths.get(0).toAbsolutePath().normalize();
    }

    private SourceFile read(Path root, LessonFile file) {
        try {
            // Only explicit, hardcoded relative paths are read. No user-controlled file paths.
            Path relative = Paths.get(file.relative());
            Path normalizedRoot = root.toAbsolutePath().normalize();
            Path target = normalizedRoot.resolve(relative).normalize();
            if (!target.startsWith(normalizedRoot) || Files.isSymbolicLink(target)
                    || !Files.isRegularFile(target, LinkOption.NOFOLLOW_LINKS)) return null;
            String name = target.getFileName().toString();
            if (name.startsWith(".") || name.contains(".env") || name.endsWith(".key") || name.endsWith(".pem")
                    || SAFE_EXTENSIONS.stream().noneMatch(name::endsWith)
                    || Files.size(target) > MAX_BYTES) return null;
            // Reject symlinks in any ancestor between source root and file.
            Path cursor = normalizedRoot;
            for (Path part : relative) {
                cursor = cursor.resolve(part);
                if (Files.isSymbolicLink(cursor)) return null;
            }
            String content = Files.readString(target, StandardCharsets.UTF_8);
            String lang = name.endsWith(".html") ? "html" : name.endsWith(".js") ? "javascript"
                    : name.endsWith(".py") ? "python" : "text";
            return new SourceFile(file.relative(), file.explanation(), lang, content,
                    content.isEmpty() ? 0 : content.split("\\R", -1).length);
        } catch (IOException | SecurityException e) {
            return null;
        }
    }
}
