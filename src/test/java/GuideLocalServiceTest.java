import entities.GuideLocal;
import org.junit.jupiter.api.*;
import services.ServiceGuideLocal;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class GuideLocalServiceTest {

    static ServiceGuideLocal sgl ;
    int idGuide;
    @BeforeAll
    static void setUp() {
        sgl = new ServiceGuideLocal();

    }


@Test
@Order(1)
public void testAjouterGuide()throws SQLException {
        GuideLocal g = new GuideLocal("salma", "Français", 2, "12357896", true);
        sgl.ajouter(g);
        List<GuideLocal> guides =sgl.recuperer();
        assertTrue(guides.stream().anyMatch(gl->gl.getNom().equals("salma")));
        idGuide = guides.get(guides.size()-1).getIdGuide();
        System.out.println(idGuide);
}


@Test
@Order(2)
public void testModifierGuide()throws SQLException {
        GuideLocal g = new GuideLocal();
        g.setIdGuide(16);
        g.setNom("Ranim");
        g.setLangue("Arabe");
        g.setExperience(1);
        g.setContact("29371905");
        sgl.modifier(g);
    List<GuideLocal> guides =sgl.recuperer();
    assertTrue(guides.stream().anyMatch(gl->gl.getNom().equals("Ranim")));
}


@Test
@Order(3)
public void testSupprimerGuide() throws SQLException {
        GuideLocal g = new GuideLocal();
        g.setIdGuide(19);
        sgl.supprimer(g);
        List<GuideLocal> guides = sgl.recuperer();
        assertFalse(guides.stream().anyMatch(gl -> gl.getIdGuide() == idGuide));
    }




}
