package tn.essat.smartstockmcpserver.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.essat.smartstockmcpserver.entity.Fournisseur;

public interface FournisseurRepository extends JpaRepository<Fournisseur, Long> {
}