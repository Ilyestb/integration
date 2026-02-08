package tests;

import entities.GuideLocal;
import services.ServiceGuideLocal;

import entities.Excursion;
import services.ServiceExcursion;

import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {

        ServiceGuideLocal serviceGuide = new ServiceGuideLocal();
        ServiceExcursion serviceExcursion = new ServiceExcursion();



        // Ajout
        GuideLocal guide1 = new GuideLocal("Youssef", "Français", 5, "0612345678", true);
        GuideLocal guide2 = new GuideLocal("Mourad", "Français", 4, "0612345678", true);
        GuideLocal guide3 = new GuideLocal(3,"tata", "Français", 5, "0612345678", true);
        GuideLocal guide4 = new GuideLocal(4,"Mourad", "Anglais", 4, "23078266", true);


        Excursion excursion1 = new Excursion("Randonnée Atlas", "Imlil", 6, 300.0, "Randonnée guidée dans l’Atlas", 1   );
        Excursion excursion2 = new Excursion("Ain drahem", "Ain drahem", 6, 300.0, "Randonnée guidée dans l’Atlas", 4   );
        Excursion excursion3 = new Excursion(3,"Chamel", "Ain drahem", 6, 90.0, "Randonnée guidée ", 4   );
        Excursion excursion4 = new Excursion("barbech", "Ain drahem", 6, 300.0, "Randonnée guidée dans l’Atlas", 10   );
        Excursion excursionASupprimer = new Excursion();
        excursionASupprimer.setIdExcursion(2);

        try {
            //serviceGuide.ajouter(guide1);
            //serviceGuide.modifier(guide4);
            //serviceGuide.supprimer(guide3);
            System.out.println(serviceGuide.recuperer());


            //serviceExcursion.ajouter(excursion2);
            serviceExcursion.modifier(excursion3);
            //serviceExcursion.supprimer(excursionASupprimer);
            System.out.println(serviceExcursion.recuperer());
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
