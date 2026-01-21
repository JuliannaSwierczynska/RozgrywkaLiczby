package max.vanach.lesson_1;

import java.io.*;

public class Person 
{
    private final String nick;        
    private String role;              
    private int najlepszyWynik;       
    private int wins;                 
    private int losses;               
    private int gamesPlayed;          
    private int lastDifficulty;       
    private boolean isLeader;         
    private boolean isChampion;       
    private final File plik;          

    public Person(String nick) 
    {
        this.nick = nick;
        this.role = "Gracz"; // domyślnie gracz
        this.plik = new File(nick + ".txt");
        this.najlepszyWynik = 0;
        this.wins = 0;
        this.losses = 0;
        this.gamesPlayed = 0;
        this.lastDifficulty = 1;
        this.isLeader = false;
        this.isChampion = false;
        wczytajDane();
    }

    // Gettery
    public String getNick() { return nick; }
    public String getRole() { return role; }
    public int getNajlepszyWynik() { return najlepszyWynik; }
    public int getWins() { return wins; }
    public int getLosses() { return losses; }
    public int getGamesPlayed() { return gamesPlayed; }
    public int getLastDifficulty() { return lastDifficulty; }
    public boolean isLeader() { return isLeader; }
    public boolean isChampion() { return isChampion; }

    // Settery
    public void setRole(String role) { this.role = role; }
    public void setLastDifficulty(int diff) { this.lastDifficulty = diff; }
    public void setLeader(boolean leader) { this.isLeader = leader; zapiszDane(); }
    public void setChampion(boolean champion) { this.isChampion = champion; zapiszDane(); }

    // Aktualizacja rekordu
    public void ustawNowyWynik(int wynik) 
    {
        if (wynik > 0 && (najlepszyWynik == 0 || wynik < najlepszyWynik)) {
            najlepszyWynik = wynik;
            zapiszDane();
        }
    }

    // Aktualizacja statystyk
    public void addWin() { wins++; gamesPlayed++; zapiszDane(); }
    public void addLoss() { losses++; gamesPlayed++; zapiszDane(); }

    // RESET danych
    public void resetData() {
        this.najlepszyWynik = 0;
        this.wins = 0;
        this.losses = 0;
        this.gamesPlayed = 0;
        this.lastDifficulty = 1;
        this.isLeader = false;
        this.isChampion = false;
        zapiszDane();
        System.out.println("Dane gracza " + nick + " zostały zresetowane.");
    }

    // Wczytanie danych z pliku
    private void wczytajDane() 
    {
        if (!plik.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(plik))) {
            String linia = br.readLine();
            if (linia != null) {
                String[] parts = linia.split(";");
                if (parts.length >= 1) najlepszyWynik = parseOrDefault(parts[0], 0);
                if (parts.length >= 2) wins = parseOrDefault(parts[1], 0);
                if (parts.length >= 3) losses = parseOrDefault(parts[2], 0);
                if (parts.length >= 4) gamesPlayed = parseOrDefault(parts[3], 0);
                if (parts.length >= 5) lastDifficulty = parseOrDefault(parts[4], 1);
                if (parts.length >= 6) isLeader = Boolean.parseBoolean(parts[5]);
                if (parts.length >= 7) isChampion = Boolean.parseBoolean(parts[6]);
            }
        } catch (IOException e) {
            System.out.println("Nie powiodła się próba wczytania danych z pliku.");
        }
    }

    // Zapis danych do pliku
    private void zapiszDane() 
    {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(plik))) {
            bw.write(najlepszyWynik + ";" + wins + ";" + losses + ";" + gamesPlayed + ";" + lastDifficulty + ";" + isLeader + ";" + isChampion);
        } catch (IOException e) {
            System.out.println("Nie powiodło się zapisanie danych do pliku.");
        }
    }

    // Podsumowanie gracza
    public String getSummary() 
    {
        String leaderTitle = isLeader ? " | Lider" : "";
        String championTitle = isChampion ? " | Mistrz" : "";
        return "Gracz " + nick + " (" + role + ")" + leaderTitle + championTitle +
               " | Rekord: " + najlepszyWynik +
               " prób | Wygrane: " + wins + " | Przegrane: " + losses +
               " | Rozegrane gry: " + gamesPlayed + " | Ostatni poziom: " + lastDifficulty;
    }

    // Pomocnicze parsowanie
    private int parseOrDefault(String text, int def) 
    {
        try { return Integer.parseInt(text.trim()); }
        catch (Exception e) { return def; }
    }
}
