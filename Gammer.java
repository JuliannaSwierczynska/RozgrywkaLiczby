package max.vanach.lesson_1;

import java.util.*;

/**
 * Logika gry: tryby single/mixed, wieloosobowe, turniejowe (BO1/BO3/BO5),
 * przyznawanie tytulow: Lider i Mistrz, oraz podstawowe przywileje.
 */
public class Gammer
{
    private final List<Person> players;
    private final Person botStats;
    private final Person program;
    private Person currentLeader;

    public Gammer(List<Person> players, Person botStats, Person program)
    {
        this.players = players;
        this.botStats = botStats;
        this.program = program;
        this.currentLeader = findLeaderOrNull();
    }

    /* 
       Pomocnicze i przywileje
    */

    private int getMaxRange(int level, int customStart, int customEnd)
    {
        switch (level)
        {
            case 2: return 10000;
            case 3: return 1000000;
            case 4: return Math.max(0, customEnd - customStart);
            default: return 100;
        }
    }

    private int drawSecret(Random rand, int level, int customStart, int customEnd, int maxRange)
    {
        if (level == 4)
        {
            int start = Math.min(customStart, customEnd);
            int end   = Math.max(customStart, customEnd);
            return start + rand.nextInt((end - start) + 1);
        }
        return rand.nextInt(maxRange + 1);
    }

    private void przyznajLidera()
    {
        if (players.isEmpty()) return;

        Person best = players.get(0);
        for (int i = 1; i < players.size(); i++)
        {
            Person p = players.get(i);
            if (isBetterLeaderCandidate(p, best)) best = p;
        }

        for (Person p : players) p.setLeader(false);
        best.setLeader(true);
        currentLeader = best;

        System.out.println("Aktualny Lider: " + best.getNick());
    }

    private boolean isBetterLeaderCandidate(Person a, Person b)
    {
        if (a.getWins() > b.getWins()) return true;
        if (a.getWins() < b.getWins()) return false;
        int ar = a.getNajlepszyWynik() == 0 ? Integer.MAX_VALUE : a.getNajlepszyWynik();
        int br = b.getNajlepszyWynik() == 0 ? Integer.MAX_VALUE : b.getNajlepszyWynik();
        return ar < br;
    }

    private Person findLeaderOrNull()
    {
        for (Person p : players) if (p.isLeader()) return p;
        return null;
    }

    private boolean leaderStarts() { return currentLeader != null; }

    private void optionalHint(Person player, int guess, int secret)
    {
        boolean hasHintPrivilege = player.isLeader() || player.isChampion();
        if (hasHintPrivilege && guess != secret)
        {
            if (guess < secret) System.out.println("[Wskazówka] Cel jest większy niż " + guess + ".");
            else System.out.println("[Wskazówka] Cel jest mniejszy niż " + guess + ".");
        }
    }

/*
       Tryby gier – zwykłe
*/

    public void normalGame(Scanner scan, int level, int customStart, int customEnd)
    {
        Random rand = new Random();
        int maxRange = getMaxRange(level, customStart, customEnd);
        int secret   = drawSecret(rand, level, customStart, customEnd, maxRange);

        for (Person player : players)
        {
            int attempts = 0;
            int guess;
            System.out.println("\nGracz " + player.getNick() + " odgaduje liczbę!");

            do
            {
                System.out.print("Twój ruch: ");
                guess = safeNextInt(scan);
                attempts++;

                if (guess < secret) System.out.println("Za mało!");
                else if (guess > secret) System.out.println("Za dużo!");

                optionalHint(player, guess, secret);

            } while (guess != secret);

            System.out.println("Super, odgadłeś po " + attempts + " podejściach.");
            player.ustawNowyWynik(attempts);
            player.addWin();
            botStats.addLoss();
        }
        przyznajLidera();
    }

