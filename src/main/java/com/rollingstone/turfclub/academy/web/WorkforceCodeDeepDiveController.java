package com.rollingstone.turfclub.academy.web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Read-only walkthrough of the checked-out Python Workforce source.
 * It reads local .py/.md files on each page request, never executes Python,
 * and does not expose .env files, caches, or arbitrary user-selected paths.
 */
@Controller
public class WorkforceCodeDeepDiveController {
    private static final int MAX_FILE_BYTES = 240_000;
    private static final int MAX_FILES_PER_GROUP = 75;
    private static final Set<String> EXTENSIONS = Set.of("py", "md", "txt");

    @Value("${academy.workforce-source-root:}")
    private String configuredSourceRoot;

    public record SourceFile(String path, String name, String language, String content, int lines, String id,
                             String explanation, String symbols) { }
    public record Layer(String id, String title, String description, List<SourceFile> files) { }
    public record Employee(String id, String name, String role, String domain,
                           String autonomy, String approval, String packageName,
                           List<SourceFile> files) { }

    private record EmployeeSpec(String id, String name, String role, String domain,
                                String autonomy, String approval, List<String> directoryCandidates) { }

    private static final List<EmployeeSpec> EMPLOYEES = List.of(
        new EmployeeSpec("nova", "Nova", "AI Raceday Steward's Aide", "Racing operations",
            "Trainer notices", "Scratching a runner", List.of("steward_aide", "raceday_steward", "racing_steward", "steward")),
        new EmployeeSpec("lena", "Lena", "AI Licensing Officer", "Racing participants",
            "Routine renewal reminders", "Urgent licensing notices", List.of("licensing", "licensing_officer", "licence_officer")),
        new EmployeeSpec("ava", "Ava", "AI Accounts Payable Clerk", "Accounts payable / procurement",
            "Clean matched invoices within policy limits; supplier queries", "High-value or exceptional invoices",
            List.of("ap_clerk", "accounts_payable", "payables_clerk", "ap")),
        new EmployeeSpec("theo", "Theo", "AI Treasury Reconciler", "Treasury / general ledger",
            "Unambiguous low-value matching and eligible bank fees", "Ambiguous or high-value matches",
            List.of("reconciler", "treasury_reconciler", "treasury")),
        new EmployeeSpec("iris", "Iris", "AI Membership Officer", "Membership / accounts receivable",
            "Renewal reminders", "Membership suspension",
            List.of("membership", "membership_officer")),
        new EmployeeSpec("felix", "Felix", "AI Events Coordinator", "Hospitality",
            "Internal event briefings", "Member-facing promotions",
            List.of("events", "events_coordinator", "event_coordinator")),
        new EmployeeSpec("rex", "Rex", "AI Stores Replenisher", "Inventory / procurement",
            "Policy-permitted small requisitions", "Larger replenishment proposals",
            List.of("replenisher", "stores_replenisher", "inventory_replenisher")),
        new EmployeeSpec("cleo", "Cleo", "AI Collections Officer", "Accounts receivable / treasury",
            "Reminders and second notices", "Final notices and account holds",
            List.of("collections_officer", "collections", "ar_collections"))
    );

