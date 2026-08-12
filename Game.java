import java.util.*;
import java.time.Year;

public class Game {

    private static Scanner scanner;

    // --- Game progress flags ---
    private static boolean hasTorch = false;   // Player picked up the torch
    private static boolean hasKey = false;     // Player found the key
    private static boolean doorOpened = false; // Fort door opened
    private static boolean escaped = false;    // Player escaped the fort
    private static boolean dead = false;       // Player died
    private static boolean easterEgg = false;  // Player found the secret room

    public static void main(String[] args) {
        scanner = new Scanner(System.in);

        System.out.println(
              " __                _   ___   __  __ \n"
            + "   / /__  ____________  _( )_____ / | ____/ / _____ ____ / /___  __________ \n"
            + "  __  / / _ \\/ ___/ ___/ / / ///___/ / /| |/ __ / | / / _ \\/ __ \\/ __/ / / / ___/ _ \\\n"
            + " / /_/ /  __/ / / / / /_/ / (__) / ___ / /_/ /| |/ / __/ / / / /_/ /_/ / / / __/ \n"
            + " \\____/\\___/_/ /_/  \\__, //____/ /_/ |_\\__,_/ |___/\\___/_/ /_/\\__/\\__,_/_/ \\___/ \n"
            + "       /____/ \n\n by: David Stefan\n");

        // Ask player information
        System.out.print("What is your name, traveler? ");
        String name = scanner.nextLine();
        System.out.print("In what year were you born? ");
        int year = scanner.nextInt();
        scanner.nextLine();
        int age = calculateAge(year);
        System.out.println("Welcome, " + name + ". You are " + age + " years old.\n");

        // Game story introduction
        System.out.println("The evening sky fades into darkness as you stand before the forest a place shrouded in whispers.\n"
            + "They say no one who enters returns.\n");

        // Story states (each represents a location)
        String[] story = new String[10];
        story[0] = "[Forest Edge]\nThe wind howls through the trees.\n"
            + "You see a narrow trail leading north.\n(Type: Go north)";
        story[1] = "[Forest Path]\nThe trail grows darker.\nTo the north, ruins rise between the trees.\n(Type: Go north or Go south)";
        story[2] = "[Ruined Fort Entrance]\nYou stand before a crumbling stone archway.\n"
            + "The wooden door is half-broken.\n(Type: Open the door or Go back)";
        story[3] = "[Inside the Fort]\nYou enter a damp hall.\nA passage leads down to the catacombs.\n"
            + "A small torch lies nearby. (Type: Take item or Go down)";
        story[4] = "[Catacomb Entrance]\nThe air is cold and heavy.\n"
            + "You can continue deeper (Type: Go north) or return upstairs (Type: Go back)";
        story[5] = "[Deep Catacombs]\nYou find an old chest glowing faintly.\n(Type: Use item to open it or Go back)";
        story[6] = "[Hidden Passage]\nYou discover a secret stone door leading outside.\n(Type: Open the door)";
        story[7] = "[Outside - Safe]\nYou step into the night. The forest seems quieter.\nYou escaped the fort!";
        story[8] = "[The Abyss]\nYou slip into a hidden pit. Your torch goes out...\nYou have died.";
        story[9] = "[Secret Room]\nYou find a strange message on the wall: 'Never gonna give you up!'\n(Type: Dance to trigger something strange...)";

        int state = 0; // Start position (forest edge)
        printStory(story[state]);

        // Main game loop
        while (!escaped && !dead && !easterEgg) {
            System.out.print("\nWhat will you do? ");
            String input = normalizeInput(scanner.nextLine());

            // Easter egg: secret command
            if (input.equals("Dance") && state == 9) {
                easterEgg = true;
                break;
            }

            // Option to quit anytime
            if (input.equals("Quit")) break;

            // State machine controlling movement and actions
            switch (state) {
                case 0: // Forest edge
                    if (input.equals("Go north")) state = 1;
                    else invalid();
                    break;
                case 1: // Forest path
                    if (input.equals("Go north")) state = 2;
                    else if (input.equals("Go south")) state = 0;
                    else invalid();
                    break;
                case 2: // Fort entrance
                    if (input.equals("Open the door")) {
                        doorOpened = true;
                        System.out.println("You push the door open. It creaks loudly.");
                        state = 3;
                    } else if (input.equals("Go back")) state = 1;
                    else invalid();
                    break;
                case 3: // Inside the fort
                    if (input.equals("Take item")) {
                        if (!hasTorch) {
                            hasTorch = true;
                            System.out.println("You pick up the torch. It flickers warmly.");
                        } else {
                            System.out.println("You already have the torch.");
                        }
                    } else if (input.equals("Go down")) {
                        if (!hasTorch) {
                            System.out.println("It is too dark to go down without a light.");
                        } else {
                            state = 4;
                        }
                    } else if (input.equals("Go back")) state = 2;
                    else invalid();
                    break;
                case 4: // Catacomb entrance
                    if (input.equals("Go north")) {
                        if (!hasTorch) state = 8; // Falls into the pit in the dark
                        else state = 5;
                    } else if (input.equals("Go back")) state = 3;
                    else invalid();
                    break;
                case 5: // Deep catacombs
                    if (input.equals("Use item")) {
                        if (hasTorch) {
                            hasKey = true;
                            System.out.println("The torchlight reveals a rusty key inside the chest.");
                            state = 6;
                        } else {
                            System.out.println("It is too dark to see what is inside.");
                        }
                    } else if (input.equals("Go north")) state = 9;
                    else if (input.equals("Go back")) state = 4;
                    else invalid();
                    break;
                case 6: // Hidden passage
                    if (input.equals("Open the door")) {
                        if (hasKey) state = 7;
                        else System.out.println("The stone door is locked. You need a key.");
                    } else if (input.equals("Go back")) state = 5;
                    else invalid();
                    break;
                case 9: // Secret room
                    if (input.equals("Go back")) state = 5;
                    else invalid();
                    break;
                default:
                    invalid();
                    break;
            }

            if (state == 7) escaped = true;
            if (state == 8) dead = true;

            printStory(story[state]);
        }

        // Endings
        if (easterEgg) {
            System.out.println("\nYou start dancing.\n"
                + "Never gonna give you up, never gonna let you down...\n"
                + "You found the secret ending, " + name + "!");
        } else if (escaped) {
            System.out.println("\nCongratulations, " + name + ". You made it out alive.");
        } else if (dead) {
            System.out.println("\nYour journey ends here, " + name + ".");
        } else {
            System.out.println("\nYou leave the story behind. Goodbye, " + name + ".");
        }

        scanner.close();
    }

    // Print a location description
    public static void printStory(String text) {
        System.out.println("\n--------------------------------------------------");
        System.out.println(text);
    }

    // Message for an unrecognized command
    public static void invalid() {
        System.out.println("You cannot do that here.");
    }

    // Make input comparisons case-insensitive ("go NORTH" -> "Go north")
    public static String normalizeInput(String input) {
        input = input.trim();
        if (input.isEmpty()) return "";
        return input.substring(0, 1).toUpperCase() + input.substring(1).toLowerCase();
    }

    // Calculate player age from birth year
    public static int calculateAge(int birthYear) {
        return Year.now().getValue() - birthYear;
    }
}
