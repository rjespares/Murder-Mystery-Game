import java.util.*;
import java.util.function.Predicate;


public class MurderMystery {

    static final Random RNG = new Random();
    static final Scanner IN = new Scanner(System.in);
    static final boolean FAST = System.getenv("NOPAUSE") != null;
    static final String LINE = "=".repeat(60);
    static final String THIN = "-".repeat(60);

    // ------------------------------------------------------------------
    // Classes
    // ------------------------------------------------------------------

    static class Suspect {
        String first, full, role, motiveKey, motiveLine;
        String outfit, build, place, claimed;
        boolean left, hasKey, muddy, liar, targeted;
        Suspect saw, withWhom;
    }

    static class Evidence {
        final String text;
        final Predicate<Suspect> fits; // does this clue match the given suspect?
        Evidence(String text, Predicate<Suspect> fits) {
            this.text = text;
            this.fits = fits;
        }
    }

    static class Scene {
        String title, intro, victim, crime;
        String[] places;
        String[][] suspects; // {first, full, role, motiveKey, motiveLine}
        Scene(String title, String victim, String crime, String intro,
              String[] places, String[][] suspects) {
            this.title = title;
            this.victim = victim;
            this.crime = crime;
            this.intro = intro;
            this.places = places;
            this.suspects = suspects;
        }
    }

    // ------------------------------------------------------------------
    // Scene data
    // ------------------------------------------------------------------

    static List<Scene> buildScenes() {
        List<Scene> list = new ArrayList<>();

        list.add(new Scene(
            "MANSION MURDER",
            "Don Alfonso Villareal",
            "the second-floor library",
            "It is the birthday party of Don Alfonso Villareal, the richest businessman in town.\n"
          + "Around 11:00 PM, he was found dead in the second-floor library.\n"
          + "He is believed to have been killed at 10:30 PM. The mansion is sealed and everyone is still inside.\n"
          + "The killer is one of the guests or household staff. You are the detective.",
            new String[]{"Kitchen", "Garden", "Garage", "Wine Cellar", "Balcony"},
            new String[][]{
                {"Isabel", "Isabel Villareal", "Don Alfonso's wife", "the new will",
                    "He was going to cut me out of his will. Yes, I was angry with him."},
                {"Marco", "Marco Villareal", "Don Alfonso's son", "a 2 million peso debt",
                    "I owe a syndicate 2 million pesos and Father refused to help me."},
                {"Tonyo", "Mang Tonyo", "gardener", "stolen jewelry",
                    "He accused me of stealing jewelry and said he would have me fired."},
                {"Ramon", "Atty. Ramon Cruz", "family lawyer", "a forged contract",
                    "He found out I forged a contract on his behalf."},
                {"Celia", "Celia", "maid", "a secret relationship",
                    "He found out about my secret relationship and threatened to expose it."}
            }));

        list.add(new Scene(
            "SCHOOL MYSTERY",
            "Mr. Dante Ramos",
            "the principal's office",
            "It is the night of the School Foundation Day. Mr. Dante Ramos, the strict principal,\n"
          + "was found dead in his office around 11:00 PM.\n"
          + "He is believed to have been killed at 10:30 PM. The gate is locked, so no one could leave.\n"
          + "The killer is still somewhere inside the school. You are the detective.",
            new String[]{"Library", "Gym", "Canteen", "Computer Lab", "Rooftop"},
            new String[][]{
                {"Lorna", "Ms. Lorna Dizon", "Math teacher", "grade tampering",
                    "He caught me changing students' grades."},
                {"Jericho", "Jericho Santos", "student", "being expelled",
                    "He was going to expel me after catching me cheating on an exam."},
                {"Berto", "Mang Berto", "janitor", "stolen equipment",
                    "He noticed equipment missing from the storeroom and suspected me."},
                {"Patricia", "Mrs. Patricia Lim", "PTA president", "missing PTA funds",
                    "He was looking for the missing PTA funds, and I was the one holding them."},
                {"Nestor", "Coach Nestor", "PE teacher", "illegal gambling",
                    "He found out I was running bets with the students."}
            }));

        list.add(new Scene(
            "HOTEL CRIME",
            "Mr. Henry Tan",
            "Room 808",
            "It is the anniversary celebration of Hotel Paraiso. Mr. Henry Tan, the owner,\n"
          + "was found dead in Room 808 around 11:00 PM.\n"
          + "He is believed to have been killed at 10:30 PM. The police have sealed the entire hotel.\n"
          + "The killer is still among the staff or guests. You are the detective.",
            new String[]{"Lobby", "Pool Area", "Restaurant", "Parking Lot", "Spa"},
            new String[][]{
                {"Diana", "Diana Reyes", "hotel manager", "the sale of the hotel",
                    "He was going to sell the hotel and I would lose my job as manager."},
                {"Kiko", "Kiko Bautista", "bellboy", "stolen guest belongings",
                    "He caught me taking a guest's belongings."},
                {"Sofia", "Sofia Alcantara", "guest", "a past relationship",
                    "We used to be together, and he humiliated me in public."},
                {"Gregorio", "Gregorio Uy", "business partner", "business fraud",
                    "I cheated him in our joint business and he found out."},
                {"Mika", "Mika Domingo", "receptionist", "hidden CCTV footage",
                    "He had footage showing me entering another guest's room."}
            }));

        return list;
    }

