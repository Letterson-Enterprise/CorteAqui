package br.com.corteAqui.backend.domains.barbeiro.model;


import br.com.corteAqui.backend.domains.horario.model.Horario;
import br.com.corteAqui.backend.domains.servico.model.Servicos;
import br.com.corteAqui.backend.domains.usuario.model.Usuario;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tb_barbeiros", schema = "comum")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Barbeiro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String sobreNome;

    @Column(nullable = false, unique = true,length = 14)
    private String cpf;

    @OneToOne
    @JoinColumn(name = "idUsuario", nullable = false)
    private Usuario usuario;

    @OneToMany(mappedBy = "barbeiro", fetch = FetchType.EAGER)
    private List<Servicos> servicos = new ArrayList<>();

    @OneToMany(mappedBy = "barbeiro", fetch = FetchType.EAGER)
    private List<Horario> horarios = new ArrayList<>();

}
