package br.com.corteAqui.backend.domains.seed.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tb_seed_controle", schema = "gerencia")
@Getter
@Setter
@NoArgsConstructor
public class ControleSeed {

    public static final Long ID_FIXO = 1L;

    @Id
    private Long id = ID_FIXO;

    private boolean horariosIniciaisCriados;
}
