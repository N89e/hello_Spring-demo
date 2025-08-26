package fr.digi.hello.services.impl;

import fr.digi.hello.HelloApplicationTest;
import fr.digi.hello.items.Ville;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = HelloApplicationTest.class)
@ActiveProfiles("test")
@Transactional
public class VilleServiceImplTest {

    @Autowired
    private VilleServiceImpl villeService;

    @Test
    public void testInsertVille() {
        Ville v = new Ville();
        v.setNom("Testville");
        v.setNbHabitants(1000);
        // Ajouter d'autres propriétés si nécessaires...

        List<Ville> villes = villeService.insertVille(v);
        assertNotNull(villes);
        assertTrue(villes.stream().anyMatch(vi -> "Testville".equals(vi.getNom())));
    }

    // Autres tests métiers...
}
