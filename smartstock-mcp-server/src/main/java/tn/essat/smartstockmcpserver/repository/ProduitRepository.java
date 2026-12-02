package tn.essat.smartstockmcpserver.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.essat.smartstockmcpserver.entity.Produit;

import java.util.List;
import java.util.Optional;

public interface ProduitRepository extends JpaRepository<Produit, Long> {

    Optional<Produit> findByReferenceIgnoreCase(String reference);

    // Recherche par mot-clé (désignation ou référence) et/ou catégorie.
    // Le service passera "" (jamais null) quand un critère n'est pas fourni.
    @Query("""
           select p from Produit p
           where (lower(p.designation) like lower(concat('%', :motCle, '%'))
                  or lower(p.reference) like lower(concat('%', :motCle, '%')))
             and (:categorie = '' or lower(p.categorie) = lower(:categorie))
           order by p.designation
           """)
    List<Produit> rechercher(@Param("motCle") String motCle,
                             @Param("categorie") String categorie);

    // Produits dont le stock est <= seuil d'alerte
    @Query("select p from Produit p where p.quantiteStock <= p.seuilAlerte order by p.quantiteStock")
    List<Produit> findProduitsEnAlerte();
}