    @GetMapping("/agentic-ai/workforce-code-deep-dive")
    public String show(Model model) {
        Path root = resolveSourceRoot();
        boolean present = Files.isDirectory(root.resolve("workforce").resolve("engine"));
        model.addAttribute("currentPath", "/agentic-ai/workforce-code-deep-dive");
        model.addAttribute("sourceAvailable", present);
        model.addAttribute("sourceRoot", root.toString());
        model.addAttribute("configuration", List.of(
            layer(root, "config", "Configuration and bootstrap",
                "Read the dependencies and environment-variable contract, then the Python entry points. No .env values are displayed.",
                List.of("requirements.txt", "workforce/config.py", "run.py", "wsgi.py", "scripts/keycloak_setup.py"))));

        List<Layer> shared = List.of(
            layerWithExtras(root, "foundation", "01 · Database and secure ERP connectors",
                "Persistence, service identities, HTTP API requests, tool definitions and message delivery. These are the lowest reusable building blocks.",
                List.of("workforce/db.py", "workforce/platform/keycloak.py", "workforce/platform/api.py",
                        "workforce/platform/tools.py", "workforce/platform/mailer.py"), root.resolve("workforce/platform")),
            layer(root, "contracts", "02 · Employee contract and governance types",
                "The shared employee interface defines facts, proposed actions, decisions and policy boundaries before any orchestration begins.",
                List.of("workforce/employees/base.py")),
            layerWithExtras(root, "engine", "03 · Durable orchestration engine",
                "Store, usage recording, execution, LangGraph, runner, scheduler and worker; order follows increasing orchestration responsibility.",
                List.of("workforce/engine/store.py", "workforce/engine/usage.py", "workforce/engine/executor.py",
                        "workforce/engine/graph.py", "workforce/engine/runner.py", "workforce/engine/scheduler.py",
                        "workforce/worker.py"), root.resolve("workforce/engine")),
            layerFromDirectory(root, "web", "04 · Flask application, authentication and routes",
                "The web surface composes the lower layers: OIDC PKCE, permission checks, employee pages, approvals, audit and usage.",
                root.resolve("workforce/app"), "workforce/app"),
            layerFromDirectory(root, "tests", "05 · Automated tests and validation",
                "Executable behavioral expectations for policy, LangGraph execution, identity and Flask behavior.",
                root.resolve("tests"), "tests")
        );
        model.addAttribute("shared", shared);

        List<Employee> employees = new ArrayList<>();
        for (EmployeeSpec spec : EMPLOYEES) {
            Path base = root.resolve("workforce/employees");
            Path dir = null;
            for (String name : spec.directoryCandidates) {
                if (Files.isDirectory(base.resolve(name))) { dir = base.resolve(name); break; }
            }
            // Newer employee names can vary; find by words only if exact aliases did not match.
            if (dir == null && Files.isDirectory(base)) {
                try (Stream<Path> s = Files.list(base)) {
                    dir = s.filter(Files::isDirectory)
                           .filter(p -> spec.directoryCandidates.stream().anyMatch(n ->
                                p.getFileName().toString().toLowerCase(Locale.ROOT).contains(n)))
                           .findFirst().orElse(null);
                } catch (IOException ignored) { /* Show a missing-source note in the view. */ }
            }
            String packageName = dir == null ? "Not found in local checkout" : dir.getFileName().toString();
            List<SourceFile> files = dir == null ? List.of() : readDirectory(root, dir);
            employees.add(new Employee(spec.id, spec.name, spec.role, spec.domain,
                    spec.autonomy, spec.approval, packageName, files));
        }
        model.addAttribute("employees", employees);
        model.addAttribute("totalFiles", shared.stream().mapToInt(x -> x.files.size()).sum()
                + employees.stream().mapToInt(x -> x.files.size()).sum()
                + 5);
        return "agentic-ai/workforce-code-deep-dive";
    }

    private Path resolveSourceRoot() {
        List<Path> candidates = new ArrayList<>();
        if (configuredSourceRoot != null && !configuredSourceRoot.isBlank()) {
            candidates.add(Paths.get(configuredSourceRoot.trim()));
        }
        Path cwd = Paths.get(System.getProperty("user.dir", ".")).toAbsolutePath();
        candidates.add(cwd.resolve("../turfclub-erp/workforce"));
        candidates.add(cwd.resolve("turfclub-erp/workforce"));
        candidates.add(Paths.get(System.getProperty("user.home", ""),
                "Development", "Turf_Club", "turfclub-erp", "workforce"));
        for (Path candidate : candidates) {
            Path normalized = candidate.toAbsolutePath().normalize();
            if (Files.isDirectory(normalized.resolve("workforce").resolve("engine"))) return normalized;
        }
        return candidates.get(0).toAbsolutePath().normalize();
    }

    private Layer layer(Path root, String id, String title, String description, List<String> paths) {
        List<SourceFile> list = new ArrayList<>();
        for (String path : paths) {
            SourceFile src = readFile(root, root.resolve(path));
            if (src != null) list.add(src);
        }
        return new Layer(id, title, description, List.copyOf(list));
    }

    private Layer layerWithExtras(Path root, String id, String title, String description, List<String> paths, Path dir) {
        List<SourceFile> ordered = new ArrayList<>(layer(root, id, title, description, paths).files());
        Set<String> included = new java.util.HashSet<>();
        for (SourceFile f : ordered) included.add(f.path());
        for (SourceFile f : readDirectory(root, dir)) {
            if (included.add(f.path())) ordered.add(f);
        }
        return new Layer(id, title, description, List.copyOf(ordered));
    }

    private Layer layerFromDirectory(Path root, String id, String title, String description, Path dir, String prefix) {
        List<SourceFile> files = readDirectory(root, dir);
        return new Layer(id, title, description, files);
    }

    private List<SourceFile> readDirectory(Path root, Path dir) {
        if (!Files.isDirectory(dir)) return List.of();
        try (Stream<Path> stream = Files.walk(dir, 5)) {
            List<Path> paths = stream.filter(Files::isRegularFile)
                    .filter(this::allowed)
                    .sorted(Comparator.comparing(p -> p.toString().replace('\\', '/')))
                    .limit(MAX_FILES_PER_GROUP).toList();
            List<SourceFile> files = new ArrayList<>();
            for (Path p : paths) {
                SourceFile f = readFile(root, p);
                if (f != null) files.add(f);
            }
            return List.copyOf(files);
        } catch (IOException ex) {
            return List.of();
        }
    }