    // Tryb odwrotny: bot zgaduje liczbę gracza z zawężaniem zakresu
    public void reverseGame(Scanner scan, int level, int customStart, int customEnd)
    {
        int maxRange = getMaxRange(level, customStart, customEnd);

        for (Person player : players)
        {
            int low  = (level == 4) ? Math.min(customStart, customEnd) : 0;
            int high = (level == 4) ? Math.max(customStart, customEnd) : maxRange;

            System.out.print("\nGracz " + player.getNick() + " podaje liczbę (" + low + " .. " + high + "): ");
            int secret = safeNextInt(scan);

            int attempts = 0;
            boolean found = false;

            while (!found && low <= high)
            {
                int guess = (low + high) / 2;
                attempts++;
                System.out.println("Bot zgaduje: " + guess + " (zakres: " + low + " - " + high + ")");

                if (guess == secret)
                {
                    System.out.println("Bot odgadł wartość po " + attempts + " próbach!");
                    botStats.ustawNowyWynik(attempts);
                    botStats.addWin();
                    player.addLoss();
                    found = true;
                }
                else if (guess < secret)
                {
                    System.out.println("Za mało! Zawężam zakres do " + (guess + 1) + " - " + high);
                    low = guess + 1;
                }
                else
                {
                    System.out.println("Za dużo! Zawężam zakres do " + low + " - " + (guess - 1));
                    high = guess - 1;
                }
            }
        }
        przyznajLidera();
    }

    public void mixedGame(Scanner scan, int level, int customStart, int customEnd)
    {
        Random rand = new Random();
        int maxRange = getMaxRange(level, customStart, customEnd);
        int secret   = drawSecret(rand, level, customStart, customEnd, maxRange);

        boolean playerTurn = leaderStarts();
        int attempts = 0;
        boolean winnerFound = false;

        System.out.println("\nRozgrywka mieszana!");

        while (!winnerFound)
        {
            attempts++;
            if (playerTurn)
            {
                for (Person player : players)
                {
                    System.out.print("Ruch gracza " + player.getNick() + ": ");
                    int guess = safeNextInt(scan);
                    if (guess == secret)
                    {
                        System.out.println("Brawo, " + player.getNick() + "! Odgadłeś liczbę po " + attempts + " podejściach.");
                        player.addWin();
                        botStats.addLoss();
                        winnerFound = true;
                        break;
                    }
                    else if (guess < secret) System.out.println("Za mało!");
                    else System.out.println("Za dużo!");
                    optionalHint(player, guess, secret);
                }
            }
            else
            {
                int guess = rand.nextInt(maxRange + 1);
                System.out.println("Ruch Bota: " + guess);
                if (guess == secret)
                {
                    System.out.println("Bot odgadł wartość po " + attempts + " podejściach!");
                    botStats.addWin();
                    for (Person player : players) player.addLoss();
                    winnerFound = true;
                }
            }
            playerTurn = !playerTurn;
        }
        przyznajLidera();
    }
/*
       Tryb turniejowy
*/

    public void tournament(Scanner scan, int level, int customStart, int customEnd)
    {
        if (players.size() < 2)
        {
            System.out.println("Za mało graczy do turnieju.");
            return;
        }

        System.out.println("\nTryb turniejowy:");
        System.out.println("1 - BO1");
        System.out.println("2 - BO3");
        System.out.println("3 - BO5");
        System.out.print("Wybierz format: ");
        int formatChoice = safeNextInt(scan);
        int targetWins   = (formatChoice == 3) ? 3 : (formatChoice == 2 ? 2 : 1);

        List<Person> bracket = new ArrayList<>(players);
        Collections.shuffle(bracket, new Random());

        Person currentChampion = getCurrentChampionOrNull();

        while (bracket.size() > 1)
        {
            List<Person> nextRound = new ArrayList<>();
            for (int i = 0; i < bracket.size(); i += 2)
            {
                if (i + 1 >= bracket.size())
                {
                    nextRound.add(bracket.get(i));
                    break;
                }

                Person a = bracket.get(i);
                Person b = bracket.get(i + 1);

                Person winner = playSeries(scan, a, b, targetWins, level, customStart, customEnd);
                nextRound.add(winner);
                System.out.println("Do kolejnej rundy przechodzi: " + winner.getNick());
            }
            bracket = nextRound;
        }

        Person champion = bracket.get(0);
        System.out.println("Zwycięzca turnieju: " + champion.getNick());

        for (Person p : players) p.setChampion(false);
        champion.setChampion(true);

        if (currentChampion != null && currentChampion != champion)
        {
            System.out.println("Poprzedni mistrz (" + currentChampion.getNick() + ") traci tytuł.");
        }

        przyznajLidera();
    }

