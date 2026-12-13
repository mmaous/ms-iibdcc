package ma.enset.ap01.mappers;

import ma.enset.ap01.dto.CompteRequestDTO;
import ma.enset.ap01.dto.CompteResponseDTO;
import ma.enset.ap01.entities.Compte;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class CompteMapper {
    public CompteResponseDTO fromCompte(Compte compte) {
        CompteResponseDTO responseDTO = new CompteResponseDTO();
        BeanUtils.copyProperties(compte, responseDTO);
        return responseDTO;
    }

    public Compte fromCompteRequestDTO(CompteRequestDTO requestDTO) {
        Compte compte = new Compte();
        BeanUtils.copyProperties(requestDTO, compte);
        return compte;
    }
}