package tn.essat.smartstockmcpserver.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.essat.smartstockmcpserver.entity.Mouvement;

public interface MouvementRepository extends JpaRepository<Mouvement, Long> {
}