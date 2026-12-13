package ma.enset.ap01.services;

import ma.enset.ap01.dto.CompteRequestDTO;
import ma.enset.ap01.dto.CompteResponseDTO;
import java.util.List;

public interface ICompteService {
    List<CompteResponseDTO> getAllComptes();
    CompteResponseDTO getCompte(Long id);
    CompteResponseDTO saveCompte(CompteRequestDTO requestDTO);
    CompteResponseDTO updateCompte(Long id, CompteRequestDTO requestDTO);
    void deleteCompte(Long id);
}