    private boolean allowed(Path path) {
        String name = path.getFileName().toString();
        if (name.startsWith(".") || name.equals("__init__.py")) return false;
        String normalized = path.toString().replace('\\', '/');
        if (normalized.contains("/__pycache__/") || normalized.contains("/.venv/")
                || normalized.contains("/.git/")) return false;
        int dot = name.lastIndexOf('.');
        return dot > 0 && EXTENSIONS.contains(name.substring(dot + 1).toLowerCase(Locale.ROOT))
                && (!name.endsWith(".txt") || name.equals("requirements.txt"));
    }

    private String explanationFor(String path) {
        if (path.endsWith("requirements.txt")) return "Third-party Python dependencies and the versions used by the application.";
        if (path.endsWith("config.py")) return "Environment-driven runtime settings, per-employee overrides and the ERP service registry.";
        if (path.endsWith("run.py")) return "Development entry point and initialization of the workforce process.";
        if (path.endsWith("wsgi.py")) return "WSGI entry point for hosting the Flask application.";
        if (path.endsWith("keycloak_setup.py")) return "Provisioning of dedicated Keycloak clients and least-privilege roles.";
        if (path.endsWith("db.py")) return "Database connectivity, serialization and persistence primitives.";
        if (path.endsWith("platform/keycloak.py")) return "Acquisition and reuse of service-to-service access tokens.";
        if (path.endsWith("platform/api.py")) return "HTTP integration with secured ERP resource-server APIs.";
        if (path.endsWith("platform/tools.py")) return "Definition of model-callable read tools and their input schemas.";
        if (path.endsWith("platform/mailer.py")) return "Outbound correspondence delivery, separated from agent reasoning.";
        if (path.endsWith("employees/base.py")) return "Employee interface, domain facts, planned actions, execution context and policy decision types.";
        if (path.endsWith("engine/store.py")) return "Durable storage of runs, approvals, actions and checkpoints.";
        if (path.endsWith("engine/usage.py")) return "LLM token counts and model-cost accounting.";
        if (path.endsWith("engine/executor.py")) return "Controlled execution of tools and permitted ERP interactions.";
        if (path.endsWith("engine/graph.py")) return "LangGraph nodes, transitions, proposal handling and human interrupt/resume boundaries.";
        if (path.endsWith("engine/runner.py")) return "Per-run construction, lifecycle and restoration of stateful execution.";
        if (path.endsWith("engine/scheduler.py")) return "Timed work detection, watches, leadership, escalations and recurring runs.";
        if (path.endsWith("worker.py")) return "Standalone worker entry point when scheduling runs outside the web process.";
        if (path.endsWith("employee.py")) return "Business-domain employee definition: worklist, policies, tools and actions.";
        if (path.endsWith("tools.py")) return "Business-specific ERP lookup tools available to this employee.";
        if (path.endsWith("prompt.md")) return "Domain instructions supplied to the LLM; they do not override deterministic policies.";
        if (path.endsWith("routes.py")) return "Flask HTTP endpoint handlers, with authorization and model bindings.";
        if (path.endsWith("pkce.py")) return "OIDC Authorization Code and PKCE generation and callback validation.";
        if (path.endsWith("session.py")) return "Human login state and authenticated Flask session management.";
        if (path.startsWith("tests/")) return "Automated assertions covering security, policy and application behavior.";
        return "Python implementation module. Public classes and functions are summarized below.";
    }

    private String symbolsFor(String code) {
        List<String> result = new ArrayList<>();
        for (String line : code.split("\\R")) {
            String trimmed = line.stripLeading();
            if ((trimmed.startsWith("def ") || trimmed.startsWith("async def ") || trimmed.startsWith("class "))
                    && result.size() < 24) {
                int paren = trimmed.indexOf('(');
                int colon = trimmed.indexOf(':');
                int cut = paren > 0 ? paren : colon > 0 ? colon : trimmed.length();
                result.add(trimmed.substring(0, cut));
            }
        }
        return String.join(" · ", result);
    }

    private SourceFile readFile(Path root, Path path) {
        try {
            Path normalized = path.toAbsolutePath().normalize();
            if (!normalized.startsWith(root.toAbsolutePath().normalize()) || !allowed(normalized)
                    || !Files.isRegularFile(normalized) || Files.isSymbolicLink(normalized)
                    || Files.size(normalized) > MAX_FILE_BYTES) return null;
            String code = Files.readString(normalized, StandardCharsets.UTF_8);
            String relative = root.relativize(normalized).toString().replace('\\', '/');
            String id = "src-" + Integer.toUnsignedString(relative.hashCode(), 36);
            String lang = relative.endsWith(".md") ? "markdown" : "python";
            return new SourceFile(relative, normalized.getFileName().toString(), lang, code,
                    code.isEmpty() ? 0 : code.split("\\R", -1).length, id,
                    explanationFor(relative), symbolsFor(code));
        } catch (IOException ex) {
            return null;
        }
    }
}
