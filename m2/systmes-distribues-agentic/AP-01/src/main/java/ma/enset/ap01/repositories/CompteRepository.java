package ma.enset.ap01.repositories;


import ma.enset.ap01.entities.Compte;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompteRepository extends JpaRepository<Compte, Long> {
}