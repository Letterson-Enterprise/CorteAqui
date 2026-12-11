package br.com.corteAqui.backend.repositories;

import br.com.corteAqui.backend.dtos.response.BarbeiroListagemResponseDTO;
import br.com.corteAqui.backend.models.Barbeiro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BarbeiroRepository extends JpaRepository<Barbeiro, Long> {

    Optional<Barbeiro> findByUsuarioId(Long id);

    @Query("""
            select new br.com.corteAqui.backend.dtos.response.BarbeiroListagemResponseDTO(
                b.id, b.nome, b.sobreNome
            )
            from Barbeiro b
            where b.usuario.papel.descricaoPapel = 'BARBEIRO'
            order by b.nome, b.sobreNome, b.id
            """)
    List<BarbeiroListagemResponseDTO> listarBarbeiros();
}