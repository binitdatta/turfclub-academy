package com.rollingstone.turfclub.academy.demo;

import java.util.List;

import com.rollingstone.turfclub.academy.demo.DemoModel.Act;
import com.rollingstone.turfclub.academy.demo.DemoModel.Command;
import com.rollingstone.turfclub.academy.demo.DemoModel.DemoUser;
import com.rollingstone.turfclub.academy.demo.DemoModel.Step;

/**
 * The AI Workforce demo script (workforce/, Stage 10): Rex the AI Stores Replenisher and Cleo the AI Collections
 * Officer, from "meet the employees" through a human-in-the-loop approval, the proof in the ERP, the guardrails and
 * the audit / cost trail. Links are built from turfclub.* URLs, so the script follows the environment.
 */
public final class WorkforceDemoScript {

    private WorkforceDemoScript() {
    }

    /** Where each screen lives. */
    public record Links(String workforce, String portal, String procurement, String inventory) {
    }

    public static final List<DemoUser> USERS = List.of(
        new DemoUser("buyer", "Decides Rex's requisitions (PROCUREMENT_MANAGE); sees only Rex"),
        new DemoUser("accountant", "Decides Cleo's final notices and account holds (AR_MANAGE); sees only Cleo"),
        new DemoUser("storekeeper", "Watches Rex's work (INVENTORY_MANAGE) - may not run him or decide"),
        new DemoUser("auditor", "Sees every run, letter and cost (TC_AUDITOR) - decides nothing"),
        new DemoUser("tcadmin", "Switches AI employees on / off, decides anything (escalations), sees usage & cost"));

    public static List<Command> setup() {
        return List.of(
            new Command("Start everything (from turfclub-erp)", "bash scripts/run-all.sh",
                        "  :8101 ... :8114 -> 200, :8120 -> 200, started workforce ... :8121 -> 200"),
            new Command("Smoke test the workforce (writes nothing)", "bash scripts/smoke-test-workforce.sh",
                        "passed 20, failed 0"));
    }

