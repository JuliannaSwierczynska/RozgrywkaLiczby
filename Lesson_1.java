package max.vanach.lesson_1;

import java.util.*;

public class Lesson_1 
{
    public static void main(String[] args) 
    {
        Scanner scan = new Scanner(System.in);

        // Tworzymy obiekt programu
        Person program = new Person("Program");
        program.setRole("Program");

        // Ustalenie liczby graczy
        System.out.print("Podaj liczbe graczy: ");
        int liczbaGraczy = scan.nextInt();
        scan.nextLine(); // czyszczenie bufora

        List<Person> players = new ArrayList<>();
        for (int i = 1; i <= liczbaGraczy; i++) {
            System.out.print("Podaj nick gracza " + i + ": ");
            String nick = scan.nextLine();
            Person p = new Person(nick);
            p.setRole("Gracz");
            players.add(p);
        }

        // Tworzymy bota
        Person botStats = new Person("Bot");
        botStats.setRole("Bot");

        boolean kontynuuj = true;
        int level = 1; // domyślny poziom trudnosci
        int customStart = 0;
        int customEnd = 100;

        while (kontynuuj) 
        {
            // Menu wyboru trybu gry
            System.out.println("\nWybierz tryb gry:");
            System.out.println("1 - Single: gracz zgaduje liczbe bota");
            System.out.println("2 - Single: bot zgaduje liczbe gracza");
            System.out.println("3 - Multi: gra mieszana (na zmiane)");
            System.out.println("4 - Turniej (BO1/BO3/BO5)");
            int choice = scan.nextInt();

            // Menu wyboru skali trudnosci
            System.out.println("\nWskaz skale trudnosci:");
            System.out.println("1 - Prosty (0–100)");
            System.out.println("2 - Standardowy (0–10000)");
            System.out.println("3 - Zaawansowany (0–1000000)");
            System.out.println("4 - Wlasny zakres (podaj poczatek i koniec)");
            level = scan.nextInt();

            if (level == 4) {
                System.out.print("Podaj wartosc poczatkowa: ");
                customStart = scan.nextInt();
                System.out.print("Podaj wartosc koncowa: ");
                customEnd = scan.nextInt();
            }

            Gammer game = new Gammer(players, botStats, program);

            // Uruchomienie wybranego trybu gry
            if (choice == 1) {
                game.normalGame(scan, level, customStart, customEnd);
            } else if (choice == 2) {
                game.reverseGame(scan, level, customStart, customEnd);
            } else if (choice == 3) {
                game.mixedGame(scan, level, customStart, customEnd);
            } else if (choice == 4) {
                game.tournament(scan, level, customStart, customEnd);
            } else {
                System.out.println("Niewlasciwy wybor.");
            }

            // Zestawienie wynikow
            System.out.println("\nZestawienie:");
            for (Person p : players) {
                System.out.println(p.getSummary());
            }
            System.out.println(botStats.getSummary());
            System.out.println(program.getSummary());

            // pytanie o reset danych
            System.out.print("\nCzy chcesz zresetować dane graczy? (tak/nie): ");
            String reset = scan.next();
            if (reset.equalsIgnoreCase("tak")) {
                for (Person p : players) {
                    p.resetData();
                }
                botStats.resetData();
                program.resetData();
            }

            // pytanie o kolejna rozgrywke
            System.out.print("\nCzy chcesz rozegrac kolejna rozgrywke? (tak/nie): ");
            String odp = scan.next();
            kontynuuj = odp.equalsIgnoreCase("tak");
        }

        scan.close();
    }
}