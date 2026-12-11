package com.vaadin.testing.unified.internal.console;

import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * A person and an AI Agent pairing on one Replay (ADR 0026, #905): who drives, and the conversation the endpoint
 * keeps of both sides. Thread-safe: the endpoint's threads add to it while the test thread reads the Driver.
 * <ul>
 * <li>The {@linkplain #driver() Driver} is {@link Side#PERSON} or {@link Side#AGENT}. Commands that act on the test
 * ({@link #ACTS}) are taken from the Driver only; only the person changes it.</li>
 * <li>The conversation holds every command with its answer and sender, every note, every change of Driver and every
 * time the page was used by hand while held, in order.</li>
 * <li>Each answer to the AI Agent carries what the person said or did since its last one ({@code fromPerson}).</li>
 * </ul>
 */
public final class Pairing {

    /** Who sent a command. */
    public enum Side {
        PERSON, AGENT;

        public String word() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }

        static Side of(String word) {
            return switch (word == null ? "" : word.strip().toLowerCase(java.util.Locale.ROOT)) {
                case "person" -> PERSON;
                case "agent" -> AGENT;
                default -> throw new IllegalArgumentException(
                        "vaadin.testing.replay.driver: expected person or agent, got " + word);
            };
        }
    }

    /**
     * The person's commands from the served report's live panel (#1068), which the Review Server sends with
     * {@code X-Replay-From: report}: every one is kept, reads included, since the console page has no line of its own
     * for them.
     */
    public static final String VIA_REPORT = "report";

    /** The commands that act on the test: only the Driver's are taken. */
    public static final Set<String> ACTS = Set.of("step", "run", "simulate", "bypass", "finish", "run-to", "resume",
            "take-over");

    /** What a conversation entry is. */
    public enum Kind {
        /** A command, with its answer. */
        COMMAND,
        /** A note to the other side. */
        NOTE,
        /** A change of Driver. */
        DRIVER,
        /** The page was used by hand while held. */
        HANDS;

        public String word() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /**
     * One line of the conversation.
     *
     * @param number its place, from 1
     * @param from who sent or did it
     * @param text the command, the note, {@code agent} or {@code person} for a change of Driver, or the step before
     *        which the page was used by hand
     * @param answer the command's answer, JSON; null for anything else
     * @param via where the person sent a command from, when not from the console page: {@value #VIA_REPORT}, the
     *        served report's live panel (#1068); null otherwise
     */
    public record Entry(int number, Instant at, Side from, Kind kind, String text, String answer, String via) {

        public Entry(int number, Instant at, Side from, Kind kind, String text, String answer) {
            this(number, at, from, kind, text, answer, null);
        }

        /** The entry in one line, as {@code fromPerson} gives it to the AI Agent. */
        String line() {
            return switch (kind) {
                case NOTE -> "note: " + text;
                case DRIVER -> text.equals("agent") ? "the AI Agent drives now: act as you see fit"
                        : "the person drives now: only describe, find, status, pick, note and end are yours";
                case HANDS -> "the page was used by hand before step " + text + ": it may no longer be the test's";
                case COMMAND -> "ran " + text + (answer != null && answer.contains("\"error\"") ? " (refused)" : "");
            };
        }
    }

    private final List<Entry> entries = new ArrayList<>();
    private final Map<Side, String> warnings = new EnumMap<>(Side.class);
    private volatile Side driver = Side.PERSON;
    private volatile UnaryOperator<String> mask = UnaryOperator.identity();
    private volatile java.util.function.Consumer<Pairing> changed = p -> {};
    private volatile boolean withPerson = true;
    /** How many entries the AI Agent has been told about. */
    private int agentSeen;

    /** Who drives first: the AI Agent in a headless Replay, where no person is; otherwise as set, the person by default. */
    void start(boolean person, String driverSetting) {
        withPerson = person;
        driver = !person ? Side.AGENT : driverSetting == null ? Side.PERSON : Side.of(driverSetting);
    }

    /** Masks the test's secrets in what the conversation shows or saves. */
    void mask(UnaryOperator<String> newMask) {
        mask = newMask == null ? UnaryOperator.identity() : newMask;
    }

    UnaryOperator<String> mask() {
        return mask;
    }

    /** Called after every new entry: the Replay saves the conversation with its evidence. */
    void onChange(java.util.function.Consumer<Pairing> listener) {
        changed = listener == null ? p -> {} : listener;
    }

    /** Who drives now. */
    public Side driver() {
        return driver;
    }

    /** Whether a person is there: a person's Replay, with a console page. */
    public boolean withPerson() {
        return withPerson;
    }

    /**
     * The side of a command: in a headless Replay always the AI Agent; otherwise the AI Agent when
     * {@code UnifiedConsole.java} said so.
     */
    Side sender(boolean saysAgent) {
        return !withPerson || saysAgent ? Side.AGENT : Side.PERSON;
    }

    /** Why the Driver's command can't be taken from {@code from}; null when it can. */
    String refusal(Side from, String verb) {
        if (!ACTS.contains(verb) || from == driver) {
            return null;
        }
        return from == Side.AGENT
                ? "the person drives this Replay: " + verb + " is theirs; describe, find, status, pick, note and end are"
                        + " yours. Ask with note '…': the person hands it back with Let the agent drive"
                : "the AI Agent drives this Replay: press Drive to drive it yourself";
    }

    /** A note from {@code from}: its answer. */
    synchronized String note(Side from, String text) {
        if (text == null || text.isBlank()) {
            return Json.object().with("error", "note '<text>': a note for the other side, such as your hypothesis")
                    .toString();
        }
        Entry entry = add(from, Kind.NOTE, text.strip(), null);
        return Json.object().with("noted", entry.number()).toString();
    }

    /** {@code drive} or {@code let-agent-drive}: only the person changes the Driver. */
    synchronized String drive(Side from, Side to) {
        if (!withPerson) {
            return Json.object().with("error", "no person is in this Replay (vaadin.testing.replay.headless): the AI "
                    + "Agent drives").toString();
        }
        if (from != Side.PERSON) {
            return Json.object().with("error", "only the person changes who drives: ask with note '…'").toString();
        }
        if (driver != to) {
            driver = to;
            add(Side.PERSON, Kind.DRIVER, to.word(), null);
        }
        return Json.object().with("driver", to.word()).toString();
    }

    /** The page was used by hand before {@code step}, while held: both sides are warned in their next answer. */
    synchronized void handActions(String step) {
        add(Side.PERSON, Kind.HANDS, step, null);
        String warning = "the page was used by hand before step " + step + ": it may no longer be the test's";
        warnings.put(Side.PERSON, warning);
        warnings.put(Side.AGENT, warning);
    }

    /**
     * A command and its answer, recorded; the answer as {@code from} gets it: with a pending warning, and for the AI
     * Agent with what the person said or did since its last answer, under {@code fromPerson}. The person's reads are
     * not recorded: the console page reads on its own (the Found line, the rows), and the AI Agent needs their acts.
     */
    synchronized String answered(Side from, String command, String answer) {
        return answered(from, null, command, answer);
    }

    /**
     * A command and its answer, as {@link #answered(Side, String, String)}; a command {@code via} the served report
     * ({@value #VIA_REPORT}) is always recorded, reads included: the console page shows it as the person's own line.
     */
    synchronized String answered(Side from, String via, String command, String answer) {
        String verb = command.strip().split("\\s+", 2)[0];
        if (from == Side.AGENT || ACTS.contains(verb) || via != null) {
            add(from, Kind.COMMAND, command, answer, from == Side.PERSON ? via : null);
        }
        return reply(from, answer);
    }

    /** An answer to {@code from} that has its own entry, or none: a note, a change of Driver, a read. */
    synchronized String reply(Side from, String answer) {
        String warning = warnings.remove(from);
        List<String> fromPerson = new ArrayList<>();
        if (from == Side.AGENT) {
            for (int i = agentSeen; i < entries.size(); i++) {
                if (entries.get(i).from() == Side.PERSON) {
                    fromPerson.add(entries.get(i).line());
                }
            }
            agentSeen = entries.size();
        }
        if (warning == null && fromPerson.isEmpty()) {
            return answer;
        }
        Json extra = Json.object();
        if (warning != null) {
            extra.with("warning", warning);
        }
        if (!fromPerson.isEmpty()) {
            extra.with("fromPerson", fromPerson);
        }
        return merge(answer, extra.toString());
    }

    /** The JSON object {@code answer} with the fields of {@code extra} after its own. */
    static String merge(String answer, String extra) {
        String a = answer.strip();
        String e = extra.strip();
        if (!a.endsWith("}") || !e.startsWith("{") || e.equals("{}")) {
            return answer;
        }
        String head = a.substring(0, a.length() - 1).stripTrailing();
        return head + (head.endsWith("{") ? "" : ", ") + e.substring(1);
    }

    private Entry add(Side from, Kind kind, String text, String answer) {
        return add(from, kind, text, answer, null);
    }

    private Entry add(Side from, Kind kind, String text, String answer, String via) {
        Entry entry = new Entry(entries.size() + 1, Instant.now(), from, kind, text, answer, via);
        entries.add(entry);
        try {
            changed.accept(this);
        } catch (RuntimeException e) {
            // the conversation stays in memory; the evidence goes without it
        }
        return entry;
    }

    /** The entries after the first {@code after}, in order. */
    public synchronized List<Entry> since(int after) {
        return List.copyOf(entries.subList(Math.max(0, Math.min(after, entries.size())), entries.size()));
    }

    /** How many entries there are. */
    public synchronized int size() {
        return entries.size();
    }

    /** {@code {"driver": …, "entries": [{"number", "at", "from", "kind", "text", "answer"}, …]}}, masked. */
    /**
     * The conversation for the Replay's report: each entry's time, who, kind and masked text, without the answers,
     * which {@code conversation.json} keeps.
     */
    public synchronized List<Map<String, String>> said(UnaryOperator<String> mask) {
        List<Map<String, String>> said = new ArrayList<>();
        for (Entry e : entries) {
            Map<String, String> m = new java.util.LinkedHashMap<>();
            m.put("at", e.at().toString());
            m.put("from", e.from().word());
            m.put("kind", e.kind().word());
            m.put("text", mask.apply(e.text()));
            if (e.via() != null) {
                m.put("via", e.via());
            }
            said.add(m);
        }
        return said;
    }

    public String json(int after, UnaryOperator<String> mask) {
        List<Json> list = new ArrayList<>();
        for (Entry e : since(after)) {
            Json entry = Json.object().with("number", e.number()).with("at", e.at().toString())
                    .with("from", e.from().word()).with("kind", e.kind().word()).with("text", mask.apply(e.text()));
            if (e.via() != null) {
                entry.with("via", e.via());
            }
            if (e.answer() != null) {
                entry.withRaw("answer", mask.apply(e.answer()));
            }
            list.add(entry);
        }
        return Json.object().with("driver", driver.word()).with("entries", list).toString();
    }
}
