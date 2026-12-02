package cl.jcrsport.repository;

import cl.jcrsport.model.Boleta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {

    List<Boleta> findAllByOrderByIdDesc();

    List<Boleta> findByUsuarioIdOrderByIdDesc(Long usuarioId);
}
