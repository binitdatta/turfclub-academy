package com.rollingstone.turfclub.academy.demo;

import java.util.Arrays;
import java.util.List;

/**
 * The building blocks of the two step-by-step demo guides (/demo-guide/turfbot and /demo-guide/workforce). Plain records, so the
 * scripts read like the README they come from and the Thymeleaf pages only lay them out.
 */
public final class DemoModel {

    private DemoModel() {
    }

    /**
     * One English question to type into TurfBot.
     *
     * @param no       the prompt number from chatbot/README_PROMPTS.md (also the progress key on the page)
     * @param text     what to type
     * @param tools    the tool chain TurfBot should call, in order ("search_parties", "get_party")
     * @param signInAs only for access checks: the user to sign in as (null = tcadmin)
     * @param expected what a correct answer looks like (null = just check the tools)
     */
    public record Prompt(int no, String text, List<String> tools, String signInAs, String expected) {

        public static Prompt of(int no, String text, String... tools) {
            return new Prompt(no, text, Arrays.asList(tools), null, null);
        }

        public static Prompt expect(int no, String text, String expected, String... tools) {
            return new Prompt(no, text, Arrays.asList(tools), null, expected);
        }

        public static Prompt as(int no, String user, String text, String expected) {
            return new Prompt(no, text, List.of(), user, expected);
        }

        public String key() {
            return "p" + no;
        }
    }

    /** A group of prompts: one ERP module, the cross-module plans, audit, access checks or robustness. */
    public record PromptSection(String id, String title, String icon, String moduleCode, String intro, List<Prompt> prompts) {
    }

    /** A demo user and what it may see or decide. */
    public record DemoUser(String username, String access) {
    }

    /**
     * One step of a guided demo.
     *
     * @param title     short imperative title
     * @param user      who to be signed in as for this step (null = unchanged)
     * @param linkLabel the button that opens the right screen (null = no button)
     * @param url       where that button goes
     * @param actions   what to click or type, in order
     * @param expect    what the audience should see
     * @param say       the talking point for the presenter (null = none)
     */
    public record Step(String title, String user, String linkLabel, String url, List<String> actions, List<String> expect,
                       String say) {
    }

    /** A chapter of the workforce demo, e.g. "Rex raises a requisition". */
    public record Act(String id, String title, String icon, String intro, List<Step> steps) {

        public String key(int stepIndex) {
            return id + "-" + (stepIndex + 1);
        }
    }

    /** A command to run in a terminal before the demo. */
    public record Command(String label, String command, String expect) {
    }
}
