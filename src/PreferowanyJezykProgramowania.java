import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class PreferowanyJezykProgramowania extends JFrame {
    // Grupa przycisków radiowych zapewniająca wzajemne wykluczanie wyboru
    private final ButtonGroup grupaJezykow = new ButtonGroup();
    // Lista przechowująca przyciski radiowe dla ułatwienia operacji na nich
    private final List<JRadioButton> przyciskiRadiowe = new ArrayList<>();
    // Etykieta wyświetlająca wynik wyboru użytkownika
    private final JLabel etykietaWyniku = new JLabel("Wybierz język programowania:");
    // Przycisk zatwierdzający wybór i zapisujący wynik do pliku
    private final JButton przyciskZatwierdz = new JButton("Zatwierdź");
    // Przycisk wczytujący poprzednio zapisany wynik z pliku
    private final JButton przyciskWczytaj = new JButton("Wczytaj wynik");
    // Pole tekstowe do wpisania imienia użytkownika
    private final JTextField poleImie = new JTextField(20);
    // Nazwa pliku, do którego zapisywane są wyniki ankiety
    private static final String NAZWA_PLIKU = "wyborjezyka.txt";

    public PreferowanyJezykProgramowania() {
        setTitle("Ankieta – ulubiony język programowania");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 320);
        setLocationRelativeTo(null);

        String[] jezyki = {"Java", "Python", "C++", "JavaScript", "Kotlin"};

        JPanel panelGlowny = new JPanel();
        panelGlowny.setLayout(new BoxLayout(panelGlowny, BoxLayout.Y_AXIS));
        panelGlowny.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        panelGlowny.add(new JLabel("Imię:"));
        panelGlowny.add(poleImie);
        panelGlowny.add(Box.createVerticalStrut(10));
        panelGlowny.add(new JLabel("Wybierz ulubiony język:"));

        // Dynamiczne tworzenie przycisków radiowych i dodawanie ich do grupy oraz panelu
        for (String jezyk : jezyki) {
            JRadioButton pr = new JRadioButton(jezyk);
            pr.setActionCommand(jezyk);
            grupaJezykow.add(pr);
            przyciskiRadiowe.add(pr);
            panelGlowny.add(pr);
        }

        panelGlowny.add(Box.createVerticalStrut(10));
        panelGlowny.add(etykietaWyniku);
        panelGlowny.add(Box.createVerticalStrut(5));

        JPanel panelPrzyciskow = new JPanel(new FlowLayout());
        panelPrzyciskow.add(przyciskZatwierdz);
        panelPrzyciskow.add(przyciskWczytaj);
        panelGlowny.add(panelPrzyciskow);

        add(panelGlowny);

        // Rejestracja nasłuchiwaczy zdarzeń dla przycisków akcji
        przyciskZatwierdz.addActionListener(e -> zapiszWynik());
        przyciskWczytaj.addActionListener(e -> wczytajWynik());
    }

    // Zapisuje imię i wybrany język do pliku tekstowego
    private void zapiszWynik() {
        String imie = poleImie.getText().trim();
        if (imie.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Podaj imię!", "Błąd", JOptionPane.ERROR_MESSAGE);
            return;
        }
        ButtonModel wybranyModel = grupaJezykow.getSelection();
        if (wybranyModel == null) {
            JOptionPane.showMessageDialog(this, "Nie wybrano języka!", "Błąd", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String wybranyJezyk = wybranyModel.getActionCommand();
        etykietaWyniku.setText("Wybrano: " + wybranyJezyk);

        try (BufferedWriter zapisywacz = new BufferedWriter(new FileWriter(NAZWA_PLIKU))) {
            zapisywacz.write(imie + ";" + wybranyJezyk);
            JOptionPane.showMessageDialog(this, "Zapisano do pliku: " + NAZWA_PLIKU);
        } catch (IOException wyjatek) {
            JOptionPane.showMessageDialog(this, "Błąd zapisu: " + wyjatek.getMessage(), "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Odczytuje zapisany wcześniej wynik z pliku i przywraca stan formularza
    private void wczytajWynik() {
        try (BufferedReader czytnik = new BufferedReader(new FileReader(NAZWA_PLIKU))) {
            String linia = czytnik.readLine();
            if (linia != null) {
                String[] czesci = linia.split(";");
                if (czesci.length == 2) {
                    poleImie.setText(czesci[0]);
                    for (JRadioButton pr : przyciskiRadiowe) {
                        if (pr.getActionCommand().equals(czesci[1])) {
                            pr.setSelected(true);
                            break;
                        }
                    }
                    etykietaWyniku.setText("Wczytano: " + czesci[0] + " wybrał(a) " + czesci[1]);
                }
            }
        } catch (FileNotFoundException wyjatek) {
            JOptionPane.showMessageDialog(this, "Plik nie istnieje.", "Info", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException wyjatek) {
            JOptionPane.showMessageDialog(this, "Błąd odczytu: " + wyjatek.getMessage(), "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Standardowe wywołanie konstruktora okna aplikacji i ustawienie jego widoczności
        PreferowanyJezykProgramowania przyklad = new PreferowanyJezykProgramowania();
        przyklad.setVisible(true);
    }
}
