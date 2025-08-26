package fr.digi.hello.services;

import fr.digi.hello.items.Ville;

import java.util.List;

public interface VilleService {

    List<Ville> insertVille(Ville ville);

    List<Ville> modifierVille(Long idVille, Ville villeModifie);

    List<Ville> modifierVilleParNom(String nom, Ville villeModifiee);


    List<Ville> supprimerVille(Long idVille);

    List<Ville> supprimerVilleParNom(String nom);
}
