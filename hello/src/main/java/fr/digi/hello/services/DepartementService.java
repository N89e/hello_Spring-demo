package fr.digi.hello.services;

import fr.digi.hello.items.Departement;

import java.util.List;

public interface DepartementService {
    List<Departement> insertDepartement(Departement departement);

    List<Departement> modifierDepartement(Long idDepartement, Departement departementModifie);

    List<Departement> modifierDepartementParNom(String nom, Departement departementModifie);

    List<Departement> supprimerDepartement(Long idDepartement);

    List<Departement> supprimerDepartementParNom(String nom);
}