    // ------------------------------------------------------------------
    // Input / output helpers
    // ------------------------------------------------------------------

    static String ask(String prompt) {
        System.out.print(prompt);
        if (!IN.hasNextLine()) {
            System.out.println();
            System.exit(0);
        }
        return IN.nextLine().trim();
    }

    static int askInt(String prompt, int min, int max) {
        while (true) {
            String s = ask(prompt);
            try {
                int v = Integer.parseInt(s);
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) { }
            System.out.println("  Invalid input. Choose a number from " + min + " to " + max + ".");
        }
    }

    static boolean askYes(String prompt) {
        while (true) {
            String s = ask(prompt + " (y/n): ").toLowerCase();
            if (s.equals("y") || s.equals("yes")) return true;
            if (s.equals("n") || s.equals("no")) return false;
        }
    }

    static void pause(int ms) {
        if (FAST) return;
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ------------------------------------------------------------------
    // Main
    // ------------------------------------------------------------------

    public static void main(String[] args) {
        List<Scene> scenes = buildScenes();

        System.out.println(LINE);
        System.out.println("                M U R D E R  M Y S T E R Y");
        System.out.println("      A Terminal-Based Detective Investigation Game");
        System.out.println(LINE);

        boolean running = true;
        while (running) {
            System.out.println("\nMAIN MENU");
            System.out.println("  1) Start a new game");
            System.out.println("  2) View instructions");
            System.out.println("  0) Exit");
            int choice = askInt("> ", 0, 2);

            switch (choice) {
                case 1:
                    if (selectAndPlay(scenes)) {
                        running = askYes("\nPlay again?");
                    }
                    break;
                case 2:
                    printInstructions();
                    break;
                case 0:
                    running = false;
                    break;
            }
        }
        System.out.println("\nThanks for playing, Detective!");
    }

    /** Scene selection. Returns true if a case was played, false if the player went back. */
    static boolean selectAndPlay(List<Scene> scenes) {
        System.out.println("\nSELECT A CRIME SCENE");
        for (int i = 0; i < scenes.size(); i++) {
            System.out.println("  " + (i + 1) + ") Scene " + (i + 1) + ": " + scenes.get(i).title);
        }
        System.out.println("  0) Back to main menu");
        int pick = askInt("> ", 0, scenes.size());
        if (pick == 0) return false;

        play(scenes.get(pick - 1));
        return true;
    }

    static void printInstructions() {
        System.out.println("\n" + LINE);
        System.out.println(" HOW TO PLAY");
        System.out.println(LINE);
        System.out.println("  1. Choose one of three crime scenes. Each has 5 suspects.");
        System.out.println("  2. The killer is chosen at random every game, so the");
        System.out.println("     answer is never the same twice.");
        System.out.println("  3. Examine the crime scene to collect evidence (5-8 clues).");
        System.out.println("  4. Read each suspect's statements: their alibi, their");
        System.out.println("     relationship with the victim, and how they describe themselves.");
        System.out.println("  5. Compare the statements and the evidence. The killer lies,");
        System.out.println("     and the evidence points to only one suspect.");
        System.out.println("  6. Review your collected clues in the notebook at any time.");
        System.out.println("  7. When you are ready, make your final accusation.");
        System.out.println("     You only get ONE chance. Choose carefully!");
        System.out.println(LINE);
    }

    // ------------------------------------------------------------------
    // Game setup
    // ------------------------------------------------------------------

    static void play(Scene sc) {
        // --- create the suspects ---
        List<Suspect> sus = new ArrayList<>();
        for (String[] d : sc.suspects) {
            Suspect s = new Suspect();
            s.first = d[0];
            s.full = d[1];
            s.role = d[2];
            s.motiveKey = d[3];
            s.motiveLine = d[4];
            sus.add(s);
        }

        // --- pick a random killer ---
        final Suspect killer = sus.get(RNG.nextInt(sus.size()));
        List<Suspect> innocents = new ArrayList<>(sus);
        innocents.remove(killer);

        // --- outfits (unique per suspect) ---
        List<String> outfits = new ArrayList<>(Arrays.asList("red", "blue", "green", "black", "yellow"));
        Collections.shuffle(outfits, RNG);
        String[] builds = {"tall", "average height", "short"};
        for (int i = 0; i < sus.size(); i++) {
            sus.get(i).outfit = outfits.get(i);
            sus.get(i).build = builds[RNG.nextInt(builds.length)];
        }

        // --- other traits ---
        killer.left = RNG.nextBoolean();
        killer.hasKey = true;
        killer.muddy = RNG.nextBoolean();
        for (Suspect s : innocents) {
            s.left = RNG.nextInt(3) == 0;
            s.muddy = RNG.nextInt(3) == 0;
        }
        Collections.shuffle(innocents, RNG);
        innocents.get(0).hasKey = true;
        innocents.get(1).hasKey = true;

        // --- locations and alibis ---
        List<String> pl = new ArrayList<>(Arrays.asList(sc.places));
        Collections.shuffle(pl, RNG);
        for (int i = 0; i < innocents.size(); i++) {
            Suspect s = innocents.get(i);
            s.place = pl.get(i);
            s.claimed = s.place;
        }
        killer.place = sc.crime;
        final Suspect victimOfLie = innocents.get(RNG.nextInt(innocents.size()));
        victimOfLie.targeted = true;
        killer.claimed = victimOfLie.place;
        killer.withWhom = victimOfLie;
        killer.liar = true;

        for (Suspect s : innocents) {
            List<Suspect> others = new ArrayList<>(innocents);
            others.remove(s);
            s.saw = others.get(RNG.nextInt(others.size()));
        }

        // --- evidence (5 to 8 pieces) ---
        final String crime = sc.crime;
        final Suspect K = killer;
        final Suspect J = victimOfLie;
        List<Evidence> pool = new ArrayList<>();

        pool.add(new Evidence(
            "A thread of " + K.outfit + " fabric was found in the victim's hand.",
            s -> s.outfit.equals(K.outfit)));
        pool.add(new Evidence(
            "Judging by the angle of the wound, the attacker was "
                + (K.left ? "left-handed." : "right-handed."),
            s -> s.left == K.left));
        pool.add(new Evidence(
            "The door of " + crime + " was not forced. Whoever entered had a key.",
            s -> s.hasKey));
        pool.add(new Evidence(
            "Hallway CCTV shows the shadow of a " + K.build + " person heading to " + crime + ".",
            s -> s.build.equals(K.build)));
        pool.add(new Evidence(
            "Next to the body lies a paper related to " + K.motiveKey + ".",
            s -> s.motiveKey.equals(K.motiveKey)));
        pool.add(new Evidence(
            "The victim's last text message was sent to someone whose name starts with the letter '"
                + K.first.charAt(0) + "'.",
            s -> s.first.charAt(0) == K.first.charAt(0)));
        pool.add(new Evidence(
            K.muddy
                ? "Muddy shoe prints were found inside " + crime + "."
                : "Clean shoe prints with no mud were found inside " + crime + ".",
            s -> s.muddy == K.muddy));
        pool.add(new Evidence(
            "According to the CCTV in the " + J.place + ", only " + J.first
                + " was there around 10:30 PM.",
            s -> s.liar));

        Collections.shuffle(pool, RNG);
        int target = 5 + RNG.nextInt(4); // 5..8
        List<Evidence> evidence = new ArrayList<>(pool.subList(0, target));
        int next = target;
        // make sure only one suspect matches all the clues
        while (candidates(evidence, sus).size() > 1 && next < pool.size()) {
            evidence.add(pool.get(next++));
        }

        gameLoop(sc, sus, killer, evidence);
    }

    static List<Suspect> candidates(List<Evidence> ev, List<Suspect> sus) {
        List<Suspect> out = new ArrayList<>();
        for (Suspect s : sus) {
            boolean ok = true;
            for (Evidence e : ev) {
                if (!e.fits.test(s)) {
                    ok = false;
                    break;
                }
            }
            if (ok) out.add(s);
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Main investigation loop
    // ------------------------------------------------------------------

    static void gameLoop(Scene sc, List<Suspect> sus, Suspect killer, List<Evidence> evidence) {
        List<String> notes = new ArrayList<>();
        int found = 0;

        System.out.println("\n" + LINE);
        System.out.println(" CASE: " + sc.title);
        System.out.println(LINE);
        printIntro(sc);
        pause(800);

        while (true) {
            System.out.println("\n" + THIN);
            System.out.println(" Evidence: " + found + "/" + evidence.size()
                + "   |   Notebook: " + notes.size() + " entries");
            System.out.println(THIN);
            System.out.println("  INVESTIGATION MENU");
            System.out.println("  1) View suspects");
            System.out.println("  2) Read statements");
            System.out.println("  3) Examine evidence");
            System.out.println("  4) Review collected clues");
            System.out.println("  5) Make an accusation");
            System.out.println("  0) Give up");
            int c = askInt("> ", 0, 5);

            switch (c) {
                case 1:
                    printIntro(sc);
                    printSuspects(sus);
                    break;

                case 3:
                    if (found < evidence.size()) {
                        Evidence e = evidence.get(found++);
                        System.out.println("\n  You examine " + sc.crime + "...");
                        pause(900);
                        System.out.println("  EVIDENCE #" + found + ": " + e.text);
                        notes.add("[Evidence #" + found + "] " + e.text);
                    } else {
                        System.out.println("\n  There is nothing new to find at the crime scene.");
                    }
                    break;

                case 2:
                    readStatements(sc, sus, notes);
                    break;

                case 4:
                    printNotes(notes);
                    break;

                case 5:
                    if (found < evidence.size()) {
                        System.out.println("\n  You have not examined all the evidence yet ("
                            + found + "/" + evidence.size() + ").");
                        if (!askYes("  Proceed to the final accusation anyway?")) break;
                    }
                    if (accuse(sc, sus, killer, evidence)) return;
                    break;

                case 0:
                    if (askYes("\n  Are you sure you want to give up?")) {
                        System.out.println("\n  The killer was " + killer.full + ". You never caught them...");
                        return;
                    }
                    break;
            }
        }
    }

    static void printIntro(Scene sc) {
        System.out.println("\n" + sc.intro);
        System.out.println("Victim: " + sc.victim + "  |  Crime scene: " + sc.crime);
    }

    static void printSuspects(List<Suspect> sus) {
        System.out.println("\n  SUSPECTS:");
        for (int i = 0; i < sus.size(); i++) {
            Suspect s = sus.get(i);
            System.out.println("   " + (i + 1) + ". " + s.full + " - " + s.role);
        }
    }

    static void printNotes(List<String> notes) {
        System.out.println("\n" + THIN);
        System.out.println(" NOTEBOOK");
        System.out.println(THIN);
        if (notes.isEmpty()) {
            System.out.println("  (Empty. Start investigating first.)");
            return;
        }
        for (String n : notes) System.out.println("  - " + n);
    }

    // ------------------------------------------------------------------
    // Interrogation
    // ------------------------------------------------------------------

    static void readStatements(Scene sc, List<Suspect> sus, List<String> notes) {
        printSuspects(sus);
        int pick = askInt("\n  Whose statements do you want to read? (0 = back): ", 0, sus.size());
        if (pick == 0) return;
        Suspect s = sus.get(pick - 1);

        while (true) {
            System.out.println("\n  --- Statements of " + s.full + " (" + s.role + ") ---");
            System.out.println("   1) Alibi: where were you at 10:30 PM?");
            System.out.println("   2) Relationship with the victim");
            System.out.println("   3) Description of themselves that night");
            System.out.println("   0) Done");
            int q = askInt("  > ", 0, 3);
            if (q == 0) return;

            String answer;
            String label;
            if (q == 1) {
                label = "Alibi";
                answer = alibi(s);
            } else if (q == 2) {
                label = "Relationship";
                answer = s.motiveLine + " But I am not the killer!";
            } else {
                label = "Description";
                answer = "I was wearing " + s.outfit + ". I am " + s.build + ". "
                    + (s.left ? "I am left-handed. " : "I am right-handed. ")
                    + (s.hasKey ? "I have a key to " : "I do not have a key to ") + sc.crime + ". "
                    + (s.muddy ? "My shoes are muddy." : "My shoes are clean.");
            }

            System.out.println();
            pause(600);
            System.out.println("  " + s.first + ": \"" + answer + "\"");
            String entry = "[" + s.first + " - " + label + "] " + answer;
            if (!notes.contains(entry)) notes.add(entry);
        }
    }

    static String alibi(Suspect s) {
        if (s.liar) {
            return "I was in the " + s.claimed + " all night with "
                + s.withWhom.first + ". I never left.";
        }
        if (s.targeted) {
            return "I was alone in the " + s.place + " all night. No one was with me.";
        }
        return "I was in the " + s.place + " for most of the night. Before 10 PM, I saw "
            + s.saw.first + " in the " + s.saw.place + " as I walked by.";
    }

    // ------------------------------------------------------------------
    // Final accusation
    // ------------------------------------------------------------------

    /** Returns true when the game is over, false if the player backed out. */
    static boolean accuse(Scene sc, List<Suspect> sus, Suspect killer, List<Evidence> evidence) {
        System.out.println("\n" + LINE);
        System.out.println(" FINAL ACCUSATION");
        System.out.println(" You only get one chance. No take-backs.");
        System.out.println(LINE);
        printSuspects(sus);

        int pick = askInt("\n  Who is the killer? (0 = back to investigation): ", 0, sus.size());
        if (pick == 0) {
            System.out.println("\n  You step back. Keep investigating.");
            return false;
        }
        Suspect accused = sus.get(pick - 1);

        System.out.println("\n  You stand in the middle of the room. Everyone is staring at you.");
        pause(1200);
        System.out.println("  You take a deep breath...");
        pause(1200);
        System.out.println("  \"The one who killed " + sc.victim + " is none other than...\"");
        pause(1500);
        System.out.print("  ");
        for (int i = 0; i < 3; i++) {
            System.out.print(".  ");
            System.out.flush();
            pause(900);
        }
        System.out.println();
        pause(600);
        System.out.println("  \"" + accused.full.toUpperCase() + "!\"");
        pause(1500);

        System.out.println("\n" + LINE);
        if (accused == killer) {
            System.out.println(" CORRECT! YOU CAUGHT THE KILLER!");
            System.out.println(LINE);
            System.out.println("  " + killer.full + " falls to their knees and confesses.");
        } else {
            System.out.println(" WRONG! THE REAL KILLER GOT AWAY...");
            System.out.println(LINE);
            System.out.println("  " + accused.full + " is innocent. The real killer was "
                + killer.full + " (" + killer.role + ").");
        }

        System.out.println("\n  HOW TO TELL:");
        System.out.println("  - " + killer.first + " claimed to be in the " + killer.claimed
            + " with " + killer.withWhom.first + ", but "
            + killer.withWhom.first + " said they were alone there.");
        System.out.println("  - In truth, " + killer.first + " was in " + sc.crime + ".");
        System.out.println("  - Motive: " + killer.motiveLine);
        System.out.println("  - Evidence pointing to the killer:");
        for (Evidence e : evidence) {
            System.out.println("      * " + e.text);
        }
        return true;
    }
}
