package fr.digi.hello.services;

import fr.digi.hello.exceptionPersonal.FunctionalException;
import fr.digi.hello.items.Ville;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface GetVilleService {

    List<Ville> extractVilles();

    Ville extractVille(Long id);

    List<Ville> findByNomStartingWith(String nom) throws FunctionalException;

    List<Ville> findByPopulationGreaterThan(int min) throws FunctionalException;

    List<Ville> findByPopulationBetween(int min, int max) throws FunctionalException;

    List<Ville> findByDepartementAndPopulationGreaterThan(String codeDepartement, int min) throws FunctionalException;

    List<Ville> findByDepartementAndPopulationBetween(String codeDepartement, int min, int max) throws FunctionalException;

    List<Ville> findTopNVillesByDepartement(String codeDepartement, int n) throws FunctionalException;

    Page<Ville> findAllPaged(Pageable pageable) throws FunctionalException;
}
