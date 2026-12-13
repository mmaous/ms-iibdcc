package ma.enset.ap01.services;

import ma.enset.ap01.dto.CompteRequestDTO;
import ma.enset.ap01.dto.CompteResponseDTO;
import ma.enset.ap01.entities.Compte;
import ma.enset.ap01.mappers.CompteMapper;
import ma.enset.ap01.repositories.CompteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@Transactional
public class CompteService implements ICompteService {

    private final CompteRepository compteRepository;
    private final CompteMapper compteMapper;

    public CompteService(CompteRepository compteRepository, CompteMapper compteMapper) {
        this.compteRepository = compteRepository;
        this.compteMapper = compteMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompteResponseDTO> getAllComptes() {
        return compteRepository.findAll().stream()
                .map(compteMapper::fromCompte)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CompteResponseDTO getCompte(Long id) {
        Compte compte = compteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compte not found: " + id));
        return compteMapper.fromCompte(compte);
    }

    @Override
    public CompteResponseDTO saveCompte(CompteRequestDTO requestDTO) {
        Compte compte = compteMapper.fromCompteRequestDTO(requestDTO);
        compte.setDateCreation(new Date());
        Compte saved = compteRepository.save(compte);
        return compteMapper.fromCompte(saved);
    }

    @Override
    public CompteResponseDTO updateCompte(Long id, CompteRequestDTO requestDTO) {
        Compte existing = compteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compte not found: " + id));
        if (requestDTO.getSolde() != null) existing.setSolde(requestDTO.getSolde());
        if (requestDTO.getType() != null) existing.setType(requestDTO.getType());
        return compteMapper.fromCompte(compteRepository.save(existing));
    }

    @Override
    public void deleteCompte(Long id) {
        compteRepository.deleteById(id);
    }
}