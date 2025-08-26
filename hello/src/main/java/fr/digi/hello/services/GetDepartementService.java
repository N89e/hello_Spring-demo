package fr.digi.hello.services;

import fr.digi.hello.exceptionPersonal.FunctionalException;
import fr.digi.hello.items.Departement;

import java.util.List;
import java.util.Optional;

public interface GetDepartementService {
    Optional<Departement> findByCode(String code) throws FunctionalException;

    List<Departement> extractDepartements() throws FunctionalException;

    Optional<Departement> extractDepartement(Long id) throws FunctionalException;

    Optional<Departement> extractDepartement(String nom) throws FunctionalException;
}
