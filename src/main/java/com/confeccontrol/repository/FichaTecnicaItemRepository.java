package com.confeccontrol.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.confeccontrol.model.FichaTecnicaItem;

public interface FichaTecnicaItemRepository extends JpaRepository<FichaTecnicaItem, Integer> {

    List<FichaTecnicaItem> findByFichaTecnica_IdFichaTecnica(Integer idFichaTecnica);

    boolean existsByFichaTecnica_IdFichaTecnicaAndMateriaPrima_IdMateriaPrima(
            Integer idFichaTecnica, Integer idMateriaPrima);

    boolean existsByFichaTecnica_IdFichaTecnicaAndMateriaPrima_IdMateriaPrimaAndIdFichaTecnicaItemNot(
            Integer idFichaTecnica, Integer idMateriaPrima, Integer idFichaTecnicaItem);
}