    public static List<Act> acts(Links l) {
        String wf = l.workforce();
        return List.of(
            new Act("meet", "Meet the AI employees", "bi-people",
                "Two digital employees, each with its own Keycloak login, one write permission, a schedule and a manager "
                    + "who approves what matters.",
                List.of(
                    new Step("Open the public landing page", null, "Open the AI Workforce", wf + "/",
                        List.of("Scroll through Overview, AI employees, How a run works and Human in the loop."),
                        List.of("Rex - AI Stores Replenisher and Cleo - AI Collections Officer, each with service account, "
                                    + "schedule, Keycloak roles and autonomy policy.",
                                "13 read tools, 1 write role each, 24/7 schedules and watches."),
                        "TurfBot answers when someone asks. These two start work on their own - on a schedule or when "
                            + "something changes in the ERP - and ask a person before anything that matters."),
                    new Step("Show the roster as an administrator", "tcadmin", "AI employees", wf + "/employees",
                        List.of("Sign in with Keycloak as tcadmin.", "Open AI employees."),
                        List.of("Both cards: On duty, service account ai-replenisher / ai-collections with SVC_READ plus "
                                    + "exactly one write role (SVC_REQUISITION_CREATE / SVC_ACCOUNT_HOLD).",
                                "Next scheduled run, the 15-minute stock watch, the approver role and the policy settings "
                                    + "($750 auto-approval limit, 14-day contact interval ...)."),
                        "Least privilege: Rex can only create requisitions and Cleo can only place an account hold. "
                            + "The ERP itself refuses anything else with HTTP 403."),
                    new Step("Open a job description", "tcadmin", "Cleo's page", wf + "/employees/collections",
                        List.of("Scroll to Read tools and Job description (system prompt)."),
                        List.of("The read tools Claude is allowed to use, plus submit_proposal.",
                                "The plain-English job description Claude works from."),
                        "There are no write tools. Claude investigates and proposes; code checks the proposal and "
                            + "carries it out."))),

            new Act("rex", "Rex raises a requisition", "bi-box-seam",
                "Rex finds stock that is running out, sizes the order for the racedays ahead, and - because it is over "
                    + "the limit - asks a buyer first.",
                List.of(
                    new Step("Sign in as the buyer and run Rex", "buyer", "AI employees", wf + "/employees",
                        List.of("Sign out, sign in as buyer.", "Press Run now on Rex."),
                        List.of("Only Rex is listed - the buyer has no AR role, so Cleo is hidden.",
                                "The run page opens and refreshes itself while Rex works (10-30 seconds)."),
                        "Run now is for the demo. In production Rex runs at 06:30 every day and checks stock every "
                            + "15 minutes."),
                    new Step("Walk through the run timeline", "buyer", null, null,
                        List.of("Read the Timeline from top to bottom.", "Scroll to Lookups (the data Claude saw)."),
                        List.of("prepare: 'N item(s) need ordering (est. $... at standard cost); M more are below reorder "
                                    + "point but already covered' - built by code, no AI.",
                                "Claude round 1: upcoming_race_meetings, upcoming_club_events, price_history ... "
                                    + "Claude round 2: submit_proposal.",
                                "Policy: 0 automatic, 1 for approval - the estimated total is above the $750 limit.",
                                "Waiting for 1 approval by a Buyer - the run is paused (checkpointed in MySQL)."),
                        "Items already on an open requisition or purchase order are skipped by code, so Rex never orders "
                            + "twice. Nothing to do means no Claude call and no cost."),
                    new Step("Review the proposal in the inbox", "buyer", "Inbox", wf + "/inbox",
                        List.of("Open Inbox (it shows a badge) and click the requisition."),
                        List.of("Rex's summary in plain English: e.g. bourbon and gin +30% for the raceday and the "
                                    + "Members' Luncheon, needed by the day before.",
                                "Why a person must decide: the amber reason box.",
                                "The proposal table: ERP net suggestion vs Rex's quantity, unit cost vs standard cost, "
                                    + "and a reason on every line.",
                                "Evidence on the right: every lookup with its arguments and a link to the raw data."),
                        "This is the human in the loop: the buyer sees exactly what the AI saw and why it decided, "
                            + "before anything reaches the ERP."),
                    new Step("Change a quantity and approve", "buyer", null, null,
                        List.of("Lower one quantity (e.g. the gin).", "Add a comment.", "Press Approve."),
                        List.of("Decision: Approved by Bianca Buyer, with the change recorded.",
                                "Outcome: Done - REQ-2026-0000nn (SUBMITTED), acted as service-account-ai-replenisher."),
                        "The approver's edits are kept next to what the AI proposed - the original proposal can never "
                            + "be changed (database trigger)."))),

            new Act("erp", "The proof in the ERP", "bi-cart-check",
                "What Rex did is an ordinary requisition in the procurement module - with the AI as its author.",
                List.of(
                    new Step("Find Rex's requisition", "buyer", "Purchase requisitions", l.procurement() + "/requisitions",
                        List.of("Open Purchasing > Requisitions."),
                        List.of("The newest row: SUBMITTED, requester AI Stores Replenisher (digital worker), raised by "
                                    + "service-account-ai-replenisher.",
                                "Every row below it was raised by a person (storekeeper)."),
                        null),
                    new Step("Open it and read the audit footer", "buyer", null, null,
                        List.of("Click the requisition number."),
                        List.of("The lines and quantities the buyer approved, needed-by date before the raceday.",
                                "Footer: Created ... by service-account-ai-replenisher."),
                        "The ERP's own audit trail names the AI as the author - not a person, and not a shared account."),
                    new Step("Approve it and order it - as a person", "buyer", null, null,
                        List.of("Press Approve, then raise the purchase order from Purchase Orders as usual."),
                        List.of("The approval and the purchase order are recorded as buyer."),
                        "Rex may request stock; he can never order it. Ordering stays with a person."),
                    new Step("Show that Rex does not repeat himself", "buyer", "AI employees", wf + "/employees",
                        List.of("Press Run now on Rex again."),
                        List.of("Run status Nothing To Do within a second; Claude rounds 0, cost $0.0000."),
                        "Those items are now covered by an open requisition, so there is nothing to do - and nothing "
                            + "to pay for."))),

            new Act("cleo", "Cleo chases overdue accounts", "bi-cash-coin",
                "Cleo writes personal letters from each customer's real history; friendly ones go out on their own, final "
                    + "notices and account holds wait for an AR manager.",
                List.of(
                    new Step("Sign in as the accountant and run Cleo", "accountant", "AI employees", wf + "/employees",
                        List.of("Sign out, sign in as accountant.", "Press Run now on Cleo."),
                        List.of("Only Cleo is listed for the accountant.",
                                "Timeline: prepare lists the customers due a letter; Claude looks up membership, "
                                    + "payment history, prize money; Policy shows automatic letters and approvals."),
                        "The stage of each letter is fixed by code from the days overdue: up to 30 days a reminder, "
                            + "31-60 a second notice, over 60 a final notice."),
                    new Step("Read a letter Cleo sent on her own", "accountant", "Activity & audit", wf + "/activity",
                        List.of("Under Letters sent, open a Payment reminder or Second notice."),
                        List.of("A personal opening paragraph written by Claude.",
                                "The statement of invoices, due dates and total - rendered by code from the ERP.",
                                "'This letter was prepared by the club's AI Collections Officer.'"),
                        "Claude writes the words; the amounts always come from the ERP. A letter that quotes any other "
                            + "amount is held for a person."),
                    new Step("Approve a final notice - with an edit", "accountant", "Inbox", wf + "/inbox",
                        List.of("Open the Final notice approval.", "Edit a sentence of the letter.", "Press Approve."),
                        List.of("Outcome Done; the sent letter ends 'approved by Arjun Accounts'."),
                        null),
                    new Step("Decide an account hold", "accountant", "Inbox", wf + "/inbox",
                        List.of("Open the Account hold approval (if the seed produced one).",
                                "Read the policy reason and the AI's view, then Approve - or Reject with a reason."),
                        List.of("Approved: outcome 'Party nn BLOCKED', acted as service-account-ai-collections.",
                                "Rejected: recorded with your reason; nothing is written to the ERP."),
                        "An account hold is never automatic - it always waits for an AR manager."),
                    new Step("Check the hold in the party register", "tcadmin", "Parties", l.portal() + "/parties",
                        List.of("Sign in to the portal as tcadmin (or coreadmin) and search the customer."),
                        List.of("Status BLOCKED, last changed by service-account-ai-collections."),
                        null),
                    new Step("Show the contact interval", "accountant", "AI employees", wf + "/employees",
                        List.of("Press Run now on Cleo again."),
                        List.of("Nothing To Do - every customer she just wrote to is left alone for 14 days."),
                        null))),

            new Act("guardrails", "Guardrails and roles", "bi-shield-lock",
                "Who may see, run and decide what - enforced by Keycloak roles in the app and by the ERP itself.",
                List.of(
                    new Step("A watcher who cannot act", "storekeeper", "AI employees", wf + "/employees",
                        List.of("Sign in as storekeeper and open a Rex run and a Rex approval."),
                        List.of("Rex's runs are visible; there is no Run now button and no Approve button."),
                        null),
                    new Step("An auditor who sees everything and decides nothing", "auditor", "Inbox", wf + "/inbox",
                        List.of("Sign in as auditor and open any pending approval."),
                        List.of("Every employee, run and letter is visible; the page says only the named role can decide."),
                        null),
                    new Step("Switch an AI employee off", "tcadmin", "AI employees", wf + "/employees",
                        List.of("Sign in as tcadmin and press Switch off on Cleo.", "Then Switch on again."),
                        List.of("The card shows Switched off; no scheduled or watch run starts until it is switched on.",
                                "Both changes are listed under Activity & audit > What people did."),
                        null),
                    new Step("Prove least privilege at the API", null, null, null,
                        List.of("Run bash scripts/smoke-test-workforce.sh from turfclub-erp."),
                        List.of("PASS POST requisition as ai-collections -> 403 and PASS POST party status as "
                                    + "ai-replenisher -> 403."),
                        "Even if the AI tried, the ERP would refuse it: each service account holds one write role."))),

            new Act("audit", "Audit, cost and 24/7", "bi-graph-up",
                "Everything the AI looked at, decided and changed is recorded - and costed.",
                List.of(
                    new Step("Open a completed run", "tcadmin", "Activity & audit", wf + "/activity",
                        List.of("Open Rex's first run."),
                        List.of("Timeline, approvals, actions on the ERP, every lookup with its data, the worklist Claude "
                                    + "was given, Claude's proposal, and each Messages API call with tokens, cache, "
                                    + "latency, cost and request id."),
                        "These tables are append-only: database triggers refuse any change or delete."),
                    new Step("Show usage and cost", "tcadmin", "Usage & cost", wf + "/usage",
                        List.of("Switch between 1d / 7d / 30d.", "Download the Excel export."),
                        List.of("Cost, runs, actions done and % without a person, estimated time saved, approvals "
                                    + "(rejected / expired / escalated), prompt-cache hit rate, by employee / day / tool."),
                        "A typical run costs a few cents; nothing-to-do runs cost nothing."),
                    new Step("Explain the 24/7 behaviour", null, null, null,
                        List.of("Point at the schedule on each AI employee card."),
                        List.of("Rex: 06:30 daily plus a stock watch every 15 minutes. Cleo: 09:05 on weekdays.",
                                "Approvals nobody picks up are escalated to TC_ADMIN, then expire - the AI does not act.",
                                "A run waiting for approval survives restarts; the decision resumes it."),
                        "In production the scheduler runs as its own worker process: python -m workforce.worker."))));
    }

    public static int stepCount(List<Act> acts) {
        return acts.stream().mapToInt(a -> a.steps().size()).sum();
    }
}