    private Person playSeries(Scanner scan, Person a, Person b, int targetWins, int level, int customStart, int customEnd)
    {
        int winsA = 0, winsB = 0;
        Random rand = new Random();

        while (winsA < targetWins && winsB < targetWins)
        {
            int maxRange = getMaxRange(level, customStart, customEnd);
            int secret   = drawSecret(rand, level, customStart, customEnd, maxRange);

            int attempts = 0;
            boolean finished = false;

            while (!finished)
            {
                attempts++;

                System.out.print("[" + a.getNick() + "] Twój ruch: ");
                int ga = safeNextInt(scan);
                if (ga == secret)
                {
                    System.out.println(a.getNick() + " wygrywa rundę po " + attempts + " podejściach!");
                    a.addWin(); b.addLoss();
                    winsA++;
                    finished = true;
                    break;
                }
                else if (ga < secret) System.out.println("Za mało!");
                else System.out.println("Za dużo!");
                optionalHint(a, ga, secret);

                System.out.print("[" + b.getNick() + "] Twój ruch: ");
                int gb = safeNextInt(scan);
                if (gb == secret)
                {
                    System.out.println(b.getNick() + " wygrywa rundę po " + attempts + " podejściach!");
                    b.addWin(); a.addLoss();
                    winsB++;
                    finished = true;
                    break;
                }
                else if (gb < secret) System.out.println("Za mało!");
                else System.out.println("Za dużo!");
                optionalHint(b, gb, secret);
            }
        }

        if (Math.abs(winsA - winsB) == 1)
        {
            if (a.isChampion() && winsB >= targetWins && winsA == targetWins - 1)
            {
                System.out.println("Mistrz " + a.getNick() + " uruchamia dodatkowe życie! Decydująca runda:");
                Person exWinner = playDecider(scan, a, b, level, customStart, customEnd);
                if (exWinner == a) winsA++; else winsB++;
            }
            else if (b.isChampion() && winsA >= targetWins && winsB == targetWins - 1)
            {
                System.out.println("Mistrz " + b.getNick() + " uruchamia dodatkowe życie! Decydująca runda:");
                Person exWinner = playDecider(scan, a, b, level, customStart, customEnd);
                if (exWinner == a) winsA++; else winsB++;
            }
        }

        return (winsA > winsB) ? a : b;
    }

    private Person playDecider(Scanner scan, Person a, Person b, int level, int customStart, int customEnd)
    {
        Random rand = new Random();
        int maxRange = getMaxRange(level, customStart, customEnd);
        int secret   = drawSecret(rand, level, customStart, customEnd, maxRange);

        int attempts = 0;
        while (true)
        {
            attempts++;
            System.out.print("[" + a.getNick() + "] Twój ruch: ");
            int ga = safeNextInt(scan);
            if (ga == secret)
            {
                System.out.println(a.getNick() + " wygrywa decydującą rundę po " + attempts + " podejściach!");
                a.addWin(); b.addLoss();
                return a;
            }
            else if (ga < secret) System.out.println("Za mało!");
            else System.out.println("Za dużo!");
            optionalHint(a, ga, secret);

            System.out.print("[" + b.getNick() + "] Twój ruch: ");
            int gb = safeNextInt(scan);
            if (gb == secret)
            {
                System.out.println(b.getNick() + " wygrywa decydującą rundę po " + attempts + " podejściach!");
                b.addWin(); a.addLoss();
                return b;
            }
            else if (gb < secret) System.out.println("Za mało!");
            else System.out.println("Za dużo!");
            optionalHint(b, gb, secret);
        }
    }
    // Aktualny mistrz znajdywanie
    private Person getCurrentChampionOrNull()
    {
        for (Person p : players)
        {
            if (p.isChampion()) return p;
        }
        return null;
    }

    /* 
       Wejście – bezpieczne int
    */

    private int safeNextInt(Scanner scan)
    {
        while (!scan.hasNextInt())
        {
            System.out.print("Wpisz liczbę całkowitą: ");
            scan.next();
        }
        return scan.nextInt();
    }
}