package fr.digi.hello.services.impl;

import fr.digi.hello.controleurs.VilleControleur;
import fr.digi.hello.items.Departement;
import fr.digi.hello.items.Ville;
import fr.digi.hello.repository.VilleRepository;
import fr.digi.hello.services.GetVilleService;
import fr.digi.hello.services.VilleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest()
@ActiveProfiles("test")
class VilleServiceImplTest {
    @Autowired
    private GetVilleService getVilleService;

    @Autowired
    private VilleService villeService;

    @Test
    void extraireToutes() {
        Iterable<Ville> villes = getVilleService.extractVilles();
        assertTrue(villes.iterator().hasNext());
    }

    @Test
    void ajoutVille() {
        Departement dpt = new Departement();
        Ville villeNew = new Ville();
        villeNew.setNom("Marie");
        villeNew.setNbHabitants(1200);

        List<Ville> villesApresInsertion = villeService.insertVille(villeNew);

        assertNotNull(villesApresInsertion);
        assertTrue(
                villesApresInsertion.stream().anyMatch(v -> "Marie".equals(v.getNom())),
                "La ville insérée doit être présente dans la liste"
        );
    }

}