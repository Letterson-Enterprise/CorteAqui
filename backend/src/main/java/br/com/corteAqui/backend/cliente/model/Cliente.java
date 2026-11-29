package br.com.corteAqui.backend.cliente.model;


import br.com.corteAqui.backend.agendamento.model.Agendamento;
import br.com.corteAqui.backend.usuario.model.Usuario;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tb_clientes", schema = "comum")
@Data
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String sobreNome;

    @OneToOne
    @JoinColumn(name = "idUsuario", nullable = false)
    private Usuario usuario;

    @OneToMany(mappedBy = "cliente", fetch = FetchType.EAGER)
    private List<Agendamento> agendamentos = new ArrayList<>();
}
