package br.com.corteAqui.backend.email.model;

import br.com.corteAqui.backend.usuario.model.Usuario;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "tb_emails", schema = "comum")
@Data
public class Email {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private boolean statusAtivo;

    @ManyToOne
    @JoinColumn(name = "idUsuario", nullable = false)
    private Usuario usuario;
}
